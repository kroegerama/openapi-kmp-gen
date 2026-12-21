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

package com.kroegerama.kmp.gen.generated31.models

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

@Serializable
@Immutable
public data class NotFound(
    @SerialName("id")
    public val id: String? = null,
)

@Serializable
@Immutable
public data class SharedRowsItems(
    @SerialName("id")
    public val id: String? = null,
)

@Serializable
@Immutable
public data class SharedGroupsItems(
    @SerialName("id")
    public val id: String? = null,
)

@Serializable
@Immutable
public data class SharedBodyModel(
    @SerialName("name")
    public val name: String? = null,
)

/**
 * @param attr1 required -> not null
 * @param attr2 required allOf -> not null
 * @param attr3 has null type -> nullable
 * @param attr4 required oneOf with null type -> nullable
 * @param attr5 required oneOf with null type and primitive -> nullable String
 * @param attr6 required oneOf with null type and inline object -> nullable generated class
 * @param attr7 required oneOf with null type around single allOf -> nullable
 * @param attr8 required with null in type list -> nullable
 * @param attr9 required array with nullable items via oneOf
 * @param attr10 required ref to intrinsically nullable named schema -> nullable
 * @param attr11 required ref to nullable schema with merged properties -> nullable
 * @param attr12 deprecated oneOf variant -> deprecated nullable property
 */
@Serializable
@Immutable
public data class NullableAttrTest(
    /**
     * required -> not null
     */
    @SerialName("attr1")
    public val attr1: Photo,
    /**
     * required allOf -> not null
     */
    @SerialName("attr2")
    public val attr2: Photo,
    /**
     * has null type -> nullable
     */
    @SerialName("attr3")
    public val attr3: Photo? = null,
    /**
     * required oneOf with null type -> nullable
     */
    @SerialName("attr4")
    public val attr4: Photo? = null,
    /**
     * required oneOf with null type and primitive -> nullable String
     */
    @SerialName("attr5")
    public val attr5: String? = null,
    /**
     * required oneOf with null type and inline object -> nullable generated class
     */
    @SerialName("attr6")
    public val attr6: Attr6? = null,
    /**
     * required oneOf with null type around single allOf -> nullable
     */
    @SerialName("attr7")
    public val attr7: Photo? = null,
    /**
     * required with null in type list -> nullable
     */
    @SerialName("attr8")
    public val attr8: String? = null,
    /**
     * required array with nullable items via oneOf
     */
    @SerialName("attr9")
    public val attr9: List<Photo?> = emptyList(),
    /**
     * required ref to intrinsically nullable named schema -> nullable
     */
    @SerialName("attr10")
    public val attr10: NullableInlineObject? = null,
    /**
     * required ref to nullable schema with merged properties -> nullable
     */
    @SerialName("attr11")
    public val attr11: NullableExtendedPhoto? = null,
    /**
     * deprecated oneOf variant -> deprecated nullable property
     */
    @SerialName("attr12")
    @Deprecated("Deprecated via OpenAPI Spec")
    public val attr12: Photo? = null,
) {
    @Serializable
    @Immutable
    public data class Attr6(
        @SerialName("innerAttr")
        public val innerAttr: String? = null,
    )
}

/**
 * oneOf with null type and sibling properties -> object with merged properties
 */
@Serializable
@Immutable
public data class NullableExtendedPhoto(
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
    @SerialName("siblingAttr")
    public val siblingAttr: String? = null,
)

/**
 * variant required list is merged -> innerRequired stays non-null
 */
@Serializable
@Immutable
public data class MergedRequiredTest(
    @SerialName("innerRequired")
    public val innerRequired: String,
    @SerialName("outerAttr")
    public val outerAttr: String? = null,
)

/**
 * named oneOf with null type and inline object -> class, nullable at reference sites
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

/**
 * allOf member wrapped in oneOf with null type -> object with merged properties
 */
@Serializable
@Immutable
public data class MergedNullableMember(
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
    @SerialName("mergedAttr")
    public val mergedAttr: String? = null,
)

/**
 * anyOf without null type -> object with merged properties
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
 * anyOf merge -> a property every variant requires stays non-null
 */
