package com.kroegerama.kmp.gen.generated30

import com.kroegerama.kmp.gen.generated30.models.AnyOfEqualTypes
import com.kroegerama.kmp.gen.generated30.models.AnyOfNestedConflicts
import com.kroegerama.kmp.gen.generated30.models.AnyOfNestedNullEnumEntry
import com.kroegerama.kmp.gen.generated30.models.AnyOfNullableInOneVariant
import com.kroegerama.kmp.gen.generated30.models.AnyOfWidenedTypes
import com.kroegerama.kmp.gen.generated30.models.Photo
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Properties of an anyOf without a discriminator are merged into a single class that has to hold
 * the values of every variant.
 */
class MergedObjectDecodingTest {

    private val json = ApiJson

    @Test
    fun anyOfNestedConflictsKeepEitherVariantsValue() {
        assertEquals(
            AnyOfNestedConflicts(
                arrayItems = JsonArray(listOf(JsonPrimitive("a"))),
                nullableItems = JsonArray(listOf(JsonNull)),
                mapValues = JsonObject(mapOf("k" to JsonPrimitive("v"))),
                objectProperty = JsonObject(mapOf("x" to JsonPrimitive("s"))),
                objectRequired = JsonObject(emptyMap()),
            ),
            json.decodeFromString<AnyOfNestedConflicts>(
                """{"arrayItems":["a"],"nullableItems":[null],"mapValues":{"k":"v"},"objectProperty":{"x":"s"},"objectRequired":{}}"""
            ),
        )
        assertEquals(
            AnyOfNestedConflicts(
                arrayItems = JsonArray(listOf(JsonPrimitive(1))),
                nullableItems = JsonArray(listOf(JsonPrimitive("a"))),
                mapValues = JsonObject(mapOf("k" to JsonPrimitive(1))),
                objectProperty = JsonObject(mapOf("x" to JsonPrimitive(1))),
                objectRequired = JsonObject(mapOf("x" to JsonPrimitive("s"))),
            ),
            json.decodeFromString<AnyOfNestedConflicts>(
                """{"arrayItems":[1],"nullableItems":["a"],"mapValues":{"k":1},"objectProperty":{"x":1},"objectRequired":{"x":"s"}}"""
            ),
        )
    }

    @Test
    fun anyOfEqualTypesStayTyped() {
        assertEquals(
            AnyOfEqualTypes(constrainedArray = listOf("a"), documentedItems = listOf("b"), refOrInline = "id", flag = true),
            json.decodeFromString<AnyOfEqualTypes>("""{"constrainedArray":["a"],"documentedItems":["b"],"refOrInline":"id","flag":true}"""),
        )
        assertEquals(
            AnyOfEqualTypes(constrainedArray = emptyList(), flag = false),
            json.decodeFromString<AnyOfEqualTypes>("""{"constrainedArray":[],"flag":false}"""),
        )
    }

    @Test
    fun anyOfWidenedTypesKeepEitherVariantsValue() {
        assertEquals(
            AnyOfWidenedTypes(
                stringOrEnum = "free text",
                differentEnums = "a",
                uuidOrString = "123e4567-e89b-12d3-a456-426614174000",
                integerOrInt32 = 3_000_000_000,
                numberOrInteger = 1.5,
                stringOrUntypedEnum = "free text",
            ),
            json.decodeFromString<AnyOfWidenedTypes>(
                """
                {"stringOrEnum":"free text","differentEnums":"a","uuidOrString":"123e4567-e89b-12d3-a456-426614174000",
                "integerOrInt32":3000000000,"numberOrInteger":1.5,"stringOrUntypedEnum":"free text"}
                """
            ),
        )
        assertEquals(
            AnyOfWidenedTypes(
                stringOrEnum = "a",
                differentEnums = "b",
                uuidOrString = "free text",
                integerOrInt32 = 1,
                numberOrInteger = 2.0,
                stringOrUntypedEnum = "a",
            ),
            json.decodeFromString<AnyOfWidenedTypes>(
                """
                {"stringOrEnum":"a","differentEnums":"b","uuidOrString":"free text","integerOrInt32":1,
                "numberOrInteger":2,"stringOrUntypedEnum":"a"}
                """
            ),
        )
    }

    @Test
    fun anyOfNullableInOneVariantKeepsNullAndValue() {
        assertEquals(
            AnyOfNullableInOneVariant(string = null, array = null, map = null, model = null, inlineObject = null, enumWithNull = null),
            json.decodeFromString<AnyOfNullableInOneVariant>(
                """{"string":null,"array":null,"map":null,"model":null,"inlineObject":null,"enumWithNull":null}"""
            ),
        )
        assertEquals(
            AnyOfNullableInOneVariant(
                string = "s",
                array = listOf("a"),
                map = mapOf("k" to "v"),
                model = Photo(id = 1),
                inlineObject = AnyOfNullableInOneVariant.InlineObject(x = "x"),
                enumWithNull = AnyOfNullableInOneVariant.EnumWithNull.B,
            ),
            json.decodeFromString<AnyOfNullableInOneVariant>(
                """{"string":"s","array":["a"],"map":{"k":"v"},"model":{"id":1},"inlineObject":{"x":"x"},"enumWithNull":"b"}"""
            ),
        )
        assertEquals(listOf("A", "B"), AnyOfNullableInOneVariant.EnumWithNull.entries.map { it.name })
    }

    @Test
    fun anyOfNestedNullEnumEntryStaysTyped() {
        assertEquals(
            AnyOfNestedNullEnumEntry(nested = AnyOfNestedNullEnumEntry.Nested(value = null)),
            json.decodeFromString<AnyOfNestedNullEnumEntry>("""{"nested":{"value":null}}"""),
        )
        assertEquals(
            AnyOfNestedNullEnumEntry(nested = AnyOfNestedNullEnumEntry.Nested(value = AnyOfNestedNullEnumEntry.Nested.Value.A)),
            json.decodeFromString<AnyOfNestedNullEnumEntry>("""{"nested":{"value":"a"}}"""),
        )
    }
}
