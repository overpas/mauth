package by.overpas.mauth.core.lock

import com.arkivanov.essenty.lifecycle.Lifecycle

interface AppLockRunner {

    suspend fun runWith(lifecycle: Lifecycle)
}
