package com.kroegerama.openapi.kmp.gen.poet

import com.kroegerama.openapi.kmp.gen.Constants
import com.kroegerama.openapi.kmp.gen.OptionSet
import com.kroegerama.openapi.kmp.gen.language.asFieldName
import com.kroegerama.openapi.kmp.gen.spec.SpecApi
import com.kroegerama.openapi.kmp.gen.spec.SpecModel
import com.kroegerama.openapi.kmp.gen.spec.SpecOperation
import com.kroegerama.openapi.kmp.gen.spec.SpecParameter
import com.kroegerama.openapi.kmp.gen.spec.SpecPrimitiveType
import com.kroegerama.openapi.kmp.gen.spec.SpecProperty
import com.kroegerama.openapi.kmp.gen.spec.SpecSchema
import com.kroegerama.openapi.kmp.gen.spec.SpecSecurityScheme
import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.FLOAT
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeAliasSpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.asTypeName
import com.squareup.kotlinpoet.buildCodeBlock
import com.squareup.kotlinpoet.joinToCode
import com.squareup.kotlinpoet.withIndent
import java.time.format.DateTimeFormatter

class PoetGenerator(
    private val specModel: SpecModel,
    private val options: OptionSet
) {
    private val types = PoetTypes(options)

    fun createFileSpecs(): List<FileSpec> {
        val apiFile = createApiFile()
        val authFile = createAuthFile()
        val modelFile = createModelFile()
        val servicesFile = createServicesFile()

        return listOf(
            apiFile,
            authFile,
            modelFile,
            servicesFile
        )
    }

    private fun FileSpec.Builder.addSuppressAnnotation() {
        addAnnotation(
            poetAnnotation(Suppress::class.asTypeName()) {
                addMember(
                    "%L", """
                    "ArrayInDataClass", "RedundantVisibilityModifier", "unused", "ConstPropertyName"
                """.trimIndent()
                )
            }
        )
    }

    private fun createApiFile(): FileSpec {
        return poetFile(
            packageName = options.packageName,
            fileName = types.api.simpleName
        ) {
            addFileComment("%L", specModel.fileHeader)
            addSuppressAnnotation()
            addType(createApi())
        }
    }

    private fun createAuthFile(): FileSpec {
        return poetFile(
            packageName = options.packageName,
            fileName = types.auth.simpleName
        ) {
            addFileComment("%L", specModel.fileHeader)
            addSuppressAnnotation()
            addType(createAuth())
        }
    }

    private fun createModelFile(): FileSpec {
        return poetFile(
            packageName = options.modelPackage,
            fileName = "Models"
        ) {
            addFileComment("%L", specModel.fileHeader)
            addSuppressAnnotation()

            val (types, typeAliases) = createTypes()
            addTypes(types)
            typeAliases.forEach(::addTypeAlias)
        }
    }

    private fun createServicesFile(): FileSpec {
        return poetFile(
            packageName = options.apiPackage,
            fileName = "Services"
        ) {
            addFileComment("%L", specModel.fileHeader)
            addSuppressAnnotation()
            addTypes(createServices())
        }
    }

    private fun createApi(): TypeSpec {
        return poetObject(types.api) {
            superclass(PoetTypes.ApiHolder)

            val title = poetProperty("title", STRING, KModifier.CONST) {
                initializer("%S", specModel.metadata.title)
            }
            val description = poetProperty("description", STRING, KModifier.CONST) {
                initializer("%S", specModel.metadata.description.orEmpty())
            }
            val version = poetProperty("version", STRING, KModifier.CONST) {
                initializer("%S", specModel.metadata.version)
            }
            val createdAt = poetProperty("createdAt", STRING, KModifier.CONST) {
                initializer(
                    "%S",
                    specModel.metadata.createdAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                )
            }
            val servers = poetProperty("servers", PoetTypes.ListOfKtorUrl) {
                initializer(
                    buildCodeBlock {
                        addStatement("%M(", MemberName("kotlin.collections", "listOf"))
                        withIndent {
                            specModel.metadata.servers.forEach { server ->
                                addStatement("%T(%S),", PoetTypes.KtorUrl, server)
                            }
                        }
                        addStatement(")")
                    }
                )
            }
            val baseUrl = poetProperty("baseUrl", PoetTypes.KtorUrl) {
                addModifiers(KModifier.OVERRIDE)
                mutable(true)
                initializer("servers.first()")
            }
            val setAuthProvider = poetFunSpec("setAuthProvider") {
                val auth = poetParameter("auth", types.auth) { }
                addParameter(auth)
                addStatement("setAuthProvider(auth.key, auth::provideAuthItem)")
            }
            val clearAuthProvider = poetFunSpec("clearAuthProvider") {
                val auth = poetParameter("auth", types.auth) { }
                addParameter(auth)
                addStatement("clearAuthProvider(auth.key)")
            }

            addProperties(
                listOf(
                    title,
                    description,
                    version,
                    createdAt,
                    servers,
                    baseUrl
                )
            )
            addFunctions(
                listOf(
                    setAuthProvider,
                    clearAuthProvider
                )
            )
        }
    }

    private fun createAuth(): TypeSpec {
        return poetInterface(types.auth) {
            addModifiers(KModifier.SEALED)
            val key = poetProperty("key", STRING) { }
            val provideAuthItem = poetFunSpec("provideAuthItem") {
                addModifiers(KModifier.ABSTRACT, KModifier.SUSPEND)
                returns(PoetTypes.AuthItem.nullable())
            }
            addProperty(key)
            addFunction(provideAuthItem)

            addTypes(createAuthItems())
        }
    }

    private fun createServices(): List<TypeSpec> {
        return specModel.apis.map { api ->
            createService(api)
        }
    }

    private fun createService(api: SpecApi): TypeSpec {
        return poetObject(types.apiName(api.name)) {
            addFunctions(api.operations.map(::createOperation))
        }
    }

    private fun createOperation(operation: SpecOperation): FunSpec {
        val multipartBody = operation.body?.let { typedMultipartBody(operation, it) }
        return poetFunSpec(operation.name) {
            addModifiers(KModifier.SUSPEND)

            val kdoc = listOfNotNull(
                operation.summary?.let { "**$it**" },
                "`${operation.method} ${operation.path}`",
                operation.description,
                multipartBody?.description?.ifBlank { null }
            ).joinToString("\n\n")
            addKdoc("%L", kdoc)

            val response = convertSimpleType(operation.response.type).nullable(operation.response.nullable)
            val either = PoetTypes.either(response)
            returns(
                returnType = either,
                kdoc = operation.response.description?.let { CodeBlock.of("%L", it) } ?: CodeBlock.builder().build()
            )
            if (operation.deprecated) {
                addAnnotation(deprecated())
            }
            addParameters(operation.parameters.map(::createParameter))

            if (multipartBody != null) {
                addParameters(multipartBody.parts.map(::createMultipartPartParameter))
            } else operation.body?.let { body ->
                addParameter(
                    when (operation.type) {
                        SpecOperation.Type.Default -> createBodyParameter(body)
                        SpecOperation.Type.Multipart -> createMultipartBodyParameter(body)
                        SpecOperation.Type.UrlEncoded -> createUrlEncodedBodyParameter(operation, body)
                        SpecOperation.Type.Unknown -> createAnyBodyParameter(body)
                    }
                )
            }

            val decoratorType = LambdaTypeName.get(
                receiver = PoetTypes.HttpRequestBuilder,
                returnType = UNIT
            )
            addParameter(
                poetParameter(
                    "decorator",
                    decoratorType
                ) {
                    defaultValue("{}")
                }
            )

            val responseSerializer = explicitItemSerializer(operation.response.type, operation.response.nullable)
            if (responseSerializer != null) {
                beginControlFlow(
                    "return %T.client.%M(deserializer = %L, json = %T.json)",
                    types.api,
                    PoetMembers.EitherRequest,
                    responseSerializer,
                    types.api
                )
            } else {
                beginControlFlow("return %T.client.%M", types.api, PoetMembers.EitherRequest)
            }

            addStatement("this.method = %T.parse(%S)", PoetTypes.HttpMethod, operation.method.name)

            if (operation.securityIds.isNotEmpty()) {
                val authKeysCodeBlock = buildCodeBlock {
                    addStatement("%M(", PoetMembers.AuthKeys)
                    withIndent {
                        operation.securityIds.forEach { securityId ->
                            addStatement("%T.ID,", types.auth.nestedClass(securityId))
                        }
                    }
                    addStatement(")")
                }
                addCode(authKeysCodeBlock)
            }

            operation.serverOverride?.let { override ->
                addStatement("this.url.%M(%S)", PoetMembers.TakeFrom, override)
            }

            val pathCodeBlock = buildCodeBlock {
                addStatement("this.url.%M(", PoetMembers.AppendPathSegments)
                withIndent {
                    operation.path.trimStart('/').split('/').forEach { part ->
                        if (part.startsWith('{') && part.endsWith('}')) {
                            val parameter = operation.parameters.first {
                                it.type == SpecParameter.Type.Path && "{${it.rawName}}" == part
                            }
                            val serializer = explicitSerializer(parameter.schema)
                            if (serializer != null) {
                                addStatement(
                                    "%M(value = %L, serializer = %L, explode = %L, json = %T.json),",
                                    PoetMembers.CreateSerializedPathSegment,
                                    parameter.name,
                                    serializer,
                                    parameter.explode,
                                    types.api
                                )
                            } else {
                                addStatement(
                                    "%M(value = %L, explode = %L, json = %T.json),",
                                    PoetMembers.CreateSerializedPathSegment,
                                    parameter.name,
                                    parameter.explode,
                                    types.api
                                )
                            }
                        } else {
                            addStatement("%S,", part)
                        }
                    }
                }
                addStatement(")")
            }
            addCode(pathCodeBlock)

            operation.parameters.forEach { parameter ->
                val appendParameter = when (parameter.type) {
                    SpecParameter.Type.Path -> return@forEach
                    SpecParameter.Type.Cookie -> PoetMembers.AppendSerializedCookieParameter
                    SpecParameter.Type.Header -> PoetMembers.AppendSerializedHeaderParameter
                    SpecParameter.Type.Query -> PoetMembers.AppendSerializedQueryParameter
                }
                val serializer = explicitSerializer(parameter.schema)
                if (serializer != null) {
                    addStatement(
                        "%M(name = %S, value = %L, serializer = %L, explode = %L, json = %T.json)",
                        appendParameter,
                        parameter.rawName,
                        parameter.name,
                        serializer,
                        parameter.explode,
                        types.api
                    )
                } else {
                    addStatement(
                        "%M(name = %S, value = %L, explode = %L, json = %T.json)",
                        appendParameter,
                        parameter.rawName,
                        parameter.name,
                        parameter.explode,
                        types.api
                    )
                }
            }

            if (multipartBody != null) {
                addMultipartBodyStatements(operation, multipartBody)
            } else operation.body?.let { body ->
                // an omitted optional body sends neither content type nor payload; a typed form body has no null representation
                val guardNull = !body.required || (isTypedUrlEncodedBody(operation, body) && body.acceptsNull)
                if (guardNull) {
                    beginControlFlow("if (body != null)")
                }
                addBodyStatements(operation, body)
                if (guardNull) {
                    endControlFlow()
                }
            }

            addStatement("decorator()")
            endControlFlow()
        }
    }

    private fun FunSpec.Builder.addBodyStatements(operation: SpecOperation, body: SpecOperation.SchemaInfo) {
        when (operation.type) {
            SpecOperation.Type.Default -> addStatement("%M(%T)", PoetMembers.ContentType, PoetTypes.ContentTypeApplicationJson)
            SpecOperation.Type.Multipart -> Unit // content type is added automatically by ktor
            SpecOperation.Type.UrlEncoded -> Unit // content type is added automatically by ktor
            SpecOperation.Type.Unknown -> Unit
        }
        val serializer = if (operation.type == SpecOperation.Type.Default) {
            explicitSerializer(body.type)
        } else {
            null
        }
        if (isTypedUrlEncodedBody(operation, body)) {
            addStatement("%M(body.%M(json = %T.json))", PoetMembers.RequestSetBody, PoetMembers.AsFormDataContent, types.api)
        } else if (serializer == null) {
            addStatement("%M(body)", PoetMembers.RequestSetBody)
        } else {
            // a required nullable body sends a JSON null
            addStatement("%M(value = body, serializer = %L, json = %T.json)", PoetMembers.SetSerializedBody, serializer, types.api)
        }
    }

    private fun createParameter(parameter: SpecParameter): ParameterSpec {
        return poetParameter(parameter.name, convertSimpleType(parameter.schema).nullable(parameter.nullable)) {
            val schema = parameter.schema
            when {
                parameter.nullable -> defaultValue("null")
                schema is SpecSchema.Array -> defaultValue("%M()", PoetMembers.EmptyList)
                schema is SpecSchema.Map -> defaultEmptyMap(schema)
            }
            parameter.description?.let {
                addKdoc("%L", it)
            }
        }
    }

    private fun ParameterSpec.Builder.handleSchemaInfo(info: SpecOperation.SchemaInfo) {
        val type = info.type
        when {
            info.acceptsNull -> defaultValue("null")
            type is SpecSchema.Array -> defaultValue("%M()", PoetMembers.EmptyList)
            type is SpecSchema.Map -> defaultEmptyMap(type)
        }
        info.description?.let {
            addKdoc("%L", it)
        }
    }

    private fun createMultipartBodyParameter(info: SpecOperation.SchemaInfo): ParameterSpec {
        return poetParameter("body", PoetTypes.MultiPartFormDataContent.nullable(info.acceptsNull)) {
            handleSchemaInfo(info)
        }
    }

    private fun createUrlEncodedBodyParameter(operation: SpecOperation, info: SpecOperation.SchemaInfo): ParameterSpec {
        val type = if (isTypedUrlEncodedBody(operation, info)) convertSimpleType(info.type) else PoetTypes.FormDataContent
        return poetParameter("body", type.nullable(info.acceptsNull)) {
            handleSchemaInfo(info)
        }
    }

    private fun isTypedUrlEncodedBody(operation: SpecOperation, info: SpecOperation.SchemaInfo): Boolean {
        if (operation.type != SpecOperation.Type.UrlEncoded) return false
        val ref = info.type as? SpecSchema.Ref ?: return false
        val schema = namedSchemas[ref.typeNames] as? SpecSchema.Object ?: return false
        return schema.additionalProperties == null
    }

    private enum class MultipartPartKind { File, FileList, Value }

    private class MultipartPart(
        val property: SpecProperty,
        val parameterName: String,
        val kind: MultipartPartKind,
        val nullable: Boolean,
        val itemsNullable: Boolean
    )

    private class MultipartBody(
        val required: Boolean,
        val description: String?,
        val parts: List<MultipartPart>
    )

    private fun typedMultipartBody(operation: SpecOperation, info: SpecOperation.SchemaInfo): MultipartBody? {
        if (operation.type != SpecOperation.Type.Multipart || operation.bodyHasAmbiguousParts) return null
        val ref = info.type as? SpecSchema.Ref ?: return null
        val schema = namedSchemas[ref.typeNames] as? SpecSchema.Object ?: return null
        if (schema.additionalProperties != null || schema.properties.isEmpty()) return null
        val usedNames = operation.parameters.map { it.name } + "decorator"
        val parts = schema.properties.map { property ->
            val kind = multipartPartKind(operation, property)
            val contentType = operation.bodyPartContentTypes[property.rawName]
            if (kind == MultipartPartKind.Value && contentType != null && !contentType.coversMediaType(defaultPartMediaType(property.type))) {
                return null
            }
            MultipartPart(
                property = property,
                parameterName = if (property.name in usedNames) "body.${property.name}".asFieldName() else property.name,
                kind = kind,
                nullable = property.nullable || !info.required,
                itemsNullable = (resolveAlias(property.type) as? SpecSchema.Array)?.itemsNullable == true
            )
        }
        return MultipartBody(
            required = info.required,
            description = info.description,
            parts = parts
        )
    }

    private fun multipartPartKind(operation: SpecOperation, property: SpecProperty): MultipartPartKind {
        val untyped = property.rawName in operation.bodyFileParts
        return when (val resolved = resolveAlias(property.type)) {
            is SpecSchema.Array -> if (untyped || isBinary(resolveAlias(resolved.items))) {
                MultipartPartKind.FileList
            } else {
                MultipartPartKind.Value
            }

            else -> if (untyped || isBinary(resolved)) MultipartPartKind.File else MultipartPartKind.Value
        }
    }

    private fun isBinary(simpleType: SpecSchema.SimpleType): Boolean =
        simpleType is SpecSchema.Primitive && simpleType.type == SpecPrimitiveType.Binary

    private fun String.asMediaType(): String = substringBefore(';').trim().lowercase()

    private fun String.coversMediaType(mediaType: String): Boolean {
        if ('*' !in this) return asMediaType() == mediaType
        val wildcards = setOf("*/*", "${mediaType.substringBefore('/')}/*")
        return split(',').any { it.asMediaType() in wildcards }
    }

    private fun defaultPartMediaType(simpleType: SpecSchema.SimpleType): String = when (val resolved = resolveAlias(simpleType)) {
        is SpecSchema.Primitive -> MIME_TYPE_TEXT_PLAIN
        is SpecSchema.Array -> if (resolveAlias(resolved.items) is SpecSchema.Array) {
            Constants.MIME_TYPE_JSON
        } else {
            defaultPartMediaType(resolved.items)
        }

        is SpecSchema.Ref -> if (namedSchemas[resolved.typeNames] is SpecSchema.Enum) MIME_TYPE_TEXT_PLAIN else Constants.MIME_TYPE_JSON
        else -> Constants.MIME_TYPE_JSON
    }

    private tailrec fun resolveAlias(simpleType: SpecSchema.SimpleType): SpecSchema.SimpleType {
        val alias = (simpleType as? SpecSchema.Ref)
            ?.let { namedSchemas[it.typeNames] as? SpecSchema.Typealias }
            ?: return simpleType
        return resolveAlias(alias.schema)
    }

    private fun createMultipartPartParameter(part: MultipartPart): ParameterSpec {
        val property = part.property
        val type = when (part.kind) {
            MultipartPartKind.File -> PoetTypes.FilePart
            MultipartPartKind.FileList -> LIST.parameterizedBy(PoetTypes.FilePart.nullable(part.itemsNullable))
            MultipartPartKind.Value -> convertSimpleType(property.type)
        }
        return poetParameter(part.parameterName, type.nullable(part.nullable)) {
            val schema = property.type
            when {
                part.nullable -> defaultValue("null")
                schema is SpecSchema.Array -> defaultValue("%M()", PoetMembers.EmptyList)
                schema is SpecSchema.Map -> defaultEmptyMap(schema)
            }
            property.description?.let {
                addKdoc("%L", it)
            }
        }
    }

    private fun FunSpec.Builder.addMultipartBodyStatements(operation: SpecOperation, body: MultipartBody) {
        if (!body.required) {
            // an optional body is only sent when at least one part is present
            val anyPresent = body.parts.map { CodeBlock.of("%N != null", it.parameterName) }.joinToCode(" || ")
            beginControlFlow("if (%L)", anyPresent)
        }
        val code = buildCodeBlock {
            add("%M(%T(%M·{\n", PoetMembers.RequestSetBody, PoetTypes.MultiPartFormDataContent, PoetMembers.FormData)
            withIndent {
                body.parts.forEach { part ->
                    addMultipartPart(operation, part)
                }
            }
            add("}))\n")
        }
        addCode(code)
        if (!body.required) {
            endControlFlow()
        }
    }

    private fun CodeBlock.Builder.addMultipartPart(operation: SpecOperation, part: MultipartPart) {
        val rawName = part.property.rawName
        val contentType = operation.bodyPartContentTypes[rawName]?.takeIf { '*' !in it }
            ?: operation.bodyPartMediaTypes[rawName]
            ?: MIME_TYPE_OCTET_STREAM
        if (part.kind != MultipartPartKind.Value && !contentTypeRegex.matches(contentType)) {
            throw IllegalStateException(
                "cannot generate '${operation.name}': the multipart part '$rawName' has the invalid content type '$contentType'"
            )
        }
        val defaultContentType = CodeBlock.of("%T.parse(%S)", PoetTypes.ContentType, contentType)
        when (part.kind) {
            MultipartPartKind.File -> addStatement(
                "%M(name = %S, value = %N, defaultContentType = %L)",
                PoetMembers.AppendFilePart,
                rawName,
                part.parameterName,
                defaultContentType
            )

            MultipartPartKind.FileList -> {
                beginControlFlow("%N%L.forEach", part.parameterName, if (part.nullable) "?" else "")
                addStatement("%M(name = %S, value = it, defaultContentType = %L)", PoetMembers.AppendFilePart, rawName, defaultContentType)
                endControlFlow()
            }

            MultipartPartKind.Value -> {
                val serializer = explicitSerializer(part.property.type)
                if (serializer != null) {
                    addStatement(
                        "%M(name = %S, value = %N, serializer = %L, json = %T.json)",
                        PoetMembers.AppendSerializedPart,
                        rawName,
                        part.parameterName,
                        serializer,
                        types.api
                    )
                } else {
                    addStatement(
                        "%M(name = %S, value = %N, json = %T.json)",
                        PoetMembers.AppendSerializedPart,
                        rawName,
                        part.parameterName,
                        types.api
                    )
                }
            }
        }
    }

    private fun createAnyBodyParameter(info: SpecOperation.SchemaInfo): ParameterSpec {
        return poetParameter("body", ANY.nullable(info.acceptsNull)) {
            handleSchemaInfo(info)
        }
    }

    private fun createBodyParameter(info: SpecOperation.SchemaInfo): ParameterSpec {
        return poetParameter("body", convertSimpleType(info.type).nullable(info.acceptsNull)) {
            handleSchemaInfo(info)
        }
    }

    private fun createAuthItems(): List<TypeSpec> {
        return specModel.securitySchemes.map { scheme ->
            val className = types.auth.nestedClass(scheme.name)
            poetClass(className) {
                addModifiers(KModifier.DATA)
                addSuperinterface(types.auth)
                when (scheme.type) {
                    SpecSecurityScheme.Type.Basic -> {
                        val getBasic = poetProperty(
                            "getBasic",
                            LambdaTypeName.get(
                                returnType = PoetTypes.AuthItemBasic.nullable()
                            ).copy(
                                suspending = true
                            )
                        ) {}
                        val key = poetProperty("key", STRING) {
                            addModifiers(KModifier.OVERRIDE)
                            initializer("ID")
                        }
                        val provideAuthItem = poetFunSpec("provideAuthItem") {
                            addModifiers(KModifier.OVERRIDE, KModifier.SUSPEND)
                            returns(PoetTypes.AuthItem.nullable())
                            addStatement("return getBasic()")
                        }
                        primaryConstructor(getBasic) { }
                        addProperty(key)
                        addFunction(provideAuthItem)
                    }

                    SpecSecurityScheme.Type.Bearer -> {
                        val getBearer = poetProperty(
                            "getBearer",
                            LambdaTypeName.get(
                                returnType = PoetTypes.AuthItemBearer.nullable()
                            ).copy(
                                suspending = true
                            )
                        ) {}
                        val key = poetProperty("key", STRING) {
                            addModifiers(KModifier.OVERRIDE)
                            initializer("ID")
                        }
                        val provideAuthItem = poetFunSpec("provideAuthItem") {
                            addModifiers(KModifier.OVERRIDE, KModifier.SUSPEND)
                            returns(PoetTypes.AuthItem.nullable())
                            addStatement("return getBearer()")
                        }
                        primaryConstructor(getBearer) { }
                        addProperty(key)
                        addFunction(provideAuthItem)
                    }

                    SpecSecurityScheme.Type.Header,
                    SpecSecurityScheme.Type.Query,
                    SpecSecurityScheme.Type.Cookie -> {
                        val typePart = scheme.type.name
                        val getValueName = "get${typePart}Value"

                        val getValue = poetProperty(
                            getValueName,
                            LambdaTypeName.get(
                                returnType = STRING.nullable()
                            ).copy(
                                suspending = true
                            )
                        ) {}
                        val key = poetProperty("key", STRING) {
                            addModifiers(KModifier.OVERRIDE)
                            initializer("ID")
                        }
                        val provideAuthItem = poetFunSpec("provideAuthItem") {
                            addModifiers(KModifier.OVERRIDE, KModifier.SUSPEND)
                            returns(PoetTypes.AuthItem.nullable())
                            addCode(
                                buildCodeBlock {
                                    beginControlFlow("return $getValueName()?.let {")
                                    addStatement("%T(", PoetTypes.AuthItemApiKey)
                                    withIndent {
                                        addStatement("position = %T.$typePart,", PoetTypes.AuthItemPosition)
                                        addStatement("name = %S,", scheme.propertyName)
                                        addStatement("value = it")
                                    }
                                    addStatement(")")
                                    endControlFlow()
                                }
                            )
                        }
                        primaryConstructor(getValue) { }
                        addProperty(key)
                        addFunction(provideAuthItem)
                    }
                }
                val companion = poetCompanionObject {
                    val id = poetProperty("ID", STRING) {
                        addModifiers(KModifier.CONST)
                        initializer("%S", scheme.rawName)
                    }
                    addProperty(id)
                }
                addType(companion)
            }
        }
    }

    private fun createTypes(): Pair<List<TypeSpec>, List<TypeAliasSpec>> {
        val typeAliases = mutableListOf<TypeAliasSpec>()

        fun inner(schemas: List<SpecSchema.NamedSpecSchema>): List<TypeSpec> {
            return schemas.mapNotNull { schema ->
                val name = types.modelName(*schema.typeNames.toTypedArray())
                when (schema) {
                    is SpecSchema.Enum -> poetEnum(name) {
                        addAnnotation(serializable())
                        if (schema.deprecated) {
                            addAnnotation(deprecated())
                        }
                        schema.description?.let {
                            addKdoc("%L", it)
                        }

                        addAnnotation(immutable())
                        schema.constants.forEach { constant ->
                            addEnumConstant(
                                name = constant.name,
                                typeSpec = poetAnonymousClass {
                                    addAnnotation(serialName(constant.value))
                                }
                            )
                        }
                    }

                    is SpecSchema.Object -> poetClass(name) {
                        addModifiers(KModifier.DATA)
                        val additionalProperties = schema.additionalProperties
                        if (additionalProperties != null) {
                            addAnnotation(serializable(name.nestedClass(additionalProperties.serializerName)))
                            addAnnotation(keepGeneratedSerializer())
                        } else {
                            addAnnotation(serializable())
                        }
                        if (schema.deprecated) {
                            addAnnotation(deprecated())
                        }
                        schema.description?.let {
                            addKdoc("%L", it)
                        }

                        addAnnotation(immutable())
                        specModel.modelSerialNames[schema.typeNames]?.let { serialName ->
                            addAnnotation(serialName(serialName))
                        }
                        val allProperties = schema.properties + listOfNotNull(additionalProperties?.asSpecProperty())
                        val properties: Array<PropertySpec> = allProperties.map(::convertSpecProperty).toTypedArray()
                        primaryConstructor(*properties) { idx ->
                            val prop = allProperties[idx]
                            val type = prop.type
                            when {
                                prop.nullable -> defaultValue("null")
                                type is SpecSchema.Array -> defaultValue("%M()", PoetMembers.EmptyList)
                                type is SpecSchema.Map -> defaultEmptyMap(type)
                            }
                            prop.description?.let {
                                addKdoc("%L", it)
                            }
                        }
                        addTypes(inner(schema.children))
                        if (additionalProperties != null) {
                            addType(createAdditionalPropertiesSerializer(name, additionalProperties))
                        }

                        specModel.modelInterfaces[schema.typeNames]?.let { interfaces ->
                            interfaces.forEach {
                                addSuperinterface(types.modelName(*it.toTypedArray()))
                            }
                        }
                    }

                    is SpecSchema.Sealed -> poetInterface(name) {
                        addModifiers(KModifier.SEALED)
                        addAnnotation(serializable())
                        if (schema.deprecated) {
                            addAnnotation(deprecated())
                        }
                        schema.description?.let {
                            addKdoc("%L", it)
                        }

                        addAnnotation(immutable())
                        addAnnotation(discriminator(schema.discriminator))
                        addTypes(inner(schema.children))
                    }

                    is SpecSchema.ShapeUnion -> poetInterface(name) {
                        addModifiers(KModifier.SEALED)
                        addAnnotation(serializable(name.nestedClass(SHAPE_UNION_SERIALIZER)))
                        if (schema.deprecated) {
                            addAnnotation(deprecated())
                        }
                        schema.description?.let {
                            addKdoc("%L", it)
                        }

                        addAnnotation(immutable())
                        schema.variants.forEach { variant ->
                            addType(createShapeUnionVariant(name, variant, inner(variant.children)))
                        }
                        addType(createShapeUnionSerializer(name, schema))
                    }

                    is SpecSchema.Typealias -> {
                        typeAliases += poetTypeAlias(
                            name = schema.typeNames.joinToString(""),
                            typeName = convertSimpleType(schema.schema).nullable(schema.nullable)
                        ) {
                            if (schema.deprecated) {
                                addAnnotation(deprecated())
                            }
                            schema.description?.let {
                                addKdoc("%L", it)
                            }
                        }

                        null
                    }
                }
            }
        }

        val types = inner(specModel.schemas)
        return types to typeAliases
    }

    private fun createShapeUnionVariant(
        unionName: ClassName,
        variant: SpecSchema.ShapeUnion.Variant,
        children: List<TypeSpec>
    ): TypeSpec {
        val name = types.modelName(*variant.typeNames.toTypedArray())
        val value = poetProperty("value", convertSimpleType(variant.type)) {}
        return poetClass(name) {
            addModifiers(KModifier.VALUE)
            addAnnotation(serializable())
            addAnnotation(poetAnnotation(PoetTypes.JvmInline) {})
            addAnnotation(immutable())
            addSuperinterface(unionName)
            primaryConstructor(value) { }
            addTypes(children)
        }
    }

    private fun createShapeUnionSerializer(
        unionName: ClassName,
        union: SpecSchema.ShapeUnion
    ): TypeSpec {
        return poetObject(unionName.nestedClass(SHAPE_UNION_SERIALIZER)) {
            superclass(PoetTypes.ShapeUnionSerializer.parameterizedBy(unionName))
            addSuperclassConstructorParameter("serialName = %S", union.typeNames.joinToString("."))
            val variantsByShape = union.variants.flatMap { variant -> variant.shapes.map { it to variant } }.sortedBy { it.first }
            variantsByShape.forEach { (shape, variant) ->
                val variantName = types.modelName(*variant.typeNames.toTypedArray())
                addSuperclassConstructorParameter(
                    "${shape.name.lowercase()}Variant = %T(%T::class, %T.serializer())",
                    PoetTypes.ShapeUnionSerializerVariant,
                    variantName,
                    variantName
                )
            }
        }
    }

    private fun SpecSchema.Object.AdditionalProperties.asSpecProperty() = SpecProperty(
        name = name,
        rawName = name,
        deprecated = false,
        nullable = false,
        type = type,
        description = null
    )

    private fun createAdditionalPropertiesSerializer(
        className: ClassName,
        additionalProperties: SpecSchema.Object.AdditionalProperties
    ): TypeSpec {
        return poetObject(className.nestedClass(additionalProperties.serializerName)) {
            superclass(PoetTypes.AdditionalPropertiesSerializer.parameterizedBy(className))
            addSuperclassConstructorParameter("tSerializer = generatedSerializer()")
            addSuperclassConstructorParameter("bucketName = %S", additionalProperties.name)
            if (additionalProperties.ignoredKeys.isNotEmpty()) {
                val keys = additionalProperties.ignoredKeys.map { CodeBlock.of("%S", it) }.joinToCode()
                addSuperclassConstructorParameter("ignoredKeys = %M(%L)", PoetMembers.SetOf, keys)
            }
        }
    }

    private fun ParameterSpec.Builder.defaultEmptyMap(map: SpecSchema.Map) {
        if (map.isFreeForm) {
            defaultValue("%T(%M())", PoetTypes.JsonObject, PoetMembers.EmptyMap)
        } else {
            defaultValue("%M()", PoetMembers.EmptyMap)
        }
    }

    private fun convertSpecProperty(property: SpecProperty): PropertySpec {
        val typeName = convertSimpleType(property.type).nullable(
            nullable = property.nullable
        )
        return poetProperty(property.name, typeName) {
            addAnnotation(serialName(property.rawName))
            if (property.deprecated) {
                addAnnotation(deprecated())
            }
        }
    }

    private val namedSchemas: Map<List<String>, SpecSchema.NamedSpecSchema> = buildMap {
        fun visit(schema: SpecSchema.NamedSpecSchema) {
            put(schema.typeNames, schema)
            when (schema) {
                is SpecSchema.Object -> schema.children.forEach(::visit)
                is SpecSchema.Sealed -> schema.children.forEach(::visit)
                is SpecSchema.ShapeUnion -> schema.variants.forEach { it.children.forEach(::visit) }
                else -> Unit
            }
        }
        specModel.schemas.forEach(::visit)
    }

    /**
     * Serializer expression for types whose custom serializer is attached via an annotated
     * typealias (e.g. `SerializableISO8601Instant`). Reified serializer lookup only sees the
     * underlying type and would silently fall back to its builtin serializer, so such values
     * must be serialized with an explicit serializer. Returns null when reified lookup is safe.
     */
    private fun explicitSerializer(simpleType: SpecSchema.SimpleType): CodeBlock? = when (simpleType) {
        is SpecSchema.Primitive -> PoetTypes.explicitSerializerFor(simpleType.type)?.let {
            CodeBlock.of("%T", it)
        }

        is SpecSchema.Array -> explicitItemSerializer(simpleType.items, simpleType.itemsNullable)?.let { items ->
            CodeBlock.of("%M(%L)", PoetMembers.ListSerializer, items)
        }

        is SpecSchema.Map -> explicitItemSerializer(simpleType.items, simpleType.itemsNullable)?.let { items ->
            CodeBlock.of(
                "%M(%T.%M(), %L)",
                PoetMembers.MapSerializer,
                STRING,
                PoetMembers.BuiltinSerializer,
                items
            )
        }

        is SpecSchema.Ref -> (namedSchemas[simpleType.typeNames] as? SpecSchema.Typealias)?.let { alias ->
            explicitSerializer(alias.schema)
        }

        else -> null
    }

    private fun explicitItemSerializer(items: SpecSchema.SimpleType, itemsNullable: Boolean): CodeBlock? {
        val serializer = explicitSerializer(items) ?: return null
        return if (itemsNullable || isAliasNullable(items)) {
            CodeBlock.of("%L.%M", serializer, PoetMembers.NullableSerializer)
        } else {
            serializer
        }
    }

    private fun isAliasNullable(simpleType: SpecSchema.SimpleType): Boolean {
        val alias = (simpleType as? SpecSchema.Ref)
            ?.let { namedSchemas[it.typeNames] as? SpecSchema.Typealias }
            ?: return false
        return alias.nullable || isAliasNullable(alias.schema)
    }

    private fun convertSimpleType(simpleType: SpecSchema.SimpleType): TypeName = when (simpleType) {
        is SpecSchema.Primitive -> when (simpleType.type) {
            SpecPrimitiveType.Boolean -> BOOLEAN
            SpecPrimitiveType.Int32 -> INT
            SpecPrimitiveType.Int64 -> LONG
            SpecPrimitiveType.Float -> FLOAT
            SpecPrimitiveType.Double -> DOUBLE
            SpecPrimitiveType.String -> STRING
            SpecPrimitiveType.Date -> PoetTypes.LocalDate
            SpecPrimitiveType.Time -> PoetTypes.LocalTime
            SpecPrimitiveType.DateTime -> PoetTypes.SerializableISO8601Instant
            SpecPrimitiveType.Duration -> PoetTypes.Duration
            SpecPrimitiveType.Base64 -> PoetTypes.SerializableBase64
            SpecPrimitiveType.EpochSeconds -> PoetTypes.SerializableEpochSeconds
            SpecPrimitiveType.EpochMilliseconds -> PoetTypes.SerializableEpochMilliseconds
            SpecPrimitiveType.UUID -> PoetTypes.Uuid
            SpecPrimitiveType.Binary -> STRING
        }

        is SpecSchema.Array -> LIST.parameterizedBy(
            convertSimpleType(simpleType.items).nullable(simpleType.itemsNullable)
        )

        is SpecSchema.Map -> if (simpleType.isFreeForm) {
            PoetTypes.JsonObject
        } else {
            MAP.parameterizedBy(
                STRING,
                convertSimpleType(simpleType.items).nullable(simpleType.itemsNullable)
            )
        }

        is SpecSchema.Ref -> types.modelName(*simpleType.typeNames.toTypedArray())
        is SpecSchema.AnyComplex -> PoetTypes.JsonElement
        SpecSchema.Raw -> PoetTypes.HttpResponse
        SpecSchema.Unit -> UNIT
    }

    private fun serializable() = poetAnnotation(PoetTypes.Serializable) {}

    private fun serializable(with: ClassName) = poetAnnotation(PoetTypes.Serializable) {
        addMember("with = %T::class", with)
    }

    private fun keepGeneratedSerializer() = poetAnnotation(PoetTypes.KeepGeneratedSerializer) {}

    private fun discriminator(discriminator: String) = poetAnnotation(PoetTypes.JsonClassDiscriminator) {
        addMember("%S", discriminator)
    }

    private fun serialName(name: String) = poetAnnotation(PoetTypes.SerialName) {
        addMember("%S", name)
    }

    private fun deprecated() = poetAnnotation(PoetTypes.Deprecated) {
        addMember("%S", "Deprecated via OpenAPI Spec")
    }

    private fun immutable() = poetAnnotation(PoetTypes.Immutable) {}

    companion object {
        private const val SHAPE_UNION_SERIALIZER = "Serializer"
        private const val MIME_TYPE_TEXT_PLAIN = "text/plain"
        private const val MIME_TYPE_OCTET_STREAM = "application/octet-stream"

        private const val TOKEN = "[!#$%&'*+.^_`|~0-9A-Za-z-]+"

        // type "/" subtype as RFC 7230 tokens, followed by parameters whose value is a token or a quoted string
        private val contentTypeRegex = Regex("""$TOKEN/$TOKEN(?:[ \t]*;[ \t]*$TOKEN=(?:$TOKEN|"(?:[^"\\]|\\.)*"))*""")
    }
}