@Serializable
@Immutable
public data class AnyOfSharedRequired(
    @SerialName("id")
    public val id: String,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * anyOf merge -> a property typed differently by the variants is raw JSON, one documented or constrained differently keeps its type
 *
 * @param name name of the list filter
 */
@Serializable
@Immutable
public data class AnyOfConflictingProperty(
    @SerialName("value")
    public val `value`: JsonElement,
    /**
     * name of the list filter
     */
    @SerialName("name")
    public val name: String? = null,
    @SerialName("kind")
    public val kind: String? = null,
    @SerialName("multipleTypes")
    public val multipleTypes: JsonElement? = null,
)

/**
 * anyOf merge -> properties whose nested types, required names or union members differ are raw JSON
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
    @SerialName("union")
    public val union: JsonElement? = null,
)

/**
 * anyOf merge -> a property with different unions is raw JSON, no sealed type is generated and the models keep their type property
 */
@Serializable
@Immutable
public data class AnyOfConflictingUnions(
    @SerialName("union")
    public val union: JsonElement? = null,
)

@Serializable
@Immutable
public data class ConflictingUnionA(
    @SerialName("type")
    public val type: String? = null,
    @SerialName("a")
    public val a: String? = null,
)

@Serializable
@Immutable
public data class ConflictingUnionB(
    @SerialName("type")
    public val type: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

@Serializable
@Immutable
public data class ConflictingUnionC(
    @SerialName("type")
    public val type: String? = null,
    @SerialName("c")
    public val c: String? = null,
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
    @SerialName("jsonValue")
    public val jsonValue: JsonValue? = null,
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
    @SerialName("stringOrConst")
    public val stringOrConst: String? = null,
    @SerialName("enumOrConst")
    public val enumOrConst: String? = null,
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
 * anyOf merge -> properties that are only null in one variant are nullable and keep the type of the other one
 */
@Serializable
@Immutable
public data class AnyOfNullOnlyInOneVariant(
    @SerialName("error")
    public val error: String? = null,
    @SerialName("errorModel")
    public val errorModel: Photo? = null,
)

/**
 * anyOf variants that extend the schema itself -> object with the merged properties of all variants
 */
@Serializable
@Immutable
public data class CyclicPet(
    @SerialName("name")
    public val name: String,
    @SerialName("meow")
    public val meow: String? = null,
    @SerialName("bark")
    public val bark: String? = null,
)

@Serializable
@Immutable
public data class CyclicCat(
    @SerialName("name")
    public val name: String,
    @SerialName("meow")
    public val meow: String? = null,
    @SerialName("bark")
    public val bark: String? = null,
)

@Serializable
@Immutable
public data class CyclicDog(
    @SerialName("name")
    public val name: String,
    @SerialName("bark")
    public val bark: String? = null,
    @SerialName("meow")
    public val meow: String? = null,
)

@Serializable
@Immutable
public data class GenericData(
    @SerialName("generic")
    public val generic: String? = null,
)

@Serializable
@Immutable
public data class FooData(
    @SerialName("foo")
    public val foo: String? = null,
)

@Serializable
@Immutable
public data class KindBase(
    @SerialName("kind")
    public val kind: String,
    @SerialName("id")
    public val id: String? = null,
)

@Serializable
@Immutable
public data class KindVariantA(
    @SerialName("kind")
    public val kind: String,
    @SerialName("id")
    public val id: String? = null,
    @SerialName("a")
    public val a: String? = null,
)

@Serializable
@Immutable
public data class KindVariantB(
    @SerialName("kind")
    public val kind: String,
    @SerialName("id")
    public val id: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

@Serializable
@Immutable
public data class DataBase(
    @SerialName("data")
    public val `data`: JsonElement? = null,
)

@Serializable
@Immutable
public data class DataVariantA(
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("a")
    public val a: String? = null,
)

@Serializable
@Immutable
public data class DataVariantB(
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * anyOf variants that redeclare an inherited string without a type -> the inherited String is kept
 */
@Serializable
@Immutable
public data class AnyOfUntypedRedeclaration(
    @SerialName("kind")
    public val kind: String,
    @SerialName("id")
    public val id: String? = null,
)

/**
 * anyOf variants that redeclare an inherited string with different enums -> the inherited String is kept
 */
@Serializable
@Immutable
public data class AnyOfConflictingRedeclaration(
    @SerialName("kind")
    public val kind: String,
    @SerialName("id")
    public val id: String? = null,
)

/**
 * anyOf variants that all narrow an inherited free-form object to the same model -> FooData
 */
@Serializable
@Immutable
public data class AnyOfNarrowedRedeclaration(
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * anyOf variants that all redeclare an earlier model property with the same other model -> FooData
 */
@Serializable
@Immutable
public data class AnyOfModelRedeclaration(
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * anyOf variants that extend the base schema again -> the enum that narrows the inherited string is kept
 */
@Serializable
@Immutable
public data class AnyOfExtendingNarrowedBase(
    @SerialName("kind")
    public val kind: Kind,
    @SerialName("id")
    public val id: String? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
) {
    @Serializable
    @Immutable
    public enum class Kind {
        @SerialName("foo")
        FOO,
    }
}

/**
 * anyOf next to the allOf with the base schema -> the model that narrows the free-form object is kept
 */
@Serializable
@Immutable
public data class AnyOfNextToAllOf(
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * anyOf as allOf member before the base schema -> the model that narrows the free-form object is kept
 */
@Serializable
@Immutable
public data class AnyOfBeforeAllOfMember(
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * anyOf merge -> base of AnyOfFooEvent with a String and a GenericData
 */
@Serializable
@Immutable
public data class AnyOfEvent(
    @SerialName("kind")
    public val kind: String? = null,
    @SerialName("data")
    public val `data`: GenericData? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
)

/**
 * properties redeclared after an inherited anyOf -> the enum and FooData are kept
 */
@Serializable
@Immutable
public data class AnyOfFooEvent(
    @SerialName("kind")
    public val kind: Kind? = null,
    @SerialName("data")
    public val `data`: FooData? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
) {
    @Serializable
    @Immutable
    public enum class Kind {
        @SerialName("foo")
        FOO,
    }
}

/**
 * @param id documented and deprecated in the base schema
 */
@Serializable
@Immutable
public data class TypedBase(
    /**
     * documented and deprecated in the base schema
     */
    @SerialName("id")
    @Deprecated("Deprecated via OpenAPI Spec")
    public val id: String,
    @SerialName("amount")
    public val amount: Long? = null,
    @SerialName("models")
    public val models: List<FooData>? = null,
    @SerialName("enums")
    public val enums: List<EnumsItem>? = null,
) {
    @Serializable
    @Immutable
    public enum class EnumsItem {
        @SerialName("a")
        A,

        @SerialName("b")
        B,
    }
}

/**
 * anyOf variants that all redeclare inherited properties with an equal, nullable or wider type -> the inherited properties are kept
 *
 * @param id documented and deprecated in the base schema
 */
@Serializable
@Immutable
public data class AnyOfWiderRedeclaration(
    /**
     * documented and deprecated in the base schema
     */
    @SerialName("id")
    @Deprecated("Deprecated via OpenAPI Spec")
    public val id: String,
    @SerialName("amount")
    public val amount: Long? = null,
    @SerialName("models")
    public val models: List<FooData>? = null,
    @SerialName("enums")
    public val enums: List<EnumsItem>? = null,
) {
    @Serializable
    @Immutable
    public enum class EnumsItem {
        @SerialName("a")
        A,

        @SerialName("b")
        B,
    }
}

/**
 * anyOf variants that all narrow properties declared after the anyOf -> non-null String and list of FooData
 */
@Serializable
@Immutable
public data class AnyOfNarrowingLaterProperties(
    @SerialName("name")
    public val name: String,
    @SerialName("models")
    public val models: List<FooData>? = null,
)

/**
 * two anyOfs that declare the same property -> the String of the last one
 */
@Serializable
@Immutable
public data class AnyOfTwice(
    @SerialName("value")
    public val `value`: String? = null,
    @SerialName("a")
    public val a: String? = null,
    @SerialName("b")
    public val b: String? = null,
    @SerialName("c")
    public val c: String? = null,
)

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
 * anyOf with an array, primitive or free-form variant -> the shared or wider primitive type, a shape union when each variant has its own JSON shape, or raw JSON
 *
 * @param severalTypes a variant that allows several types -> raw JSON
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
    @SerialName("sameType")
    public val sameType: String? = null,
    @SerialName("sameTypeNullable")
    public val sameTypeNullable: Long? = null,
    @SerialName("mixed")
    public val mixed: JsonElement? = null,
    @SerialName("integerOrNumber")
    public val integerOrNumber: Double? = null,
    @SerialName("uuidOrString")
    public val uuidOrString: String? = null,
    @SerialName("nullableNumberOrInteger")
    public val nullableNumberOrInteger: Double? = null,
    /**
     * a variant that allows several types -> raw JSON
     */
    @SerialName("severalTypes")
    public val severalTypes: JsonElement? = null,
    @SerialName("anyValue")
    public val anyValue: JsonElement? = null,
    @SerialName("objectOrArray")
    public val objectOrArray: ObjectOrArray? = null,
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
    @Serializable(with = ObjectOrArray.Serializer::class)
    @Immutable
    public sealed interface ObjectOrArray {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: JsonElement,
        ) : ObjectOrArray

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: List<JsonElement>,
        ) : ObjectOrArray

        public object Serializer : ShapeUnionSerializer<ObjectOrArray>(
            serialName = "NonObjectAnyOf.ObjectOrArray",
            objectVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
            arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer())
        )
    }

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
 * map declared next to an anyOf -> class with a bucket
 */
@Serializable(with = SiblingMapAnyOf.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class SiblingMapAnyOf(
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<SiblingMapAnyOf>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * anyOf of arrays or maps -> the shared type, or raw JSON
 *
 * @param nullableArray null in one variant -> nullable
 * @param differentArrays different item types -> raw JSON
 * @param differentMapNullability values that allow null in only one variant -> raw JSON
 * @param arrayOrString variant with several types -> raw JSON
 * @param severalItemTypesInOne items with several types in one variant -> raw JSON
 * @param severalItemTypesInBoth items with several types in both variants -> raw JSON
 * @param untypedArray array without items -> list of raw JSON
 * @param nestedUntypedArrays equal arrays of arrays without items -> list of lists of raw JSON
 */
@Serializable
@Immutable
public data class CollectionAnyOf(
    @SerialName("maps")
    public val maps: RefMapAnyOf? = null,
    @SerialName("arrays")
    public val arrays: List<String>? = null,
    @SerialName("modelArrays")
    public val modelArrays: List<ModelArraysItem>? = null,
    /**
     * null in one variant -> nullable
     */
    @SerialName("nullableArray")
    public val nullableArray: List<String>? = null,
    /**
     * different item types -> raw JSON
     */
    @SerialName("differentArrays")
    public val differentArrays: JsonElement? = null,
    /**
     * values that allow null in only one variant -> raw JSON
     */
    @SerialName("differentMapNullability")
    public val differentMapNullability: JsonElement? = null,
    /**
     * variant with several types -> raw JSON
     */
    @SerialName("arrayOrString")
    public val arrayOrString: JsonElement? = null,
    /**
     * items with several types in one variant -> raw JSON
     */
    @SerialName("severalItemTypesInOne")
    public val severalItemTypesInOne: JsonElement? = null,
    /**
     * items with several types in both variants -> raw JSON
     */
    @SerialName("severalItemTypesInBoth")
    public val severalItemTypesInBoth: JsonElement? = null,
    /**
     * array without items -> list of raw JSON
     */
    @SerialName("untypedArray")
    public val untypedArray: List<JsonElement>? = null,
    /**
     * equal arrays of arrays without items -> list of lists of raw JSON
     */
    @SerialName("nestedUntypedArrays")
    public val nestedUntypedArrays: List<List<JsonElement>>? = null,
) {
    @Serializable
    @Immutable
    public data class ModelArraysItem(
        @SerialName("name")
        public val name: String? = null,
    )
}

/**
 * shape-based oneOf with an anyOf of equal maps -> that variant is the map
 */
@Serializable(with = MapVariantShapeUnion.Serializer::class)
@Immutable
public sealed interface MapVariantShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : MapVariantShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: TypedMapAnyOf,
    ) : MapVariantShapeUnion

    public object Serializer : ShapeUnionSerializer<MapVariantShapeUnion>(
        serialName = "MapVariantShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * anyOf or oneOf with a variant that allows null -> nullable
 *
 * @param notNull no variant allows null -> not null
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
    /**
     * no variant allows null -> not null
     */
    @SerialName("notNull")
    public val notNull: String,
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

/**
 * oneOf with null type and multiple variants -> sealed interface without extra null child
 */
@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface NullableUnion

@Serializable
@Immutable
@SerialName("a")
public data class NullableUnionChildA(
    @SerialName("aValue")
    public val aValue: String? = null,
) : NullableUnion

@Serializable
@Immutable
@SerialName("b")
public data class NullableUnionChildB(
    @SerialName("bValue")
    public val bValue: Int? = null,
) : NullableUnion

/**
 * oneOf without discriminator whose variants differ by JSON shape -> sealed interface with value class variants
 */
@Serializable(with = ShapeUnion.Serializer::class)
@Immutable
public sealed interface ShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: ShapeUnionItem,
    ) : ShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: List<ShapeUnionItem>,
    ) : ShapeUnion

    public object Serializer : ShapeUnionSerializer<ShapeUnion>(
        serialName = "ShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer())
    )
}

/**
 * @param type not a discriminator, kept as a regular property
 */
@Serializable
@Immutable
public data class ShapeUnionItem(
    @SerialName("name")
    public val name: String,
    /**
     * not a discriminator, kept as a regular property
     */
    @SerialName("type")
    public val type: String? = null,
)

/**
 * shape-based oneOf with inline object, inline array items and a primitive -> nested types under each variant
 */
@Serializable(with = InlineShapeUnion.Serializer::class)
@Immutable
public sealed interface InlineShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: Value,
    ) : InlineShapeUnion {
        @Serializable
        @Immutable
        public data class Value(
            @SerialName("id")
            public val id: String,
        )
    }

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: List<ValueItem>,
    ) : InlineShapeUnion {
        @Serializable
        @Immutable
        public data class ValueItem(
            @SerialName("id")
            public val id: String,
        )
    }

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf2(
        public val `value`: String,
    ) : InlineShapeUnion

    public object Serializer : ShapeUnionSerializer<InlineShapeUnion>(
        serialName = "InlineShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf2::class, OneOf2.serializer())
    )
}

/**
 * shape-based oneOf with a shape union variant -> that variant covers both the object and the array shape
 */
@Serializable(with = NestedShapeUnion.Serializer::class)
@Immutable
public sealed interface NestedShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : NestedShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: ShapeUnion,
    ) : NestedShapeUnion

    public object Serializer : ShapeUnionSerializer<NestedShapeUnion>(
        serialName = "NestedShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * anyOf of an array and an object -> shape union
 */
@Serializable(with = ObjectOrArray.Serializer::class)
@Immutable
public sealed interface ObjectOrArray {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: List<String>,
    ) : ObjectOrArray

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: Value,
    ) : ObjectOrArray {
        @Serializable
        @Immutable
        public data class Value(
            @SerialName("name")
            public val name: String? = null,
        )
    }

    public object Serializer : ShapeUnionSerializer<ObjectOrArray>(
        serialName = "ObjectOrArray",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * anyOf of an array, an object and null -> shape union, null does not count as a shape
 */
@Serializable(with = ObjectOrArrayOrNull.Serializer::class)
@Immutable
public sealed interface ObjectOrArrayOrNull {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: List<String>,
    ) : ObjectOrArrayOrNull

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: Value,
    ) : ObjectOrArrayOrNull {
        @Serializable
        @Immutable
        public data class Value(
            @SerialName("name")
            public val name: String? = null,
        )
    }

    public object Serializer : ShapeUnionSerializer<ObjectOrArrayOrNull>(
        serialName = "ObjectOrArrayOrNull",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with a shape union variant from an anyOf -> that variant covers both the object and the array shape
 */
@Serializable(with = RawVariantShapeUnion.Serializer::class)
@Immutable
public sealed interface RawVariantShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : RawVariantShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: ObjectOrArray,
    ) : RawVariantShapeUnion

    public object Serializer : ShapeUnionSerializer<RawVariantShapeUnion>(
        serialName = "RawVariantShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with a nullable anyOf shape union variant -> null does not count as a shape
 */
@Serializable(with = NullableRawVariantShapeUnion.Serializer::class)
@Immutable
public sealed interface NullableRawVariantShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : NullableRawVariantShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: ObjectOrArrayOrNull,
    ) : NullableRawVariantShapeUnion

    public object Serializer : ShapeUnionSerializer<NullableRawVariantShapeUnion>(
        serialName = "NullableRawVariantShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with a raw JSON variant that covers the object and the array shape -> that variant wraps raw JSON
 */
@Serializable(with = ObjectsOrArrayShapeUnion.Serializer::class)
@Immutable
public sealed interface ObjectsOrArrayShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : ObjectsOrArrayShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: ObjectsOrArray,
    ) : ObjectsOrArrayShapeUnion

    public object Serializer : ShapeUnionSerializer<ObjectsOrArrayShapeUnion>(
        serialName = "ObjectsOrArrayShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * anyOf of an array, an object, a referenced null type and an enum with only null -> shape union, null does not count as a shape
 */
@Serializable(with = ObjectOrArrayOrRefNull.Serializer::class)
@Immutable
public sealed interface ObjectOrArrayOrRefNull {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: List<String>,
    ) : ObjectOrArrayOrRefNull

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: Value,
    ) : ObjectOrArrayOrRefNull {
        @Serializable
        @Immutable
        public data class Value(
            @SerialName("name")
            public val name: String? = null,
        )
    }

    public object Serializer : ShapeUnionSerializer<ObjectOrArrayOrRefNull>(
        serialName = "ObjectOrArrayOrRefNull",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with a variant that allows null through a reference and an enum -> null does not count as a shape
 */
@Serializable(with = RefNullVariantShapeUnion.Serializer::class)
@Immutable
public sealed interface RefNullVariantShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : RefNullVariantShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: ObjectOrArrayOrRefNull,
    ) : RefNullVariantShapeUnion

    public object Serializer : ShapeUnionSerializer<RefNullVariantShapeUnion>(
        serialName = "RefNullVariantShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with an anyOf of a free-form object and a map -> that variant is raw JSON and covers the object shape
 */
@Serializable(with = FreeFormVariantShapeUnion.Serializer::class)
@Immutable
public sealed interface FreeFormVariantShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : FreeFormVariantShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: JsonElement,
    ) : FreeFormVariantShapeUnion

    public object Serializer : ShapeUnionSerializer<FreeFormVariantShapeUnion>(
        serialName = "FreeFormVariantShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with a free-form object -> that variant is raw JSON and covers the object shape
 */
@Serializable(with = FreeFormShapeUnion.Serializer::class)
@Immutable
public sealed interface FreeFormShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: String,
    ) : FreeFormShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: FreeFormObject,
    ) : FreeFormShapeUnion

    public object Serializer : ShapeUnionSerializer<FreeFormShapeUnion>(
        serialName = "FreeFormShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * shape-based oneOf with an anyOf of different primitive types -> that variant is raw JSON and covers the primitive shape
 */
@Serializable(with = PrimitivesShapeUnion.Serializer::class)
@Immutable
public sealed interface PrimitivesShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: JsonElement,
    ) : PrimitivesShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: List<String>,
    ) : PrimitivesShapeUnion

    public object Serializer : ShapeUnionSerializer<PrimitivesShapeUnion>(
        serialName = "PrimitivesShapeUnion",
        arrayVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * @param type not a discriminator, kept as a regular property
 */
@Serializable
@Immutable
public data class OverlappingRawVariantItem(
    /**
     * not a discriminator, kept as a regular property
     */
    @SerialName("type")
    public val type: String? = null,
    @SerialName("n")
    public val n: String? = null,
)

/**
 * shape-based oneOf with a variant of several primitive types -> that variant is raw JSON and covers the primitive shape
 */
@Serializable(with = SeveralTypesShapeUnion.Serializer::class)
@Immutable
public sealed interface SeveralTypesShapeUnion {
    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf0(
        public val `value`: JsonElement,
    ) : SeveralTypesShapeUnion

    @Serializable
    @JvmInline
    @Immutable
    public value class OneOf1(
        public val `value`: ShapeUnionItem,
    ) : SeveralTypesShapeUnion

    public object Serializer : ShapeUnionSerializer<SeveralTypesShapeUnion>(
        serialName = "SeveralTypesShapeUnion",
        objectVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer()),
        primitiveVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer())
    )
}

