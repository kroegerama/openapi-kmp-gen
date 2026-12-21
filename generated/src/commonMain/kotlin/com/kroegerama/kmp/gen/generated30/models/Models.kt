/* 
 * NOTE: This file is auto generated. Do not edit the file manually!
 * 
 * Test API
 * Test API Description
 * Version 1.0.0-SNAPSHOT
 * 
 * Generated Mon, 1 Jun 2026 13:00:00 GMT
 * OpenAPI KMP Gen (version 1.7.0-rc04) by kroegerama
 */
@file:Suppress("ArrayInDataClass", "RedundantVisibilityModifier", "unused", "ConstPropertyName")

package com.kroegerama.kmp.gen.generated30.models

import androidx.compose.runtime.Immutable
import com.kroegerama.openapi.kmp.gen.companion.AdditionalPropertiesSerializer
import com.kroegerama.openapi.kmp.gen.companion.SerializableBase64
import com.kroegerama.openapi.kmp.gen.companion.SerializableEpochMilliseconds
import com.kroegerama.openapi.kmp.gen.companion.SerializableEpochSeconds
import com.kroegerama.openapi.kmp.gen.companion.SerializableISO8601Instant
import com.kroegerama.openapi.kmp.gen.companion.ShapeUnionSerializer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlin.jvm.JvmInline
import kotlin.time.Duration
import kotlin.uuid.Uuid

/**
 * @param attr1 nullable=false -> not null
 * @param attr2 required -> not null
 * @param attr3 nullable=true -> nullable
 * @param attr4 required + nullable=true -> nullable
 */
@Serializable
@Immutable
public data class NullableAttrTest(
    /**
     * nullable=false -> not null
     */
    @SerialName("attr1")
    public val attr1: Photo,
    /**
     * required -> not null
     */
    @SerialName("attr2")
    public val attr2: Photo,
    /**
     * nullable=true -> nullable
     */
    @SerialName("attr3")
    public val attr3: Photo? = null,
    /**
     * required + nullable=true -> nullable
     */
    @SerialName("attr4")
    public val attr4: Photo? = null,
    @SerialName("attr5")
    public val attr5: NullableInlineObject? = null,
)

/**
 * nullable inline object -> class, nullable at reference sites
 */
@Serializable
@Immutable
public data class NullableInlineObject(
    @SerialName("value")
    public val `value`: String? = null,
)

/**
 * enum with only null -> enum class without constants, nullable at reference sites
 */
@Serializable
@Immutable
public enum class NullEnum

/**
 * required properties and items with a null enum entry or a null-only oneOf variant -> nullable
 */
@Serializable
@Immutable
public data class NullEnumEntries(
    @SerialName("nullEnum")
    public val nullEnum: NullEnum? = null,
    @SerialName("modelOrNullEnum")
    public val modelOrNullEnum: Photo? = null,
    @SerialName("enumOrNullEnum")
    public val enumOrNullEnum: SealedClassType? = null,
    @SerialName("stringOrModelOrNullEnum")
    public val stringOrModelOrNullEnum: StringOrModelOrNullEnum? = null,
    @SerialName("enumWithNull")
    public val enumWithNull: EnumWithNull? = null,
    @SerialName("enumItems")
    public val enumItems: List<EnumItemsItem?> = emptyList(),
) {
    @Serializable(with = StringOrModelOrNullEnum.Serializer::class)
    @Immutable
    public sealed interface StringOrModelOrNullEnum {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: String,
        ) : StringOrModelOrNullEnum

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: Photo,
        ) : StringOrModelOrNullEnum

        public object Serializer : ShapeUnionSerializer<StringOrModelOrNullEnum>(
            serialName = "NullEnumEntries.StringOrModelOrNullEnum",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }

    @Serializable
    @Immutable
    public enum class EnumWithNull {
        @SerialName("a")
        A,
    }

    @Serializable
    @Immutable
    public enum class EnumItemsItem {
        @SerialName("a")
        A,
    }
}

@Serializable
@Immutable
public data class Photo(
    @SerialName("albumId")
    public val albumId: Int? = null,
    @SerialName("id")
    public val id: Int? = null,
    @SerialName("title")
    public val title: String? = null,
    @SerialName("url")
    public val url: String? = null,
    @SerialName("thumbnailUrl")
    public val thumbnailUrl: String? = null,
)

@Serializable
@Immutable
public data class SerialTest(
    @SerialName("date")
    public val date: LocalDate? = null,
    @SerialName("time")
    public val time: LocalTime? = null,
    @SerialName("instant")
    public val instant: SerializableISO8601Instant? = null,
    @SerialName("duration")
    public val duration: Duration? = null,
    @SerialName("uuid")
    public val uuid: Uuid? = null,
    @SerialName("base64")
    public val base64: SerializableBase64? = null,
    @SerialName("epochSeconds")
    public val epochSeconds: SerializableEpochSeconds? = null,
    @SerialName("epochMillis")
    public val epochMillis: SerializableEpochMilliseconds? = null,
)

@Serializable
@Immutable
public data class IntegerTest(
    @SerialName("unknown")
    public val unknown: Long? = null,
    @SerialName("int32")
    public val int32: Int? = null,
    @SerialName("int64")
    public val int64: Long? = null,
    @SerialName("float")
    public val float: Float? = null,
    @SerialName("double")
    public val double: Double? = null,
)

