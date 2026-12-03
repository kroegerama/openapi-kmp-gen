package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.InlineShapeUnion
import com.kroegerama.kmp.gen.generated31.models.NestedShapeUnion
import com.kroegerama.kmp.gen.generated31.models.ShapeUnion
import com.kroegerama.kmp.gen.generated31.models.ShapeUnionItem
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ShapeUnionRoundTripTest {

    private val json = ApiJson

    private inline fun <reified T> roundTrip(value: T, expectedJson: String) {
        val encoded = json.encodeToString(value)
        assertEquals(json.parseToJsonElement(expectedJson), json.parseToJsonElement(encoded))
        assertEquals(value, json.decodeFromString<T>(encoded))
    }

    @Test
    fun objectAndArrayVariantsRoundTrip() {
        roundTrip<ShapeUnion>(
            ShapeUnion.OneOf0(ShapeUnionItem(name = "a", type = "plain")),
            expectedJson = """{"name":"a","type":"plain"}"""
        )
        roundTrip<ShapeUnion>(
            ShapeUnion.OneOf1(listOf(ShapeUnionItem(name = "a"), ShapeUnionItem(name = "b"))),
            expectedJson = """[{"name":"a"},{"name":"b"}]"""
        )
    }

    @Test
    fun inlineVariantsRoundTrip() {
        roundTrip<InlineShapeUnion>(
            InlineShapeUnion.OneOf0(InlineShapeUnion.OneOf0.Value(id = "1")),
            expectedJson = """{"id":"1"}"""
        )
        roundTrip<InlineShapeUnion>(
            InlineShapeUnion.OneOf1(listOf(InlineShapeUnion.OneOf1.ValueItem(id = "1"))),
            expectedJson = """[{"id":"1"}]"""
        )
        roundTrip<InlineShapeUnion>(
            InlineShapeUnion.OneOf2("plain"),
            expectedJson = "\"plain\""
        )
    }

    @Test
    fun nestedUnionVariantCoversItsShapes() {
        roundTrip<NestedShapeUnion>(
            NestedShapeUnion.OneOf0("plain"),
            expectedJson = "\"plain\""
        )
        roundTrip<NestedShapeUnion>(
            NestedShapeUnion.OneOf1(ShapeUnion.OneOf0(ShapeUnionItem(name = "a"))),
            expectedJson = """{"name":"a"}"""
        )
        roundTrip<NestedShapeUnion>(
            NestedShapeUnion.OneOf1(ShapeUnion.OneOf1(listOf(ShapeUnionItem(name = "a")))),
            expectedJson = """[{"name":"a"}]"""
        )
    }

    @Test
    fun unmatchedShapeFails() {
        assertFailsWith<SerializationException> {
            json.decodeFromString<ShapeUnion>("\"text\"")
        }
    }
}
