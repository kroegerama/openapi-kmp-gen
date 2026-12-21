/* 
 * NOTE: This file is auto generated. Do not edit the file manually!
 * 
 * Test API
 * Test API Description
 * Version 1.0.0-SNAPSHOT
 * 
 * Generated Mon, 1 Jun 2026 13:00:00 GMT
 * OpenAPI KMP Gen (version 1.7.0-rc04) by kroegerama
 */
@file:Suppress("ArrayInDataClass", "RedundantVisibilityModifier", "unused", "ConstPropertyName")

package com.kroegerama.kmp.gen.generated30.api

import arrow.core.Either
import com.kroegerama.kmp.gen.generated30.Api
import com.kroegerama.kmp.gen.generated30.Auth
import com.kroegerama.kmp.gen.generated30.models.DateTime
import com.kroegerama.kmp.gen.generated30.models.DefaultValue
import com.kroegerama.kmp.gen.generated30.models.HybridBody200Response
import com.kroegerama.kmp.gen.generated30.models.HybridBodyRequest
import com.kroegerama.kmp.gen.generated30.models.InlineAnyOfItems200Response
import com.kroegerama.kmp.gen.generated30.models.InlineItems200Response
import com.kroegerama.kmp.gen.generated30.models.InlineItemsJoinedStates
import com.kroegerama.kmp.gen.generated30.models.InlineItemsRequest
import com.kroegerama.kmp.gen.generated30.models.InlineItemsStates
import com.kroegerama.kmp.gen.generated30.models.InlineNestedItems200Response
import com.kroegerama.kmp.gen.generated30.models.IntegerTest
import com.kroegerama.kmp.gen.generated30.models.MethodBodiesRequest
import com.kroegerama.kmp.gen.generated30.models.MixedBodyRequest
import com.kroegerama.kmp.gen.generated30.models.MultipartTypedRequest
import com.kroegerama.kmp.gen.generated30.models.NumberTest
import com.kroegerama.kmp.gen.generated30.models.Photo
import com.kroegerama.kmp.gen.generated30.models.PostMethodBodiesRequest
import com.kroegerama.kmp.gen.generated30.models.SerialTest
import com.kroegerama.kmp.gen.generated30.models.TypedHybrid
import com.kroegerama.kmp.gen.generated30.models.UrlencodedTypedRequest
import com.kroegerama.openapi.kmp.gen.companion.AuthPlugin.Plugin.authKeys
import com.kroegerama.openapi.kmp.gen.companion.Base64Serializer
import com.kroegerama.openapi.kmp.gen.companion.CallException
import com.kroegerama.openapi.kmp.gen.companion.EpochMillisecondsSerializer
import com.kroegerama.openapi.kmp.gen.companion.EpochSecondsSerializer
import com.kroegerama.openapi.kmp.gen.companion.FilePart
import com.kroegerama.openapi.kmp.gen.companion.HttpCallResponse
import com.kroegerama.openapi.kmp.gen.companion.ISO8601InstantSerializer
import com.kroegerama.openapi.kmp.gen.companion.SerializableBase64
import com.kroegerama.openapi.kmp.gen.companion.SerializableEpochMilliseconds
import com.kroegerama.openapi.kmp.gen.companion.SerializableEpochSeconds
import com.kroegerama.openapi.kmp.gen.companion.SerializableISO8601Instant
import com.kroegerama.openapi.kmp.gen.companion.appendFilePart
import com.kroegerama.openapi.kmp.gen.companion.appendSerializedHeaderParameter
import com.kroegerama.openapi.kmp.gen.companion.appendSerializedPart
import com.kroegerama.openapi.kmp.gen.companion.appendSerializedQueryParameter
import com.kroegerama.openapi.kmp.gen.companion.asFormDataContent
import com.kroegerama.openapi.kmp.gen.companion.createSerializedPathSegment
import com.kroegerama.openapi.kmp.gen.companion.eitherRequest
import com.kroegerama.openapi.kmp.gen.companion.setSerializedBody
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

public object DefaultApi {
    /**
     * `POST /refTest`
     *
     * @return OK
     */
    public suspend fun refTest(
        testParam: DateTime? = null,
        body: List<String> = emptyList(),
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Photo>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "refTest",
        )
        appendSerializedQueryParameter(name = "testParam", value = testParam, serializer = ISO8601InstantSerializer, explode = true, json = Api.json)
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `GET /{status}`
     *
     * @return OK
     */
    public suspend fun redirectTest(
        status: String,
        count: Int? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("GET")
        this.url.takeFrom("https://mock.httpstatus.io/")
        this.url.appendPathSegments(
            createSerializedPathSegment(value = status, explode = false, json = Api.json),
        )
        appendSerializedQueryParameter(name = "count", value = count, explode = true, json = Api.json)
        decorator()
    }

