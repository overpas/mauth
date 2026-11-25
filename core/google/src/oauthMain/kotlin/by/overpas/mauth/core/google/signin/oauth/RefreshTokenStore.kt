package by.overpas.mauth.core.google.signin.oauth

internal interface RefreshTokenStore {

    suspend fun read(): Result<String?>

    suspend fun write(token: String): Result<Unit>

    suspend fun clear(): Result<Unit>
}
