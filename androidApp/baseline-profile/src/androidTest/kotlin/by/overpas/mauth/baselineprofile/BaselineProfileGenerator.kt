package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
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
        val arguments = InstrumentationRegistry.getArguments()
        val targetPackage = checkNotNull(arguments.getString("targetAppId")) {
            "The instrumentation arguments have no targetAppId"
        }
        baselineProfileRule.collect(
            packageName = targetPackage,
            includeInStartupProfile = true,
        ) {
            pressHome()
            startActivityAndWait()
            val accountsShown = device.wait(
                Until.hasObject(By.res(AccountsTags.ROOT_CONTAINER)),
                ACCOUNTS_TIMEOUT_MILLIS,
            )
            check(accountsShown) {
                "The screen shows no node with the resource id ${AccountsTags.ROOT_CONTAINER}"
            }
        }
    }
}
