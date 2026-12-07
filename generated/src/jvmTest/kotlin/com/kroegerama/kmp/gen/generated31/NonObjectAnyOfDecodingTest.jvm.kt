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
 * anyOf properties with nothing to merge decode as the shared primitive type, or as raw JSON when the
 * variants differ. A variant that declares properties still merges into an object.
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
    fun variantWithPropertiesStillMerges() {
        val decoded = json.decodeFromString<NonObjectAnyOf>("""{"objectWithPropertiesOrArray":{"name":"n"}}""")
        assertEquals(NonObjectAnyOf.ObjectWithPropertiesOrArray(name = "n"), decoded.objectWithPropertiesOrArray)
    }
}
