package by.overpas.mauth.core.google.oauth

internal interface RefreshTokenStore {

    fun read(): Result<String?>

    fun write(token: String): Result<Unit>

    fun clear(): Result<Unit>
}
