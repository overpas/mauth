package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle

interface WorkScheduler {

    suspend fun start(lifecycle: Lifecycle)

    suspend fun runNow(id: String): Result<Unit>

    fun schedulePeriodic(id: String)

    fun cancel(id: String)
}
