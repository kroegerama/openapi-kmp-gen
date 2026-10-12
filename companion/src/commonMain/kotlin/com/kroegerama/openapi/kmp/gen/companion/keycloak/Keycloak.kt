package com.kroegerama.openapi.kmp.gen.companion.keycloak

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.getOrElse
import arrow.core.left
import arrow.core.right
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import com.kroegerama.openapi.kmp.gen.companion.AuthItem
import com.kroegerama.openapi.kmp.gen.companion.CallException
import com.kroegerama.openapi.kmp.gen.companion.HttpCallException
import com.kroegerama.openapi.kmp.gen.companion.PlatformHttpClientEngineFactory
import com.kroegerama.openapi.kmp.gen.companion.PlatformHttpClientEngineConfig
import com.kroegerama.openapi.kmp.gen.companion.UnauthorizedHandler
import com.kroegerama.openapi.kmp.gen.companion.UnexpectedCallException
import com.kroegerama.openapi.kmp.gen.companion.createApiHttpClient
import com.kroegerama.openapi.kmp.gen.companion.eitherRequest
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.ParametersBuilder
import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.parameters
import io.ktor.http.takeFrom
import io.ktor.util.generateNonceSuspend
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Loads a previously persisted token set, e.g. from DataStore or the Keychain.
 * Invoked lazily on the first token access; once it completes, it is not invoked again. A thrown
 * exception is swallowed - the access proceeds as if no tokens were stored - and the load
 * is retried on the next token access. The retry is skipped once an explicit state change
 * (a login, [Keycloak.updateTokens], or [Keycloak.logout]) has made the in-memory state
 * authoritative.
 *
 * Runs while the [Keycloak] instance's internal (non-reentrant) lock is held: it must not
 * call back into the instance, or the call deadlocks.
 */
public typealias KeycloakTokenLoader = suspend () -> KeycloakTokens?

/**
 * Notified whenever the token set changes: after login, refresh, [Keycloak.updateTokens],
 * and with `null` after logout or when the refresh token was rejected. Use it to persist tokens.
 * Exceptions thrown by the listener are ignored - handle persistence failures inside.
 *
 * Runs while the [Keycloak] instance's internal (non-reentrant) lock is held: it must not
 * call back into the instance, or the call deadlocks.
 */
public typealias KeycloakTokenListener = suspend (KeycloakTokens?) -> Unit

/** Why a [Keycloak] session ended; emitted via [Keycloak.sessionEnded]. */
public enum class KeycloakSessionEndReason {
    /** [Keycloak.logout] was called, or [Keycloak.updateTokens] cleared the state with `null`. */
    Logout,

    /**
     * The refresh token was rejected by the server or expired locally, and the session could
     * not be renewed. A new login is required - use this to show a "you were logged out"
     * notification and return to the login screen.
     */
    SessionExpired
}

/**
 * Creates the [HttpClient] used by [Keycloak] by default: a [createApiHttpClient] on the [PlatformHttpClientEngineFactory] with [HttpTimeout]
 * limits, so a hung token request cannot stall the calls waiting for a bearer token.
 *
 * @param block additional configuration, run after the defaults; the `Json` instance of [createApiHttpClient] stays in place.
 */
public fun createKeycloakHttpClient(
    block: HttpClientConfig<PlatformHttpClientEngineConfig>.() -> Unit = {}
): HttpClient = createKeycloakHttpClient(PlatformHttpClientEngineFactory, block)

/**
 * Creates the [HttpClient] for [Keycloak] on the given engine factory, with the same timeouts and [block] handling as
 * [createKeycloakHttpClient].
 *
 * ```kotlin
 * val client = createKeycloakHttpClient(MockEngine) {
 *     engine { addHandler { respond("") } }
 * }
 * ```
 *
 * @param engine the Ktor engine factory to use instead of the [PlatformHttpClientEngineFactory].
 */
public fun <T : HttpClientEngineConfig> createKeycloakHttpClient(
    engine: HttpClientEngineFactory<T>,
    block: HttpClientConfig<T>.() -> Unit = {}
): HttpClient = createApiHttpClient(engine) {
    installKeycloakTimeouts()
    block()
}

/**
 * Creates the [HttpClient] for [Keycloak] on an existing engine instance, with the same timeouts and [block] handling as
 * [createKeycloakHttpClient].
 *
 * ```kotlin
 * val engine = MockEngine { respond("") }
 * val client = createKeycloakHttpClient(engine)
 * ```
 *
 * @param engine the engine instance to use; the client does not own it, so closing the client leaves the engine open.
 */
public fun createKeycloakHttpClient(
    engine: HttpClientEngine,
    block: HttpClientConfig<*>.() -> Unit = {}
): HttpClient = createApiHttpClient(engine) {
    installKeycloakTimeouts()
    block()
}

private fun HttpClientConfig<*>.installKeycloakTimeouts() {
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 30_000
        socketTimeoutMillis = 30_000
    }
}

