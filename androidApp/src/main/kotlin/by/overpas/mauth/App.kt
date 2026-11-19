package by.overpas.mauth

import android.app.Application
import by.overpas.mauth.core.platform.di.AndroidPlatformGraph
import by.overpas.mauth.di.AppEntryPoint
import by.overpas.mauth.di.createAppEntryPoint
import dev.zacsweers.metro.createGraphFactory

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        appEntryPoint = createGraphFactory<AndroidPlatformGraph.Factory>()
            .create(applicationContext)
            .createAppEntryPoint()
        appEntryPoint.workScheduler.start()
    }

    companion object {

        lateinit var appEntryPoint: AppEntryPoint
    }
}
