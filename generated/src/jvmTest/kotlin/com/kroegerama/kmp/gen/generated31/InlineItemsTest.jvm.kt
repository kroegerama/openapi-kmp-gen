package com.kroegerama.kmp.gen.generated31

import arrow.core.Either
import com.kroegerama.kmp.gen.generated31.api.DefaultApi
import com.kroegerama.kmp.gen.generated31.models.InlineAnyOfItems200ResponseItems
import com.kroegerama.kmp.gen.generated31.models.InlineItems200ResponseItems
import com.kroegerama.kmp.gen.generated31.models.InlineItemsJoinedStatesItems
import com.kroegerama.kmp.gen.generated31.models.InlineItemsRequestItems
import com.kroegerama.kmp.gen.generated31.models.InlineItemsStatesItems
import com.kroegerama.kmp.gen.generated31.models.InlineNestedItems200ResponseItemsItem
import com.kroegerama.openapi.kmp.gen.companion.HttpCallResponse
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class InlineItemsTest {

    @Test
    fun enumListsSendSpecValues() = runTest {
        val (request, _) = exchange("[]") {
            DefaultApi.inlineItems(
                states = listOf(InlineItemsStatesItems.IN_STOCK, InlineItemsStatesItems.SOLD_OUT),
                joinedStates = listOf(InlineItemsJoinedStatesItems.IN_STOCK, InlineItemsJoinedStatesItems.SOLD_OUT)
            )
        }

        assertEquals(listOf("in-stock", "soldOut"), request.url.parameters.getAll("states"))
        assertEquals(listOf("in-stock,soldOut"), request.url.parameters.getAll("joinedStates"))
    }

    @Test
    fun arrayOfInlineObjectsDecodes() = runTest {
        val (_, items) = exchange("""[{"name":"a"},{"name":"b"}]""") { DefaultApi.inlineItems() }

        assertEquals(listOf(InlineItems200ResponseItems(name = "a"), InlineItems200ResponseItems(name = "b")), items)
    }

    @Test
    fun anyOfArraysOfInlineObjectsDecode() = runTest {
        val (_, items) = exchange("""[{"name":"a"}]""") { DefaultApi.inlineAnyOfItems() }

        assertEquals(listOf(InlineAnyOfItems200ResponseItems(name = "a")), items)
    }

    @Test
    fun nestedInlineObjectsDecode() = runTest {
        val (_, items) = exchange("""[[{"name":"a"},null],[]]""") { DefaultApi.inlineNestedItems() }

        assertEquals(listOf(listOf(InlineNestedItems200ResponseItemsItem(name = "a"), null), emptyList()), items)
    }

    @Test
    fun mapOfInlineObjectsIsSent() = runTest {
        val (request, _) = exchange("") { DefaultApi.inlineMapBody(mapOf("a" to InlineItemsRequestItems(count = 1))) }

        assertEquals("""{"a":{"count":1}}""", request.body.toByteArray().decodeToString())
    }

    private suspend fun <T> exchange(response: String, call: suspend () -> Either<*, HttpCallResponse<T>>): Pair<HttpRequestData, T> {
        var captured: HttpRequestData? = null
        Api.updateClient(MockEngine { request ->
            captured = request
            respond(response, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        })
        val result = try {
            call()
        } finally {
            Api.updateClient()
        }
        return assertNotNull(captured) to assertIs<Either.Right<HttpCallResponse<T>>>(result).value.data
    }
}
