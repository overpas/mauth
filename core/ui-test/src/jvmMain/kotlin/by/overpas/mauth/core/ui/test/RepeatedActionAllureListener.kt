package by.overpas.mauth.core.ui.test

import com.atiurin.ultron.core.common.Operation
import com.atiurin.ultron.core.common.OperationResult
import com.atiurin.ultron.exceptions.UltronAssertionBlockException
import com.atiurin.ultron.listeners.UltronLifecycleListener
import io.qameta.allure.Allure
import io.qameta.allure.model.StatusDetails

object RepeatedActionAllureListener : UltronLifecycleListener() {

    override fun afterSuccess(operationResult: OperationResult<Operation>) {
        if (operationResult.exceptions.any { it is UltronAssertionBlockException }) {
            Allure.getLifecycle().updateTestCase { testResult ->
                val statusDetails = testResult.statusDetails ?: StatusDetails()
                testResult.statusDetails = statusDetails.setFlaky(true)
            }
        }
    }
}
