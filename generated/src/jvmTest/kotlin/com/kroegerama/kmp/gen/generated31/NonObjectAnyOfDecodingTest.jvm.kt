package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.NonObjectAnyOf
import com.kroegerama.kmp.gen.generated31.models.NonObjectAnyOf.NestedShapeUnionOrObject
import com.kroegerama.kmp.gen.generated31.models.NonObjectAnyOf.RefShapeUnionOrObject
import com.kroegerama.kmp.gen.generated31.models.StringOrStringArray
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * anyOf properties with an array, primitive or free-form variant decode as the shared or wider primitive type, as a
 * shape union when each variant has its own JSON shape, or as raw JSON otherwise.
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
        assertEquals(NonObjectAnyOf.ObjectOrArray.OneOf0(buildJsonObject { put("k", "v") }), single)
        val bulk = json.decodeFromString<NonObjectAnyOf>("""{"objectOrArray":[{"k":"v"}]}""").objectOrArray
        assertEquals(NonObjectAnyOf.ObjectOrArray.OneOf1(listOf(buildJsonObject { put("k", "v") })), bulk)
    }

    @Test
    fun roundTripsUnchanged() {
        val value = NonObjectAnyOf(sameType = "x", sameTypeNullable = 3, mixed = JsonPrimitive(2), objectOrArray = NonObjectAnyOf.ObjectOrArray.OneOf1(emptyList()))
        assertEquals(value, json.decodeFromString<NonObjectAnyOf>(json.encodeToString(value)))
    }

    @Test
    fun objectWithPropertiesKeepsTheOtherVariant() {
        assertEquals(
            NonObjectAnyOf(
                objectWithPropertiesOrArray = NonObjectAnyOf.ObjectWithPropertiesOrArray.OneOf1(NonObjectAnyOf.ObjectWithPropertiesOrArray.OneOf1.Value(name = "n")),
                objectWithPropertiesOrString = NonObjectAnyOf.ObjectWithPropertiesOrString.OneOf1(NonObjectAnyOf.ObjectWithPropertiesOrString.OneOf1.Value(name = "n")),
                objectWithPropertiesOrRefArray = NonObjectAnyOf.ObjectWithPropertiesOrRefArray.OneOf1(NonObjectAnyOf.ObjectWithPropertiesOrRefArray.OneOf1.Value(name = "n"))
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
                objectWithPropertiesOrArray = NonObjectAnyOf.ObjectWithPropertiesOrArray.OneOf0(listOf("a")),
                objectWithPropertiesOrString = NonObjectAnyOf.ObjectWithPropertiesOrString.OneOf0("a"),
                objectWithPropertiesOrRefArray = NonObjectAnyOf.ObjectWithPropertiesOrRefArray.OneOf0(listOf("a"))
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

    @Test
    fun variantsWithTheirOwnShapeDecodeTyped() {
        assertEquals(
            NonObjectAnyOf(
                booleanOrObject = NonObjectAnyOf.BooleanOrObject.OneOf0(true),
                arrayStringOrObject = NonObjectAnyOf.ArrayStringOrObject.OneOf0(listOf("a"))
            ),
            json.decodeFromString<NonObjectAnyOf>("""{"booleanOrObject":true,"arrayStringOrObject":["a"]}""")
        )
        assertEquals(
            NonObjectAnyOf(
                booleanOrObject = NonObjectAnyOf.BooleanOrObject.OneOf1(NonObjectAnyOf.BooleanOrObject.OneOf1.Value(name = "n")),
                arrayStringOrObject = NonObjectAnyOf.ArrayStringOrObject.OneOf1("a")
            ),
            json.decodeFromString<NonObjectAnyOf>("""{"booleanOrObject":{"name":"n"},"arrayStringOrObject":"a"}""")
        )
        val value = NonObjectAnyOf(arrayStringOrObject = NonObjectAnyOf.ArrayStringOrObject.OneOf2(NonObjectAnyOf.ArrayStringOrObject.OneOf2.Value(name = "n")))
        assertEquals("""{"arrayStringOrObject":{"name":"n"}}""", json.encodeToString(value))
        assertEquals(value, json.decodeFromString<NonObjectAnyOf>(json.encodeToString(value)))
    }

    @Test
    fun variantsSharingAShapeKeepTheRawValue() {
        assertEquals(JsonPrimitive(true), json.decodeFromString<NonObjectAnyOf>("""{"primitivesOrObject":true}""").primitivesOrObject)
        assertEquals(buildJsonObject { put("name", "n") }, json.decodeFromString<NonObjectAnyOf>("""{"primitivesOrObject":{"name":"n"}}""").primitivesOrObject)
    }

    @Test
    fun shapeUnionNextToFreeFormObjectWrapsTheInnerUnion() {
        fun assertRoundTrip(element: String, nested: NestedShapeUnionOrObject, ref: RefShapeUnionOrObject) {
            val encoded = """{"nestedShapeUnionOrObject":$element,"refShapeUnionOrObject":$element}"""
            val decoded = json.decodeFromString<NonObjectAnyOf>(encoded)
            assertEquals(NonObjectAnyOf(nestedShapeUnionOrObject = nested, refShapeUnionOrObject = ref), decoded)
            assertEquals(json.parseToJsonElement(encoded), json.parseToJsonElement(json.encodeToString(decoded)))
        }
        assertRoundTrip(
            "\"abc\"",
            NestedShapeUnionOrObject.OneOf0(NestedShapeUnionOrObject.OneOf0.Value.OneOf0("abc")),
            RefShapeUnionOrObject.OneOf0(StringOrStringArray.OneOf0("abc"))
        )
        assertRoundTrip(
            """["a"]""",
            NestedShapeUnionOrObject.OneOf0(NestedShapeUnionOrObject.OneOf0.Value.OneOf1(listOf("a"))),
            RefShapeUnionOrObject.OneOf0(StringOrStringArray.OneOf1(listOf("a")))
        )
        val empty = buildJsonObject {}
        assertRoundTrip("{}", NestedShapeUnionOrObject.OneOf1(empty), RefShapeUnionOrObject.OneOf1(empty))
    }
}
