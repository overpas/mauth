package by.overpas.mauth.core.work

interface BackgroundWork {

    val id: String

    suspend fun isEnabled(): Boolean

    suspend fun run(): Result<Unit>
}
