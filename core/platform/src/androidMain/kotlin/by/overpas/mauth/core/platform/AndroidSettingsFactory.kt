package by.overpas.mauth.core.platform

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import dev.zacsweers.metro.Inject

private const val PREFERENCES_NAME = "mauth_settings"

@Inject
internal class AndroidSettingsFactory(private val context: Context) {

    fun create(): Settings =
        SharedPreferencesSettings(
            context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
        )
}
