package by.overpas.mauth.core.ui.test

import com.atiurin.ultron.core.compose.config.UltronComposeConfig

fun configureCompose(operationTimeoutMillis: Long = UI_TEST_TIMEOUT_MILLIS) {
    UltronComposeConfig.applyRecommended()
    UltronComposeConfig.params.operationTimeoutMs = operationTimeoutMillis
}
