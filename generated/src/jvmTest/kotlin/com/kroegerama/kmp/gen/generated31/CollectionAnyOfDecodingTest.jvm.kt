package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.CollectionAnyOf
import com.kroegerama.kmp.gen.generated31.models.MapVariantShapeUnion
import com.kroegerama.kmp.gen.generated31.models.RefMapAnyOf
import com.kroegerama.kmp.gen.generated31.models.SiblingMapAnyOf
import com.kroegerama.kmp.gen.generated31.models.SingleRefMapAnyOf
import com.kroegerama.kmp.gen.generated31.models.TypedMapAnyOf
import com.kroegerama.kmp.gen.generated31.models.UntypedArray
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

/** anyOf schemas with only array or only map variants decode as the shared type, or as raw JSON when the variants differ. */
class CollectionAnyOfDecodingTest {

    private val json = ApiJson

    @Test
    fun equalMapsDecodeAsMap() {
        val map = mapOf("k" to "v")
        val typed: TypedMapAnyOf = json.decodeFromString("""{"k":"v"}""")
        val ref: RefMapAnyOf = json.decodeFromString("""{"k":"v"}""")
        val single: SingleRefMapAnyOf = json.decodeFromString("""{"k":"v"}""")
        assertEquals(listOf(map, map, map), listOf(typed, ref, single))
    }

    @Test
    fun mapNextToAnyOfKeepsItsValues() {
        val value = SiblingMapAnyOf(additionalProperties = mapOf("a" to "x"))
        assertEquals(value, json.decodeFromString<SiblingMapAnyOf>("""{"a":"x"}"""))
        assertEquals("""{"a":"x"}""", json.encodeToString(value))
    }

    @Test
    fun equalCollectionPropertiesStayTyped() {
        assertEquals(
            CollectionAnyOf(
                maps = mapOf("k" to "v"),
                arrays = listOf("a"),
                modelArrays = listOf(CollectionAnyOf.ModelArraysItem(name = "n")),
                nullableArray = listOf("b")
            ),
            json.decodeFromString<CollectionAnyOf>("""{"maps":{"k":"v"},"arrays":["a"],"modelArrays":[{"name":"n"}],"nullableArray":["b"]}""")
        )
    }

    @Test
    fun nullInOneVariantStaysNull() {
        assertEquals(CollectionAnyOf(nullableArray = null), json.decodeFromString<CollectionAnyOf>("""{"nullableArray":null}"""))
    }

    @Test
    fun differentCollectionsKeepTheRawValue() {
        assertEquals(
            CollectionAnyOf(
                differentArrays = JsonArray(listOf(JsonPrimitive(1))),
                differentMapNullability = buildJsonObject { put("k", JsonNull) },
                arrayOrString = JsonPrimitive("a")
            ),
            json.decodeFromString<CollectionAnyOf>(
                """{"nullableArray":null,"differentArrays":[1],"differentMapNullability":{"k":null},"arrayOrString":"a"}"""
            )
        )
    }

    @Test
    fun itemsWithSeveralTypesKeepTheRawValue() {
        val strings = JsonArray(listOf(JsonPrimitive("a")))
        assertEquals(
            CollectionAnyOf(nullableArray = null, severalItemTypesInOne = strings, severalItemTypesInBoth = strings),
            json.decodeFromString<CollectionAnyOf>("""{"nullableArray":null,"severalItemTypesInOne":["a"],"severalItemTypesInBoth":["a"]}""")
        )
    }

    @Test
    fun arraysWithoutItemsDecodeAsListsOfRawValues() {
        val items = listOf(JsonPrimitive(1), JsonPrimitive("a"))
        val alias: UntypedArray = json.decodeFromString("""[1,"a"]""")
        assertEquals(items, alias)
        assertEquals(
            CollectionAnyOf(nullableArray = null, untypedArray = items, nestedUntypedArrays = listOf(items)),
            json.decodeFromString<CollectionAnyOf>("""{"nullableArray":null,"untypedArray":[1,"a"],"nestedUntypedArrays":[[1,"a"]]}""")
        )
    }

    @Test
    fun mapVariantOfShapeUnionStaysTyped() {
        assertEquals(MapVariantShapeUnion.OneOf0("a"), json.decodeFromString<MapVariantShapeUnion>("\"a\""))
        assertEquals(MapVariantShapeUnion.OneOf1(mapOf("k" to "v")), json.decodeFromString<MapVariantShapeUnion>("""{"k":"v"}"""))
    }
}