/**
 * oneOf without a discriminator whose variants share a JSON shape and generate no class -> wider primitive type or raw JSON
 */
@Serializable
@Immutable
public data class ClasslessOneOf(
    @SerialName("stringOrInteger")
    public val stringOrInteger: JsonElement? = null,
    @SerialName("integerOrNumber")
    public val integerOrNumber: Double? = null,
    @SerialName("constants")
    public val constants: String? = null,
    @SerialName("enums")
    public val enums: String? = null,
    @SerialName("arrays")
    public val arrays: JsonElement? = null,
    @SerialName("modelOrPrimitives")
    public val modelOrPrimitives: JsonElement? = null,
)

/**
 * properties with several types -> raw JSON, or a double for integer and number
 */
@Serializable
@Immutable
public data class SeveralTypes(
    @SerialName("stringOrArray")
    public val stringOrArray: JsonElement? = null,
    @SerialName("nullableStringOrInteger")
    public val nullableStringOrInteger: JsonElement? = null,
    @SerialName("integerOrNumber")
    public val integerOrNumber: Double? = null,
    @SerialName("nullableString")
    public val nullableString: String? = null,
    @SerialName("modelOrSeveralTypes")
    public val modelOrSeveralTypes: ModelOrSeveralTypes? = null,
) {
    @Serializable(with = ModelOrSeveralTypes.Serializer::class)
    @Immutable
    public sealed interface ModelOrSeveralTypes {
        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf0(
            public val `value`: Photo,
        ) : ModelOrSeveralTypes

        @Serializable
        @JvmInline
        @Immutable
        public value class OneOf1(
            public val `value`: JsonElement,
        ) : ModelOrSeveralTypes

        public object Serializer : ShapeUnionSerializer<ModelOrSeveralTypes>(
            serialName = "SeveralTypes.ModelOrSeveralTypes",
            objectVariant = ShapeUnionSerializer.Variant(OneOf0::class, OneOf0.serializer()),
            primitiveVariant = ShapeUnionSerializer.Variant(OneOf1::class, OneOf1.serializer())
        )
    }
}