@Serializable
@Immutable
public data class NumberTest(
    @SerialName("unknown")
    public val unknown: Double? = null,
    @SerialName("float")
    public val float: Float? = null,
    @SerialName("double")
    public val double: Double? = null,
    @SerialName("int32")
    public val int32: Int? = null,
    @SerialName("int64")
    public val int64: Long? = null,
)

@Serializable
@Immutable
public data class DefaultValue(
    @SerialName("nullableString")
    public val nullableString: String? = null,
    @SerialName("nullableList")
    public val nullableList: List<String>? = null,
    @SerialName("requiredList")
    public val requiredList: List<String> = emptyList(),
    @SerialName("requiredMap")
    public val requiredMap: Map<String, String> = emptyMap(),
)

@Serializable
@Immutable
public enum class SealedClassType {
    @SerialName("C1")
    C_1,

    @SerialName("C2")
    C_2,
}

@Serializable
@Immutable
@JsonClassDiscriminator("#discriminator")
public sealed interface SealedClass1

@Serializable
@Immutable
@SerialName("C1")
public data class SealedClass1Child1(
    @SerialName("commonAttr")
    public val commonAttr: String? = null,
    @SerialName("child1Only")
    public val child1Only: Long? = null,
) : SealedClass1

@Serializable
@Immutable
@SerialName("C2")
public data class SealedClass1Child2(
    @SerialName("commonAttr")
    public val commonAttr: String? = null,
    @SerialName("child2Only")
    public val child2Only: String? = null,
) : SealedClass1

@Serializable
@Immutable
@JsonClassDiscriminator("#discriminator")
public sealed interface SealedClass2

@Serializable
@Immutable
@SerialName("C1")
public data class SealedClass2Child1(
    @SerialName("commonAttr")
    public val commonAttr: String? = null,
    @SerialName("child1Only")
    public val child1Only: Long? = null,
) : SealedClass2

@Serializable
@Immutable
@SerialName("C2")
public data class SealedClass2Child2(
    @SerialName("commonAttr")
    public val commonAttr: String? = null,
    @SerialName("child2Only")
    public val child2Only: String? = null,
) : SealedClass2

/**
 * anyOf without discriminator -> object with merged properties
 */
@Serializable
@Immutable
public data class CombinedAnyOf(
    @SerialName("albumId")
    public val albumId: Int? = null,
    @SerialName("id")
    public val id: Int? = null,
    @SerialName("title")
    public val title: String? = null,
    @SerialName("url")
    public val url: String? = null,
    @SerialName("thumbnailUrl")
    public val thumbnailUrl: String? = null,
    @SerialName("combinedExtraAttr")
    public val combinedExtraAttr: String? = null,
)

/**
 * anyOf merge -> properties whose nested types or required names differ are raw JSON
 */
@Serializable
@Immutable
public data class AnyOfNestedConflicts(
    @SerialName("arrayItems")
    public val arrayItems: JsonElement? = null,
    @SerialName("nullableItems")
    public val nullableItems: JsonElement? = null,
    @SerialName("mapValues")
    public val mapValues: JsonElement? = null,
    @SerialName("objectProperty")
    public val objectProperty: JsonElement? = null,
    @SerialName("objectRequired")
    public val objectRequired: JsonElement? = null,
)

/**
 * anyOf merge -> properties that generate the same type in every variant keep it
 */
@Serializable
@Immutable
public data class AnyOfEqualTypes(
    @SerialName("constrainedArray")
    public val constrainedArray: List<String>? = null,
    @SerialName("documentedItems")
    public val documentedItems: List<String>? = null,
    @SerialName("refOrInline")
    public val refOrInline: String? = null,
    @SerialName("flag")
    public val flag: Boolean? = null,
)

/**
 * anyOf merge -> compatible primitive types are widened to String, Long or Double, in any order
 */
@Serializable
@Immutable
public data class AnyOfWidenedTypes(
    @SerialName("stringOrEnum")
    public val stringOrEnum: String? = null,
    @SerialName("differentEnums")
    public val differentEnums: String? = null,
    @SerialName("uuidOrString")
    public val uuidOrString: String? = null,
    @SerialName("integerOrInt32")
    public val integerOrInt32: Long? = null,
    @SerialName("numberOrInteger")
    public val numberOrInteger: Double? = null,
    @SerialName("stringOrUntypedEnum")
    public val stringOrUntypedEnum: String? = null,
)

/**
 * anyOf merge -> required properties that are nullable in one variant are nullable, a null enum entry is no constant
 *
 * @param string documented and deprecated in the non-null variant
 * @param model documented next to the reference
 */
@Serializable
@Immutable
public data class AnyOfNullableInOneVariant(
    /**
     * documented and deprecated in the non-null variant
     */
    @SerialName("string")
    @Deprecated("Deprecated via OpenAPI Spec")
    public val string: String? = null,
    @SerialName("array")
    public val array: List<String>? = null,
    @SerialName("map")
    public val map: Map<String, String>? = null,
    /**
     * documented next to the reference
     */
    @SerialName("model")
    public val model: Photo? = null,
    @SerialName("inlineObject")
    public val inlineObject: InlineObject? = null,
    @SerialName("enumWithNull")
    public val enumWithNull: EnumWithNull? = null,
) {
    @Serializable
    @Immutable
    public data class InlineObject(
        @SerialName("x")
        public val x: String? = null,
    )

    @Serializable
    @Immutable
    public enum class EnumWithNull {
        @SerialName("a")
        A,

        @SerialName("b")
        B,
    }
}

