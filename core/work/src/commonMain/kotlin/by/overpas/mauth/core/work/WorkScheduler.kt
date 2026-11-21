package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle

interface WorkScheduler {

    suspend fun start(lifecycle: Lifecycle)

    fun schedulePeriodic(id: String)

    fun cancel(id: String)
}
