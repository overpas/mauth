package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleUserInfoApi

class FakeGoogleUserInfoApi(private val email: Result<String> = Result.success("me@example.com")) :
    GoogleUserInfoApi {

    val accessTokens = mutableListOf<String>()

    override suspend fun emailOf(accessToken: String): Result<String> {
        accessTokens.add(accessToken)
        return email
    }
}