/**
 * A Keycloak client that obtains, stores, and refreshes OAuth 2.0 tokens.
 *
 * Supported grants: [login] (Direct Access Grants / password), [loginClientCredentials],
 * the Authorization Code + PKCE flow via [createAuthorizationRequest] /
 * [handleAuthorizationRedirect] (browser presentation is the application's responsibility),
 * and the Device Authorization Grant via [startDeviceAuthorization] /
 * [awaitDeviceAuthorization].
 * Obtained tokens are refreshed automatically by [bearerOrNull] when the access token is
 * expired, which makes [asBearerProvider] a drop-in provider for a generated bearer `Auth`
 * variant:
 *
 * ```kotlin
 * val keycloak = Keycloak(Url("https://auth.example.com"), realm = "my-realm", clientId = "my-app")
 * Api.setAuthProvider(Auth.OIDCAuth(keycloak.asBearerProvider()))
 * Api.setUnauthorizedHandler(keycloak.asUnauthorizedHandler())
 * ```
 *
 * [bearerOrNull] refreshes proactively, based on the token's own expiry information. A server
 * may reject an access token earlier - e.g. after an administrator terminated the session -
 * which surfaces as a 401 on an API request; [handleUnauthorized] / [asUnauthorizedHandler]
 * cover that reactive case.
 *
 * Token persistence is optional and fully delegated to the application via [KeycloakTokenLoader]
 * and [KeycloakTokenListener]; the serialized form is the [KeycloakTokens] class itself.
 * The current state is observable via [tokens]; the end of a session - an explicit [logout]
 * or an expired/rejected refresh token - is additionally signaled via [sessionEnded].
 *
 * All token state transitions are serialized through an internal [Mutex], so concurrent
 * [bearerOrNull] calls trigger at most one refresh request (single flight).
 *
 * An instance is intended to live for the application's lifetime: [httpClient] is never
 * closed, whether it was provided by the caller or created by default.
 *
 * @param clientId the Keycloak client id.
 * @param endpoints the endpoints to use; see [KeycloakEndpoints.fromRealm] and [discover].
 * @param clientSecret the client secret for confidential clients, sent in the request body.
 * @param accessTokenLeeway an access token expiring within this duration is
 *   treated as already expired, so a request never leaves with a token about to lapse.
 *   Defaults to [DEFAULT_ACCESS_TOKEN_LEEWAY].
 * @param tokenLoader see [KeycloakTokenLoader].
 * @param tokenListener see [KeycloakTokenListener].
 * @param httpClient the client used for token requests. Defaults to [createKeycloakHttpClient].
 */
