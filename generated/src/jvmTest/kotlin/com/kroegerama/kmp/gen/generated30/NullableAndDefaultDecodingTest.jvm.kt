package com.kroegerama.kmp.gen.generated30

import com.kroegerama.kmp.gen.generated30.models.DefaultValue
import com.kroegerama.kmp.gen.generated30.models.NullEnumEntries
import com.kroegerama.kmp.gen.generated30.models.NullableAttrTest
import com.kroegerama.kmp.gen.generated30.models.NullableInlineObject
import com.kroegerama.kmp.gen.generated30.models.NullableVariants
import com.kroegerama.kmp.gen.generated30.models.Photo
import com.kroegerama.kmp.gen.generated30.models.SealedClassType
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NullableAndDefaultDecodingTest {

    private val json = ApiJson

    @Test
    fun defaultValueDecodesFromEmptyObject() {
        val decoded = json.decodeFromString<DefaultValue>("{}")

        assertNull(decoded.nullableString)
        assertNull(decoded.nullableList)
        assertEquals(emptyList(), decoded.requiredList)
        assertEquals(emptyMap(), decoded.requiredMap)
    }

    @Test
    fun defaultValueRoundTrips() {
        val value = DefaultValue(
            nullableString = "text",
            nullableList = listOf("a", "b"),
            requiredList = listOf("c"),
            requiredMap = mapOf("key" to "value"),
        )
        assertEquals(value, json.decodeFromString<DefaultValue>(json.encodeToString(value)))
    }

    @Test
    fun nullableAttrsDecodeFromExplicitNulls() {
        val decoded = json.decodeFromString<NullableAttrTest>(
            """
            {
              "attr1": {"id": 1},
              "attr2": {"id": 2},
              "attr3": null,
              "attr4": null,
              "attr5": null
            }
            """.trimIndent()
        )

        assertEquals(Photo(id = 1), decoded.attr1)
        assertEquals(Photo(id = 2), decoded.attr2)
        assertNull(decoded.attr3)
        assertNull(decoded.attr4)
        assertNull(decoded.attr5)
    }

    @Test
    fun nullableAttrsDecodeFromAbsentKeys() {
        val decoded = json.decodeFromString<NullableAttrTest>("""{"attr1": {"id": 1}, "attr2": {"id": 2}}""")

        assertNull(decoded.attr3)
        assertNull(decoded.attr4)
        assertNull(decoded.attr5)
    }

    @Test
    fun nullableAttrsDecodeFromValues() {
        val decoded = json.decodeFromString<NullableAttrTest>(
            """
            {
              "attr1": {"id": 1},
              "attr2": {"id": 2},
              "attr3": {"id": 3},
              "attr4": {"id": 4},
              "attr5": {"value": "five"}
            }
            """.trimIndent()
        )

        assertEquals(Photo(id = 3), decoded.attr3)
        assertEquals(Photo(id = 4), decoded.attr4)
        assertEquals(NullableInlineObject(value = "five"), decoded.attr5)
    }

    @Test
    fun nullableVariantsDecodeFromNullAndValue() {
        assertEquals(
            NullableVariants(mode = null, refMode = null, modelOrEnum = null, maps = null, array = null),
            json.decodeFromString<NullableVariants>("""{"mode":null,"refMode":null,"modelOrEnum":null,"maps":null,"array":null}"""),
        )
        assertEquals(
            NullableVariants(
                mode = "auto",
                refMode = "other",
                modelOrEnum = NullableVariants.ModelOrEnum.OneOf1(NullableVariants.ModelOrEnum.OneOf1.Value.A),
                maps = mapOf("k" to "v"),
                array = listOf("a"),
            ),
            json.decodeFromString<NullableVariants>("""{"mode":"auto","refMode":"other","modelOrEnum":"a","maps":{"k":"v"},"array":["a"]}"""),
        )
    }

    @Test
    fun nullEnumEntriesDecodeFromNullAndValue() {
        assertEquals(
            NullEnumEntries(nullEnum = null, modelOrNullEnum = null, enumWithNull = null, enumItems = listOf(NullEnumEntries.EnumItemsItem.A, null)),
            json.decodeFromString<NullEnumEntries>("""{"nullEnum":null,"modelOrNullEnum":null,"enumWithNull":null,"enumItems":["a",null]}"""),
        )
        assertEquals(
            NullEnumEntries(
                modelOrNullEnum = Photo(id = 1),
                enumWithNull = NullEnumEntries.EnumWithNull.A,
            ),
            json.decodeFromString<NullEnumEntries>("""{"nullEnum":null,"modelOrNullEnum":{"id":1},"enumWithNull":"a","enumItems":[]}"""),
        )
    }

    @Test
    fun oneOfWithNullEnumStaysTypedAndNullable() {
        assertEquals(
            NullEnumEntries(enumOrNullEnum = null, stringOrModelOrNullEnum = null),
            json.decodeFromString<NullEnumEntries>("""{"enumOrNullEnum":null,"stringOrModelOrNullEnum":null}"""),
        )
        listOf(
            NullEnumEntries.StringOrModelOrNullEnum.OneOf0("a") to """{"enumOrNullEnum":"C1","stringOrModelOrNullEnum":"a"}""",
            NullEnumEntries.StringOrModelOrNullEnum.OneOf1(Photo(id = 1)) to """{"enumOrNullEnum":"C1","stringOrModelOrNullEnum":{"id":1}}""",
        ).forEach { (union, text) ->
            val value = NullEnumEntries(enumOrNullEnum = SealedClassType.C_1, stringOrModelOrNullEnum = union)
            assertEquals(value, json.decodeFromString<NullEnumEntries>(text))
            assertEquals(value, json.decodeFromString<NullEnumEntries>(json.encodeToString(value)))
        }
    }
}