/**
 * oneOf without a discriminator whose inline objects have a constant type -> sealed interface that uses the constants
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface InlineOneOf {
    @Serializable
    @Immutable
    @SerialName("text")
    public data class OneOf0(
        @SerialName("text")
        public val text: String,
    ) : InlineOneOf

    @Serializable
    @Immutable
    @SerialName("image")
    public data class OneOf1(
        @SerialName("url")
        public val url: String? = null,
        @SerialName("width")
        public val width: Long? = null,
    ) : InlineOneOf
}

@Serializable
@Immutable
public data class InlineOneOfImage(
    @SerialName("type")
    public val type: Type,
    @SerialName("url")
    public val url: String? = null,
) {
    @Serializable
    @Immutable
    public enum class Type {
        @SerialName("image")
        IMAGE,
    }
}

@Serializable
@Immutable
@SerialName("InlineOneOfOther")
public data class InlineOneOfOther(
    @SerialName("other")
    public val other: String? = null,
) : InlineOneOf

/**
 * oneOf with a discriminator and inline objects -> sealed interface that uses the constants
 */
@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface InlineDiscriminatedOneOf {
    @Serializable
    @Immutable
    @SerialName("a")
    public data class OneOf0(
        @SerialName("aValue")
        public val aValue: String? = null,
    ) : InlineDiscriminatedOneOf

    @Serializable
    @Immutable
    @SerialName("b")
    public data class OneOf1(
        @SerialName("bValue")
        public val bValue: String? = null,
    ) : InlineDiscriminatedOneOf
}

