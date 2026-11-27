package by.overpas.mauth.e2e

import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.test.platform.app.InstrumentationRegistry
import by.overpas.mauth.MainActivity
import kotlin.time.Duration

object SystemNavigation {

    fun pressBack(activity: ComponentActivity) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            activity.onBackPressedDispatcher.onBackPressed()
        }
    }

    fun leaveAndOpenAgain(awayFor: Duration) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.startActivity(
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        Thread.sleep(awayFor.inWholeMilliseconds)
        context.startActivity(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
