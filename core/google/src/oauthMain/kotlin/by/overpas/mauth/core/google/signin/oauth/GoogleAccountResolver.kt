package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoApi
import by.overpas.mauth.core.google.account.response.EmailClaim
import by.overpas.mauth.core.google.url.base64UrlDecode
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import dev.zacsweers.metro.Inject

private const val ID_TOKEN_PARTS = 3

@Inject
internal class GoogleAccountResolver(
    private val jsonCodec: JsonCodec,
    private val googleUserInfoApi: GoogleUserInfoApi,
) {

    suspend fun resolve(
        accessToken: AccessToken,
        idToken: String?,
    ): Result<GoogleAccount> =
        idToken?.let(::accountOfIdToken)
            ?.let { account -> Result.success(account) }
            ?: googleUserInfoApi.accountOf(accessToken)

    private fun accountOfIdToken(idToken: String): GoogleAccount? {
        val parts = idToken.split('.')
        return if (parts.size == ID_TOKEN_PARTS) {
            parts[1].base64UrlDecode()
                .flatMap { payload -> jsonCodec.decode<EmailClaim>(payload) }
                .getOrNull()
                ?.email
                ?.let(::GoogleAccount)
        } else {
            null
        }
    }
}
