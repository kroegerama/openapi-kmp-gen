package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.RecursiveAnyOfNode
import com.kroegerama.kmp.gen.generated31.models.RecursiveCollections
import com.kroegerama.kmp.gen.generated31.models.RecursiveUnionA
import com.kroegerama.kmp.gen.generated31.models.RecursiveUnionB
import com.kroegerama.kmp.gen.generated31.models.RecursiveUnionC
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.putJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class RecursiveAnyOfDecodingTest {

    @Test
    fun nestedLevelsDecode() {
        val text = """{"name":"root","children":[{"name":"node","children":[{"value":1}]},{"value":2}],"parent":{"depth":1,"parent":{"depth":0}}}"""
        val expected = RecursiveAnyOfNode(
            name = "root",
            children = listOf(
                RecursiveAnyOfNode.ChildrenItem(name = "node", children = listOf(RecursiveAnyOfNode.ChildrenItem(value = 1))),
                RecursiveAnyOfNode.ChildrenItem(value = 2)
            ),
            parent = RecursiveAnyOfNode.Parent(depth = 1, parent = RecursiveAnyOfNode.Parent(depth = 0))
        )

        assertEquals(expected, ApiJson.decodeFromString<RecursiveAnyOfNode>(text))
        assertEquals(expected, ApiJson.decodeFromString<RecursiveAnyOfNode>(ApiJson.encodeToString(expected)))
    }

    @Test
    fun recursiveCollectionsKeepTheRawElements() {
        val text = """{"arrays":[[[]]],"inlineArrays":[[]],"maps":{"a":{"b":{}}}}"""
        val emptyArray = JsonArray(emptyList())
        val expected = RecursiveCollections(
            arrays = listOf(JsonArray(listOf(emptyArray))),
            inlineArrays = listOf(emptyArray),
            maps = buildJsonObject { putJsonObject("a") { putJsonObject("b") {} } }
        )

        assertEquals(expected, ApiJson.decodeFromString<RecursiveCollections>(text))
        assertEquals(text, ApiJson.encodeToString(expected))
    }

    @Test
    fun unionsThatReferToEachOtherDecodeAsTheSharedType() {
        val a: RecursiveUnionA = ApiJson.decodeFromString("\"a\"")
        val b: RecursiveUnionB = ApiJson.decodeFromString("\"b\"")
        val c: RecursiveUnionC = ApiJson.decodeFromString("\"c\"")
        assertEquals(listOf("a", "b", "c"), listOf(a, b, c))
    }
}