/**
 * oneOf without a discriminator whose referenced models have a constant type -> sealed interface that uses the constants
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface ConstantTypeOneOf {
    @Serializable
    @Immutable
    @SerialName("dog")
    public data class OneOf2(
        @SerialName("bark")
        public val bark: String? = null,
    ) : ConstantTypeOneOf
}

/**
 * the mapping takes precedence over the constant type
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface ConstantTypeDiscriminatedOneOf

/**
 * the name from the discriminated oneOf that is declared before is kept
 */
@Serializable
@Immutable
@JsonClassDiscriminator("type")
public sealed interface ConstantTypeFishOneOf

@Serializable
@Immutable
@SerialName("cat")
public data class ConstantTypeCat(
    @SerialName("meow")
    public val meow: String,
) : ConstantTypeOneOf,
    ConstantTypeFishOneOf

@Serializable
@Immutable
@SerialName("parrot")
public data class ConstantTypeBird(
    @SerialName("song")
    public val song: String? = null,
) : ConstantTypeOneOf,
    ConstantTypeDiscriminatedOneOf

@Serializable
@Immutable
@SerialName("ConstantTypeFish")
public data class ConstantTypeFish(
    @SerialName("depth")
    public val depth: Long? = null,
) : ConstantTypeDiscriminatedOneOf,
    ConstantTypeFishOneOf

