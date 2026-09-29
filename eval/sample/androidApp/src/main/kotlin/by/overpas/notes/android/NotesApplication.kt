package by.overpas.notes.android

import android.app.Application
import by.overpas.mauth.core.platform.di.AndroidPlatformGraph
import by.overpas.notes.di.AppEntryPoint
import by.overpas.notes.di.createAppEntryPoint
import dev.zacsweers.metro.createGraphFactory

class NotesApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        appEntryPoint = createGraphFactory<AndroidPlatformGraph.Factory>()
            .create(applicationContext)
            .createAppEntryPoint()
    }

    companion object {

        lateinit var appEntryPoint: AppEntryPoint
    }
}
