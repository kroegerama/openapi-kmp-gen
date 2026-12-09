package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.ClasslessOneOf
import com.kroegerama.kmp.gen.generated31.models.SeveralTypes
import com.kroegerama.kmp.gen.generated31.models.SeveralTypesShapeUnion
import com.kroegerama.kmp.gen.generated31.models.ShapeUnionItem
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals

/** oneOf variants without a class and properties with several types decode as the wider primitive type or as raw JSON. */
class ClasslessUnionDecodingTest {

    private inline fun <reified T> assertRoundTrip(expected: T, text: String) {
        assertEquals(expected, ApiJson.decodeFromString<T>(text))
        assertEquals(expected, ApiJson.decodeFromString<T>(ApiJson.encodeToString(expected)))
    }

    @Test
    fun differentPrimitivesKeepTheRawValue() {
        assertRoundTrip(ClasslessOneOf(stringOrInteger = JsonPrimitive("a")), """{"stringOrInteger":"a"}""")
        assertRoundTrip(ClasslessOneOf(stringOrInteger = JsonPrimitive(1)), """{"stringOrInteger":1}""")
    }

    @Test
    fun compatiblePrimitivesDecodeAsTheWiderType() {
        assertRoundTrip(
            ClasslessOneOf(integerOrNumber = 1.5, constants = "b", enums = "other"),
            """{"integerOrNumber":1.5,"constants":"b","enums":"other"}"""
        )
    }

    @Test
    fun variantsWithTheSameShapeKeepTheRawValue() {
        assertRoundTrip(ClasslessOneOf(arrays = JsonArray(listOf(JsonPrimitive(1)))), """{"arrays":[1]}""")
        assertRoundTrip(ClasslessOneOf(modelOrPrimitives = JsonPrimitive(true)), """{"modelOrPrimitives":true}""")
        assertRoundTrip(ClasslessOneOf(modelOrPrimitives = buildJsonObject { put("id", 1) }), """{"modelOrPrimitives":{"id":1}}""")
    }

    @Test
    fun severalTypesKeepTheRawValue() {
        assertRoundTrip(
            SeveralTypes(stringOrArray = JsonArray(listOf(JsonPrimitive("a"))), nullableStringOrInteger = JsonPrimitive(1)),
            """{"stringOrArray":["a"],"nullableStringOrInteger":1}"""
        )
        assertRoundTrip(
            SeveralTypes(stringOrArray = JsonPrimitive("a"), nullableStringOrInteger = null, modelOrSeveralTypes = SeveralTypes.ModelOrSeveralTypes.OneOf1(JsonPrimitive("b"))),
            """{"stringOrArray":"a","nullableStringOrInteger":null,"modelOrSeveralTypes":"b"}"""
        )
    }

    @Test
    fun integerAndNumberDecodeAsDouble() {
        assertRoundTrip(SeveralTypes(integerOrNumber = 1.5, nullableString = "a"), """{"integerOrNumber":1.5,"nullableString":"a"}""")
    }

    @Test
    fun severalPrimitiveTypesCoverThePrimitiveShape() {
        assertRoundTrip<SeveralTypesShapeUnion>(SeveralTypesShapeUnion.OneOf0(JsonPrimitive(1)), "1")
        assertRoundTrip<SeveralTypesShapeUnion>(SeveralTypesShapeUnion.OneOf1(ShapeUnionItem(name = "a")), """{"name":"a"}""")
    }
}
