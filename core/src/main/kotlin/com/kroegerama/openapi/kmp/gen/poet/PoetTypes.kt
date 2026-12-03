package com.kroegerama.openapi.kmp.gen.poet

import com.kroegerama.openapi.kmp.gen.OptionSet
import com.kroegerama.openapi.kmp.gen.spec.SpecPrimitiveType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.MemberName.Companion.member
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName

private const val COMPANION_PACKAGE = "com.kroegerama.openapi.kmp.gen.companion"

class PoetTypes(
    private val options: OptionSet
) {
    val api = ClassName(options.packageName, "Api")
    val auth = ClassName(options.packageName, "Auth")

    fun modelName(vararg name: String) = ClassName(options.modelPackage, *name)

    fun apiName(name: String) = ClassName(options.apiPackage, name + "Api")

    companion object {
        private const val KTOR_HTTP_PACKAGE = "io.ktor.http"
        val KtorUrl = ClassName(KTOR_HTTP_PACKAGE, "Url")
        val HttpMethod = ClassName(KTOR_HTTP_PACKAGE, "HttpMethod")
        val HttpResponse = ClassName("io.ktor.client.statement", "HttpResponse")
        val HttpRequestBuilder = ClassName("io.ktor.client.request", "HttpRequestBuilder")
        val ListOfKtorUrl = LIST.parameterizedBy(KtorUrl)

        private const val KTOR_CLIENT_REQUEST_FORMS = "io.ktor.client.request.forms"
        val MultiPartFormDataContent = ClassName(KTOR_CLIENT_REQUEST_FORMS, "MultiPartFormDataContent")
        val FormDataContent = ClassName(KTOR_CLIENT_REQUEST_FORMS, "FormDataContent")
        val FilePart = ClassName(COMPANION_PACKAGE, "FilePart")
        val ContentType = ClassName(KTOR_HTTP_PACKAGE, "ContentType")

        val ApiHolder = ClassName(COMPANION_PACKAGE, "ApiHolder")
        val AuthItem = ClassName(COMPANION_PACKAGE, "AuthItem")
        val AuthItemBasic = ClassName(COMPANION_PACKAGE, "AuthItem", "Basic")
        val AuthItemBearer = ClassName(COMPANION_PACKAGE, "AuthItem", "Bearer")
        val AuthItemApiKey = ClassName(COMPANION_PACKAGE, "AuthItem", "ApiKey")
        val AuthItemPosition = ClassName(COMPANION_PACKAGE, "AuthItem", "Position")

        val LocalDate = ClassName("kotlinx.datetime", "LocalDate")
        val LocalTime = ClassName("kotlinx.datetime", "LocalTime")
        val Duration = ClassName("kotlin.time", "Duration")
        val Uuid = ClassName("kotlin.uuid", "Uuid")
        val SerializableISO8601Instant = ClassName(COMPANION_PACKAGE, "SerializableISO8601Instant")
        val SerializableBase64 = ClassName(COMPANION_PACKAGE, "SerializableBase64")
        val SerializableEpochSeconds = ClassName(COMPANION_PACKAGE, "SerializableEpochSeconds")
        val SerializableEpochMilliseconds = ClassName(COMPANION_PACKAGE, "SerializableEpochMilliseconds")
        val ISO8601InstantSerializer = ClassName(COMPANION_PACKAGE, "ISO8601InstantSerializer")
        val Base64Serializer = ClassName(COMPANION_PACKAGE, "Base64Serializer")
        val EpochSecondsSerializer = ClassName(COMPANION_PACKAGE, "EpochSecondsSerializer")
        val EpochMillisecondsSerializer = ClassName(COMPANION_PACKAGE, "EpochMillisecondsSerializer")

        /**
         * The custom serializer of the annotated typealias a primitive type maps to, or null for
         * types generated with their builtin serializer. Values of these types must be serialized
         * explicitly: reified serializer lookup only sees the underlying type and would silently
         * fall back to its builtin serializer.
         */
        fun explicitSerializerFor(type: SpecPrimitiveType): ClassName? = when (type) {
            SpecPrimitiveType.DateTime -> ISO8601InstantSerializer
            SpecPrimitiveType.Base64 -> Base64Serializer
            SpecPrimitiveType.EpochSeconds -> EpochSecondsSerializer
            SpecPrimitiveType.EpochMilliseconds -> EpochMillisecondsSerializer

            SpecPrimitiveType.Boolean,
            SpecPrimitiveType.Int32,
            SpecPrimitiveType.Int64,
            SpecPrimitiveType.Float,
            SpecPrimitiveType.Double,
            SpecPrimitiveType.String,
            SpecPrimitiveType.Date,
            SpecPrimitiveType.Time,
            SpecPrimitiveType.Duration,
            SpecPrimitiveType.UUID,
            SpecPrimitiveType.Binary -> null
        }

        private val CALL_EXCEPTION = ClassName(COMPANION_PACKAGE, "CallException")
        private val CALL_RESPONSE = ClassName(COMPANION_PACKAGE, "HttpCallResponse")

        private const val KTX_SERIALIZATION = "kotlinx.serialization"
        private const val KTX_SERIALIZATION_JSON = "kotlinx.serialization.json"

        val Serializable = ClassName(KTX_SERIALIZATION, "Serializable")
        val SerialName = ClassName(KTX_SERIALIZATION, "SerialName")
        val JsonElement = ClassName(KTX_SERIALIZATION_JSON, "JsonElement")
        val JsonObject = ClassName(KTX_SERIALIZATION_JSON, "JsonObject")
        val JsonClassDiscriminator = ClassName(KTX_SERIALIZATION_JSON, "JsonClassDiscriminator")
        val KeepGeneratedSerializer = ClassName(KTX_SERIALIZATION, "KeepGeneratedSerializer")
        val AdditionalPropertiesSerializer = ClassName(COMPANION_PACKAGE, "AdditionalPropertiesSerializer")
        val ShapeUnionSerializer = ClassName(COMPANION_PACKAGE, "ShapeUnionSerializer")
        val ShapeUnionSerializerVariant = ClassName(COMPANION_PACKAGE, "ShapeUnionSerializer", "Variant")
        val JvmInline = ClassName("kotlin.jvm", "JvmInline")

        val Deprecated = ClassName("kotlin", "Deprecated")
        val Immutable = ClassName("androidx.compose.runtime", "Immutable")

        val ContentTypeApplicationJson = ClassName(KTOR_HTTP_PACKAGE, "ContentType", "Application", "Json")

        private val Either = ClassName("arrow.core", "Either")

        fun either(cn: TypeName) = Either.parameterizedBy(
            CALL_EXCEPTION,
            CALL_RESPONSE.parameterizedBy(cn)
        )
    }
}

