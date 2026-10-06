package by.overpas.mauth.core.ui.test

import com.atiurin.ultron.allure.screenshot.AllureScreenshot
import com.atiurin.ultron.allure.step.step as allureStep

fun <T> step(
    description: String,
    block: () -> T,
): T =
    allureStep(description) {
        block().also {
            AllureScreenshot().takeAndAttach(description)
        }
    }
