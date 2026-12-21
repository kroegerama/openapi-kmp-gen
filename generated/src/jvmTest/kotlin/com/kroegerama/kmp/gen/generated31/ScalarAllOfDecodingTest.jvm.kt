package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.ScalarAllOf
import com.kroegerama.kmp.gen.generated31.models.ScalarAllOfNullable
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

/** An allOf whose members are all primitives decodes as the most specific primitive type, an allOf with an object member as a class. */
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

    @Test
    fun membersOfOneFamilyDecodeAsTheMostSpecificType() {
        val decoded = json.decodeFromString<ScalarAllOf>("""{"dateTimeWithPattern":"2026-05-05T10:15:30Z","integerAndNumber":9007199254740993}""")
        assertEquals(Instant.parse("2026-05-05T10:15:30Z"), decoded.dateTimeWithPattern)
        assertEquals(9007199254740993L, decoded.integerAndNumber)
    }

    @Test
    fun objectMemberDecodesInheritedAndOwnProperties() {
        val decoded = json.decodeFromString<ScalarAllOf>("""{"inheritedObject":{"name":"a","extra":"b"}}""")
        assertEquals(ScalarAllOf.InheritedObject(name = "a", extra = "b"), decoded.inheritedObject)
    }

    @Test
    fun onlyNullableMembersDecodeNull() {
        val decoded = json.decodeFromString<ScalarAllOfNullable>("""{"code":null,"diamond":null,"child":{"extra":"a"}}""")
        assertNull(decoded.code)
        assertNull(decoded.diamond)
    }
}