object PoetMembers {
    private const val KTOR_HTTP_PACKAGE = "io.ktor.http"
    private const val KTOR_CLIENT_REQUEST_PACKAGE = "io.ktor.client.request"
    private const val KTX_SERIALIZATION_BUILTINS = "kotlinx.serialization.builtins"
    val ListSerializer = MemberName(KTX_SERIALIZATION_BUILTINS, "ListSerializer")
    val MapSerializer = MemberName(KTX_SERIALIZATION_BUILTINS, "MapSerializer")
    val BuiltinSerializer = MemberName(KTX_SERIALIZATION_BUILTINS, "serializer")
    val NullableSerializer = MemberName(KTX_SERIALIZATION_BUILTINS, "nullable")
    val SetSerializedBody = MemberName(COMPANION_PACKAGE, "setSerializedBody")
    val EitherRequest = MemberName(COMPANION_PACKAGE, "eitherRequest")
    val AppendSerializedQueryParameter = MemberName(COMPANION_PACKAGE, "appendSerializedQueryParameter")
    val AppendSerializedHeaderParameter = MemberName(COMPANION_PACKAGE, "appendSerializedHeaderParameter")
    val AppendSerializedCookieParameter = MemberName(COMPANION_PACKAGE, "appendSerializedCookieParameter")
    val CreateSerializedPathSegment = MemberName(COMPANION_PACKAGE, "createSerializedPathSegment")
    val AsFormDataContent = MemberName(COMPANION_PACKAGE, "asFormDataContent")
    val AppendFilePart = MemberName(COMPANION_PACKAGE, "appendFilePart")
    val AppendSerializedPart = MemberName(COMPANION_PACKAGE, "appendSerializedPart")
    val FormData = MemberName("io.ktor.client.request.forms", "formData")
    val AuthKeys = ClassName(COMPANION_PACKAGE, "AuthPlugin", "Plugin").member("authKeys")
    val AppendPathSegments = MemberName(KTOR_HTTP_PACKAGE, "appendPathSegments")
    val TakeFrom = MemberName(KTOR_HTTP_PACKAGE, "takeFrom")
    val RequestSetBody = MemberName(KTOR_CLIENT_REQUEST_PACKAGE, "setBody")
    val ContentType = MemberName(KTOR_HTTP_PACKAGE, "contentType")
    val EmptyList = MemberName("kotlin.collections", "emptyList")
    val EmptyMap = MemberName("kotlin.collections", "emptyMap")
    val SetOf = MemberName("kotlin.collections", "setOf")
}
