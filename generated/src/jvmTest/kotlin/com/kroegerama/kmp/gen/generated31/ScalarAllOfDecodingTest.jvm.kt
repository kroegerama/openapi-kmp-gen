package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.ScalarAllOf
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

/** An allOf whose members are all primitives decodes as the shared or wider primitive type. */
class ScalarAllOfDecodingTest {

    private val json = ApiJson

    @Test
    fun sameTypeMembersDecodeAsThatType() {
        val decoded = json.decodeFromString<ScalarAllOf>("""{"sameType":"abc123","integerLimits":3}""")
        assertEquals("abc123", decoded.sameType)
        assertEquals(3L, decoded.integerLimits)
    }

    @Test
    fun membersOfDifferentTypesKeepTheRawValue() {
        assertEquals(JsonPrimitive("a"), json.decodeFromString<ScalarAllOf>("""{"mixed":"a"}""").mixed)
    }
}
