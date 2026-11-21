package by.overpas.mauth

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import by.overpas.mauth.core.platform.di.AndroidPlatformGraph
import by.overpas.mauth.di.AppEntryPoint
import by.overpas.mauth.di.createAppEntryPoint
import by.overpas.mauth.di.startWork
import com.arkivanov.essenty.lifecycle.asEssentyLifecycle
import dev.zacsweers.metro.createGraphFactory

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        appEntryPoint = createGraphFactory<AndroidPlatformGraph.Factory>()
            .create(applicationContext)
            .createAppEntryPoint()
        appEntryPoint.startWork(ProcessLifecycleOwner.get().lifecycle.asEssentyLifecycle())
    }

    companion object {

        lateinit var appEntryPoint: AppEntryPoint
    }
}
