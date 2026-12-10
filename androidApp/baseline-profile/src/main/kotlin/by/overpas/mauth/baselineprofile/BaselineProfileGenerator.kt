package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.platform.app.InstrumentationRegistry
import by.overpas.mauth.smoke.AccountsPage
import org.junit.Rule
import org.junit.Test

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
            AccountsPage.assertRootContainerIsDisplayed()
        }
    }
}
