package by.overpas.mauth

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import by.overpas.mauth.core.platform.di.AndroidPlatformGraph
import by.overpas.mauth.di.AppEntryPoint
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.essenty.lifecycle.asEssentyLifecycle
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        appEntryPoint = createGraphFactory<AndroidPlatformGraph.Factory>()
            .create(applicationContext)
            .createAppEntryPoint()
        val lifecycle = ProcessLifecycleOwner.get().lifecycle.asEssentyLifecycle()
        val workScheduler = appEntryPoint.workScheduler
        CoroutineScope(appEntryPoint.computationDispatcher).apply {
            launch { workScheduler.runWith(lifecycle) }
            launch { appEntryPoint.appLockRunner.runWith(lifecycle) }
        }
    }

    companion object {

        lateinit var appEntryPoint: AppEntryPoint
    }
}