/**
 * properties with recursive arrays and maps -> raw JSON at the point of recursion
 */
@Serializable
@Immutable
public data class RecursiveCollections(
    @SerialName("arrays")
    public val arrays: RecursiveArrayA? = null,
    @SerialName("inlineArrays")
    public val inlineArrays: List<JsonElement>? = null,
    @SerialName("maps")
    public val maps: RecursiveMapA? = null,
)

/**
 * inline unions that contain the enclosing model -> the nested class refers to itself
 */
@Serializable
@Immutable
public data class RecursiveAnyOfNode(
    @SerialName("name")
    public val name: String? = null,
    @SerialName("children")
    public val children: List<ChildrenItem>? = null,
    @SerialName("parent")
    public val parent: Parent? = null,
) {
    @Serializable
    @Immutable
    public data class ChildrenItem(
        @SerialName("name")
        public val name: String? = null,
        @SerialName("children")
        public val children: List<ChildrenItem>? = null,
        @SerialName("parent")
        public val parent: Parent? = null,
        @SerialName("value")
        public val `value`: Long? = null,
    ) {
        @Serializable
        @Immutable
        public data class Parent(
            @SerialName("name")
            public val name: String? = null,
            @SerialName("children")
            public val children: List<ChildrenItem>? = null,
            @SerialName("parent")
            public val parent: Parent? = null,
            @SerialName("depth")
            public val depth: Long? = null,
        )
    }

    @Serializable
    @Immutable
    public data class Parent(
        @SerialName("name")
        public val name: String? = null,
        @SerialName("children")
        public val children: List<ChildrenItem>? = null,
        @SerialName("parent")
        public val parent: Parent? = null,
        @SerialName("depth")
        public val depth: Long? = null,
    ) {
        @Serializable
        @Immutable
        public data class ChildrenItem(
            @SerialName("name")
            public val name: String? = null,
            @SerialName("children")
            public val children: List<ChildrenItem>? = null,
            @SerialName("parent")
            public val parent: Parent? = null,
            @SerialName("value")
            public val `value`: Long? = null,
        )
    }
}

