package com.kroegerama.kmp.gen.generated30

import arrow.core.Either
import com.kroegerama.kmp.gen.generated30.api.DefaultApi
import com.kroegerama.kmp.gen.generated31.renderParts
import com.kroegerama.kmp.gen.generated31.toLatin1String
import com.kroegerama.openapi.kmp.gen.companion.FilePart
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormRequestBodyTest {

    @Test
    fun unionPartsSendValueAndFile() = runTest {
        val request = capture {
            DefaultApi.multipartUnion(value = JsonPrimitive(5), image = FilePart(byteArrayOf(1, 2), filename = "a.png"))
        }

        val (value, image) = request.renderParts()
        assertEquals("""form-data; name="value"""", value.header("Content-Disposition"))
        assertNull(value.header("Content-Type"))
        assertEquals("5", value.body)
        assertEquals("""form-data; name="image"; filename="a.png"""", image.header("Content-Disposition"))
        assertEquals(byteArrayOf(1, 2).toLatin1String(), image.body)
    }

    @Test
    fun conflictingPartsSendValueAndFile() = runTest {
        val request = capture {
            DefaultApi.multipartConflict(limit = JsonPrimitive("all"), file = FilePart(byteArrayOf(3, 4), filename = "data.bin"), b = "x")
        }

        val (limit, file, b) = request.renderParts()
        assertEquals("""form-data; name="limit"""", limit.header("Content-Disposition"))
        assertNull(limit.header("Content-Type"))
        assertEquals("all", limit.body)
        assertEquals("""form-data; name="file"; filename="data.bin"""", file.header("Content-Disposition"))
        assertEquals(byteArrayOf(3, 4).toLatin1String(), file.body)
        assertEquals("b", b.name)
        assertEquals("x", b.body)
    }

    private suspend fun capture(call: suspend () -> Either<*, *>): HttpRequestData {
        var captured: HttpRequestData? = null
        Api.updateClient(MockEngine { request ->
            captured = request
            respond("")
        })
        val result = try {
            call()
        } finally {
            Api.updateClient()
        }
        assertTrue(result.isRight(), result.toString())
        return assertNotNull(captured)
    }
}
