package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.ConstantTypeBird
import com.kroegerama.kmp.gen.generated31.models.ConstantTypeCat
import com.kroegerama.kmp.gen.generated31.models.ConstantTypeConflictOneOf
import com.kroegerama.kmp.gen.generated31.models.ConstantTypeDiscriminatedOneOf
import com.kroegerama.kmp.gen.generated31.models.ConstantTypeFish
import com.kroegerama.kmp.gen.generated31.models.ConstantTypeFishOneOf
import com.kroegerama.kmp.gen.generated31.models.ConstantTypeOneOf
import com.kroegerama.kmp.gen.generated31.models.InlineDiscriminatedOneOf
import com.kroegerama.kmp.gen.generated31.models.InlineOneOf
import com.kroegerama.kmp.gen.generated31.models.InlineOneOfOther
import com.kroegerama.kmp.gen.generated31.models.InlineOneOfWithoutConstants
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals

class InlineOneOfRoundTripTest {

    private inline fun <reified T> assertRoundTrip(value: T, text: String) {
        assertEquals(value, ApiJson.decodeFromString<T>(text))
        assertEquals(ApiJson.parseToJsonElement(text), ApiJson.parseToJsonElement(ApiJson.encodeToString(value)))
    }

    @Test
    fun constantTypeSelectsTheVariant() {
        assertRoundTrip<InlineOneOf>(InlineOneOf.OneOf0(text = "a"), """{"type":"text","text":"a"}""")
        assertRoundTrip<InlineOneOf>(InlineOneOf.OneOf1(url = "u", width = 1), """{"type":"image","url":"u","width":1}""")
        assertRoundTrip<InlineOneOf>(InlineOneOfOther(other = "o"), """{"type":"InlineOneOfOther","other":"o"}""")
    }

    @Test
    fun constantDiscriminatorSelectsTheVariant() {
        assertRoundTrip<InlineDiscriminatedOneOf>(InlineDiscriminatedOneOf.OneOf0(aValue = "a"), """{"kind":"a","aValue":"a"}""")
        assertRoundTrip<InlineDiscriminatedOneOf>(InlineDiscriminatedOneOf.OneOf1(bValue = "b"), """{"kind":"b","bValue":"b"}""")
    }

    @Test
    fun variantsWithoutConstantsKeepTheRawValue() {
        assertRoundTrip<InlineOneOfWithoutConstants>(buildJsonObject { put("b", "x") }, """{"b":"x"}""")
    }

    @Test
    fun constantTypeOfReferencedModelSelectsTheVariant() {
        assertRoundTrip<ConstantTypeOneOf>(ConstantTypeCat(meow = "m"), """{"type":"cat","meow":"m"}""")
        assertRoundTrip<ConstantTypeOneOf>(ConstantTypeOneOf.OneOf2(bark = "b"), """{"type":"dog","bark":"b"}""")
        assertRoundTrip<ConstantTypeFishOneOf>(ConstantTypeCat(meow = "m"), """{"type":"cat","meow":"m"}""")
    }

    @Test
    fun discriminatorNamesTakePrecedenceOverConstantTypes() {
        assertRoundTrip<ConstantTypeDiscriminatedOneOf>(ConstantTypeBird(song = "s"), """{"type":"parrot","song":"s"}""")
        assertRoundTrip<ConstantTypeDiscriminatedOneOf>(ConstantTypeFish(depth = 1), """{"type":"ConstantTypeFish","depth":1}""")
    }

    @Test
    fun equalConstantTypesKeepTheRawValue() {
        val cat = buildJsonObject {
            put("type", "cat")
            put("lives", 9)
        }
        assertRoundTrip<ConstantTypeConflictOneOf>(cat, """{"type":"cat","lives":9}""")
    }
}