@Serializable
@Immutable
public data class RecursiveAnyOfLeaf(
    @SerialName("value")
    public val `value`: Long? = null,
)

/**
 * deprecated oneOf -> deprecated sealed interface
 */
@Serializable
@Deprecated("Deprecated via OpenAPI Spec")
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface DeprecatedUnion

@Serializable
@Immutable
@SerialName("DeprecatedUnionChildA")
public data class DeprecatedUnionChildA(
    @SerialName("aValue")
    public val aValue: String? = null,
) : DeprecatedUnion

@Serializable
@Immutable
@SerialName("DeprecatedUnionChildB")
public data class DeprecatedUnionChildB(
    @SerialName("bValue")
    public val bValue: String? = null,
) : DeprecatedUnion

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

/**
 * enum values without letters or digits -> constants named EMPTY or by character code
 */
@Serializable
@Immutable
public enum class SymbolEnum {
    @SerialName("a")
    A,

    @SerialName("")
    EMPTY,

    @SerialName("-")
    U002D,

    @SerialName("<=")
    U003C_U003D,
}

/**
 * enum values with the same constant name -> every value keeps a constant
 */
@Serializable
@Immutable
public enum class CollidingEnum {
    @SerialName("-name")
    U002D_NAME,

    @SerialName("name")
    NAME,

    @SerialName("+1")
    _1,

    @SerialName("-1")
    U002D_1,

    @SerialName("asc")
    ASC,

    @SerialName("ASC")
    ASC_,

    @SerialName("")
    EMPTY,

    @SerialName("empty")
    EMPTY_,
}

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
) : EventNotification,
    NullableEventNotification

@Serializable
@Immutable
@SerialName("delete")
public data class DeleteEventNotification(
    @SerialName("eventId")
    public val eventId: String,
) : EventNotification,
    NullableEventNotification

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

@Serializable
@Immutable
@JsonClassDiscriminator("kind")
public sealed interface NullableEventNotification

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
 * nullable wrapper around a map with sibling properties -> hybrid, nullable at reference sites
 */
@Serializable(with = NullableMapWithSiblings.Serializer::class)
@KeepGeneratedSerializer
@Immutable
public data class NullableMapWithSiblings(
    @SerialName("id")
    public val id: Long? = null,
    @SerialName("additionalProperties")
    public val additionalProperties: Map<String, String> = emptyMap(),
) {
    public object Serializer :
        AdditionalPropertiesSerializer<NullableMapWithSiblings>(tSerializer = generatedSerializer(), bucketName = "additionalProperties")
}

/**
 * property redeclared with additionalProperties false keeps the inherited type
 */
@Serializable
@Immutable
public data class ClosedRedeclaration(
    @SerialName("type")
    public val type: String? = null,
    @SerialName("value")
    public val `value`: String? = null,
)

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

