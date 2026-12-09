package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.FreeFormShapeUnion
import com.kroegerama.kmp.gen.generated31.models.FreeFormVariantShapeUnion
import com.kroegerama.kmp.gen.generated31.models.InlineShapeUnion
import com.kroegerama.kmp.gen.generated31.models.NestedShapeUnion
import com.kroegerama.kmp.gen.generated31.models.NullableRawVariantShapeUnion
import com.kroegerama.kmp.gen.generated31.models.ObjectOrArray
import com.kroegerama.kmp.gen.generated31.models.ObjectOrArrayOrNull
import com.kroegerama.kmp.gen.generated31.models.ObjectOrArrayOrRefNull
import com.kroegerama.kmp.gen.generated31.models.ObjectsOrArrayShapeUnion
import com.kroegerama.kmp.gen.generated31.models.OverlappingPrimitiveVariant
import com.kroegerama.kmp.gen.generated31.models.OverlappingRawVariant
import com.kroegerama.kmp.gen.generated31.models.OverlappingRawVariantItem
import com.kroegerama.kmp.gen.generated31.models.PrimitivesShapeUnion
import com.kroegerama.kmp.gen.generated31.models.RawVariantShapeUnion
import com.kroegerama.kmp.gen.generated31.models.RefNullVariantShapeUnion
import com.kroegerama.kmp.gen.generated31.models.ShapeUnion
import com.kroegerama.kmp.gen.generated31.models.ShapeUnionItem
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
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
    fun anyOfShapeUnionVariantCoversItsShapes() {
        roundTrip<RawVariantShapeUnion>(RawVariantShapeUnion.OneOf0("plain"), expectedJson = "\"plain\"")
        roundTrip<RawVariantShapeUnion>(
            RawVariantShapeUnion.OneOf1(ObjectOrArray.OneOf1(ObjectOrArray.OneOf1.Value(name = "n"))),
            expectedJson = """{"name":"n"}"""
        )
        roundTrip<RawVariantShapeUnion>(RawVariantShapeUnion.OneOf1(ObjectOrArray.OneOf0(listOf("a"))), expectedJson = """["a"]""")
        roundTrip<NullableRawVariantShapeUnion>(NullableRawVariantShapeUnion.OneOf0("plain"), expectedJson = "\"plain\"")
        roundTrip<NullableRawVariantShapeUnion>(
            NullableRawVariantShapeUnion.OneOf1(ObjectOrArrayOrNull.OneOf1(ObjectOrArrayOrNull.OneOf1.Value(name = "n"))),
            expectedJson = """{"name":"n"}"""
        )
        roundTrip<NullableRawVariantShapeUnion>(
            NullableRawVariantShapeUnion.OneOf1(ObjectOrArrayOrNull.OneOf0(listOf("a"))),
            expectedJson = """["a"]"""
        )
    }

    @Test
    fun rawVariantCoversTheObjectAndTheArrayShape() {
        val obj = buildJsonObject { put("a", "x") }
        val array = JsonArray(listOf(JsonPrimitive("a")))
        roundTrip<ObjectsOrArrayShapeUnion>(ObjectsOrArrayShapeUnion.OneOf0("plain"), expectedJson = "\"plain\"")
        roundTrip<ObjectsOrArrayShapeUnion>(ObjectsOrArrayShapeUnion.OneOf1(obj), expectedJson = """{"a":"x"}""")
        roundTrip<ObjectsOrArrayShapeUnion>(ObjectsOrArrayShapeUnion.OneOf1(array), expectedJson = """["a"]""")
    }

    @Test
    fun referencedNullIsNoShape() {
        roundTrip<RefNullVariantShapeUnion>(RefNullVariantShapeUnion.OneOf0("plain"), expectedJson = "\"plain\"")
        roundTrip<RefNullVariantShapeUnion>(
            RefNullVariantShapeUnion.OneOf1(ObjectOrArrayOrRefNull.OneOf1(ObjectOrArrayOrRefNull.OneOf1.Value(name = "n"))),
            expectedJson = """{"name":"n"}"""
        )
        roundTrip<RefNullVariantShapeUnion>(RefNullVariantShapeUnion.OneOf1(ObjectOrArrayOrRefNull.OneOf0(listOf("a"))), expectedJson = """["a"]""")
    }

    @Test
    fun freeFormObjectCoversTheObjectShape() {
        val named = buildJsonObject { put("name", "n") }
        roundTrip<FreeFormVariantShapeUnion>(FreeFormVariantShapeUnion.OneOf0("plain"), expectedJson = "\"plain\"")
        roundTrip<FreeFormVariantShapeUnion>(FreeFormVariantShapeUnion.OneOf1(named), expectedJson = """{"name":"n"}""")
        roundTrip<FreeFormShapeUnion>(FreeFormShapeUnion.OneOf0("plain"), expectedJson = "\"plain\"")
        roundTrip<FreeFormShapeUnion>(FreeFormShapeUnion.OneOf1(named), expectedJson = """{"name":"n"}""")
    }

    @Test
    fun differentPrimitivesShareOneVariant() {
        roundTrip<PrimitivesShapeUnion>(PrimitivesShapeUnion.OneOf0(JsonPrimitive("a")), expectedJson = "\"a\"")
        roundTrip<PrimitivesShapeUnion>(PrimitivesShapeUnion.OneOf0(JsonPrimitive(1.5)), expectedJson = "1.5")
        roundTrip<PrimitivesShapeUnion>(PrimitivesShapeUnion.OneOf1(listOf("a")), expectedJson = """["a"]""")
    }

    @Test
    fun overlappingRawVariantIsRawJson() {
        val union: OverlappingRawVariant = JsonArray(listOf(JsonPrimitive("a")))
        roundTrip<OverlappingRawVariant>(union, expectedJson = """["a"]""")
        roundTrip(OverlappingRawVariantItem(type = "t", n = "x"), expectedJson = """{"type":"t","n":"x"}""")
    }

    @Test
    fun overlappingPrimitiveVariantIsRawJson() {
        val text: OverlappingPrimitiveVariant = JsonPrimitive("a")
        val number: OverlappingPrimitiveVariant = JsonPrimitive(1.5)
        roundTrip<OverlappingPrimitiveVariant>(text, expectedJson = "\"a\"")
        roundTrip<OverlappingPrimitiveVariant>(number, expectedJson = "1.5")
    }

    @Test
    fun unmatchedShapeFails() {
        assertFailsWith<SerializationException> {
            json.decodeFromString<ShapeUnion>("\"text\"")
        }
    }
}
