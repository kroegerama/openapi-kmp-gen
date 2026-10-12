# Keycloak / OpenID Connect client

Self-contained Keycloak / OpenID Connect client (`keycloak` subpackage) that obtains, stores, and refreshes OAuth 2.0 tokens. Uses its own lightweight
`HttpClient` (`createKeycloakHttpClient()`, with conservative timeouts so a hung token request cannot stall API calls), never the `ApiHolder` client,
so token requests bypass the API's auth plugin.

## Client basics

- Grants: `login(username, password)` (Direct Access Grants), `loginClientCredentials()`, the Authorization Code + PKCE flow, and the Device
  Authorization Grant (both below); all accept optional scopes and extra parameters (e.g. `append("totp", otp)`)
- Endpoints: `KeycloakEndpoints.fromRealm(baseUrl, realm)` builds Keycloak's standard URL layout; `Keycloak.discover(...)` resolves them from
  `.well-known/openid-configuration` instead
- `bearerOrNull()` returns the current access token as `AuthItem.Bearer`, refreshing it first when expired (configurable leeway, single-flight behind
  a `Mutex`); `asBearerProvider()` adapts it to a generated bearer `Auth` variant. Client-credentials sessions (usually issued without a refresh
  token) are renewed by repeating the `client_credentials` request instead
- Refresh failure semantics: HTTP 400/401 with a Keycloak error body of `invalid_grant` clears the token state (a new login is required;
  client-credentials sessions relogin instead); any other failure - transient errors, a 400/401 without a readable Keycloak error body (reverse
  proxies, gateways, VPN portals), but also e.g. `invalid_client` - keeps the tokens so a later call can retry. An unreachable server therefore
  never ends the session on its own. A refresh response without a `refresh_token` keeps the current one (RFC 6749 allows the server to omit
  it)
- Local refresh-token expiry: `bearerOrNull()` checks the refresh token's own expiry (JWT `exp` claim, falling back to
  `obtainedAt + refresh_expires_in`) *before* sending a refresh request. A locally expired refresh token would deterministically be rejected with
  `invalid_grant`, so the session ends immediately - `sessionEnded` emits `SessionExpired` without a server round trip. This is the expected
  outcome when tokens outlive the realm's SSO Session Idle timeout while the app is closed or the server is unreachable: the logout is triggered
  by the token's expiry, not by the failed connection. The check applies no leeway, so it relies on a reasonably accurate device clock
- State: observable via `tokens: StateFlow<KeycloakTokens?>` and `isLoggedIn: Flow<Boolean>`; the latter runs the token loader before its first
  emission, so it reflects persisted tokens at startup while `tokens` stays `null` until the loader has run. Persistence is delegated to the app via
  `KeycloakTokenLoader` (runs lazily on first access; a throwing loader is retried on the next access until an explicit login/logout/`updateTokens`
  makes the in-memory state authoritative) and `KeycloakTokenListener` (called on every change, `null` on logout) -
  `KeycloakTokens` is `@Serializable` for exactly this purpose. Both callbacks run while the client's internal lock is held and must not call back
  into the `Keycloak` instance
- Session end is signaled via `sessionEnded: SharedFlow<KeycloakSessionEndReason>`, emitted only when a session actually existed:
  `SessionExpired` (refresh token rejected or expired - drive a "you were logged out" notification) vs `Logout` (explicit `logout()` or
  `updateTokens(null)`); events are not replayed, so collect it for the lifetime of the UI
- `logout()` clears local state (always) and best-effort notifies Keycloak's end-session endpoint using the refresh token. The state clears before
  the request is sent; the request runs `NonCancellable` (bounded by the client's timeouts), so an observer of the cleared state tearing down the
  calling scope - e.g. by navigating to a login screen - cannot cancel the token revocation mid-flight. This backchannel call
  cannot clear an SSO cookie held by the browser - use the RP-initiated browser logout (see below) to end that session too
- `userInfo()` fetches the end-user's claims from the OIDC userinfo endpoint, authenticated with the current access token (refreshed first when
  expired). Requires a session obtained with the `openid` scope; the response's `sub` claim is verified against the ID token's. Because the claims
  come straight from the server, they are trustworthy without local signature validation - unlike the locally parsed `KeycloakTokens.idJwt`.
  `KeycloakUserInfo` exposes the standard profile claims as typed properties and everything else via `getClaim(name)`
- Errors use the module's `Either<CallException, T>` model; `CallException.keycloakErrorOrNull()` extracts the Keycloak error body

```kotlin
val keycloak = Keycloak(
    baseUrl = Url("https://auth.example.com"),
    realm = "my-realm",
    clientId = "my-app",
    tokenLoader = { storage.loadTokens() },
    tokenListener = { storage.saveTokens(it) },
)

keycloak.login("alice", "password")

// OpenAPI oauth2/openIdConnect security schemes generate bearer Auth variants:
Api.setAuthProvider(Auth.OIDCAuth(keycloak.asBearerProvider()))
```

## Authorization Code + PKCE

For browser-based login (SSO, social logins, WebAuthn, required actions), the package provides all protocol-level pieces; presenting the browser and
capturing the redirect is the application's responsibility:

