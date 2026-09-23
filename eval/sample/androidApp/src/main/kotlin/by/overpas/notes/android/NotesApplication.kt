package by.overpas.notes.android

import android.app.Application
import by.overpas.notes.android.di.AppContainer

class NotesApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }
}
