package com.kroegerama.kmp.gen.generated30

import com.kroegerama.kmp.gen.generated30.models.NonObjectAnyOf
import com.kroegerama.kmp.gen.generated30.models.RecursiveArrayA
import com.kroegerama.kmp.gen.generated30.models.RecursiveMapA
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * anyOf properties with an array or primitive variant decode as the shared or wider primitive type, or as raw JSON
 * when there is none, even if one of the variants declares properties.
 */
class NonObjectAnyOfDecodingTest {

    private val json = ApiJson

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
    fun incompatiblePrimitivesKeepTheRawValue() {
        assertEquals(JsonPrimitive("a"), json.decodeFromString<NonObjectAnyOf>("""{"mixed":"a"}""").mixed)
        assertEquals(JsonPrimitive(1), json.decodeFromString<NonObjectAnyOf>("""{"mixed":1}""").mixed)
    }

    @Test
    fun recursiveCollectionsKeepTheRawElements() {
        val array: RecursiveArrayA = json.decodeFromString("[[[]]]")
        assertEquals(listOf(JsonArray(listOf(JsonArray(emptyList())))), array)
        assertEquals("[[[]]]", json.encodeToString(array))

        val map: RecursiveMapA = json.decodeFromString("""{"a":{"b":{}}}""")
        assertEquals("""{"a":{"b":{}}}""", json.encodeToString(map))
    }
}
