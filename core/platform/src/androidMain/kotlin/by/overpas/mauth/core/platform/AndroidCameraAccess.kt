package by.overpas.mauth.core.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

internal const val CAMERA_ACCESS_PREFERENCES = "mauth_camera_access"
internal const val CAMERA_ASKED_KEY = "asked"

@Inject
@SingleIn(AppScope::class)
internal class AndroidCameraAccess(private val context: Context) : CameraAccess {

    private val preferences = context.getSharedPreferences(
        CAMERA_ACCESS_PREFERENCES,
        Context.MODE_PRIVATE,
    )

    override val isSupported: Boolean = true

    override fun status(): CameraAccessStatus =
        when {
            context.checkSelfPermission(
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED ->
                CameraAccessStatus.Granted

            preferences.getBoolean(CAMERA_ASKED_KEY, false) -> CameraAccessStatus.Denied

            else -> CameraAccessStatus.NotAsked
        }

    override fun markAsked() {
        preferences.edit().putBoolean(CAMERA_ASKED_KEY, true).apply()
    }

    override fun openSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
