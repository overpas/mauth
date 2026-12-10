package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import by.overpas.mauth.feature.accounts.ui.AccountsTags

private const val ACCOUNTS_TIMEOUT_MILLIS = 15_000L

object MauthStartup {

    val packageName: String = checkNotNull(
        InstrumentationRegistry.getArguments().getString("androidx.benchmark.targetPackageName"),
    ) {
        "The instrumentation arguments have no androidx.benchmark.targetPackageName"
    }

    fun MacrobenchmarkScope.startAndWaitForAccounts() {
        pressHome()
        startActivityAndWait()
        check(
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
                .wait(
                    Until.hasObject(By.res(AccountsTags.ROOT_CONTAINER)),
                    ACCOUNTS_TIMEOUT_MILLIS,
                ),
        ) {
            "The accounts screen did not appear"
        }
    }
}
