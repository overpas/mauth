package by.overpas.mauth

import android.app.Application
import by.overpas.mauth.core.platform.di.AndroidPlatformApiGraph
import by.overpas.mauth.di.AppEntryPoint
import by.overpas.mauth.di.createAppEntryPoint
import dev.zacsweers.metro.createGraphFactory

class App : Application() {

    companion object {

        lateinit var appEntryPoint: AppEntryPoint
    }


    override fun onCreate() {
        super.onCreate()
        appEntryPoint = createAppEntryPoint(
            platformApi = createGraphFactory<AndroidPlatformApiGraph.Factory>()
                .create(applicationContext),
        )
    }
}