/**
 * anyOf merge -> an inline object whose nested nullable enums differ only in the null entry keeps its class
 */
@Serializable
@Immutable
public data class AnyOfNestedNullEnumEntry(
    @SerialName("nested")
    public val nested: Nested? = null,
) {
    @Serializable
    @Immutable
    public data class Nested(
        @SerialName("value")
        public val `value`: Value? = null,
    ) {
        @Serializable
        @Immutable
        public enum class Value {
            @SerialName("a")
            A,
        }
    }
}

/**
 * anyOf merge -> properties with conflicting types are raw JSON and keep the documentation of the last variant
 *
 * @param limit documented and deprecated in the last variant
 * Example: 10
 */
@Serializable
@Immutable
public data class MultipartConflict(
    /**
     * documented and deprecated in the last variant
     * Example: 10
     */
    @SerialName("limit")
    @Deprecated("Deprecated via OpenAPI Spec")
    public val limit: JsonElement,
    @SerialName("file")
    public val `file`: JsonElement,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

@Serializable
@Immutable
public enum class ModelIds {
    @SerialName("m1")
    M_1,

    @SerialName("m2")
    M_2,
}

@Serializable
@Immutable
public enum class LegacyModelIds {
    @SerialName("old1")
    OLD_1,
}

/**
 * anyOf of a string and an array of strings -> shape union
 */
@Serializable(with = StringOrStringArray.Serializer::class)
@Immutable
public sealed interface StringOrStringArray {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : StringOrStringArray

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: List<String>,
    ) : StringOrStringArray

    public object Serializer : ShapeUnionSerializer<StringOrStringArray>(
        serialName = "StringOrStringArray",
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * allOf of primitives -> the most specific primitive type, not a class without properties
 *
 * @param sameType pattern and length limit on one string -> String
 * @param integerLimits -> Long
 * @param mixed members of different types -> raw JSON
 * @param dateTimeWithPattern a format next to a plain string -> the type of the format
 * @param integerAndNumber an integer next to a number -> Long
 * @param binaryWithLength binary next to a plain string -> binary
 * @param refEnumAndString an enum next to a plain string -> String
 * @param inheritedObject a member that is not a primitive keeps the object
 */
@Serializable
@Immutable
public data class ScalarAllOf(
    /**
     * pattern and length limit on one string -> String
     */
    @SerialName("sameType")
    public val sameType: String? = null,
    /**
     * -> Long
     */
    @SerialName("integerLimits")
    public val integerLimits: Long? = null,
    /**
     * members of different types -> raw JSON
     */
    @SerialName("mixed")
    public val mixed: JsonElement? = null,
    /**
     * a format next to a plain string -> the type of the format
     */
    @SerialName("dateTimeWithPattern")
    public val dateTimeWithPattern: SerializableISO8601Instant? = null,
    /**
     * an integer next to a number -> Long
     */
    @SerialName("integerAndNumber")
    public val integerAndNumber: Long? = null,
    /**
     * binary next to a plain string -> binary
     */
    @SerialName("binaryWithLength")
    public val binaryWithLength: String? = null,
    /**
     * an enum next to a plain string -> String
     */
    @SerialName("refEnumAndString")
    public val refEnumAndString: String? = null,
    /**
     * a member that is not a primitive keeps the object
     */
    @SerialName("inheritedObject")
    public val inheritedObject: InheritedObject? = null,
) {
    /**
     * a member that is not a primitive keeps the object
     */
    @Serializable
    @Immutable
    public data class InheritedObject(
        @SerialName("name")
        public val name: String? = null,
        @SerialName("extra")
        public val extra: String? = null,
    )
}

@Serializable
@Immutable
public data class ScalarAllOfParent(
    @SerialName("name")
    public val name: String? = null,
)

/**
 * @param code required, but every member allows null -> String?
 * @param diamond two members that share a nullable member -> String?
 */
@Serializable
@Immutable
public data class ScalarAllOfNullable(
    /**
     * required, but every member allows null -> String?
     */
    @SerialName("code")
    public val code: String? = null,
    /**
     * two members that share a nullable member -> String?
     */
    @SerialName("diamond")
    public val diamond: String? = null,
    @SerialName("child")
    public val child: ScalarAllOfNullableChild,
)

@Serializable
@Immutable
public data class ScalarAllOfNullableParent(
    @SerialName("name")
    public val name: String? = null,
)

/**
 * declares its own object type, so a nullable parent leaves it non-nullable
 */
@Serializable
@Immutable
public data class ScalarAllOfNullableChild(
    @SerialName("name")
    public val name: String? = null,
    @SerialName("extra")
    public val extra: String? = null,
)

/**
 * anyOf with an array or primitive variant -> the shared or wider primitive type, a shape union when each variant has its own JSON shape, or raw JSON
 *
 * @param booleanOrObject a boolean next to an object -> shape union
 * @param arrayStringOrObject an array, a string and an object -> shape union with a variant per shape
 * @param primitivesOrObject two primitives next to an object share a shape -> raw JSON
 * @param nestedShapeUnionOrObject a shape union of a string and an array next to a free-form object -> shape union that wraps the inner union
 * @param refShapeUnionOrObject a referenced shape union of a string and an array next to a free-form object -> shape union that wraps the referenced union
 * @param stringOrRefEnum string next to a referenced string enum -> String
 * @param refEnums only referenced string enums -> String
 */
@Serializable
@Immutable
public data class NonObjectAnyOf(
    @SerialName("mixed")
    public val mixed: JsonElement? = null,
    @SerialName("integerOrNumber")
    public val integerOrNumber: Double? = null,
    @SerialName("uuidOrString")
    public val uuidOrString: String? = null,
    @SerialName("nullableNumberOrInteger")
    public val nullableNumberOrInteger: Double? = null,
    @SerialName("objectWithPropertiesOrArray")
    public val objectWithPropertiesOrArray: ObjectWithPropertiesOrArray? = null,
    @SerialName("objectWithPropertiesOrString")
    public val objectWithPropertiesOrString: ObjectWithPropertiesOrString? = null,
    @SerialName("objectWithPropertiesOrRefArray")
    public val objectWithPropertiesOrRefArray: ObjectWithPropertiesOrRefArray? = null,
    /**
     * a boolean next to an object -> shape union
     */
    @SerialName("booleanOrObject")
    public val booleanOrObject: BooleanOrObject? = null,
    /**
     * an array, a string and an object -> shape union with a variant per shape
     */
    @SerialName("arrayStringOrObject")
    public val arrayStringOrObject: ArrayStringOrObject? = null,
    /**
     * two primitives next to an object share a shape -> raw JSON
     */
    @SerialName("primitivesOrObject")
    public val primitivesOrObject: JsonElement? = null,
    /**
     * a shape union of a string and an array next to a free-form object -> shape union that wraps the inner union
     */
    @SerialName("nestedShapeUnionOrObject")
    public val nestedShapeUnionOrObject: NestedShapeUnionOrObject? = null,
    /**
     * a referenced shape union of a string and an array next to a free-form object -> shape union that wraps the referenced union
     */
    @SerialName("refShapeUnionOrObject")
    public val refShapeUnionOrObject: RefShapeUnionOrObject? = null,
    /**
     * string next to a referenced string enum -> String
     */
    @SerialName("stringOrRefEnum")
    public val stringOrRefEnum: String? = null,
    /**
     * only referenced string enums -> String
     */
    @SerialName("refEnums")
    public val refEnums: String? = null,
) {
    @Serializable(with = ObjectWithPropertiesOrArray.Serializer::class)
    @Immutable
    public sealed interface ObjectWithPropertiesOrArray {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: List<String>,
        ) : ObjectWithPropertiesOrArray

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: Value,
        ) : ObjectWithPropertiesOrArray {
            @Serializable
            @Immutable
            public data class Value(
                @SerialName("name")
                public val name: String? = null,
            )
        }

        public object Serializer : ShapeUnionSerializer<ObjectWithPropertiesOrArray>(
            serialName = "NonObjectAnyOf.ObjectWithPropertiesOrArray",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }

    @Serializable(with = ObjectWithPropertiesOrString.Serializer::class)
    @Immutable
    public sealed interface ObjectWithPropertiesOrString {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: String,
        ) : ObjectWithPropertiesOrString

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: Value,
        ) : ObjectWithPropertiesOrString {
            @Serializable
            @Immutable
            public data class Value(
                @SerialName("name")
                public val name: String? = null,
            )
        }

        public object Serializer : ShapeUnionSerializer<ObjectWithPropertiesOrString>(
            serialName = "NonObjectAnyOf.ObjectWithPropertiesOrString",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }

    @Serializable(with = ObjectWithPropertiesOrRefArray.Serializer::class)
    @Immutable
    public sealed interface ObjectWithPropertiesOrRefArray {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: Names,
        ) : ObjectWithPropertiesOrRefArray

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: Value,
        ) : ObjectWithPropertiesOrRefArray {
            @Serializable
            @Immutable
            public data class Value(
                @SerialName("name")
                public val name: String? = null,
            )
        }

        public object Serializer : ShapeUnionSerializer<ObjectWithPropertiesOrRefArray>(
            serialName = "NonObjectAnyOf.ObjectWithPropertiesOrRefArray",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }

    /**
     * a boolean next to an object -> shape union
     */
    @Serializable(with = BooleanOrObject.Serializer::class)
    @Immutable
    public sealed interface BooleanOrObject {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: Boolean,
        ) : BooleanOrObject

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: Value,
        ) : BooleanOrObject {
            @Serializable
            @Immutable
            public data class Value(
                @SerialName("name")
                public val name: String? = null,
            )
        }

        public object Serializer : ShapeUnionSerializer<BooleanOrObject>(
            serialName = "NonObjectAnyOf.BooleanOrObject",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }

    /**
     * an array, a string and an object -> shape union with a variant per shape
     */
    @Serializable(with = ArrayStringOrObject.Serializer::class)
    @Immutable
    public sealed interface ArrayStringOrObject {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: List<String>,
        ) : ArrayStringOrObject

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: String,
        ) : ArrayStringOrObject

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf2(
            public val `value`: Value,
        ) : ArrayStringOrObject {
            @Serializable
            @Immutable
            public data class Value(
                @SerialName("name")
                public val name: String? = null,
            )
        }

        public object Serializer : ShapeUnionSerializer<ArrayStringOrObject>(
            serialName = "NonObjectAnyOf.ArrayStringOrObject",
            objectVariant = ShapeUnionSerializer.Variant(OneOf2::class, OneOf2.serializer()),
            arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer())
        )
    }

    /**
     * a shape union of a string and an array next to a free-form object -> shape union that wraps the inner union
     */
    @Serializable(with = NestedShapeUnionOrObject.Serializer::class)
    @Immutable
    public sealed interface NestedShapeUnionOrObject {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: Value,
        ) : NestedShapeUnionOrObject {
            @Serializable(with = Value.Serializer::class)
            @Immutable
            public sealed interface Value {
                @Serializable
                @JvmInline
                @Immutable
                public value class OneOf0(
                    public val `value`: String,
                ) : Value

                @Serializable
                @JvmInline
                @Immutable
                public value class OneOf1(
                    public val `value`: List<String>,
                ) : Value

                public object Serializer : ShapeUnionSerializer<Value>(
                    serialName = "NonObjectAnyOf.NestedShapeUnionOrObject.OneOf0.Value",
                    arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
                    primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
                )
            }
        }

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: JsonElement,
        ) : NestedShapeUnionOrObject

        public object Serializer : ShapeUnionSerializer<NestedShapeUnionOrObject>(
            serialName = "NonObjectAnyOf.NestedShapeUnionOrObject",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }

    /**
     * a referenced shape union of a string and an array next to a free-form object -> shape union that wraps the referenced union
     */
    @Serializable(with = RefShapeUnionOrObject.Serializer::class)
    @Immutable
    public sealed interface RefShapeUnionOrObject {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: StringOrStringArray,
        ) : RefShapeUnionOrObject

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: JsonElement,
        ) : RefShapeUnionOrObject

        public object Serializer : ShapeUnionSerializer<RefShapeUnionOrObject>(
            serialName = "NonObjectAnyOf.RefShapeUnionOrObject",
            objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
            arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
        )
    }
}

