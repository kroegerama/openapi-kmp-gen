package com.kroegerama.openapi.kmp.gen.spec

import com.kroegerama.openapi.kmp.gen.Constants
import com.kroegerama.openapi.kmp.gen.OptionSet
import com.kroegerama.openapi.kmp.gen.language.asConstantName
import com.kroegerama.openapi.kmp.gen.language.asFieldName
import com.kroegerama.openapi.kmp.gen.language.asFunctionName
import com.kroegerama.openapi.kmp.gen.language.asTypeName
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.PathItem
import io.swagger.v3.oas.models.SpecVersion
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.media.Discriminator
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.parameters.CookieParameter
import io.swagger.v3.oas.models.parameters.HeaderParameter
import io.swagger.v3.oas.models.parameters.Parameter
import io.swagger.v3.oas.models.parameters.PathParameter
import io.swagger.v3.oas.models.parameters.QueryParameter
import io.swagger.v3.oas.models.security.SecurityScheme
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Collections
import java.util.IdentityHashMap

typealias SchemaNameEvaluator = (List<String>) -> List<String>
typealias SchemaEmitter = (SpecSchema.NamedSpecSchema) -> Unit

class SpecConverter(
    private val spec: OpenAPI,
    private val options: OptionSet
) {

    private val modelSerialNames = mutableMapOf<List<String>, String>()
    private val modelInterfaces = mutableMapOf<List<String>, MutableList<List<String>>>()
    private val ignoredProperties = mutableMapOf<List<String>, MutableSet<String>>()

    fun convert(
        createdAt: OffsetDateTime
    ): SpecModel {
        registerSealedDiscriminatorProperties()

        val info = spec.info

        val fileHeader = with(info) {
            buildString {
                appendLine(Constants.FILE_HEADER_NOTE)
                appendLine()
                appendLine(title)
                description?.let { d -> d.split("\n").forEach { appendLine(it) } }
                appendLine("Version $version")
                contact?.run {
                    appendLine()
                    appendLine("Contact")
                    name?.let { appendLine("  $it") }
                    email?.let { appendLine("  Mail: $it") }
                    url?.let { appendLine("  URL: $it") }
                }
                license?.run {
                    appendLine()
                    appendLine("Spec License")
                    name?.let { appendLine("  $it") }
                    url?.let { appendLine("  $it") }
                }
                appendLine()
                val formattedDateTime = createdAt.format(DateTimeFormatter.RFC_1123_DATE_TIME)
                appendLine("Generated $formattedDateTime")
                appendLine(Constants.generatorInfo)
            }
        }

        return SpecModel(
            metadata = convertMetadata(info, createdAt),
            fileHeader = fileHeader,
            apis = convertApis(),
            schemas = convertSchemas(),
            modelSerialNames = modelSerialNames,
            modelInterfaces = modelInterfaces,
            securitySchemes = convertSecuritySchemes()
        )
    }

    /**
     * Registers each sealed schema's effective discriminator property, the `type` fallback included, as an
     * ignored property of its `$ref` variants. Must run before schema conversion: [convertObject] consumes
     * [ignoredProperties] in spec declaration order, so a variant declared before its sealed
     * wrapper would otherwise keep an explicit discriminator property that collides with the
     * inherited `@JsonClassDiscriminator` at runtime.
     */
    private fun registerSealedDiscriminatorProperties() {
        SpecVisitor(spec, options).visit(allComponentSchemas = true) { schema ->
            val discriminatorProperty = schema.sealedDiscriminatorName() ?: return@visit
            if (schema.shapeVariants() != null) return@visit
            schema.sealedVariants()?.forEach { variant ->
                val ref = variant.effectiveSchema().`$ref` ?: return@forEach
                ignoredProperties.getOrPut(ref.refAsTypeNames(), ::mutableSetOf) += discriminatorProperty
            }
        }
    }

    private fun convertMetadata(
        info: Info?,
        createdAt: OffsetDateTime
    ): SpecMetadata {
        val specServers = spec.servers.orEmpty()
        val servers = specServers.map { server -> server.asBaseUrl() }

        return SpecMetadata(
            title = info?.title ?: "<undefined>",
            description = info?.description,
            version = info?.version ?: "0.0.0",
            servers = servers,
            createdAt = createdAt
        )
    }

    private fun convertSecuritySchemes(): List<SpecSecurityScheme> {
        return spec.components?.securitySchemes.orEmpty().mapNotNull { (securitySchemeName, securityScheme) ->
            val type = when (securityScheme.type) {
                SecurityScheme.Type.APIKEY -> when (securityScheme.`in`) {
                    SecurityScheme.In.HEADER -> SpecSecurityScheme.Type.Header
                    SecurityScheme.In.QUERY -> SpecSecurityScheme.Type.Query
                    SecurityScheme.In.COOKIE -> SpecSecurityScheme.Type.Cookie
                    else -> return@mapNotNull null
                }

                SecurityScheme.Type.HTTP -> when (securityScheme.scheme) {
                    "bearer" -> SpecSecurityScheme.Type.Bearer
                    "basic" -> SpecSecurityScheme.Type.Basic
                    else -> return@mapNotNull null
                }

                SecurityScheme.Type.OAUTH2,
                SecurityScheme.Type.OPENIDCONNECT -> SpecSecurityScheme.Type.Bearer

                null,
                SecurityScheme.Type.MUTUALTLS -> return@mapNotNull null // not supported yet
            }

            SpecSecurityScheme(
                name = securitySchemeName.asTypeName(),
                rawName = securitySchemeName,
                propertyName = securityScheme.name,
                type = type,
                description = securityScheme.description
            )
        }
    }

    private fun convertSchemas(): List<SpecSchema.NamedSpecSchema> {
        val schemas = mutableListOf<SpecSchema.NamedSpecSchema>()
        spec.components?.schemas?.forEach { (name, schema) ->
            val typeName = name.asTypeName()
            val converted = convertNamedSchema(
                typeNames = listOf(typeName),
                schema = schema,
                schemaNameEvaluator = { names ->
                    listOf(names.joinToString(""))
                },
                schemaEmitter = { schemas += it }
            )
            schemas += converted
        }
        return schemas
    }

    private fun convertApis(): List<SpecApi> {
        val apis = mutableMapOf<String, MutableList<SpecOperation>>()

        spec.paths?.forEach { (path, pathItem) ->
            pathItem.readOperationsMap().forEach { (method, operation) ->
                val tags = operation.resolveTags()
                val specOperation = convertOperation(path, pathItem, method, operation)
                tags.forEach { tag ->
                    apis.getOrPut(tag.asTypeName(), ::mutableListOf) += specOperation
                }
            }
        }
        return apis.map { (name, operations) ->
            SpecApi(
                name = name,
                operations = operations
            )
        }
    }

    private fun convertOperation(path: String, pathItem: PathItem, method: PathItem.HttpMethod, operation: Operation): SpecOperation {
        val name = operation.operationId ?: buildString {
            append(method.name)
            append(".")
            append(path)
        }

        val allParameters = (pathItem.parameters.orEmpty() + operation.parameters.orEmpty()).map {
            convertParameter(it)
        }.groupBy { parameter ->
            parameter.name
        }.flatMap { (_, parameters) ->
            if (parameters.size > 1) {
                parameters.map { parameter ->
                    parameter.copy(
                        name = (parameter.type.name + "." + parameter.name).asFieldName()
                    )
                }
            } else {
                parameters
            }
        }.sortedBy {
            it.type.priority
        }

        val requestBody = operation.requestBody?.let { requestBody ->
            if (requestBody.`$ref` != null) {
                requireNotNull(requestBody.resolveRef(spec)) { "cannot resolve requestBody ref" }
            } else {
                requestBody
            }
        }
        val requestBodyEntry = requestBody?.let { requestBody ->
            val contentTypes = if (requestBody.`$ref` != null) {
                requireNotNull(requestBody.resolveRef(spec)) { "cannot resolve requestBody ref" }
            } else {
                requestBody
            }.content.orEmpty().entries
            contentTypes.firstOrNull { (mime, _) ->
                mime in preferredMimes
            } ?: contentTypes.firstOrNull()
        }
        val requestBodyType = requestBodyEntry?.key?.let(::convertMimeType) ?: SpecOperation.Type.Default
        val request = requestBodyEntry?.let { (_, mediaType) ->
            val schema: Schema<*>? = mediaType.schema
            if (schema == null) {
                null
            } else {
                SpecOperation.SchemaInfo(
                    type = resolveSchema(schema),
                    required = requestBody.required == true,
                    nullable = schema.isNullable(spec, null),
                    description = requestBody.description
                )
            }
        }
        val multipartParts = requestBodyEntry?.value?.takeIf {
            requestBodyType == SpecOperation.Type.Multipart
        }?.let { classifyMultipartParts(it) } ?: MultipartParts.None

        val response = operation.responses?.let {
            val (_, apiResponse) = it.entries.minByOrNull { (code, _) ->
                code.responseCodePriority
            } ?: return@let null

            val response = if (apiResponse.`$ref` != null) {
                requireNotNull(apiResponse.resolveRef(spec)) { "cannot resolve response ref" }
            } else {
                apiResponse
            }

            val description = response.description
            val contentEntries = response.content.orEmpty().entries

            val entry = contentEntries.firstOrNull { (mime, _) ->
                mime == Constants.MIME_TYPE_JSON
            } ?: contentEntries.firstOrNull()

            if (entry != null) {
                val (mime, mediaType) = entry
                val schema: Schema<*>? = mediaType.schema
                val type = if (mime == Constants.MIME_TYPE_JSON && schema != null) {
                    resolveSchema(schema)
                } else {
                    SpecSchema.Raw
                }
                SpecOperation.SchemaInfo(
                    type = type,
                    required = true,
                    // Raw maps to the plain http response, which can never be null
                    nullable = type != SpecSchema.Raw && schema != null && schema.isNullable(spec, null),
                    description = description
                )
            } else {
                SpecOperation.SchemaInfo(
                    type = SpecSchema.Unit,
                    required = true,
                    nullable = false,
                    description = description
                )
            }
        } ?: SpecOperation.SchemaInfo(
            type = SpecSchema.Unit,
            required = true,
            nullable = false,
            description = null
        )

        val securityIds = operation.security.orEmpty().ifEmpty {
            spec.security.orEmpty()
        }.flatMap { it.keys }.distinct().map {
            it.asTypeName()
        }

        val serverOverride = when {
            operation.servers != null -> operation.servers.firstOrNull()?.asBaseUrl()
            pathItem.servers != null -> pathItem.servers.firstOrNull()?.asBaseUrl()
            else -> null
        }

        return SpecOperation(
            name = name.asFunctionName(),
            method = method,
            type = requestBodyType,
            serverOverride = serverOverride,
            path = path,
            parameters = allParameters,
            body = request,
            response = response,
            deprecated = operation.deprecated ?: false,
            securityIds = securityIds,
            description = operation.description?.ifBlank { null },
            summary = operation.summary?.ifBlank { null },
            bodyFileParts = multipartParts.fileParts,
            bodyHasAmbiguousParts = multipartParts.hasAmbiguousParts,
            bodyPartContentTypes = multipartParts.contentTypes,
            bodyPartMediaTypes = multipartParts.mediaTypes
        )
    }

    private data class MultipartParts(
        val fileParts: Set<String>,
        val hasAmbiguousParts: Boolean,
        val contentTypes: Map<String, String>,
        val mediaTypes: Map<String, String>
    ) {
        companion object {
            val None = MultipartParts(emptySet(), false, emptyMap(), emptyMap())
        }
    }

    private fun classifyMultipartParts(mediaType: MediaType): MultipartParts {
        val bodySchema = mediaType.schema ?: return MultipartParts.None
        val bodyTypeNames = bodySchema.effectiveSchema().`$ref`?.refAsTypeNames()
        val properties = bodySchema.resolveProperties(
            spec = spec,
            ignoreProperties = bodyTypeNames?.let { ignoredProperties[it] }.orEmpty()
        )
        val is31 = spec.specVersion == SpecVersion.V31
        val untypedParts = mutableSetOf<String>()
        val mediaTypes = mutableMapOf<String, String>()
        properties.forEach { (name, propertySchema) ->
            val resolved = propertySchema.resolvePart()
            val target = if (resolved.getSpecType() == SpecSchemaType.Array) resolved.items?.resolvePart() else resolved
            if (target != null && target.isUntyped()) {
                untypedParts += name
            }
            target?.contentMediaType?.trim()?.takeIf { it.isNotEmpty() && '*' !in it }?.let {
                mediaTypes[name] = it
            }
        }
        val contentTypes = mediaType.encoding.orEmpty().mapNotNull { (name, encoding) ->
            if (name !in properties) return@mapNotNull null
            val entries = encoding.contentType?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
            val contentType = entries.firstOrNull { '*' !in it } ?: entries.joinToString(",").ifEmpty { null }
            contentType?.let { name to it }
        }.toMap()
        return MultipartParts(
            fileParts = if (is31) untypedParts else emptySet(),
            hasAmbiguousParts = !is31 && untypedParts.isNotEmpty(),
            contentTypes = contentTypes,
            mediaTypes = mediaTypes
        )
    }

    private fun Schema<*>.resolvePart(): Schema<*> {
        val visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
        var resolved = effectiveSchema()
        while (resolved.`$ref` != null && visited.add(resolved)) {
            resolved = (resolved.resolveRef(spec) ?: break).effectiveSchema()
        }
        return resolved
    }

    private fun Schema<*>.isUntyped(): Boolean =
        type == null && types.isNullOrEmpty() && enum.isNullOrEmpty() && getSpecType() == SpecSchemaType.Raw

    private fun convertParameter(parameter: Parameter): SpecParameter {
        if (parameter.`$ref` != null) {
            val actualParameter = parameter.resolveRef(spec)
            require(actualParameter != null) { "cannot resolve parameter ref" }
            return convertParameter(actualParameter)
        }
        require(parameter.name != null) { "parameter name must not be null $parameter" }
        return SpecParameter(
            name = parameter.name.asFieldName(),
            rawName = parameter.name,
            type = convertParameterType(parameter),
            schema = resolveSchema(parameter.schema),
            nullable = parameter.required != true,
            description = parameter.description,
            style = parameter.style ?: getDefaultParameterStyle(parameter),
            explode = parameter.explode ?: getDefaultParameterExplode(parameter)
        )
    }

    private fun resolveSchema(schema: Schema<*>): SpecSchema.SimpleType {
        val effective = schema.effectiveSchema()
        return when (val type = effective.getSpecType()) {
            SpecSchemaType.Raw -> SpecSchema.AnyComplex
            SpecSchemaType.Ref -> SpecSchema.Ref(
                typeNames = effective.`$ref`.refAsTypeNames()
            )

            is SpecSchemaType.Primitive -> SpecSchema.Primitive(
                type = type.type
            )

            SpecSchemaType.Array -> SpecSchema.Array(
                items = resolveSchema(effective.items),
                itemsNullable = effective.items.isNullable(spec, null)
            )

            SpecSchemaType.Map -> {
                val mapItemsSchema = requireNotNull(effective.additionalPropertiesSchema())
                SpecSchema.Map(
                    items = resolveSchema(mapItemsSchema),
                    itemsNullable = mapItemsSchema.isNullable(spec, null)
                )
            }

            SpecSchemaType.Enum,
            SpecSchemaType.Object,
            SpecSchemaType.Sealed -> SpecSchema.Raw
        }
    }

    private fun convertParameterType(parameter: Parameter): SpecParameter.Type = when (parameter) {
        is CookieParameter -> SpecParameter.Type.Cookie
        is HeaderParameter -> SpecParameter.Type.Header
        is PathParameter -> SpecParameter.Type.Path
        is QueryParameter -> SpecParameter.Type.Query
        else -> throw IllegalStateException("Invalid parameter type $parameter")
    }

    private fun getDefaultParameterStyle(parameter: Parameter): Parameter.StyleEnum = when (parameter) {
        is CookieParameter -> Parameter.StyleEnum.FORM
        is HeaderParameter -> Parameter.StyleEnum.SIMPLE
        is PathParameter -> Parameter.StyleEnum.SIMPLE
        is QueryParameter -> Parameter.StyleEnum.FORM
        else -> throw IllegalStateException("Invalid parameter type $parameter")
    }

    private fun getDefaultParameterExplode(parameter: Parameter): Boolean = when (parameter) {
        is CookieParameter -> true
        is HeaderParameter -> false
        is PathParameter -> false
        is QueryParameter -> true
        else -> throw IllegalStateException("Invalid parameter type $parameter")
    }

    private fun convertMimeType(mime: String): SpecOperation.Type = when (mime) {
        Constants.MIME_TYPE_JSON -> SpecOperation.Type.Default
        Constants.MIME_TYPE_MULTIPART_FORM_DATA -> SpecOperation.Type.Multipart
        Constants.MIME_TYPE_URL_ENCODED -> SpecOperation.Type.UrlEncoded
        else -> SpecOperation.Type.Unknown
    }

    private fun convertNamedSchema(
        typeNames: List<String>,
        schema: Schema<*>,
        schemaNameEvaluator: SchemaNameEvaluator,
        schemaEmitter: SchemaEmitter
    ): SpecSchema.NamedSpecSchema {
        val effective = schema.effectiveSchema()
        if (effective !== schema) {
            val converted = convertNamedSchema(
                typeNames = typeNames,
                schema = effective,
                schemaNameEvaluator = schemaNameEvaluator,
                schemaEmitter = schemaEmitter
            )
            val deprecated = schema.deprecated ?: converted.deprecated
            val description = schema.fullDescription() ?: converted.description
            return when (converted) {
                is SpecSchema.Typealias -> converted.copy(
                    deprecated = deprecated,
                    nullable = converted.nullable || schema.isNullable(spec, null),
                    description = description
                )

                is SpecSchema.Enum -> converted.copy(
                    deprecated = deprecated,
                    description = description
                )

                is SpecSchema.Object -> converted.copy(
                    deprecated = deprecated,
                    description = description
                )

                is SpecSchema.Sealed -> converted.copy(
                    deprecated = deprecated,
                    description = description
                )

                is SpecSchema.ShapeUnion -> converted.copy(
                    deprecated = deprecated,
                    description = description
                )
            }
        }
        return when (val type = schema.getSpecType()) {
            SpecSchemaType.Raw -> SpecSchema.Typealias(
                typeNames = typeNames,
                deprecated = schema.deprecated ?: false,
                nullable = schema.isNullable(spec, null),
                schema = SpecSchema.AnyComplex,
                description = schema.fullDescription()
            )

            SpecSchemaType.Ref -> SpecSchema.Typealias(
                typeNames = typeNames,
                deprecated = schema.deprecated ?: false,
                description = schema.fullDescription(),
                nullable = schema.isNullable(spec, null),
                schema = SpecSchema.Ref(
                    typeNames = schema.`$ref`.refAsTypeNames()
                )
            )

            is SpecSchemaType.Primitive -> SpecSchema.Typealias(
                typeNames = typeNames,
                deprecated = schema.deprecated ?: false,
                nullable = schema.isNullable(spec, null),
                description = schema.fullDescription(),
                schema = SpecSchema.Primitive(
                    type = type.type
                )
            )

            SpecSchemaType.Array -> SpecSchema.Typealias(
                typeNames = typeNames,
                deprecated = schema.deprecated ?: false,
                description = schema.fullDescription(),
                nullable = schema.isNullable(spec, null),
                schema = SpecSchema.Array(
                    items = convertSimpleType(
                        parentTypeNames = typeNames,
                        guessedName = "Items",
                        schema = schema.items,
                        schemaNameEvaluator = schemaNameEvaluator,
                        schemaEmitter = schemaEmitter
                    ),
                    itemsNullable = schema.items.isNullable(spec, null)
                )
            )

            SpecSchemaType.Map -> {
                val mapItemsSchema = requireNotNull(schema.additionalPropertiesSchema())
                SpecSchema.Typealias(
                    typeNames = typeNames,
                    deprecated = schema.deprecated ?: false,
                    description = schema.fullDescription(),
                    nullable = schema.isNullable(spec, null),
                    schema = SpecSchema.Map(
                        items = convertSimpleType(
                            parentTypeNames = typeNames,
                            guessedName = "Items",
                            schema = mapItemsSchema,
                            schemaNameEvaluator = schemaNameEvaluator,
                            schemaEmitter = schemaEmitter
                        ),
                        itemsNullable = mapItemsSchema.isNullable(spec, null)
                    )
                )
            }

            SpecSchemaType.Enum -> SpecSchema.Enum(
                typeNames = typeNames,
                deprecated = schema.deprecated ?: false,
                description = schema.fullDescription(),
                constants = convertEnumConstants(schema.enum)
            )

            SpecSchemaType.Object -> convertObject(
                typeNames = typeNames,
                schema = schema
            )

            SpecSchemaType.Sealed -> convertSealed(
                typeNames = typeNames,
                schema = schema
            )
        }
    }

    private fun convertSealed(
        typeNames: List<String>,
        schema: Schema<*>
    ): SpecSchema.NamedSpecSchema {
        schema.shapeVariants()?.let { return convertShapeUnion(typeNames, schema, it) }
        val discriminator: Discriminator? = schema.discriminator
        val discriminatorPropertyName = schema.sealedDiscriminatorName()!!
        val children = mutableListOf<SpecSchema.NamedSpecSchema>()

        val types: List<SpecSchema.Ref> = schema.sealedVariants().orEmpty().mapIndexed { index, rawItem ->
            val item = rawItem.effectiveSchema()
            if (item.`$ref` != null) {
                val mappedName = discriminator?.mapping.orEmpty().entries.firstOrNull { (name, ref) ->
                    ref == item.`$ref`
                }?.key ?: item.`$ref`.substringAfterLast('/')

                val refTypeNames = item.`$ref`.refAsTypeNames()
                modelSerialNames[refTypeNames] = mappedName
                modelInterfaces.getOrPut(refTypeNames, ::mutableListOf) += typeNames
                ignoredProperties.getOrPut(refTypeNames, ::mutableSetOf) += discriminatorPropertyName

                SpecSchema.Ref(
                    typeNames = refTypeNames
                )
            } else {
                val childTypeNames = typeNames + "OneOf$index"
                ignoredProperties.getOrPut(childTypeNames, ::mutableSetOf) += discriminatorPropertyName
                children += convertNamedSchema(
                    typeNames = childTypeNames,
                    schema = item,
                    schemaNameEvaluator = { it },
                    schemaEmitter = { children += it }
                )
                SpecSchema.Ref(
                    typeNames = childTypeNames
                )
            }
        }

        val sealed = SpecSchema.Sealed(
            typeNames = typeNames,
            deprecated = schema.deprecated ?: false,
            discriminator = discriminatorPropertyName,
            types = types,
            children = children,
            description = schema.fullDescription()
        )

        return sealed
    }

    /**
     * The variants of a `oneOf` without a discriminator that are told apart by JSON shape, each with the shapes it
     * covers: no shape may be covered by two variants. Returns `null` for any other `oneOf`, which stays a sealed type.
     */
    private fun Schema<*>.shapeVariants(): List<Pair<Set<SpecSchema.ShapeUnion.Shape>, Schema<*>>>? {
        if (discriminator != null || oneOf.isNullOrEmpty()) return null
        val variants = sealedVariants()?.map { variant ->
            val path: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
            path += this
            (variant.jsonShapes(path) ?: return null) to variant
        } ?: return null
        val shapes = variants.flatMap { it.first }
        if (shapes.distinct().size != shapes.size) return null
        if (shapes.all { it == SpecSchema.ShapeUnion.Shape.Object }) return null
        return variants
    }

    /**
     * The JSON shapes a value of this schema can take, or `null` when unknown or when the schema refers back to
     * a schema in [path].
     */
    private fun Schema<*>.jsonShapes(path: MutableSet<Schema<*>>): Set<SpecSchema.ShapeUnion.Shape>? {
        val effective = effectiveSchema()
        if (!path.add(effective)) return null
        val shapes = when (effective.getSpecType()) {
            SpecSchemaType.Ref -> effective.resolveRef(spec)?.jsonShapes(path)
            SpecSchemaType.Array -> setOf(SpecSchema.ShapeUnion.Shape.Array)
            is SpecSchemaType.Primitive, SpecSchemaType.Enum -> setOf(SpecSchema.ShapeUnion.Shape.Primitive)
            SpecSchemaType.Object, SpecSchemaType.Map -> setOf(SpecSchema.ShapeUnion.Shape.Object)
            SpecSchemaType.Sealed -> effective.sealedVariants().orEmpty().flatMapTo(mutableSetOf()) { variant ->
                variant.jsonShapes(path) ?: return null
            }

            SpecSchemaType.Raw -> null
        }
        path -= effective
        return shapes
    }

    private fun convertShapeUnion(
        typeNames: List<String>,
        schema: Schema<*>,
        variants: List<Pair<Set<SpecSchema.ShapeUnion.Shape>, Schema<*>>>
    ): SpecSchema.ShapeUnion = SpecSchema.ShapeUnion(
        typeNames = typeNames,
        deprecated = schema.deprecated ?: false,
        description = schema.fullDescription(),
        variants = variants.mapIndexed { index, (shapes, variant) ->
            val variantTypeNames = typeNames + "OneOf$index"
            val children = mutableListOf<SpecSchema.NamedSpecSchema>()
            // nested types are emitted into the variant's wrapper, so their names resolve under it
            val type = convertSimpleType(
                parentTypeNames = variantTypeNames,
                guessedName = "Value",
                schema = variant,
                schemaNameEvaluator = { it },
                schemaEmitter = { children += it }
            )
            SpecSchema.ShapeUnion.Variant(
                typeNames = variantTypeNames,
                shapes = shapes,
                type = type,
                children = children
            )
        }
    )

    private fun convertObject(
        typeNames: List<String>,
        schema: Schema<*>
    ): SpecSchema.Object {
        schema.requireMergeableVariant(spec) { typeNames.joinToString(".") }
        val children = mutableListOf<SpecSchema.NamedSpecSchema>()
        val requiredNames = schema.resolveRequired(spec)
        val properties = schema.resolveProperties(
            spec = spec,
            ignoreProperties = ignoredProperties[typeNames].orEmpty()
        ).map { (propertyName, propertySchema) ->
            SpecProperty(
                name = propertyName.asFieldName(),
                rawName = propertyName,
                deprecated = propertySchema.deprecated ?: propertySchema.effectiveSchema().deprecated ?: false,
                nullable = propertySchema.isNullable(
                    spec = spec,
                    required = propertyName in requiredNames
                ),
                type = convertSimpleType(
                    parentTypeNames = typeNames,
                    guessedName = propertyName.asTypeName(),
                    schema = propertySchema,
                    schemaNameEvaluator = { it },
                    schemaEmitter = { children += it }
                ),
                description = propertySchema.fullDescription() ?: propertySchema.effectiveSchema().fullDescription()
            )
        }
        val additionalProperties = schema.resolveAdditionalProperties(spec)?.let { valueSchema ->
            val usedNames = properties.flatMapTo(mutableSetOf()) { listOf(it.name, it.rawName) }
            val type = SpecSchema.Map(
                items = convertSimpleType(
                    parentTypeNames = typeNames,
                    guessedName = "AdditionalProperty".distinctPrefixFrom(children.map { it.typeNames.last() }),
                    schema = valueSchema,
                    schemaNameEvaluator = { it },
                    schemaEmitter = { children += it }
                ),
                itemsNullable = valueSchema.isNullable(spec, null)
            )
            SpecSchema.Object.AdditionalProperties(
                name = "additionalProperties".distinctFrom(usedNames),
                type = type,
                serializerName = "Serializer".distinctFrom(children.map { it.typeNames.last() }),
                ignoredKeys = ignoredProperties[typeNames].orEmpty().toSet()
            )
        }
        return SpecSchema.Object(
            typeNames = typeNames,
            deprecated = schema.deprecated ?: false,
            properties = properties,
            additionalProperties = additionalProperties,
            children = children,
            description = schema.fullDescription()
        )
    }

    private fun String.distinctFrom(used: Collection<String>): String {
        var name = this
        while (name in used) name += "_"
        return name
    }

    private fun String.distinctPrefixFrom(used: Collection<String>): String {
        var name = this
        while (used.any { it.startsWith(name) }) name += "_"
        return name
    }

    private fun convertSimpleType(
        parentTypeNames: List<String>,
        guessedName: String,
        schema: Schema<*>,
        schemaNameEvaluator: SchemaNameEvaluator,
        schemaEmitter: SchemaEmitter
    ): SpecSchema.SimpleType {
        val effective = schema.effectiveSchema()
        return when (val type = effective.getSpecType()) {
            SpecSchemaType.Raw -> SpecSchema.AnyComplex

            SpecSchemaType.Ref -> SpecSchema.Ref(
                typeNames = effective.`$ref`.refAsTypeNames()
            )

            is SpecSchemaType.Primitive -> SpecSchema.Primitive(
                type = type.type
            )

            SpecSchemaType.Array -> SpecSchema.Array(
                items = convertSimpleType(
                    parentTypeNames = parentTypeNames,
                    guessedName = guessedName + "Item",
                    schema = effective.items,
                    schemaNameEvaluator = schemaNameEvaluator,
                    schemaEmitter = schemaEmitter
                ),
                itemsNullable = effective.items.isNullable(spec, null)
            )

            SpecSchemaType.Map -> {
                val mapItemsSchema = requireNotNull(effective.additionalPropertiesSchema())
                SpecSchema.Map(
                    items = convertSimpleType(
                        parentTypeNames = parentTypeNames,
                        guessedName = guessedName + "Item",
                        schema = mapItemsSchema,
                        schemaNameEvaluator = schemaNameEvaluator,
                        schemaEmitter = schemaEmitter
                    ),
                    itemsNullable = mapItemsSchema.isNullable(spec, null)
                )
            }

            SpecSchemaType.Enum -> {
                val typeNames = schemaNameEvaluator(parentTypeNames + guessedName)
                val enum = SpecSchema.Enum(
                    typeNames = typeNames,
                    deprecated = effective.deprecated ?: false,
                    constants = convertEnumConstants(effective.enum),
                    description = effective.fullDescription()
                )
                schemaEmitter(enum)
                SpecSchema.Ref(
                    typeNames = typeNames
                )
            }

            SpecSchemaType.Object -> {
                val typeNames = schemaNameEvaluator(parentTypeNames + guessedName)
                val innerObject = convertObject(
                    typeNames = typeNames,
                    schema = effective
                )
                schemaEmitter(innerObject)
                SpecSchema.Ref(
                    typeNames = typeNames
                )
            }

            SpecSchemaType.Sealed -> {
                val typeNames = schemaNameEvaluator(parentTypeNames + guessedName)
                val innerObject = convertSealed(
                    typeNames = typeNames,
                    schema = effective
                )
                schemaEmitter(innerObject)
                SpecSchema.Ref(
                    typeNames = typeNames
                )
            }
        }
    }

    private fun convertEnumConstants(enum: List<*>): List<SpecSchema.Enum.Constant> {
        return enum.map {
            SpecSchema.Enum.Constant(
                value = it.toString(),
                name = it.toString().asConstantName()
            )
        }
    }

    companion object {
        private val String.responseCodePriority: Int
            get() = when (val c = toIntOrNull()) {
                null -> 999
                in 200..299 -> c
                else -> 1000 + c
            }
        private val SpecParameter.Type.priority: Int
            get() = when (this) {
                SpecParameter.Type.Cookie -> 0
                SpecParameter.Type.Header -> 1
                SpecParameter.Type.Path -> 2
                SpecParameter.Type.Query -> 3
            }
        private val preferredMimes: List<String> = listOf(
            Constants.MIME_TYPE_JSON,
            Constants.MIME_TYPE_MULTIPART_FORM_DATA,
            Constants.MIME_TYPE_URL_ENCODED
        )
    }
}
