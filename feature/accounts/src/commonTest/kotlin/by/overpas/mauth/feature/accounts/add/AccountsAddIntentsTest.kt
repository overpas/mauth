package by.overpas.mauth.feature.accounts.add

import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountsAddIntentsTest {

    private val sentIntents = mutableListOf<Intent>()
    private val sut = AccountsAddIntents(send = { intent -> sentIntents += intent })

    @Test
    fun `onNewAccountClick sends OnAddButtonClick`() {
        val expected = listOf<Intent>(Intent.OnAddButtonClick)

        sut.onNewAccountClick()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onNewAccountMenuDismiss sends OnAddMenuDismiss`() {
        val expected = listOf<Intent>(Intent.OnAddMenuDismiss)

        sut.onNewAccountMenuDismiss()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onScanClick sends OnScanClick`() {
        val expected = listOf<Intent>(Intent.OnScanClick)

        sut.onScanClick()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onEnterManuallyClick sends OnEnterManuallyClick`() {
        val expected = listOf<Intent>(Intent.OnEnterManuallyClick)

        sut.onEnterManuallyClick()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onCameraSheetDismiss sends OnCameraSheetDismiss`() {
        val expected = listOf<Intent>(Intent.OnCameraSheetDismiss)

        sut.onCameraSheetDismiss()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onUseCameraClick sends OnUseCameraClick`() {
        val expected = listOf<Intent>(Intent.OnUseCameraClick)

        sut.onUseCameraClick()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onCameraAccessResult sends OnCameraAccessResult`() {
        val expected = listOf<Intent>(Intent.OnCameraAccessResult(isGranted = true))

        sut.onCameraAccessResult(isGranted = true)
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }

    @Test
    fun `onOpenSettingsClick sends OnOpenSettingsClick`() {
        val expected = listOf<Intent>(Intent.OnOpenSettingsClick)

        sut.onOpenSettingsClick()
        val actual = sentIntents.toList()

        assertEquals(expected, actual)
    }
}
