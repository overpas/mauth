package by.overpas.mauth.di

import by.overpas.mauth.core.platform.di.IosPlatformGraph
import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.createGraph
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

fun createIosAppEntryPoint(): AppEntryPoint =
    createGraph<IosPlatformGraph>().createAppEntryPoint()

fun AppEntryPoint.startWork(lifecycle: Lifecycle) {
    val workScope = MainScope()
    workScope.launch(start = CoroutineStart.UNDISPATCHED) { workScheduler.start(lifecycle) }
}
