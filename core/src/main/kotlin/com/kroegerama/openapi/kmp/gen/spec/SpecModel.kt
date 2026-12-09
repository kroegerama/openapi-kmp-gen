package com.kroegerama.openapi.kmp.gen.spec

import io.swagger.v3.oas.models.PathItem.HttpMethod
import io.swagger.v3.oas.models.parameters.Parameter
import java.time.OffsetDateTime

data class SpecModel(
    val metadata: SpecMetadata,
    val fileHeader: String,
    val apis: List<SpecApi>,
    val schemas: List<SpecSchema.NamedSpecSchema>,
    val modelSerialNames: Map<List<String>, String>,
    val modelInterfaces: Map<List<String>, List<List<String>>>,
    val securitySchemes: List<SpecSecurityScheme>
)

data class SpecMetadata(
    val title: String,
    val description: String?,
    val version: String,
    val servers: List<String>,
    val createdAt: OffsetDateTime
)

data class SpecApi(
    val name: String,
    val operations: List<SpecOperation>
)

data class SpecOperation(
    val name: String,
    val method: HttpMethod,
    val type: Type,
    val serverOverride: String?,
    val path: String,
    val parameters: List<SpecParameter>,
    val body: SchemaInfo?,
    val response: SchemaInfo,
    val deprecated: Boolean,
    val securityIds: List<String>,
    val description: String?,
    val summary: String?,
    /** Raw names of the multipart body properties without type information, which are file parts in a 3.1 document. */
    val bodyFileParts: Set<String>,
    /** Whether a multipart body of a 3.0 document has a property without type information. */
    val bodyHasAmbiguousParts: Boolean,
    /** By raw property name, the first `encoding.contentType` entry without a wildcard, or the whole list if all are wildcards. */
    val bodyPartContentTypes: Map<String, String>,
    /** By raw property name, the `contentMediaType` without a wildcard of the multipart body properties or their array items. */
    val bodyPartMediaTypes: Map<String, String>
) {
    enum class Type {
        Default,
        Multipart,
        UrlEncoded,
        Unknown
    }

    /**
     * Schema of a request or response body.
     *
     * @param required whether a request body must be sent. A non-required body may be omitted entirely. Always true for responses.
     * @param nullable whether the schema itself allows a JSON null value
     */
    data class SchemaInfo(
        val type: SpecSchema.SimpleType,
        val required: Boolean,
        val nullable: Boolean,
        val description: String?
    ) {
        /** True when the generated Kotlin parameter has to accept null, either for an omitted body or a JSON null. */
        val acceptsNull: Boolean get() = !required || nullable
    }
}

data class SpecParameter(
    val name: String,
    val rawName: String,
    val type: Type,
    val schema: SpecSchema.SimpleType,
    val nullable: Boolean,
    val description: String?,
    val style: Parameter.StyleEnum,
    val explode: Boolean
) {
    enum class Type {
        Cookie,
        Header,
        Path,
        Query
    }
}

sealed interface SpecSchema {
    sealed interface NamedSpecSchema : SpecSchema {
        val typeNames: List<String>
        val deprecated: Boolean
        val description: String?
    }

    sealed interface SimpleType : SpecSchema

    data object Raw : SimpleType

    data object Unit : SimpleType

    data object AnyComplex : SimpleType

    data class Ref(
        val typeNames: List<String>
    ) : SimpleType

    data class Primitive(
        val type: SpecPrimitiveType
    ) : SimpleType

    data class Array(
        val items: SimpleType,
        val itemsNullable: Boolean
    ) : SimpleType

    data class Map(
        val items: SimpleType,
        val itemsNullable: Boolean
    ) : SimpleType {
        /** True for a map whose values are unconstrained JSON, rendered as `JsonObject`. */
        val isFreeForm: Boolean get() = items is AnyComplex
    }

    data class Typealias(
        override val typeNames: List<String>,
        override val deprecated: Boolean,
        override val description: String?,
        val nullable: Boolean,
        val schema: SimpleType
    ) : NamedSpecSchema

    data class Enum(
        override val typeNames: List<String>,
        override val deprecated: Boolean,
        override val description: String?,
        val constants: List<Constant>
    ) : NamedSpecSchema {
        data class Constant(
            val name: String,
            val value: String
        )
    }

    data class Object(
        override val typeNames: List<String>,
        override val deprecated: Boolean,
        override val description: String?,
        val properties: List<SpecProperty>,
        val additionalProperties: AdditionalProperties?,
        val children: List<NamedSpecSchema>
    ) : NamedSpecSchema {
        data class AdditionalProperties(
            val name: String,
            val type: Map,
            val serializerName: String,
            val ignoredKeys: Set<String>
        )
    }

    data class Sealed(
        override val typeNames: List<String>,
        override val deprecated: Boolean,
        override val description: String?,
        val discriminator: String,
        val types: List<Ref>,
        val children: List<NamedSpecSchema>
    ) : NamedSpecSchema

    /** A `oneOf` or `anyOf` without a discriminator whose variants differ by JSON shape; each variant wraps its type. */
    data class ShapeUnion(
        override val typeNames: List<String>,
        override val deprecated: Boolean,
        override val description: String?,
        val variants: List<Variant>
    ) : NamedSpecSchema {
        enum class Shape {
            Object,
            Array,
            Primitive
        }

        data class Variant(
            val typeNames: List<String>,
            val shapes: Set<Shape>,
            val type: SimpleType,
            val children: List<NamedSpecSchema>
        )
    }
}

data class SpecProperty(
    val name: String,
    val rawName: String,
    val deprecated: Boolean,
    val nullable: Boolean,
    val type: SpecSchema.SimpleType,
    val description: String?
)

data class SpecSecurityScheme(
    val name: String,
    val rawName: String,
    val propertyName: String?,
    val type: Type,
    val description: String?
) {
    enum class Type {
        Basic,
        Bearer,
        Header,
        Query,
        Cookie
    }
}
