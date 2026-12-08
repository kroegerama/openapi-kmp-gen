package com.kroegerama.kmp.gen.generated31

import arrow.core.Either
import com.kroegerama.kmp.gen.generated31.api.DefaultApi
import com.kroegerama.kmp.gen.generated31.models.NotFoundResponse
import com.kroegerama.kmp.gen.generated31.models.SharedBodyModelResponse
import com.kroegerama.kmp.gen.generated31.models.SharedGroupsItemsResponse
import com.kroegerama.kmp.gen.generated31.models.SharedInlineBody
import com.kroegerama.kmp.gen.generated31.models.SharedInlineListItems
import com.kroegerama.kmp.gen.generated31.models.SharedInlineListItemsResponse
import com.kroegerama.kmp.gen.generated31.models.SharedInlineResult
import com.kroegerama.kmp.gen.generated31.models.SharedRowsResponseItems
import com.kroegerama.kmp.gen.generated31.models.SharedStatesItems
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

class SharedInlineComponentsTest {

    @Test
    fun sharedParameterSendsSpecValues() = runTest {
        val (request, result) = exchange("""{"message":"a"}""") {
            DefaultApi.sharedInlineGet(states = listOf(SharedStatesItems.IN_STOCK, SharedStatesItems.SOLD_OUT))
        }

        assertEquals(listOf("in-stock", "soldOut"), request.url.parameters.getAll("states"))
        assertEquals(SharedInlineResult(message = "a"), result)
    }

    @Test
    fun sharedBodyIsSent() = runTest {
        val (request, result) = exchange("""{"message":"b"}""") { DefaultApi.sharedInlinePost(SharedInlineBody(count = 1)) }

        assertEquals("""{"count":1}""", request.body.toByteArray().decodeToString())
        assertEquals(SharedInlineResult(message = "b"), result)
    }

    @Test
    fun sharedArrayOfInlineObjectsDecodes() = runTest {
        val (_, items) = exchange("""[{"title":"a"}]""") { DefaultApi.sharedInlineList() }

        assertEquals(listOf(SharedInlineListItems(title = "a")), items)
    }

    @Test
    fun sharedResponseWithUsedNameDecodes() = runTest {
        val (_, result) = exchange("""{"code":1}""") { DefaultApi.sharedInlineConflict() }

        assertEquals(SharedBodyModelResponse(code = 1), result)
    }

    @Test
    fun sharedResponseWithUsedKotlinNameDecodes() = runTest {
        val (_, result) = exchange("""{"reason":"a"}""") { DefaultApi.sharedInlineSpelling() }

        assertEquals(NotFoundResponse(reason = "a"), result)
    }

    @Test
    fun sharedArrayWithUsedItemNameDecodes() = runTest {
        val (_, rows) = exchange("""[{"row":1}]""") { DefaultApi.sharedInlineRows() }

        assertEquals(listOf(SharedRowsResponseItems(row = 1)), rows)
    }

    @Test
    fun sharedResponseWithNameOfItemClassDecodes() = runTest {
        val (_, result) = exchange("""{"total":1}""") { DefaultApi.sharedInlineListItems() }

        assertEquals(SharedInlineListItemsResponse(total = 1), result)
    }

    @Test
    fun sharedResponseWithNameOfComponentItemClassDecodes() = runTest {
        val (_, result) = exchange("""{"size":1}""") { DefaultApi.sharedInlineGroups() }

        assertEquals(SharedGroupsItemsResponse(size = 1), result)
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
