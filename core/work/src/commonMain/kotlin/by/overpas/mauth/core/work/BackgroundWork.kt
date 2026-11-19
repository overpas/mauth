package by.overpas.mauth.core.work

import kotlinx.coroutines.flow.Flow

interface BackgroundWork {

    val id: String

    val enabled: Flow<Boolean>

    suspend fun run(): Result<Unit>
}
