package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.feature.add.importing.FakeCameraAccess
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnResumeHandlerTest {

    private val cameraAccess = FakeCameraAccess()
    private val scannerScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(step = Step.TransferScanner)),
            context = StandardTestDispatcher(),
        )
    private val stepsScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(step = Step.GoogleSteps)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnResumeHandler(cameraAccess)

    @Test
    fun `scanner closes when the camera access is off`() =
        with(scannerScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            val expected = listOf(Message.StepChanged(Step.GoogleSteps))

            sut.runWith(Intent.OnResume)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner stays open when the camera access is on`() =
        with(scannerScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Granted
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnResume)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `other screens stay open when the camera access is off`() =
        with(stepsScope) {
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnResume)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