public class Keycloak(
    public val clientId: String,
    public val endpoints: KeycloakEndpoints,
    private val clientSecret: String? = null,
    private val accessTokenLeeway: Duration = DEFAULT_ACCESS_TOKEN_LEEWAY,
    private val tokenLoader: KeycloakTokenLoader? = null,
    private val tokenListener: KeycloakTokenListener? = null,
    private val httpClient: HttpClient = createKeycloakHttpClient()
) {
    /**
     * Convenience constructor using Keycloak's standard realm URL layout,
     * see [KeycloakEndpoints.fromRealm]. The remaining parameters match the primary constructor.
     *
     * @param baseUrl the Keycloak base URL, e.g. `Url("https://auth.example.com")`; may contain
     *   a path prefix.
     * @param realm the realm name.
     */
    public constructor(
        baseUrl: Url,
        realm: String,
        clientId: String,
        clientSecret: String? = null,
        accessTokenLeeway: Duration = DEFAULT_ACCESS_TOKEN_LEEWAY,
        tokenLoader: KeycloakTokenLoader? = null,
        tokenListener: KeycloakTokenListener? = null,
        httpClient: HttpClient = createKeycloakHttpClient()
    ) : this(
        clientId = clientId,
        endpoints = KeycloakEndpoints.fromRealm(baseUrl, realm),
        clientSecret = clientSecret,
        accessTokenLeeway = accessTokenLeeway,
        tokenLoader = tokenLoader,
        tokenListener = tokenListener,
        httpClient = httpClient
    )

    init {
        require(accessTokenLeeway >= Duration.ZERO) {
            "The access token leeway must not be negative. Got $accessTokenLeeway instead."
        }
    }

    private val mutex = Mutex()
    private var loaded = tokenLoader == null
    private val mutableTokens = MutableStateFlow<KeycloakTokens?>(null)

    /**
     * Set while the current token set came from [loginClientCredentials]; repeats that request.
     * A client-credentials session can always be renewed this way instead of being cleared:
     * [bearerOrNull] uses it directly when the grant issued no refresh token (the usual case),
     * and [refreshLocked] falls back to it when a refresh token was issued but is rejected.
     * Guarded by [mutex].
     */
    private var clientCredentialsRelogin: (suspend () -> Either<CallException, KeycloakTokens>)? = null

    /**
     * The current token set. `null` while logged out - but also before the [KeycloakTokenLoader]
     * has run, which happens lazily on the first suspending token access. Collect [isLoggedIn]
     * or call [currentTokens] first when that distinction matters, e.g. to decide the start
     * screen of an app.
     */
    public val tokens: StateFlow<KeycloakTokens?> = mutableTokens.asStateFlow()

    /**
     * Whether a session exists, i.e. whether [tokens] is non-`null`. Unlike [tokens], collecting
     * this flow first runs the [KeycloakTokenLoader] if it has not run yet, so the first emission
     * already reflects persisted tokens instead of reporting a logged-out state at startup.
     */
    public val isLoggedIn: Flow<Boolean> = flow {
        currentTokens()
        emitAll(mutableTokens.map { it != null }.distinctUntilChanged())
    }

    private val mutableSessionEnded = MutableSharedFlow<KeycloakSessionEndReason>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    /**
     * Emits after the token state transitioned from an existing session to logged-out, tagged
     * with the reason. [KeycloakSessionEndReason.SessionExpired] fires only for involuntary
     * session loss, so it can directly drive a "you were logged out" notification. When it
     * emits, [tokens] is already `null`. Events are not replayed: only collectors active at
     * emission time receive them.
     */
    public val sessionEnded: SharedFlow<KeycloakSessionEndReason> = mutableSessionEnded.asSharedFlow()

    /**
     * Direct Access Grants (`grant_type=password`) login. Stores the tokens on success.
     *
     * @param username the resource owner's username.
     * @param password the resource owner's password.
     * @param scopes optional scopes, joined with a space.
     * @param decorator appends additional form parameters, e.g. `append("totp", otp)`.
     */
    public suspend fun login(
        username: String,
        password: String,
        scopes: List<String> = emptyList(),
        decorator: ParametersBuilder.() -> Unit = {}
    ): Either<CallException, KeycloakTokens> = mutex.withLock {
        ensureLoaded()
        tokenRequest {
            append("grant_type", "password")
            append("username", username)
            append("password", password)
            appendScopes(scopes)
            decorator()
        }.onRight {
            clientCredentialsRelogin = null
            store(it)
        }
    }

    /**
     * Service-account (`grant_type=client_credentials`) login. Requires a confidential
     * client, i.e. a `clientSecret`. Stores the tokens on success.
     *
     * Client-credentials grants usually issue no refresh token; [bearerOrNull] therefore
     * renews the session by repeating this request (with the same [scopes] and [decorator])
     * once the access token expires.
     *
     * @param scopes optional scopes, joined with a space.
     * @param decorator appends additional form parameters.
     */
    public suspend fun loginClientCredentials(
        scopes: List<String> = emptyList(),
        decorator: ParametersBuilder.() -> Unit = {}
    ): Either<CallException, KeycloakTokens> = mutex.withLock {
        ensureLoaded()
        val request: suspend () -> Either<CallException, KeycloakTokens> = {
            tokenRequest {
                append("grant_type", "client_credentials")
                appendScopes(scopes)
                decorator()
            }
        }
        request().onRight {
            clientCredentialsRelogin = request
            store(it)
        }
    }

    /**
     * Forces a refresh using the current refresh token, regardless of the access token's expiry.
     * A response without a `refresh_token` keeps the current refresh token, as RFC 6749 allows
     * the server to omit it.
     *
     * When the server rejects the refresh token - an [HttpCallException] with status 400 or 401
     * whose Keycloak error body says `invalid_grant` - the token is expired, revoked, or the
     * session ended, and the local token state is cleared. A session obtained via
     * [loginClientCredentials] is renewed by repeating that request instead, also when the
     * grant issued no refresh token in the first place. Any other failure - transient errors,
     * a 400/401 without a readable Keycloak error body (e.g. from a reverse proxy, gateway, or
     * VPN portal), or e.g. `invalid_client` from a misconfigured client secret - keeps the
     * current tokens, since the refresh token was not consumed.
     */
    public suspend fun refresh(): Either<CallException, KeycloakTokens> = mutex.withLock {
        ensureLoaded()
        refreshLocked()
    }

    /**
     * Clears the local token state and notifies the Keycloak end-session endpoint (best effort).
     * The local state is cleared even when the server call fails. Without a refresh token or
     * a configured logout endpoint, no request is sent.
     *
     * The state is cleared - and [tokens], [isLoggedIn], and [sessionEnded] emit - before the
     * request is sent. The request runs in a [NonCancellable] context (bounded by the
     * [httpClient]'s timeouts), so an observer of those emissions tearing down the calling
     * scope - e.g. by navigating to a login screen - cannot cancel the revocation mid-flight.
     *
     * This backchannel call cannot reach an SSO session held in browser cookies: after a
     * login via [createAuthorizationRequest], the next authorization request may log the
     * user back in without credentials. Use [createLogoutRequest] to also end the browser
     * session.
     */
    public suspend fun logout(): Either<CallException, Unit> = mutex.withLock {
        ensureLoaded()
        clientCredentialsRelogin = null
        val refreshToken = mutableTokens.value?.refreshToken
        clear(KeycloakSessionEndReason.Logout)
        val logoutEndpoint = endpoints.logoutEndpoint
        if (refreshToken == null || logoutEndpoint == null) return Unit.right()
        withContext(NonCancellable) {
            httpClient.eitherRequest<Unit> {
                method = HttpMethod.Post
                url.takeFrom(logoutEndpoint)
                setBody(FormDataContent(parameters {
                    appendClient()
                    append("refresh_token", refreshToken)
                }))
            }.map { }
        }
    }

    /** The current token set, running the [KeycloakTokenLoader] first if it has not run yet. */
    public suspend fun currentTokens(): KeycloakTokens? = mutex.withLock {
        ensureLoaded()
        mutableTokens.value
    }

    /**
     * Replaces the current token set with externally obtained tokens (e.g. from a platform
     * OAuth library, or the built-in Authorization Code flow when the exchange is done
     * elsewhere - see [createAuthorizationRequest]) and notifies the [KeycloakTokenListener].
     * Refreshing is handled by this instance from then on. Pass `null` to clear the state locally.
     */
    public suspend fun updateTokens(tokens: KeycloakTokens?): Unit = mutex.withLock {
        loaded = true
        clientCredentialsRelogin = null
        if (tokens == null) {
            clear(KeycloakSessionEndReason.Logout)
        } else {
            store(tokens)
        }
    }

    /**
     * Builds an Authorization Code + PKCE (`S256`) request. Presenting
     * [AuthorizationRequest.url] in a browser and capturing the redirect is the application's
     * responsibility; pass the captured redirect to [handleAuthorizationRedirect] (or
     * [AuthorizationRequest.parseRedirect] + [exchangeAuthorizationCode]).
     *
     * An OIDC `nonce` is not added automatically, because this library does not validate ID
     * tokens. Applications that verify the `nonce` claim themselves can add one via
     * [decorator]: `append("nonce", myNonce)`.
     *
     * For [pkce] and [state], `null` (the default) generates fresh secure values; pass
     * persisted values to rebuild an identical request after process death.
     *
     * @param redirectUri the URI the browser is redirected to after authentication; must be
     *   listed in the Keycloak client's "Valid redirect URIs".
     * @param scopes optional scopes, joined with a space. The default requests `openid`, so
     *   the token response contains an ID token and [userInfo] works.
     * @param decorator appends additional query parameters. Use it for the optional OIDC and
     *   Keycloak parameters, e.g. `append("prompt", "login")` to force re-authentication or
     *   `append("login_hint", email)` to prefill the username.
     * @throws IllegalStateException when [endpoints] contains no
     *   [KeycloakEndpoints.authorizationEndpoint].
     * @throws IllegalArgumentException when [redirectUri] is not a valid URL.
     */
    public suspend fun createAuthorizationRequest(
        redirectUri: String,
        scopes: List<String> = listOf("openid"),
        pkce: Pkce? = null,
        state: String? = null,
        decorator: ParametersBuilder.() -> Unit = {}
    ): AuthorizationRequest {
        val authorizationEndpoint = checkNotNull(endpoints.authorizationEndpoint) {
            "endpoints.authorizationEndpoint is null - the discovery document did not contain " +
                "an authorization_endpoint, or the endpoints were constructed without one."
        }
        val actualPkce = pkce ?: Pkce.generate()
        val actualState = state ?: generateNonceSuspend(32)
        val url = URLBuilder(authorizationEndpoint).apply {
            with(parameters) {
                append("response_type", "code")
                append("client_id", clientId)
                append("redirect_uri", redirectUri)
                appendScopes(scopes)
                append("state", actualState)
                append("code_challenge", actualPkce.codeChallenge)
                append("code_challenge_method", Pkce.CHALLENGE_METHOD_S256)
                decorator()
            }
        }.build()
        return AuthorizationRequest(
            url = url,
            state = actualState,
            pkce = actualPkce,
            redirectUri = redirectUri
        )
    }

    /**
     * Redeems an authorization code (`grant_type=authorization_code`) obtained via the
     * Authorization Code + PKCE flow. Stores the tokens on success, like [login].
     *
     * @param code the authorization code from the captured redirect,
     *   see [AuthorizationRequest.parseRedirect].
     * @param codeVerifier the verifier of the PKCE pair the authorization request was built
     *   with, see [AuthorizationRequest.pkce].
     * @param redirectUri the redirect URI the authorization request was built with
     *   ([AuthorizationRequest.redirectUri]); the token endpoint rejects the code on a mismatch.
     * @param decorator appends additional form parameters.
     */
    public suspend fun exchangeAuthorizationCode(
        code: String,
        codeVerifier: String,
        redirectUri: String,
        decorator: ParametersBuilder.() -> Unit = {}
    ): Either<CallException, KeycloakTokens> = mutex.withLock {
        ensureLoaded()
        tokenRequest {
            append("grant_type", "authorization_code")
            append("code", code)
            append("redirect_uri", redirectUri)
            append("code_verifier", codeVerifier)
            decorator()
        }.onRight {
            clientCredentialsRelogin = null
            store(it)
        }
    }

    /**
     * Convenience for the Authorization Code + PKCE flow: parses the captured redirect against
     * [request] and exchanges the code in one call. Parse failures surface as
     * [UnexpectedCallException] with a [KeycloakAuthorizationException] cause; use
     * [authorizationExceptionOrNull] to inspect them, e.g. to detect a cancelled login.
     */
    public suspend fun handleAuthorizationRedirect(
        request: AuthorizationRequest,
        redirectedUrl: Url
    ): Either<CallException, KeycloakTokens> =
        exchangeParsedRedirect(request, request.parseRedirect(redirectedUrl))

    /**
     * [handleAuthorizationRedirect] overload for platform APIs that surface the redirect as a
     * string. An unparseable [redirectedUrl] surfaces like the other parse failures, with a
     * [KeycloakAuthorizationException.InvalidRedirectUrl] cause.
     */
    public suspend fun handleAuthorizationRedirect(
        request: AuthorizationRequest,
        redirectedUrl: String
    ): Either<CallException, KeycloakTokens> =
        exchangeParsedRedirect(request, request.parseRedirect(redirectedUrl))

    private suspend fun exchangeParsedRedirect(
        request: AuthorizationRequest,
        parsedCode: Either<KeycloakAuthorizationException, String>
    ): Either<CallException, KeycloakTokens> = parsedCode
        .mapLeft<CallException> { UnexpectedCallException(it.message, it) }
        .flatMap { code ->
            exchangeAuthorizationCode(
                code = code,
                codeVerifier = request.pkce.codeVerifier,
                redirectUri = request.redirectUri
            )
        }

    /**
     * Starts an OAuth 2.0 Device Authorization Grant (RFC 8628) by requesting a device code
     * and user code from the device authorization endpoint. Intended for devices where a
     * browser redirect is awkward (TVs, CLIs, kiosks): display
     * [DeviceAuthorization.userCode] and [DeviceAuthorization.verificationUri] to the user
     * (or encode [DeviceAuthorization.verificationUriComplete] in a QR code), then call
     * [awaitDeviceAuthorization] to poll for the tokens.
     *
     * The grant must be enabled on the Keycloak client ("OAuth 2.0 Device Authorization Grant"
     * in the client's capability config); a client without it answers with
     * `unauthorized_client`. It also fails when [endpoints] contains no
     * [KeycloakEndpoints.deviceAuthorizationEndpoint].
     *
     * @param scopes optional scopes, joined with a space. Add `"openid"` for an ID token and
     *   [userInfo] access.
     * @param pkce an optional PKCE (`S256`) pair, carried into the returned
     *   [DeviceAuthorization] so [awaitDeviceAuthorization] sends the verifier with every
     *   poll. RFC 8628 does not include PKCE, but Keycloak requires it here when the
     *   client's "Proof Key for Code Exchange Code Challenge Method" is enforced - pass
     *   [Pkce.generate] for such clients.
     * @param decorator appends additional form parameters.
     */
    public suspend fun startDeviceAuthorization(
        scopes: List<String> = emptyList(),
        pkce: Pkce? = null,
        decorator: ParametersBuilder.() -> Unit = {}
    ): Either<CallException, DeviceAuthorization> {
        val deviceAuthorizationEndpoint = endpoints.deviceAuthorizationEndpoint
            ?: return UnexpectedCallException(
                "endpoints.deviceAuthorizationEndpoint is null - the discovery document did not " +
                    "contain a device_authorization_endpoint, or the endpoints were constructed " +
                    "without one.",
                null
            ).left()
        return httpClient.eitherRequest<DeviceAuthorization> {
            method = HttpMethod.Post
            url.takeFrom(deviceAuthorizationEndpoint)
            setBody(FormDataContent(parameters {
                appendClient()
                appendScopes(scopes)
                if (pkce != null) {
                    append("code_challenge", pkce.codeChallenge)
                    append("code_challenge_method", Pkce.CHALLENGE_METHOD_S256)
                }
                decorator()
            }))
        }.map { it.data.copy(pkce = pkce) }
    }

    /**
     * Polls the token endpoint (`grant_type=urn:ietf:params:oauth:grant-type:device_code`)
     * until the user approved or declined the [authorization], respecting its announced poll
     * interval and the server's `slow_down` requests (RFC 8628 section 3.5). Stores the
     * tokens on success, like [login].
     *
     * The call suspends for the whole flow - typically many seconds to minutes, while the
     * user completes the verification on a second device; cancel the calling coroutine to
     * abort, e.g. when the user dismisses the screen. Polling does not hold this instance's
     * internal lock, so concurrent token operations stay unblocked.
     *
     * Terminal failures surface as the underlying [CallException]; inspect them via
     * [keycloakErrorOrNull]:
     *
     * ```kotlin
     * val declined = exception.keycloakErrorOrNull()?.error == "access_denied"
     * val expired = exception.keycloakErrorOrNull()?.error == "expired_token"
     * ```
     *
     * The server decides when the codes expire (`expired_token`). A server that keeps
     * reporting `authorization_pending` beyond [DeviceAuthorization.expiresAt] is cut off
     * with an [UnexpectedCallException], so the call always terminates.
     *
     * @param decorator appends additional form parameters to each poll request.
     */
    public suspend fun awaitDeviceAuthorization(
        authorization: DeviceAuthorization,
        decorator: ParametersBuilder.() -> Unit = {}
    ): Either<CallException, KeycloakTokens> {
        // A non-positive interval from a misbehaving server must not turn into a busy loop.
        var interval = authorization.interval.coerceAtLeast(1).seconds
        while (true) {
            // Delay first: the user cannot have approved before seeing the code.
            delay(interval)
            val result = tokenRequest {
                append("grant_type", DEVICE_CODE_GRANT_TYPE)
                append("device_code", authorization.deviceCode)
                authorization.pkce?.let { append("code_verifier", it.codeVerifier) }
                decorator()
            }.onRight { tokens ->
                mutex.withLock {
                    ensureLoaded()
                    clientCredentialsRelogin = null
                    store(tokens)
                }
            }
            val exception = result.leftOrNull() ?: return result
            when (exception.devicePollErrorOrNull()) {
                "authorization_pending" -> Unit
                "slow_down" -> interval += SLOW_DOWN_INTERVAL_INCREASE
                else -> return result
            }
            // The server stays authoritative on expiry: the local deadline is only checked
            // after a pending answer, as a bound against a server that never reports
            // expired_token (or severe clock skew).
            if (Clock.System.now() > authorization.expiresAt) {
                return UnexpectedCallException(
                    "The device code expired while the server still reported a pending authorization.",
                    null
                ).left()
            }
        }
    }

    /**
     * Builds an OIDC RP-Initiated Logout request for the end-session endpoint. Presenting
     * [LogoutRequest.url] in a browser ends the Keycloak SSO session held in browser cookies,
     * which the backchannel [logout] cannot reach: after a plain [logout], the next
     * [createAuthorizationRequest] logs the user back in silently, because the browser is
     * still authenticated.
     *
     * The URL carries an `id_token_hint` when the current token set contains an ID token
     * (i.e. the session was obtained with the `openid` scope), so the server logs out without
     * asking; without one, Keycloak presents a confirmation screen first. Create the request
     * while the session still exists - the local token state stays untouched until
     * [handleLogoutRedirect] (or an explicit `updateTokens(null)`) clears it.
     *
     * [postLogoutRedirectUri] must be listed in the Keycloak client's "Valid post logout
     * redirect URIs". When set, the server redirects back to it with the `state` echoed;
     * pass the captured redirect to [handleLogoutRedirect]. When `null`, the browser stays
     * on a Keycloak page after the logout and no redirect can be captured - clear the local
     * state via `updateTokens(null)` instead.
     *
     * For [state], `null` (the default) generates a fresh secure value; pass a persisted
     * value to rebuild an identical request after process death.
     *
     * @param decorator appends additional query parameters, e.g. `append("ui_locales", "de")`.
     * @throws IllegalStateException when [endpoints] contains no
     *   [KeycloakEndpoints.logoutEndpoint].
     * @throws IllegalArgumentException when [postLogoutRedirectUri] is not a valid URL.
     */
    public suspend fun createLogoutRequest(
        postLogoutRedirectUri: String? = null,
        state: String? = null,
        decorator: ParametersBuilder.() -> Unit = {}
    ): LogoutRequest {
        val logoutEndpoint = checkNotNull(endpoints.logoutEndpoint) {
            "endpoints.logoutEndpoint is null - the discovery document did not contain " +
                "an end_session_endpoint, or the endpoints were constructed without one."
        }
        val idToken = currentTokens()?.idToken
        val actualState = state ?: generateNonceSuspend(32)
        val url = URLBuilder(logoutEndpoint).apply {
            with(parameters) {
                append("client_id", clientId)
                idToken?.let { append("id_token_hint", it) }
                if (postLogoutRedirectUri != null) {
                    append("post_logout_redirect_uri", postLogoutRedirectUri)
                    append("state", actualState)
                }
                decorator()
            }
        }.build()
        return LogoutRequest(
            url = url,
            state = actualState,
            postLogoutRedirectUri = postLogoutRedirectUri
        )
    }

    /**
     * Completes an RP-initiated logout: validates the captured redirect against [request]
     * (see [LogoutRequest.parseRedirect]) and clears the local token state - [sessionEnded]
     * emits [KeycloakSessionEndReason.Logout]. No token request is sent; the browser flow
     * already ended the server-side session.
     *
     * A validation failure keeps the current tokens and surfaces as [UnexpectedCallException]
     * with a [KeycloakAuthorizationException] cause; use [authorizationExceptionOrNull] to
     * inspect it.
     */
    public suspend fun handleLogoutRedirect(
        request: LogoutRequest,
        redirectedUrl: Url
    ): Either<CallException, Unit> =
        finishLogoutRedirect(request.parseRedirect(redirectedUrl))

    /**
     * [handleLogoutRedirect] overload for platform APIs that surface the redirect as a
     * string. An unparseable [redirectedUrl] surfaces like the other parse failures, with a
     * [KeycloakAuthorizationException.InvalidRedirectUrl] cause.
     */
    public suspend fun handleLogoutRedirect(
        request: LogoutRequest,
        redirectedUrl: String
    ): Either<CallException, Unit> =
        finishLogoutRedirect(request.parseRedirect(redirectedUrl))

    private suspend fun finishLogoutRedirect(
        parsed: Either<KeycloakAuthorizationException, Unit>
    ): Either<CallException, Unit> = parsed
        .mapLeft<CallException> { UnexpectedCallException(it.message, it) }
        .onRight { updateTokens(null) }

    /**
     * Returns a bearer item for the current access token, refreshing it first when it is
     * expired (with [accessTokenLeeway] leeway). A session obtained via
     * [loginClientCredentials] is renewed by repeating that request instead, since it
     * usually has no refresh token.
     *
     * Returns `null` when logged out, when the refresh token is expired or rejected (state
     * is cleared, a new [login] is required), or when the renewal fails otherwise (tokens
     * are kept; the API request then proceeds without authentication and surfaces its own
     * error).
     */
    public suspend fun bearerOrNull(): AuthItem.Bearer? = mutex.withLock {
        ensureLoaded()
        val current = mutableTokens.value ?: return null
        if (!current.isAccessTokenExpired(accessTokenLeeway)) {
            return AuthItem.Bearer(current.accessToken)
        }
        if (current.refreshToken == null || current.isRefreshTokenExpired()) {
            val relogin = clientCredentialsRelogin ?: run {
                clear(KeycloakSessionEndReason.SessionExpired)
                return null
            }
            return relogin()
                .onRight { store(it) }
                .getOrNull()?.let { AuthItem.Bearer(it.accessToken) }
        }
        refreshLocked().getOrNull()?.let { AuthItem.Bearer(it.accessToken) }
    }

    /**
     * This instance as an auto-refreshing token provider for a generated bearer `Auth` variant:
     * `Api.setAuthProvider(Auth.MyScheme(keycloak.asBearerProvider()))`.
     */
    public fun asBearerProvider(): suspend () -> AuthItem.Bearer? = ::bearerOrNull

    /**
     * Handles a 401 Unauthorized received by an API request that carried [rejectedAccessToken],
     * returning whether a retry is worthwhile. This complements [bearerOrNull], which refreshes
     * only tokens that are expired by their local expiry information: a server may reject an
     * access token earlier, e.g. after an administrator terminated the session or the realm
     * keys rotated.
     *
     * When the current access token already differs from [rejectedAccessToken], the session was
     * renewed in the meantime (e.g. by a concurrent request) and `true` is returned without a
     * server round trip. Otherwise a refresh is forced with the semantics of [refresh]: a
     * rejected refresh token ends the session - [sessionEnded] emits
     * [KeycloakSessionEndReason.SessionExpired] - and `false` is returned (a session obtained
     * via [loginClientCredentials] is renewed by repeating that request instead), while
     * transient failures keep the current tokens. Returns `false` while logged out.
     */
    public suspend fun handleUnauthorized(rejectedAccessToken: String): Boolean = mutex.withLock {
        ensureLoaded()
        val current = mutableTokens.value ?: return false
        if (current.accessToken != rejectedAccessToken) return true
        refreshLocked().isRight()
    }

    /**
     * This instance as an [UnauthorizedHandler] for
     * [com.kroegerama.openapi.kmp.gen.companion.ApiHolder.setUnauthorizedHandler]: a 401 on a
     * request that carried a bearer token triggers [handleUnauthorized], so the request is
     * retried once with a fresh token when the session could be renewed. Intended for APIs
     * whose bearer tokens all come from this instance; requests without a bearer item are
     * never retried:
     *
     * ```kotlin
     * Api.setAuthProvider(Auth.MyScheme(keycloak.asBearerProvider()))
     * Api.setUnauthorizedHandler(keycloak.asUnauthorizedHandler())
     * ```
     */
    public fun asUnauthorizedHandler(): UnauthorizedHandler = { appliedItems ->
        val bearer = appliedItems.values.filterIsInstance<AuthItem.Bearer>().firstOrNull()
        bearer != null && handleUnauthorized(bearer.token)
    }

    /**
     * Fetches the end-user's claims from the OpenID Connect userinfo endpoint, authenticated
     * with the current access token (refreshed first when expired, like [bearerOrNull]).
     * Unlike the locally parsed [KeycloakTokens.idJwt], the returned claims come from a direct
     * response of the server, so they are trustworthy without local signature validation.
     *
     * The endpoint requires a token issued with the `openid` scope - [createAuthorizationRequest]
     * requests it by default, [login] and [loginClientCredentials] do not. As required by the
     * OIDC specification, the response's `sub` claim is compared to the ID token's when one is
     * present; a mismatch fails with an [UnexpectedCallException]. It also fails while logged
     * out and when [endpoints] contains no [KeycloakEndpoints.userInfoEndpoint].
     *
     * A userinfo endpoint configured to respond with a signed or encrypted JWT instead of
     * plain JSON is not supported, in line with this library not validating token signatures.
     */
    public suspend fun userInfo(): Either<CallException, KeycloakUserInfo> {
        val userInfoEndpoint = endpoints.userInfoEndpoint
            ?: return UnexpectedCallException(
                "endpoints.userInfoEndpoint is null - the discovery document did not contain " +
                    "a userinfo_endpoint, or the endpoints were constructed without one.",
                null
            ).left()
        val bearer = bearerOrNull()
            ?: return UnexpectedCallException(
                "No access token available - the userinfo endpoint requires a session.",
                null
            ).left()
        // bearerOrNull just stored any refreshed token set, so this reads the ID token
        // matching the bearer without taking the mutex again.
        val idTokenSubject = mutableTokens.value?.idJwt?.subject
        return httpClient.eitherRequest<JsonObject> {
            method = HttpMethod.Get
            url.takeFrom(userInfoEndpoint)
            header(HttpHeaders.Authorization, "Bearer ${bearer.token}")
        }.map {
            KeycloakUserInfo(it.data)
        }.flatMap { userInfo ->
            if (idTokenSubject != null && userInfo.subject != idTokenSubject) {
                UnexpectedCallException(
                    "The userinfo sub claim '${userInfo.subject}' does not match " +
                        "the ID token sub claim '$idTokenSubject'.",
                    null
                ).left()
            } else {
                userInfo.right()
            }
        }
    }

    /** Must be called with [mutex] held. */
    private suspend fun ensureLoaded() {
        if (loaded) return
        // A throwing loader (e.g. a transient storage failure) must neither leak out of the
        // token accessors nor count as a completed load: [loaded] stays false, so the next
        // access retries. Either.catch rethrows fatal exceptions including CancellationException.
        val loadedTokens = Either.catch { tokenLoader?.invoke() }.getOrElse { return }
        loaded = true
        // Tokens came from storage - set them without notifying the listener,
        // which would only write the same value back.
        loadedTokens?.let { mutableTokens.value = it }
    }

    /**
     * Clears the token state and emits [sessionEnded] when there actually was a session to
     * end. Must be called with [mutex] held.
     */
    private suspend fun clear(reason: KeycloakSessionEndReason) {
        val hadSession = mutableTokens.value != null
        store(null)
        if (hadSession) {
            // tryEmit never suspends and cannot fail with DROP_OLDEST, so a slow collector
            // cannot block token operations while the mutex is held.
            mutableSessionEnded.tryEmit(reason)
        }
    }

    /** Must be called with [mutex] held. */
    private suspend fun store(tokens: KeycloakTokens?) {
        // An explicit state change makes the in-memory state authoritative: a pending
        // (previously failed) token load must not overwrite it on a later access.
        loaded = true
        mutableTokens.value = tokens
        val listener = tokenListener ?: return
        // The listener only persists an already-applied state change, so its failures must not
        // turn a successful token request into an error. Either.catch rethrows fatal exceptions
        // including CancellationException.
        Either.catch { listener(tokens) }
    }

    /** Must be called with [mutex] held. */
    private suspend fun refreshLocked(): Either<CallException, KeycloakTokens> {
        val refreshToken = mutableTokens.value?.refreshToken
        if (refreshToken == null) {
            // A client-credentials session usually has no refresh token; renew it by
            // repeating the original request, consistent with the rejected-token fallback below.
            val relogin = clientCredentialsRelogin
                ?: return UnexpectedCallException("No refresh token available", null).left()
            return relogin().onRight { store(it) }
        }
        val result = tokenRequest {
            append("grant_type", "refresh_token")
            append("refresh_token", refreshToken)
        }.map { refreshed ->
            // RFC 6749 section 6: a refresh response may omit the refresh token, in which case the
            // previous one stays valid (e.g. Cognito without refresh token rotation).
            if (refreshed.refreshToken != null) refreshed else refreshed.copy(refreshToken = refreshToken)
        }.onRight {
            store(it)
        }
        val exception = result.leftOrNull() ?: return result
        if (!exception.isRefreshTokenRejected()) return result
        // A rejected refresh token ends the session - except for a client-credentials session,
        // which is renewed by repeating the original request. Like in [bearerOrNull], a failed
        // renewal keeps the current tokens, so a later call can retry.
        val relogin = clientCredentialsRelogin ?: run {
            clear(KeycloakSessionEndReason.SessionExpired)
            return result
        }
        return relogin().onRight { store(it) }
    }

    /**
     * Whether this failure means the refresh token itself was rejected, as opposed to a
     * transient or client-configuration failure (e.g. `invalid_client`). Keycloak reports a
     * rejected refresh token as 400/401 with a JSON error body of `invalid_grant` (per
     * RFC 6749). A body on those statuses that cannot be read or has no `error` field does
     * not count as rejected: it did not come from the token endpoint (e.g. a reverse proxy,
     * gateway, or VPN portal answering with an HTML page) and must not end the session.
     */
    private suspend fun CallException.isRefreshTokenRejected(): Boolean {
        if (this !is HttpCallException || code !in REFRESH_REJECTED_CODES) return false
        return keycloakErrorOrNull()?.error == "invalid_grant"
    }

    /**
     * The Keycloak error code of a device-flow poll response that may allow further polling
     * (RFC 8628 reports `authorization_pending` and `slow_down` as HTTP 400), or `null` for
     * anything else - which is terminal, including transport errors and error bodies that
     * did not come from the token endpoint.
     */
    private suspend fun CallException.devicePollErrorOrNull(): String? {
        if (this !is HttpCallException || code != HttpStatusCode.BadRequest.value) return null
        return keycloakErrorOrNull()?.error
    }

    private suspend fun tokenRequest(
        parameters: ParametersBuilder.() -> Unit
    ): Either<CallException, KeycloakTokens> = httpClient.eitherRequest<KeycloakTokens> {
        method = HttpMethod.Post
        url.takeFrom(endpoints.tokenEndpoint)
        setBody(FormDataContent(parameters {
            appendClient()
            parameters()
        }))
    }.map { it.data }

    private fun ParametersBuilder.appendClient() {
        append("client_id", clientId)
        clientSecret?.let { append("client_secret", it) }
    }

    private fun ParametersBuilder.appendScopes(scopes: List<String>) {
        if (scopes.isNotEmpty()) {
            append("scope", scopes.joinToString(" "))
        }
    }

    public companion object {
        /** Default [accessTokenLeeway]: an access token expiring within this duration is refreshed up front. */
        public val DEFAULT_ACCESS_TOKEN_LEEWAY: Duration = 10.seconds

        private val REFRESH_REJECTED_CODES = setOf(
            HttpStatusCode.BadRequest.value,
            HttpStatusCode.Unauthorized.value
        )

        private const val DEVICE_CODE_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:device_code"

        /** RFC 8628 section 3.5: a `slow_down` answer increases the poll interval by 5 seconds. */
        private val SLOW_DOWN_INTERVAL_INCREASE = 5.seconds
    }
}

