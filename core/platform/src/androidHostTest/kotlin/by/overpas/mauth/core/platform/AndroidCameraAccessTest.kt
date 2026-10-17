package by.overpas.mauth.core.platform

import android.Manifest
import android.app.Application
import android.net.Uri
import android.provider.Settings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidCameraAccessTest {

    private val application: Application = RuntimeEnvironment.getApplication()
    private val sut = AndroidCameraAccess(application)

    @Test
    fun cameraAccessIsSupported() {
        val isSupported = sut.isSupported

        assertTrue(isSupported)
    }

    @Test
    fun statusIsNotAskedBeforeTheUserIsAsked() {
        shadowOf(application).denyPermissions(Manifest.permission.CAMERA)

        val actual = sut.status()

        assertEquals(CameraAccessStatus.NotAsked, actual)
    }

    @Test
    fun statusIsDeniedAfterTheUserIsAskedAndDenies() {
        shadowOf(application).denyPermissions(Manifest.permission.CAMERA)
        sut.markAsked()

        val actual = sut.status()

        assertEquals(CameraAccessStatus.Denied, actual)
    }

    @Test
    fun statusIsGrantedWhenThePermissionIsGranted() {
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)

        val actual = sut.status()

        assertEquals(CameraAccessStatus.Granted, actual)
    }

    @Test
    fun statusIsGrantedEvenWhenAskedBefore() {
        sut.markAsked()
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)

        val actual = sut.status()

        assertEquals(CameraAccessStatus.Granted, actual)
    }

    @Test
    fun askedFlagIsKeptByAnotherInstance() {
        shadowOf(application).denyPermissions(Manifest.permission.CAMERA)
        AndroidCameraAccess(application).markAsked()

        val actual = sut.status()

        assertEquals(CameraAccessStatus.Denied, actual)
    }

    @Test
    fun settingsOpenTheAppDetailsAction() {
        val shadow = shadowOf(application)

        sut.openSettings()
        val actual = shadow.nextStartedActivity.action

        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, actual)
    }

    @Test
    fun settingsOpenThePageOfThisApp() {
        val shadow = shadowOf(application)
        val expected = Uri.fromParts("package", application.packageName, null)

        sut.openSettings()
        val actual = shadow.nextStartedActivity.data

        assertEquals(expected, actual)
    }
}
