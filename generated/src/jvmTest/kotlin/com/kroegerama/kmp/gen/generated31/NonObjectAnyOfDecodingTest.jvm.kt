package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.NonObjectAnyOf
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * anyOf properties with an array, primitive or free-form variant decode as the shared or wider primitive type, or as
 * raw JSON when there is none, even if one of the variants declares properties.
 */
class NonObjectAnyOfDecodingTest {

    private val json = ApiJson

    @Test
    fun sameTypeVariantsDecodeAsThatType() {
        val decoded = json.decodeFromString<NonObjectAnyOf>("""{"sameType":"auto","sameTypeNullable":null}""")
        assertEquals(NonObjectAnyOf(sameType = "auto", sameTypeNullable = null), decoded)
    }

    @Test
    fun mixedVariantsKeepTheRawValue() {
        assertEquals(JsonPrimitive("a"), json.decodeFromString<NonObjectAnyOf>("""{"mixed":"a"}""").mixed)
        assertEquals(JsonPrimitive(1.5), json.decodeFromString<NonObjectAnyOf>("""{"mixed":1.5}""").mixed)
        assertEquals(JsonPrimitive(true), json.decodeFromString<NonObjectAnyOf>("""{"anyValue":true}""").anyValue)
    }

    @Test
    fun objectOrArrayKeepsEitherShape() {
        val single = json.decodeFromString<NonObjectAnyOf>("""{"objectOrArray":{"k":"v"}}""").objectOrArray
        assertEquals(buildJsonObject { put("k", "v") }, single)
        val bulk = json.decodeFromString<NonObjectAnyOf>("""{"objectOrArray":[{"k":"v"}]}""").objectOrArray
        assertEquals(JsonArray(listOf(buildJsonObject { put("k", "v") })), bulk)
    }

    @Test
    fun roundTripsUnchanged() {
        val value = NonObjectAnyOf(sameType = "x", sameTypeNullable = 3, mixed = JsonPrimitive(2), objectOrArray = JsonArray(emptyList()))
        assertEquals(value, json.decodeFromString<NonObjectAnyOf>(json.encodeToString(value)))
    }

    @Test
    fun objectWithPropertiesKeepsTheOtherVariant() {
        val named = buildJsonObject { put("name", "n") }
        val names = JsonArray(listOf(JsonPrimitive("a")))
        assertEquals(
            NonObjectAnyOf(
                objectWithPropertiesOrArray = named,
                objectWithPropertiesOrString = named,
                objectWithPropertiesOrRefArray = named
            ),
            json.decodeFromString<NonObjectAnyOf>(
                """
                {
                  "objectWithPropertiesOrArray": {"name":"n"},
                  "objectWithPropertiesOrString": {"name":"n"},
                  "objectWithPropertiesOrRefArray": {"name":"n"}
                }
                """
            )
        )
        assertEquals(
            NonObjectAnyOf(
                objectWithPropertiesOrArray = names,
                objectWithPropertiesOrString = JsonPrimitive("a"),
                objectWithPropertiesOrRefArray = names
            ),
            json.decodeFromString<NonObjectAnyOf>(
                """{"objectWithPropertiesOrArray":["a"],"objectWithPropertiesOrString":"a","objectWithPropertiesOrRefArray":["a"]}"""
            )
        )
    }

    @Test
    fun referencedStringEnumsDecodeAsString() {
        assertEquals(
            NonObjectAnyOf(stringOrRefEnum = "other", refEnums = "old1"),
            json.decodeFromString<NonObjectAnyOf>("""{"stringOrRefEnum":"other","refEnums":"old1"}""")
        )
    }

    @Test
    fun compatiblePrimitivesDecodeAsTheWiderType() {
        assertEquals(
            NonObjectAnyOf(integerOrNumber = 1.5, uuidOrString = "no uuid", nullableNumberOrInteger = 2.5),
            json.decodeFromString<NonObjectAnyOf>("""{"integerOrNumber":1.5,"uuidOrString":"no uuid","nullableNumberOrInteger":2.5}""")
        )
        assertEquals(
            NonObjectAnyOf(integerOrNumber = 1.0, nullableNumberOrInteger = null),
            json.decodeFromString<NonObjectAnyOf>("""{"integerOrNumber":1,"nullableNumberOrInteger":null}""")
        )
    }

    @Test
    fun variantWithSeveralTypesKeepsTheRawValue() {
        assertEquals(JsonPrimitive("a"), json.decodeFromString<NonObjectAnyOf>("""{"severalTypes":"a"}""").severalTypes)
        assertEquals(JsonPrimitive(1), json.decodeFromString<NonObjectAnyOf>("""{"severalTypes":1}""").severalTypes)
    }
}