/**
 * anyOf or oneOf with a variant that allows null -> nullable
 */
@Serializable
@Immutable
public data class NullableVariants(
    @SerialName("mode")
    public val mode: String? = null,
    @SerialName("refMode")
    public val refMode: String? = null,
    @SerialName("modelOrEnum")
    public val modelOrEnum: ModelOrEnum? = null,
    @SerialName("maps")
    public val maps: Map<String, String>? = null,
    @SerialName("array")
    public val array: List<String>? = null,
) {
    @Serializable(with = ModelOrEnum.Serializer::class)
    @Immutable
    public sealed interface ModelOrEnum {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: Photo,
        ) : ModelOrEnum

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: Value,
        ) : ModelOrEnum {
            @Serializable
            @Immutable
            public enum class Value {
                @SerialName("a")
                A,
            }
        }

        public object Serializer : ShapeUnionSerializer<ModelOrEnum>(
            serialName = "NullableVariants.ModelOrEnum",
            objectVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer())
        )
    }
}

@Serializable
@Immutable
public enum class NullableMode {
    @SerialName("auto")
    AUTO,
}

@Serializable
@Immutable
@SerialName("ModelOrNullEnum")
public data class ModelOrNullEnumBase(
    @SerialName("a")
    public val a: String? = null,
) : ModelOrNullEnumUnion