    /**
     * `GET /photos/{id}`
     *
     * @return OK
     */
    public suspend fun getPhoto(id: Int, decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<Photo>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "photos",
                createSerializedPathSegment(value = id, explode = false, json = Api.json),
            )
            decorator()
        }

    /**
     * `GET /serialTest`
     *
     * @return OK
     */
    public suspend fun getSerialTest(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<SerialTest>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "serialTest",
            )
            decorator()
        }

    /**
     * `GET /integerTest`
     *
     * @return OK
     */
    public suspend fun getIntegerTest(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<IntegerTest>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "integerTest",
            )
            decorator()
        }

    /**
     * `GET /numberTest`
     *
     * @return OK
     */
    public suspend fun getNumberTest(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<NumberTest>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "numberTest",
            )
            decorator()
        }

    /**
     * `GET /defaultValue`
     *
     * @return OK
     */
    public suspend fun defaultValue(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<DefaultValue>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "defaultValue",
            )
            decorator()
        }

    /**
     * `GET /rawResponse`
     *
     * @return media type without schema -> raw response, not null
     */
    public suspend fun rawResponse(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<HttpResponse>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "rawResponse",
            )
            decorator()
        }

    /**
     * `POST /nullableBody`
     *
     * @return required body with nullable=true -> nullable body parameter
     */
    public suspend fun nullableBody(
        body: Photo? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "nullableBody",
        )
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `POST /listBody`
     *
     * @return OK
     */
    public suspend fun listBody(
        body: List<Long> = emptyList(),
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "listBody",
        )
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `POST /mapBody`
     *
     * @return OK
     */
    public suspend fun mapBody(
        body: Map<String, Long> = emptyMap(),
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "mapBody",
        )
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `POST /hybridBody`
     *
     * @return inline hybrid body and response -> hoisted classes with a bucket property
     */
    public suspend fun hybridBody(
        body: HybridBodyRequest,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<HybridBody200Response>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "hybridBody",
        )
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `GET /hybridList`
     *
     * @return list of hybrids -> reified list serializer goes through the class serializer
     */
    public suspend fun hybridList(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<List<TypedHybrid>>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "hybridList",
            )
            decorator()
        }

    /**
     * `POST /freeFormBody`
     *
     * @return free-form body and response -> JsonObject
     */
    public suspend fun freeFormBody(
        body: JsonObject = JsonObject(emptyMap()),
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<JsonObject>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "freeFormBody",
        )
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `POST /multipart`
     *
     * @return OK
     */
    public suspend fun multipart(
        body: MultiPartFormDataContent? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        authKeys(
            Auth.BasicAuth.ID,
            Auth.TokenAuth.ID,
            Auth.APIKeyAuth.ID,
        )
        this.url.takeFrom("https://example.com/")
        this.url.appendPathSegments(
            "multipart",
        )
        if (body != null) {
            setBody(body)
        }
        decorator()
    }

    /**
     * `POST /urlencoded`
     *
     * @return OK
     */
    public suspend fun urlEncoded(
        body: FormDataContent? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        authKeys(
            Auth.BearerAuth.ID,
            Auth.TokenAuth.ID,
            Auth.APIKeyAuth.ID,
            Auth.OAuth.ID,
            Auth.OIDCAuth.ID,
        )
        this.url.takeFrom("https://example.com/")
        this.url.appendPathSegments(
            "urlencoded",
        )
        if (body != null) {
            setBody(body)
        }
        decorator()
    }

    /**
     * `POST /urlencodedTyped`
     *
     * @return OK
     */
    public suspend fun urlEncodedTyped(
        body: UrlencodedTypedRequest? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "urlencodedTyped",
        )
        if (body != null) {
            setBody(body.asFormDataContent(json = Api.json))
        }
        decorator()
    }

    /**
     * `POST /multipartTyped`
     *
     * typed multipart body
     * @param file file with an encoding content type
     * @param url shadows the request builder member
     * @param bodyDescription clashes with the query parameter -> body prefix
     *
     * @return OK
     */
    public suspend fun multipartTyped(
        description: String? = null,
        `file`: FilePart,
        attachments: List<FilePart>? = null,
        avatar: FilePart? = null,
        metadata: MultipartTypedRequest.Metadata? = null,
        options: JsonElement? = null,
        url: String,
        bodyDescription: String? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "multipartTyped",
        )
        appendSerializedQueryParameter(name = "description", value = description, explode = true, json = Api.json)
        setBody(MultiPartFormDataContent(formData {
            appendFilePart(name = "file", value = `file`, defaultContentType = ContentType.parse("application/pdf"))
            attachments?.forEach {
                appendFilePart(name = "attachments", value = it, defaultContentType = ContentType.parse("image/png"))
            }
            appendFilePart(name = "avatar", value = avatar, defaultContentType = ContentType.parse("application/octet-stream"))
            appendSerializedPart(name = "metadata", value = metadata, json = Api.json)
            appendSerializedPart(name = "options", value = options, json = Api.json)
            appendSerializedPart(name = "url", value = url, json = Api.json)
            appendSerializedPart(name = "description", value = bodyDescription, json = Api.json)
        }))
        decorator()
    }

    /**
     * `POST /multipartOptional`
     *
     * @return optional body -> nullable parts, no body when all parts are null
     */
    public suspend fun multipartOptional(
        `file`: FilePart? = null,
        note: String? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "multipartOptional",
        )
        if (`file` != null || note != null) {
            setBody(MultiPartFormDataContent(formData {
                appendFilePart(name = "file", value = `file`, defaultContentType = ContentType.parse("application/octet-stream"))
                appendSerializedPart(name = "note", value = note, json = Api.json)
            }))
        }
        decorator()
    }

    /**
     * `POST /multipartUntyped`
     *
     * @return untyped part is ambiguous in 3.0 -> MultiPartFormDataContent parameter
     */
    public suspend fun multipartUntyped(
        body: MultiPartFormDataContent,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "multipartUntyped",
        )
        setBody(body)
        decorator()
    }

    /**
     * `POST /multipartUnion`
     *
     * @return anyOf with a binary variant -> file part, other anyOf -> value part
     */
    public suspend fun multipartUnion(
        `value`: JsonElement,
        image: FilePart,
        limitedFile: FilePart? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "multipartUnion",
        )
        setBody(MultiPartFormDataContent(formData {
            appendSerializedPart(name = "value", value = `value`, json = Api.json)
            appendFilePart(name = "image", value = image, defaultContentType = ContentType.parse("application/octet-stream"))
            appendFilePart(name = "limitedFile", value = limitedFile, defaultContentType = ContentType.parse("application/octet-stream"))
        }))
        decorator()
    }

    /**
     * `POST /multipartConflict`
     *
     * @param limit documented and deprecated in the last variant
     * Example: 10
     * @return conflicting types with a binary variant -> file part, other conflicting types -> value part
     */
    public suspend fun multipartConflict(
        limit: JsonElement,
        `file`: FilePart,
        a: String? = null,
        b: String? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "multipartConflict",
        )
        setBody(MultiPartFormDataContent(formData {
            appendSerializedPart(name = "limit", value = limit, json = Api.json)
            appendFilePart(name = "file", value = `file`, defaultContentType = ContentType.parse("application/octet-stream"))
            appendSerializedPart(name = "a", value = a, json = Api.json)
            appendSerializedPart(name = "b", value = b, json = Api.json)
        }))
        decorator()
    }

    /**
     * `PUT /methodBodies`
     *
     * @return OK
     */
    public suspend fun methodBodiesPut(
        body: MethodBodiesRequest? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("PUT")
        this.url.appendPathSegments(
            "methodBodies",
        )
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        decorator()
    }

    /**
     * `POST /methodBodies`
     *
     * @return OK
     */
    public suspend fun methodBodiesPost(
        body: PostMethodBodiesRequest? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "methodBodies",
        )
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        decorator()
    }

    /**
     * `POST /mixedBody`
     *
     * @return OK
     */
    public suspend fun mixedBody(
        body: MixedBodyRequest? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "mixedBody",
        )
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        decorator()
    }

    /**
     * `GET /serializedParams/{pathInstant}`
     *
     * @return OK
     */
    public suspend fun serializedParams(
        xEpochMillis: SerializableEpochMilliseconds? = null,
        pathInstant: SerializableISO8601Instant,
        queryInstant: SerializableISO8601Instant? = null,
        queryEpochSeconds: SerializableEpochSeconds? = null,
        queryBase64: SerializableBase64? = null,
        queryInstantList: List<SerializableISO8601Instant>? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("GET")
        this.url.appendPathSegments(
            "serializedParams",
            createSerializedPathSegment(value = pathInstant, serializer = ISO8601InstantSerializer, explode = false, json = Api.json),
        )
        appendSerializedHeaderParameter(
            name = "X-Epoch-Millis",
            value = xEpochMillis,
            serializer = EpochMillisecondsSerializer,
            explode = false,
            json = Api.json
        )
        appendSerializedQueryParameter(
            name = "queryInstant",
            value = queryInstant,
            serializer = ISO8601InstantSerializer,
            explode = true,
            json = Api.json
        )
        appendSerializedQueryParameter(
            name = "queryEpochSeconds",
            value = queryEpochSeconds,
            serializer = EpochSecondsSerializer,
            explode = true,
            json = Api.json
        )
        appendSerializedQueryParameter(name = "queryBase64", value = queryBase64, serializer = Base64Serializer, explode = true, json = Api.json)
        appendSerializedQueryParameter(
            name = "queryInstantList",
            value = queryInstantList,
            serializer = ListSerializer(ISO8601InstantSerializer),
            explode = true,
            json = Api.json
        )
        decorator()
    }

    /**
     * `POST /instantBody`
     *
     * @return OK
     */
    public suspend fun instantBody(
        body: SerializableISO8601Instant,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "instantBody",
        )
        contentType(ContentType.Application.Json)
        setSerializedBody(value = body, serializer = ISO8601InstantSerializer, json = Api.json)
        decorator()
    }

    /**
     * `POST /optionalBody`
     *
     * @return optional body -> nullable parameter, null sends no body
     */
    public suspend fun optionalBody(
        body: Photo? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "optionalBody",
        )
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        decorator()
    }

    /**
     * `POST /optionalInstantBody`
     *
     * @return optional body with explicit serializer -> nullable parameter, null sends no body
     */
    public suspend fun optionalInstantBody(
        body: SerializableISO8601Instant? = null,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "optionalInstantBody",
        )
        if (body != null) {
            contentType(ContentType.Application.Json)
            setSerializedBody(value = body, serializer = ISO8601InstantSerializer, json = Api.json)
        }
        decorator()
    }

    /**
     * `GET /epochSecondsResponse`
     *
     * @return OK
     */
    public suspend fun epochSecondsResponse(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<SerializableEpochSeconds>> =
        Api.client.eitherRequest(deserializer = EpochSecondsSerializer, json = Api.json) {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "epochSecondsResponse",
            )
            decorator()
        }

    /**
     * `GET /instantListResponse`
     *
     * @return OK
     */
    public suspend fun instantListResponse(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<List<SerializableISO8601Instant>>> =
        Api.client.eitherRequest(deserializer = ListSerializer(ISO8601InstantSerializer), json = Api.json) {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "instantListResponse",
            )
            decorator()
        }

    /**
     * `GET /inlineItems`
     *
     * @return array of inline objects
     */
    public suspend fun inlineItems(
        states: InlineItemsStates? = null,
        joinedStates: InlineItemsJoinedStates? = null,
        decorator: HttpRequestBuilder.() -> Unit = {},
    ): Either<CallException, HttpCallResponse<InlineItems200Response>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("GET")
        this.url.appendPathSegments(
            "inlineItems",
        )
        appendSerializedQueryParameter(name = "states", value = states, explode = true, json = Api.json)
        appendSerializedQueryParameter(name = "joinedStates", value = joinedStates, explode = false, json = Api.json)
        decorator()
    }

    /**
     * `POST /inlineItems`
     *
     * @return map of inline objects as the body
     */
    public suspend fun inlineMapBody(
        body: InlineItemsRequest,
        decorator: HttpRequestBuilder.() -> Unit = {}
    ): Either<CallException, HttpCallResponse<Unit>> = Api.client.eitherRequest {
        this.method = HttpMethod.parse("POST")
        this.url.appendPathSegments(
            "inlineItems",
        )
        contentType(ContentType.Application.Json)
        setBody(body)
        decorator()
    }

    /**
     * `GET /inlineAnyOfItems`
     *
     * @return anyOf of two equal arrays of inline objects
     */
    public suspend fun inlineAnyOfItems(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<InlineAnyOfItems200Response>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "inlineAnyOfItems",
            )
            decorator()
        }

    /**
     * `GET /inlineNestedItems`
     *
     * @return nullable inline objects in nested arrays
     */
    public suspend fun inlineNestedItems(decorator: HttpRequestBuilder.() -> Unit = {}): Either<CallException, HttpCallResponse<InlineNestedItems200Response>> =
        Api.client.eitherRequest {
            this.method = HttpMethod.parse("GET")
            this.url.appendPathSegments(
                "inlineNestedItems",
            )
            decorator()
        }
}
