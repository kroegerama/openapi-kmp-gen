package com.kroegerama.openapi.kmp.gen.spec

import com.kroegerama.openapi.kmp.gen.Constants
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
    private val openAPI: OpenAPI
) {

    private val spec = ClassifiedSpec(openAPI)

    private val modelSerialNames = mutableMapOf<List<String>, String>()
    private val modelInterfaces = mutableMapOf<List<String>, MutableList<List<String>>>()
    private val ignoredProperties = mutableMapOf<List<String>, MutableSet<String>>()

    /** The type names of the inline schemas that are being converted. A merged schema can contain itself through a reference to its parent. */
    private val inlineTypeNames = IdentityHashMap<Schema<*>, List<String>>()

    fun convert(
        createdAt: OffsetDateTime
    ): SpecModel {
        registerDiscriminatorProperties()

        val info = openAPI.info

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
     * Fills [ignoredProperties] with the discriminator properties of all generated sealed types by converting the schemas once and discarding
     * the result. Must run before the actual conversion, because a variant can be declared before its sealed type.
     */
    private fun registerDiscriminatorProperties() {
        convertSchemas()
        modelSerialNames.clear()
        modelInterfaces.clear()
    }

    private fun convertMetadata(
        info: Info?,
        createdAt: OffsetDateTime
    ): SpecMetadata {
        val specServers = openAPI.servers.orEmpty()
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
        return openAPI.components?.securitySchemes.orEmpty().mapNotNull { (securitySchemeName, securityScheme) ->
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
        openAPI.components?.schemas?.forEach { (name, schema) ->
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

        openAPI.paths?.forEach { (path, pathItem) ->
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
                requireNotNull(requestBody.resolveRef(openAPI)) { "cannot resolve requestBody ref" }
            } else {
                requestBody
            }
        }
        val requestBodyEntry = requestBody?.let { requestBody ->
            val contentTypes = if (requestBody.`$ref` != null) {
                requireNotNull(requestBody.resolveRef(openAPI)) { "cannot resolve requestBody ref" }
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
                requireNotNull(apiResponse.resolveRef(openAPI)) { "cannot resolve response ref" }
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
            openAPI.security.orEmpty()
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
        val bodyTypeNames = bodySchema.effectiveSchema(spec).`$ref`?.refAsTypeNames()
        val properties = bodySchema.resolveProperties(
            spec = spec,
            ignoreProperties = bodyTypeNames?.let { ignoredProperties[it] }.orEmpty()
        )
        val is31 = openAPI.specVersion == SpecVersion.V31
        val fileParts = mutableSetOf<String>()
        var hasAmbiguousParts = false
        val mediaTypes = mutableMapOf<String, String>()
        properties.forEach { (name, propertySchema) ->
            val target = propertySchema.resolvePart()
            val fileVariants = target.fileVariants()
            if (fileVariants.any { is31 || it.isBinary() }) {
                fileParts += name
            } else if (fileVariants.isNotEmpty()) {
                hasAmbiguousParts = true
            }
            target.contentMediaType?.trim()?.takeIf { it.isNotEmpty() && '*' !in it }?.let {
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
            fileParts = fileParts,
            hasAmbiguousParts = hasAmbiguousParts,
            contentTypes = contentTypes,
            mediaTypes = mediaTypes
        )
    }

    // An array is sent as one part per item, so its items are the part.
    private fun Schema<*>.resolvePart(): Schema<*> {
        val resolved = resolveEffectiveSchema(spec)
        return if (resolved.getSpecType(spec) == SpecSchemaType.Array) resolved.itemsSchema().resolveEffectiveSchema(spec) else resolved
    }

    /** The binary and untyped schemas this resolved part can match, including those in nested unions. */
    private fun Schema<*>.fileVariants(
        visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
    ): List<Schema<*>> {
        if (!visited.add(this)) return emptyList()
        if (isBinary()) return listOf(this)
        if (!isUntyped()) return emptyList()
        val variants = if (this is RawUnionSchema) variants else oneOf.orEmpty() + anyOf.orEmpty()
        if (variants.isEmpty()) return listOf(this)
        return variants.flatMap { it.resolvePart().fileVariants(visited) }
    }

    private fun Schema<*>.isBinary(): Boolean = getSpecType(spec) == SpecSchemaType.Primitive(SpecPrimitiveType.Binary)

    private fun Schema<*>.isUntyped(): Boolean =
        type == null && types.isNullOrEmpty() && enum.isNullOrEmpty() && const == null && getSpecType(spec) == SpecSchemaType.Raw

    private fun convertParameter(parameter: Parameter): SpecParameter {
        if (parameter.`$ref` != null) {
            val actualParameter = parameter.resolveRef(openAPI)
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
        val effective = schema.mergedEffectiveSchema(spec)
        return when (val type = effective.getSpecType(spec)) {
            SpecSchemaType.Raw -> SpecSchema.AnyComplex
            SpecSchemaType.Ref -> SpecSchema.Ref(
                typeNames = effective.`$ref`.refAsTypeNames()
            )

            is SpecSchemaType.Primitive -> SpecSchema.Primitive(
                type = type.type
            )

            SpecSchemaType.Array -> SpecSchema.Array(
                items = resolveSchema(effective.itemsSchema()),
                itemsNullable = effective.itemsSchema().isNullable(spec, null)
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
        val effective = schema.mergedEffectiveSchema(spec)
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
        return when (val type = schema.getSpecType(spec)) {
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
                        guessedName = elementName(),
                        schema = schema.itemsSchema(),
                        schemaNameEvaluator = schemaNameEvaluator,
                        schemaEmitter = schemaEmitter
                    ),
                    itemsNullable = schema.itemsSchema().isNullable(spec, null)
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
                            guessedName = elementName(),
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
        val discriminator: Discriminator? = schema.discriminator
        // fails for a reference that can't be resolved, which the classification treats as an object
        if (discriminator == null) schema.sealedVariants(spec)?.forEach { it.resolveEffectiveSchema(spec) }
        schema.shapeVariants(spec)?.let { return convertShapeUnion(typeNames, schema, it) }
        val discriminatorPropertyName = discriminator?.propertyName ?: Constants.DEFAULT_DISCRIMINATOR
        val children = mutableListOf<SpecSchema.NamedSpecSchema>()

        val types: List<SpecSchema.Ref> = schema.sealedVariants(spec).orEmpty().mapIndexed { index, rawItem ->
            val item = rawItem.effectiveSchema(spec)
            if (item.`$ref` != null) {
                val schemaName = item.`$ref`.substringAfterLast('/')
                val refTypeNames = item.withoutNullableAlias().`$ref`.refAsTypeNames()
                if (discriminator == null) {
                    // a class has one serial name, and the one of a union with a discriminator takes precedence
                    modelSerialNames.putIfAbsent(refTypeNames, item.defaultSerialName(spec) ?: schemaName)
                } else {
                    modelSerialNames[refTypeNames] = discriminator.mapping.orEmpty().entries.firstOrNull { (_, ref) ->
                        ref == item.`$ref`
                    }?.key ?: schemaName
                }
                modelInterfaces.getOrPut(refTypeNames, ::mutableListOf) += typeNames
                ignoredProperties.getOrPut(refTypeNames, ::mutableSetOf) += discriminatorPropertyName

                SpecSchema.Ref(
                    typeNames = refTypeNames
                )
            } else {
                val childTypeNames = typeNames + "OneOf$index"
                modelSerialNames[childTypeNames] = item.constantValue(spec, discriminatorPropertyName) ?: childTypeNames.last()
                modelInterfaces.getOrPut(childTypeNames, ::mutableListOf) += typeNames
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

    // A component that only adds `null` to a referenced schema generates a typealias, which can't implement a sealed type.
    private fun Schema<*>.withoutNullableAlias(): Schema<*> {
        val target = spec.findSchema(`$ref`)?.takeIf { it.singleNonNullVariant(spec) != null } ?: return this
        return target.effectiveSchema(spec).takeIf { it.`$ref` != null } ?: this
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
                deprecated = propertySchema.deprecated ?: propertySchema.effectiveSchema(spec).deprecated ?: false,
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
                description = propertySchema.fullDescription() ?: propertySchema.effectiveSchema(spec).fullDescription()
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
        val effective = schema.mergedEffectiveSchema(spec)
        inlineTypeNames[effective]?.let { return SpecSchema.Ref(typeNames = it) }
        return when (val type = effective.getSpecType(spec)) {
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
                    guessedName = elementName(guessedName),
                    schema = effective.itemsSchema(),
                    schemaNameEvaluator = schemaNameEvaluator,
                    schemaEmitter = schemaEmitter
                ),
                itemsNullable = effective.itemsSchema().isNullable(spec, null)
            )

            SpecSchemaType.Map -> {
                val mapItemsSchema = requireNotNull(effective.additionalPropertiesSchema())
                SpecSchema.Map(
                    items = convertSimpleType(
                        parentTypeNames = parentTypeNames,
                        guessedName = elementName(guessedName),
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
                inlineTypeNames[effective] = typeNames
                val innerObject = convertObject(
                    typeNames = typeNames,
                    schema = effective
                )
                inlineTypeNames -= effective
                schemaEmitter(innerObject)
                SpecSchema.Ref(
                    typeNames = typeNames
                )
            }

            SpecSchemaType.Sealed -> {
                val typeNames = schemaNameEvaluator(parentTypeNames + guessedName)
                inlineTypeNames[effective] = typeNames
                val innerObject = convertSealed(
                    typeNames = typeNames,
                    schema = effective
                )
                inlineTypeNames -= effective
                schemaEmitter(innerObject)
                SpecSchema.Ref(
                    typeNames = typeNames
                )
            }
        }
    }

    /** Values that share a constant name are told apart by the codes of their leading symbols (`-name` is `U002D_NAME`) or a trailing underscore. */
    private fun convertEnumConstants(enum: List<*>): List<SpecSchema.Enum.Constant> {
        val symbols = enum.filterNotNull().map { it.toString() }.associateWith { value ->
            value.takeWhile { it !in 'a'..'z' && it !in 'A'..'Z' && it !in '0'..'9' }
        }
        val names = mutableMapOf<String, String>()
        // the value with the fewest leading symbols keeps the plain name, regardless of the order in the spec
        symbols.entries.sortedBy { it.value.length }.forEach { (value, prefix) ->
            val plainName = value.asConstantName()
            val name = if (plainName in names.values && prefix.isNotEmpty() && prefix != value) {
                prefix.asConstantName() + "_" + plainName.removePrefix("_")
            } else {
                plainName
            }
            names[value] = name.distinctFrom(names.values)
        }
        return symbols.keys.map { SpecSchema.Enum.Constant(value = it, name = names.getValue(it)) }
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