/**
 * Creates a [Keycloak] instance by resolving the endpoints from the realm's OpenID Connect
 * discovery document (`.well-known/openid-configuration`).
 *
 * The client used for discovery is reused by the resulting instance:
 * - A caller-provided [httpClient] is never closed, even on failure - its lifecycle stays
 *   with the caller, so it can be reused across discovery retries. Its `Json` configuration
 *   must ignore unknown keys (like [ApiJson]), because discovery documents contain
 *   many more fields than the decoded [OpenIdConfiguration] subset.
 * - When [httpClient] is `null`, a [createKeycloakHttpClient] is created for this call: on
 *   success the resulting instance takes it over; on failure - including cancellation - it
 *   is closed, so retried discoveries do not accumulate abandoned clients. A Keycloak error
 *   body carried by the returned [CallException] stays readable via [keycloakErrorOrNull]
 *   after that close, because it is buffered in memory.
 *
 * Fails with an [UnexpectedCallException] when the document's `issuer` is not
 * `{baseUrl}/realms/{realm}`, as required by the OIDC discovery specification.
 *
 * @param baseUrl the Keycloak base URL, e.g. `Url("https://auth.example.com")`; may contain
 *   a path prefix.
 * @param realm the realm name.
 * @param clientId the Keycloak client id.
 * @param clientSecret the client secret for confidential clients, sent in the request body.
 * @param accessTokenLeeway an access token expiring within this duration is treated as already
 *   expired. Defaults to [Keycloak.DEFAULT_ACCESS_TOKEN_LEEWAY].
 * @param tokenLoader see [KeycloakTokenLoader].
 * @param tokenListener see [KeycloakTokenListener].
 * @param httpClient the client used for discovery and token requests, see above; `null` (the
 *   default) creates a [createKeycloakHttpClient].
 */