@Serializable
@Immutable
@SerialName("ModelOrNullEnumSibling")
public data class ModelOrNullEnumSibling(
    @SerialName("b")
    public val b: String? = null,
) : ModelOrNullEnumUnion

/**
 * oneOf with a model that allows null through an enum -> sealed interface, implemented by the model
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface ModelOrNullEnumUnion

/**
 * oneOf without a discriminator whose variants have a constant type -> sealed interface that uses the constants
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface ConstantTypeOneOf {
    @Serializable
    @Immutable
    @SerialName("dog")
    public data class OneOf1(
        @SerialName("bark")
        public val bark: String? = null,
    ) : ConstantTypeOneOf
}

@Serializable
@Immutable
@SerialName("cat")
public data class ConstantTypeCat(
    @SerialName("meow")
    public val meow: String,
) : ConstantTypeOneOf

/**
 * single allOf with sibling properties -> object with merged properties
 */
@Serializable
@Immutable
public data class ExtendedPhoto(
    @SerialName("albumId")
    public val albumId: Int? = null,
    @SerialName("id")
    public val id: Int? = null,
    @SerialName("title")
    public val title: String? = null,
    @SerialName("url")
    public val url: String? = null,
    @SerialName("thumbnailUrl")
    public val thumbnailUrl: String? = null,
    @SerialName("extendedAttr")
    public val extendedAttr: String? = null,
)

@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface ActionResponse

@Serializable
@Immutable
@SerialName("create")
public data class CreateActionResponse(
    @SerialName("itemId")
    public val itemId: String,
) : ActionResponse

@Serializable
@Immutable
@SerialName("update")
public data class UpdateActionResponse(
    @SerialName("oldItemId")
    public val oldItemId: String,
    @SerialName("newItemId")
    public val newItemId: String,
) : ActionResponse

