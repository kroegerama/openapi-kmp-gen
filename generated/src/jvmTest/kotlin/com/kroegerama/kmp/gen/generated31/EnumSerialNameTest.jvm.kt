package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.CollidingEnum
import com.kroegerama.kmp.gen.generated31.models.SealedClassType
import com.kroegerama.kmp.gen.generated31.models.SymbolEnum
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlin.test.Test
import kotlin.test.assertEquals

class EnumSerialNameTest {

    private val json = ApiJson

    @Test
    fun enumConstantsEncodeToSpecValues() {
        assertEquals("\"C1\"", json.encodeToString(SealedClassType.C_1))
        assertEquals("\"C2\"", json.encodeToString(SealedClassType.C_2))
    }

    @Test
    fun enumConstantsDecodeFromSpecValues() {
        assertEquals(SealedClassType.C_1, json.decodeFromString<SealedClassType>("\"C1\""))
        assertEquals(SealedClassType.C_2, json.decodeFromString<SealedClassType>("\"C2\""))
    }

    @Test
    fun enumValuesWithoutLettersOrDigitsRoundTrip() {
        val constants = mapOf("a" to SymbolEnum.A, "" to SymbolEnum.EMPTY, "-" to SymbolEnum.U002D, "<=" to SymbolEnum.U003C_U003D)
        constants.forEach { (value, constant) ->
            assertEquals("\"$value\"", json.encodeToString(constant))
            assertEquals(constant, json.decodeFromString<SymbolEnum>("\"$value\""))
        }
        assertEquals(constants.values.toList(), SymbolEnum.entries.toList())
    }

    @Test
    fun enumValuesWithTheSameConstantNameRoundTrip() {
        val constants = mapOf(
            "-name" to CollidingEnum.U002D_NAME,
            "name" to CollidingEnum.NAME,
            "+1" to CollidingEnum._1,
            "-1" to CollidingEnum.U002D_1,
            "asc" to CollidingEnum.ASC,
            "ASC" to CollidingEnum.ASC_,
            "" to CollidingEnum.EMPTY,
            "empty" to CollidingEnum.EMPTY_
        )
        constants.forEach { (value, constant) ->
            assertEquals("\"$value\"", json.encodeToString(constant))
            assertEquals(constant, json.decodeFromString<CollidingEnum>("\"$value\""))
        }
        assertEquals(constants.values.toList(), CollidingEnum.entries.toList())
    }
}