```kotlin
val request = keycloak.createAuthorizationRequest(redirectUri = "myapp://callback")
// 1. open request.url in a browser (see recipes below)
// 2. capture the redirect and hand it back:
val result = keycloak.handleAuthorizationRedirect(request, capturedRedirectUrl)
// tokens are stored; refresh/persistence/asBearerProvider() work as usual
```

- `createAuthorizationRequest` builds the full authorization URL with `S256` PKCE and a random `state`
  (`Pkce.generate()` draws 256 bits from the platform CSPRNG; on the JVM, entropy gathering suspends instead of blocking); a `decorator` adds extra
  query parameters
- `AuthorizationRequest.parseRedirect` validates `state` **before** trusting `error`/`code` and surfaces
  `KeycloakAuthorizationException` (`AuthorizationError` such as `access_denied`, `StateMismatch`, `MissingCode`);
  `exchangeAuthorizationCode` is available separately when the one-shot `handleAuthorizationRedirect` doesn't fit;
  `CallException.authorizationExceptionOrNull()` recovers the parse failure from a failed
  `handleAuthorizationRedirect`, e.g. to detect a cancelled login (`access_denied`)
- `AuthorizationRequest` and `Pkce` are `@Serializable`: persist the pending request (e.g. in a `SavedStateHandle`)
  before launching the browser so the flow survives process death, and pass the restored `pkce`/`state` back in
- An OIDC `nonce` is not sent by default - this library does not validate ID tokens. Apps that verify the claim themselves can add one via the
  decorator and check it with `JWT.parseOrNull(tokens.idToken)`
- Prefer the platform's browser integration over an embedded WebView (RFC 8252):
    - **Android**: Custom Tabs (`CustomTabsIntent`) or AppAuth; declare an `intent-filter` (or App Link) for the redirect URI and feed
      `intent.data.toString()` to `handleAuthorizationRedirect` - the [Custom Tabs recipe](keycloak-android-custom-tabs.md) shows the
      complete integration (manifest, redirect receiver, view model, process death, cancellation)
    - **iOS/macOS**: `ASWebAuthenticationSession(url:callbackURLScheme:)`; pass `callbackURL.absoluteString`
    - **Desktop/JVM**: open the URL in the system browser and listen on a loopback redirect (`http://127.0.0.1:{port}/callback`) with a throwaway
      embedded server
- For first-party logins into your own realm (enterprise/kiosk apps), `androidMain` provides
  `KeycloakWebViewClient(request) { redirectedUrl -> ... }`, a `WebViewClient` that intercepts the redirect and loads everything else normally.
  Caveats of any embedded WebView: brokered identity providers (e.g. Google) block WebView logins, passkeys/WebAuthn do not work, no SSO cookie
  sharing with the browser, and the Keycloak login page requires
  `javaScriptEnabled = true` (plus `domStorageEnabled = true`)
- Custom integrations can use `AuthorizationRequest.matchesRedirect(url)` to decide when a navigation is the redirect (compares scheme, host, port,
  and path; ignores query and fragment; trailing slashes are normalized unless
  `normalizePath = false`)
- The browser session is ended the same way, via OIDC RP-Initiated Logout: `createLogoutRequest(postLogoutRedirectUri)` builds the end-session URL
  (with an `id_token_hint` when the session has an ID token, so no confirmation screen is shown; the URI must be listed in the client's
  "Valid post logout redirect URIs"), the app opens it in the browser and captures the redirect, and `handleLogoutRedirect` validates `state` and
  clears the local tokens. `LogoutRequest` is `@Serializable` and offers `parseRedirect`/`matchesRedirect` like its login counterpart

## Device Authorization Grant (RFC 8628)

The login flow for devices where a browser redirect is awkward - TVs, CLIs, kiosks: the user completes the verification on a second device while the
app polls for the result.

```kotlin
val authorization = keycloak.startDeviceAuthorization(scopes = listOf("openid")).getOrElse { return }
// show authorization.userCode and authorization.verificationUri to the user,
// or render authorization.verificationUriComplete as a QR code
val result = keycloak.awaitDeviceAuthorization(authorization)
// tokens are stored; refresh/persistence/asBearerProvider() work as usual
```

- `awaitDeviceAuthorization` polls the token endpoint at the server-announced interval and honors `slow_down` answers; it suspends until the user
  approved or declined - cancel the calling coroutine to abort (e.g. when the user dismisses the screen). Polling does not hold the client's internal
  lock, so concurrent token operations stay unblocked
- Terminal failures surface as the underlying `CallException`; `keycloakErrorOrNull()?.error` distinguishes `access_denied` (the user declined) from
  `expired_token` (the codes lapsed - start a new authorization)
- `DeviceAuthorization` is `@Serializable`, so a pending flow can survive process death; `isExpired()` tells whether a persisted authorization is
  still worth resuming
- RFC 8628 does not include PKCE, but Keycloak requires it on the device flow when the client's "Proof Key for Code Exchange Code Challenge Method"
  is enforced - pass `pkce = Pkce.generate()` for such clients; the verifier is sent automatically with every poll
- The grant must be enabled on the Keycloak client: "OAuth 2.0 Device Authorization Grant" in the client's capability config

## Integration tests

Integration tests against a real Keycloak instance (including headless runs of the Authorization Code + PKCE and device flows)
live in `src/jvmTest` and are gated on `KEYCLOAK_BASE_URL`; see [`keycloak-testenv/`](../keycloak-testenv/README.md) for the Docker setup.