@Serializable
@Immutable
@SerialName("delete")
public data class DeleteActionResponse(
    @SerialName("itemId")
    public val itemId: String,
) : ActionResponse

@Serializable
@Immutable
@SerialName("create")
public data class CreateEventNotification(
    @SerialName("eventId")
    public val eventId: String,
) : EventNotification

@Serializable
@Immutable
@SerialName("delete")
public data class DeleteEventNotification(
    @SerialName("eventId")
    public val eventId: String,
) : EventNotification

@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface EventNotification

@Serializable
@Immutable
public data class AuditedAction(
    @SerialName("auditId")
    public val auditId: String,
)

/**
 * additionalProperties false -> plain class without bucket
 */
@Serializable
@Immutable
public data class ClosedObject(
    @SerialName("id")
    public val id: Long? = null,
)

/**
 * typed bucket with a companion serializer for the values
 */
@Serializable(with = TypedHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class TypedHybrid(
    @SerialName("id")
    public val id: Long,
    @SerialName("name")
    public val name: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, SerializableISO8601Instant> = emptyMap(),
) {
    public object Serializer : AdditionalPropertiesSerializer<TypedHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * free-form bucket next to declared properties
 */
@Serializable(with = FreeFormHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class FreeFormHybrid(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: JsonObject = JsonObject(emptyMap()),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<FreeFormHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * bucket with nullable values
 */
@Serializable(with = NullableValueHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class NullableValueHybrid(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String?> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<NullableValueHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * declared nested types occupy the default names of the bucket value type and the serializer object
 */
@Serializable(with = NestedNameHybrid.Serializer_::class)
@KeepGeneratedSerializer
@Immutable
public data class NestedNameHybrid(
    @SerialName("additionalProperty")
    public val additionalProperty: AdditionalProperty? = null,
    @SerialName("serializer")
    public val serializer: Serializer? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, AdditionalProperty_> = emptyMap(),
) {
    @Serializable
    @Immutable
    public data class AdditionalProperty(
        @SerialName("inner")
        public val `inner`: String? = null,
    )

    @Serializable
    @Immutable
    public data class Serializer(
        @SerialName("inner")
        public val `inner`: String? = null,
    )

    @Serializable
    @Immutable
    public data class AdditionalProperty_(
        @SerialName("value")
        public val `value`: String? = null,
    )

    public object Serializer_ :
        AdditionalPropertiesSerializer<NestedNameHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * bucket inherited through allOf
 */
@Serializable(with = InheritedHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class InheritedHybrid(
    @SerialName("id")
    public val id: Long,
    @SerialName("name")
    public val name: String? = null,
    @SerialName("extra")
    public val extra: Boolean? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, SerializableISO8601Instant> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<InheritedHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * later allOf member overrides the inherited bucket
 */
@Serializable(with = OverridingHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class OverridingHybrid(
    @SerialName("id")
    public val id: Long,
    @SerialName("name")
    public val name: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, Long> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<OverridingHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * anyOf variants with different value types -> JsonElement values
 */
@Serializable(with = ConflictingHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class ConflictingHybrid(
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: JsonObject = JsonObject(emptyMap()),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<ConflictingHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * anyOf variants with compatible value types -> values of the wider type
 */
@Serializable(with = WidenedHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class WidenedHybrid(
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, Double> = emptyMap(),
) {
    public object Serializer : AdditionalPropertiesSerializer<WidenedHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * only one anyOf variant allows null values -> nullable values
 */
@Serializable(with = NullableInOneVariantHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class NullableInOneVariantHybrid(
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String?> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<NullableInOneVariantHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * inline object value type -> nested AdditionalProperty class
 */
@Serializable(with = ObjectValueHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class ObjectValueHybrid(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, AdditionalProperty> = emptyMap(),
) {
    @Serializable
    @Immutable
    public data class AdditionalProperty(
        @SerialName("label")
        public val label: String? = null,
        @SerialName("count")
        public val count: Long? = null,
    )

    public object Serializer :
        AdditionalPropertiesSerializer<ObjectValueHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * declared property occupies the default bucket name
 */
@Serializable(with = CollidingHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class CollidingHybrid(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: String? = null,
    @SerialName("additionalProperties_")
    public val additionalProperties_: Map<String, String> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<CollidingHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties_")
}

/**
 * discriminated oneOf whose variants are hybrids
 */
@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface HybridUnion

@Serializable(with = HybridUnionA.Serializer::class)
@KeepGeneratedSerializer
@Immutable
@SerialName("a")
public data class HybridUnionA(
    @SerialName("aValue")
    public val aValue: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) : HybridUnion {
    public object Serializer : AdditionalPropertiesSerializer<HybridUnionA>(
        tSerializer = generatedSerializer(),
        bucketName = "additionalProperties",
        ignoredKeys = setOf("kind")
    )
}

@Serializable(with = HybridUnionB.Serializer::class)
@KeepGeneratedSerializer
@Immutable
@SerialName("b")
public data class HybridUnionB(
    @SerialName("bValue")
    public val bValue: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: JsonObject = JsonObject(emptyMap()),
) : HybridUnion {
    public object Serializer : AdditionalPropertiesSerializer<HybridUnionB>(
        tSerializer = generatedSerializer(),
        bucketName = "additionalProperties",
        ignoredKeys = setOf("kind")
    )
}

/**
 * oneOf without discriminator whose variants are hybrids
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface UntaggedHybridUnion

@Serializable(with = UntaggedHybridA.Serializer::class)
@KeepGeneratedSerializer
@Immutable
@SerialName("UntaggedHybridA")
public data class UntaggedHybridA(
    @SerialName("aValue")
    public val aValue: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) : UntaggedHybridUnion {
    public object Serializer : AdditionalPropertiesSerializer<UntaggedHybridA>(
        tSerializer = generatedSerializer(),
        bucketName = "additionalProperties",
        ignoredKeys = setOf("type")
    )
}

@Serializable(with = UntaggedHybridB.Serializer::class)
@KeepGeneratedSerializer
@Immutable
@SerialName("UntaggedHybridB")
public data class UntaggedHybridB(
    @SerialName("bValue")
    public val bValue: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: JsonObject = JsonObject(emptyMap()),
) : UntaggedHybridUnion {
    public object Serializer : AdditionalPropertiesSerializer<UntaggedHybridB>(
        tSerializer = generatedSerializer(),
        bucketName = "additionalProperties",
        ignoredKeys = setOf("type")
    )
}

@Serializable
@Immutable
public data class TypedThing(
    @SerialName("type")
    public val type: String? = null,
    @SerialName("value")
    public val `value`: String? = null,
)

/**
 * inline hybrid property -> nested class with its own serializer object
 */
@Serializable
@Immutable
public data class HybridOwner(
    @SerialName("inline")
    public val `inline`: Inline? = null,
) {
    @Serializable(with = Inline.Serializer::class)
    @KeepGeneratedSerializer
    @Immutable
    public data class Inline(
        @SerialName("id")
        public val id: Long? = null,
        @SerialName("additionalProperties")
        public val additionalProperties: Map<String, String> = emptyMap(),
    ) {
        public object Serializer : AdditionalPropertiesSerializer<Inline>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
    }
}

/**
 * allOf of two maps -> data class with only a bucket, later member wins
 */
@Serializable(with = BucketOnly.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class BucketOnly(
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) {
    public object Serializer : AdditionalPropertiesSerializer<BucketOnly>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * map ref with sibling properties -> hybrid
 */
@Serializable(with = MapWithSiblings.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class MapWithSiblings(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<MapWithSiblings>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * hybrid values inside a bucket
 */
@Serializable(with = NestedHybrid.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class NestedHybrid(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, FreeFormHybrid> = emptyMap(),
) {
    public object Serializer : AdditionalPropertiesSerializer<NestedHybrid>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * free-form and typed map properties
 */
@Serializable
@Immutable
public data class MapProperties(
    @SerialName("meta")
    public val meta: JsonObject? = null,
    @SerialName("photos")
    public val photos: Map<String, Photo>? = null,
)

/**
 * sealed schema with an additionalProperties sibling -> variants inherit the bucket
 */
@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface SealedHybridBase

@Serializable(with = SealedHybridChild1.Serializer::class)
@KeepGeneratedSerializer
@Immutable
@SerialName("one")
public data class SealedHybridChild1(
    @SerialName("one")
    public val one: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) : SealedHybridBase {
    public object Serializer : AdditionalPropertiesSerializer<SealedHybridChild1>(
        tSerializer = generatedSerializer(),
        bucketName = "additionalProperties",
        ignoredKeys = setOf("kind")
    )
}

@Serializable(with = SealedHybridChild2.Serializer::class)
@KeepGeneratedSerializer
@Immutable
@SerialName("two")
public data class SealedHybridChild2(
    @SerialName("two")
    public val two: String? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: JsonObject = JsonObject(emptyMap()),
) : SealedHybridBase {
    public object Serializer : AdditionalPropertiesSerializer<SealedHybridChild2>(
        tSerializer = generatedSerializer(),
        bucketName = "additionalProperties",
        ignoredKeys = setOf("kind")
    )
}

@Serializable(with = HybridBodyRequest.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class HybridBodyRequest(
    @SerialName("id")
    public val id: Long,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<HybridBodyRequest>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

@Serializable(with = HybridBody200Response.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class HybridBody200Response(
    @SerialName("count")
    public val count: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: JsonObject = JsonObject(emptyMap()),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<HybridBody200Response>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

@Serializable
@Immutable
public data class UrlencodedTypedRequest(
    @SerialName("name")
    public val name: String? = null,
    @SerialName("count")
    public val count: Long? = null,
    @SerialName("tags")
    public val tags: List<String>? = null,
)

/**
 * @param file file with an encoding content type
 * @param url shadows the request builder member
 * @param description clashes with the query parameter -> body prefix
 */
@Serializable
@Immutable
public data class MultipartTypedRequest(
    /**
     * file with an encoding content type
     */
    @SerialName("file")
    public val `file`: String,
    @SerialName("attachments")
    public val attachments: List<String>? = null,
    @SerialName("avatar")
    public val avatar: BinaryFile? = null,
    @SerialName("metadata")
    public val metadata: Metadata? = null,
    @SerialName("options")
    public val options: JsonElement? = null,
    /**
     * shadows the request builder member
     */
    @SerialName("url")
    public val url: String,
    /**
     * clashes with the query parameter -> body prefix
     */
    @SerialName("description")
    public val description: String? = null,
) {
    @Serializable
    @Immutable
    public data class Metadata(
        @SerialName("title")
        public val title: String? = null,
        @SerialName("pages")
        public val pages: Long? = null,
    )
}

@Serializable
@Immutable
public data class MultipartOptionalRequest(
    @SerialName("file")
    public val `file`: String,
    @SerialName("note")
    public val note: String? = null,
)

@Serializable
@Immutable
public data class MultipartUntypedRequest(
    @SerialName("file")
    public val `file`: JsonElement? = null,
    @SerialName("note")
    public val note: String? = null,
)

@Serializable
@Immutable
public data class MultipartUnionRequest(
    @SerialName("value")
    public val `value`: JsonElement,
    @SerialName("image")
    public val image: JsonElement,
    @SerialName("limitedFile")
    public val limitedFile: String? = null,
)

@Serializable
@Immutable
public data class MethodBodiesRequest(
    @SerialName("title")
    public val title: String? = null,
    @SerialName("priority")
    public val priority: Long? = null,
)

@Serializable
@Immutable
public data class PostMethodBodiesRequest(
    @SerialName("label")
    public val label: String? = null,
    @SerialName("enabled")
    public val enabled: Boolean? = null,
)

@Serializable
@Immutable
public data class MixedBodyRequest(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("note")
    public val note: String? = null,
)

@Serializable
@Immutable
public data class MixedBodyFormRequest(
    @SerialName("name")
    public val name: String? = null,
    @SerialName("count")
    public val count: Long? = null,
)

@Serializable
@Immutable
public enum class InlineItemsStatesItems {
    @SerialName("in-stock")
    IN_STOCK,

    @SerialName("soldOut")
    SOLD_OUT,
}

@Serializable
@Immutable
public enum class InlineItemsJoinedStatesItems {
    @SerialName("in-stock")
    IN_STOCK,

    @SerialName("soldOut")
    SOLD_OUT,
}

@Serializable
@Immutable
public data class InlineItems200ResponseItems(
    @SerialName("name")
    public val name: String,
)

@Serializable
@Immutable
public data class InlineItemsRequestItems(
    @SerialName("count")
    public val count: Long? = null,
)

@Serializable
@Immutable
public data class InlineAnyOfItems200ResponseItems(
    @SerialName("name")
    public val name: String? = null,
)

@Serializable
@Immutable
public data class InlineNestedItems200ResponseItemsItem(
    @SerialName("name")
    public val name: String? = null,
)

public typealias DateTime = SerializableISO8601Instant

public typealias BinaryFile = String

/**
 * Nullable Photo via allOf
 */
public typealias NullableTestAllOfTypealias = Photo?

public typealias RefTypealias = Photo

/**
 * primitive typealias
 */
public typealias Id = String

/**
 * array typealias
 */
public typealias Names = List<String>

public typealias ScalarAllOfNullableBranchA = String?

public typealias ScalarAllOfNullableBranchB = String?

public typealias ScalarAllOfNullableLeaf = String?

/**
 * allOf cycle without properties -> String
 */
public typealias ScalarAllOfCycleA = String

/**
 * allOf cycle without properties -> String
 */
public typealias ScalarAllOfCycleB = String

/**
 * allOf with two parents per level -> String
 */
public typealias ScalarAllOfDeep = String

public typealias ScalarAllOfDeep1A = String

public typealias ScalarAllOfDeep1B = String

public typealias ScalarAllOfDeep2A = String

public typealias ScalarAllOfDeep2B = String

public typealias ScalarAllOfDeep3A = String

public typealias ScalarAllOfDeep3B = String

/**
 * anyOf of a model and an enum with only null -> nullable typealias
 */
public typealias ModelOrNullEnum = ModelOrNullEnumBase?

/**
 * arrays that contain each other through an anyOf -> lists of raw JSON
 */
public typealias RecursiveArrayA = List<JsonElement>

public typealias RecursiveArrayB = List<JsonElement>

/**
 * maps that contain each other through an anyOf -> maps of raw JSON
 */
public typealias RecursiveMapA = JsonObject

public typealias RecursiveMapB = JsonObject

/**
 * additionalProperties true -> JsonObject typealias
 */
public typealias FreeFormMap = JsonObject

/**
 * empty value schema -> JsonObject typealias
 */
public typealias EmptySchemaMap = JsonObject

/**
 * nullable empty value schema -> JsonObject typealias
 */
public typealias NullableFreeFormMap = JsonObject

/**
 * typed map referenced by the bucket-only fixtures
 */
public typealias StringMap = Map<String, String>

/**
 * additionalProperties false without properties -> JsonElement
 */
public typealias ClosedEmpty = JsonElement

/**
 * additionalProperties false next to a single ref -> typealias
 */
public typealias ClosedAlias = ClosedObject

public typealias InlineItemsStates = List<InlineItemsStatesItems>

public typealias InlineItemsJoinedStates = List<InlineItemsJoinedStatesItems>

public typealias InlineItems200Response = List<InlineItems200ResponseItems>

public typealias InlineItemsRequest = Map<String, InlineItemsRequestItems>

public typealias InlineAnyOfItems200Response = List<InlineAnyOfItems200ResponseItems>

public typealias InlineNestedItems200Response = List<List<InlineNestedItems200ResponseItemsItem?>>
