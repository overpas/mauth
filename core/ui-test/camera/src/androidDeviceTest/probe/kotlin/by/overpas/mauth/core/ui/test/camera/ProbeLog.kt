package by.overpas.mauth.core.ui.test.camera

import android.util.Log

private const val TAG = "CameraProbe"

internal object ProbeLog {

    fun info(message: String) {
        if (Log.isLoggable(TAG, Log.INFO)) {
            Log.i(TAG, message)
        }
    }
}
