package by.overpas.mauth.e2e

import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.test.platform.app.InstrumentationRegistry
import by.overpas.mauth.MainActivity
import java.util.concurrent.FutureTask
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val APP_STOP_POLL_INTERVAL = 100.milliseconds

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
        awaitAppStop()
        Thread.sleep(awayFor.inWholeMilliseconds)
        context.startActivity(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun awaitAppStop() {
        while (isAppStarted()) {
            Thread.sleep(APP_STOP_POLL_INTERVAL.inWholeMilliseconds)
        }
    }

    private fun isAppStarted(): Boolean {
        val state = FutureTask { ProcessLifecycleOwner.get().lifecycle.currentState }
        InstrumentationRegistry.getInstrumentation().runOnMainSync(state)
        return state.get().isAtLeast(Lifecycle.State.STARTED)
    }
}
