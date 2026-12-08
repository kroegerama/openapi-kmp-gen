package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.DefaultValue
import com.kroegerama.kmp.gen.generated31.models.NullEnumEntries
import com.kroegerama.kmp.gen.generated31.models.NullableAttrTest
import com.kroegerama.kmp.gen.generated31.models.NullableVariants
import com.kroegerama.kmp.gen.generated31.models.Photo
import com.kroegerama.kmp.gen.generated31.models.SealedClassType
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlin.test.Test
import kotlin.test.assertContentEquals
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
              "attr5": null,
              "attr6": null,
              "attr7": null,
              "attr8": null,
              "attr9": [null, {"id": 9}],
              "attr10": null,
              "attr11": null,
              "attr12": null
            }
            """.trimIndent()
        )

        assertEquals(Photo(id = 1), decoded.attr1)
        assertEquals(Photo(id = 2), decoded.attr2)
        assertNull(decoded.attr3)
        assertNull(decoded.attr4)
        assertNull(decoded.attr5)
        assertNull(decoded.attr6)
        assertNull(decoded.attr7)
        assertNull(decoded.attr8)
        assertContentEquals(listOf(null, Photo(id = 9)), decoded.attr9)
        assertNull(decoded.attr10)
        assertNull(decoded.attr11)
    }

    @Test
    fun nullableAttrsDecodeFromAbsentKeys() {
        val decoded = json.decodeFromString<NullableAttrTest>("""{"attr1": {"id": 1}, "attr2": {"id": 2}}""")

        assertNull(decoded.attr3)
        assertNull(decoded.attr8)
        assertEquals(emptyList(), decoded.attr9)
        assertNull(decoded.attr10)
    }

    @Test
    fun nullableVariantsDecodeFromNullAndValue() {
        assertEquals(
            NullableVariants(mode = null, refMode = null, modelOrEnum = null, notNull = "auto"),
            json.decodeFromString<NullableVariants>("""{"mode":null,"refMode":null,"modelOrEnum":null,"notNull":"auto"}"""),
        )
        assertEquals(
            NullableVariants(
                mode = "auto",
                refMode = "other",
                modelOrEnum = NullableVariants.ModelOrEnum.OneOf0(Photo(id = 1)),
                notNull = "x",
            ),
            json.decodeFromString<NullableVariants>("""{"mode":"auto","refMode":"other","modelOrEnum":{"id":1},"notNull":"x"}"""),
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
