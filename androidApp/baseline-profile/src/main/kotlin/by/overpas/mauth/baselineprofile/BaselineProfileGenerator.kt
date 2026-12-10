package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import org.junit.Rule
import org.junit.Test

private const val ACCOUNTS_TIMEOUT_MILLIS = 15_000L

class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() {
        val targetPackage = checkNotNull(
            InstrumentationRegistry.getArguments().getString("targetAppId"),
        ) {
            "The instrumentation arguments have no targetAppId"
        }

        baselineProfileRule.collect(
            packageName = targetPackage,
            includeInStartupProfile = true,
        ) {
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
}