@Serializable
@Immutable
public data class NullableResponse200Response(
    @SerialName("payload")
    public val payload: String? = null,
)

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
public data class MultipartMediaTypesRequest(
    @SerialName("image")
    public val image: String,
    @SerialName("document")
    public val document: JsonElement? = null,
    @SerialName("files")
    public val files: List<JsonElement>? = null,
    @SerialName("filesWithoutItems")
    public val filesWithoutItems: List<JsonElement>? = null,
    @SerialName("wildcard")
    public val wildcard: JsonElement? = null,
    @SerialName("notes")
    public val notes: String? = null,
    @SerialName("encoded")
    public val encoded: String? = null,
    @SerialName("encodedTyped")
    public val encodedTyped: String? = null,
    @SerialName("token")
    public val token: Uuid? = null,
)

@Serializable
@Immutable
public data class MultipartWildcardRequest(
    @SerialName("file")
    public val `file`: String? = null,
    @SerialName("photo")
    public val photo: String? = null,
)

@Serializable
@Immutable
public data class MultipartXmlRequest(
    @SerialName("file")
    public val `file`: String? = null,
    @SerialName("metadata")
    public val metadata: Metadata? = null,
) {
    @Serializable
    @Immutable
    public data class Metadata(
        @SerialName("title")
        public val title: String? = null,
    )
}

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
public data class MultipartRawOneOfRequest(
    @SerialName("value")
    public val `value`: JsonElement,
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

@Serializable
@Immutable
public enum class SharedStatesItems {
    @SerialName("in-stock")
    IN_STOCK,

    @SerialName("soldOut")
    SOLD_OUT,
}

@Serializable
@Immutable
public data class SharedInlineBody(
    @SerialName("count")
    public val count: Long,
)

@Serializable
@Immutable
public data class SharedInlineResult(
    @SerialName("message")
    public val message: String,
)

@Serializable
@Immutable
public data class SharedInlineListItems(
    @SerialName("title")
    public val title: String,
)

@Serializable
@Immutable
public data class SharedBodyModelResponse(
    @SerialName("code")
    public val code: Long,
)

@Serializable
@Immutable
public data class NotFoundResponse(
    @SerialName("reason")
    public val reason: String,
)

@Serializable
@Immutable
public data class SharedRowsResponseItems(
    @SerialName("row")
    public val row: Long,
)

@Serializable
@Immutable
public data class SharedInlineListItemsResponse(
    @SerialName("total")
    public val total: Long,
)

@Serializable
@Immutable
public data class SharedGroupsItemsResponse(
    @SerialName("size")
    public val size: Long,
)

public typealias SharedGroups = List<SharedGroupsItems>

public typealias DateTime = SerializableISO8601Instant

public typealias BinaryFile = String

/**
 * ref to intrinsically nullable named schema -> nullable typealias
 */
public typealias NullableRefTypealias = NullableInlineObject?

/**
 * Nullable Photo via anyOf
 */
public typealias NullableTestAnyOfTypealias = Photo?

/**
 * Nullable Photo via oneOf
 */
public typealias NullableTestOneOfTypealias = Photo?

/**
 * primitive typealias
 */
public typealias Id = String

/**
 * recursive anyOf without properties -> raw JSON typealias
 */
public typealias JsonValue = JsonElement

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

public typealias TypedMapAnyOf = Map<String, String>

/**
 * anyOf of references to the same map type -> map typealias
 */
public typealias RefMapAnyOf = Map<String, String>

/**
 * anyOf with a single map -> map typealias
 */
public typealias SingleRefMapAnyOf = Map<String, String>

/**
 * anyOf of maps that refer back to it -> raw JSON, a typealias can't be recursive
 */
public typealias RecursiveMapAnyOf = JsonElement

/**
 * array without items -> typealias for a list of raw JSON
 */
public typealias UntypedArray = List<JsonElement>

/**
 * anyOf of an array and two objects that share a shape -> raw JSON typealias
 */
public typealias ObjectsOrArray = JsonElement

/**
 * type null -> raw JSON typealias
 */
public typealias NullType = JsonElement?

/**
 * object without properties -> raw JSON typealias
 */
public typealias FreeFormObject = JsonElement

/**
 * oneOf of an object and an anyOf shape union that also covers the object shape -> raw JSON typealias
 */
public typealias OverlappingRawVariant = JsonElement

/**
 * oneOf with an anyOf of compatible primitive types next to another primitive -> raw JSON typealias
 */
public typealias OverlappingPrimitiveVariant = JsonElement

/**
 * oneOf with inline objects that can't be told apart by their type -> raw JSON typealias
 */
public typealias InlineOneOfWithoutConstants = JsonElement

/**
 * oneOf with the same constant type in two variants -> raw JSON typealias
 */
public typealias ConstantTypeConflictOneOf = JsonElement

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
 * unions that refer to each other and only allow primitives -> the shared or wider type
 */
public typealias RecursiveUnionA = String

public typealias RecursiveUnionB = String

public typealias RecursiveUnionC = String

public typealias RefTypealias = Photo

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
 * nullable wrapper around a schema with a type property -> nullable typealias
 */
public typealias NullableTypedThing = TypedThing?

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

public typealias SharedStates = List<SharedStatesItems>

public typealias SharedInlineList = List<SharedInlineListItems>

public typealias SharedRowsResponse = List<SharedRowsResponseItems>
