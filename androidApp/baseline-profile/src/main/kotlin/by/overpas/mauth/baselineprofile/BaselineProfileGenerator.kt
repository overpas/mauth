package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import by.overpas.mauth.baselineprofile.MauthStartup.startAndWaitForAccounts
import org.junit.Rule
import org.junit.Test

class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() {
        baselineProfileRule.collect(
            packageName = MauthStartup.packageName,
            includeInStartupProfile = true,
        ) {
            startAndWaitForAccounts()
        }
    }
}
