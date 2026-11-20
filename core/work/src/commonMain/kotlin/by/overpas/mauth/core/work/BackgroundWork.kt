package by.overpas.mauth.core.work

interface BackgroundWork {

    val id: String

    suspend fun isOn(): Boolean

    suspend fun run(): Result<Unit>
}