public suspend fun Keycloak.Companion.discover(
    baseUrl: Url,
    realm: String,
    clientId: String,
    clientSecret: String? = null,
    accessTokenLeeway: Duration = Keycloak.DEFAULT_ACCESS_TOKEN_LEEWAY,
    tokenLoader: KeycloakTokenLoader? = null,
    tokenListener: KeycloakTokenListener? = null,
    httpClient: HttpClient? = null
): Either<CallException, Keycloak> {
    val client = httpClient ?: createKeycloakHttpClient()
    val ownsClient = httpClient == null
    try {
        return client.eitherRequest<OpenIdConfiguration> {
            method = HttpMethod.Get
            url.takeFrom(KeycloakEndpoints.wellKnownUrl(baseUrl, realm))
        }.flatMap { response ->
            val configuration = response.data
            val expectedIssuer = KeycloakEndpoints.issuerUrl(baseUrl, realm)
            val actualIssuer = Either.catch { Url(configuration.issuer) }.getOrElse { throwable ->
                return@flatMap UnexpectedCallException(
                    "Discovery document issuer '${configuration.issuer}' is not a valid URL",
                    throwable
                ).left()
            }
            if (actualIssuer != expectedIssuer) {
                return@flatMap UnexpectedCallException(
                    "Discovery document issuer '${configuration.issuer}' does not match the expected issuer '$expectedIssuer'",
                    null
                ).left()
            }
            val endpoints = Either.catch { configuration.toEndpoints() }.getOrElse { throwable ->
                return@flatMap UnexpectedCallException(
                    "The discovery document contains a malformed endpoint URL",
                    throwable
                ).left()
            }
            Keycloak(
                clientId = clientId,
                endpoints = endpoints,
                clientSecret = clientSecret,
                accessTokenLeeway = accessTokenLeeway,
                tokenLoader = tokenLoader,
                tokenListener = tokenListener,
                httpClient = client
            ).right()
        }.onLeft {
            if (ownsClient) client.close()
        }
    } catch (throwable: Throwable) {
        // The request rethrows fatal exceptions and every CancellationException of an open client (caller
        // cancellation, timeouts) instead of returning a Left, so the self-created client must be closed here too.
        if (ownsClient) client.close()
        throw throwable
    }
}
