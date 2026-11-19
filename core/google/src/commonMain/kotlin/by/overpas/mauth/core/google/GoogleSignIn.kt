package by.overpas.mauth.core.google

interface GoogleSignIn {

    val isLauncherRequired: Boolean

    suspend fun begin(loginHint: String?): Result<String>

    suspend fun finish(accessToken: String): Result<String>

    suspend fun accessToken(): Result<String>

    suspend fun clear()
}
