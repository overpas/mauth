package by.overpas.mauth.core.google.error

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import kotlin.test.Test
import kotlin.test.assertIs

internal class PlayServicesFailureMapperTest {

    @Test
    fun aNetworkErrorIsNoConnection() {
        val sut = ApiException(Status(CommonStatusCodes.NETWORK_ERROR))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.NoConnection>(actual)
    }

    @Test
    fun aTimeoutIsNoConnection() {
        val sut = ApiException(Status(CommonStatusCodes.TIMEOUT))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.NoConnection>(actual)
    }

    @Test
    fun aRequiredSignInIsNoAccess() {
        val sut = ApiException(Status(CommonStatusCodes.SIGN_IN_REQUIRED))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.NoAccess>(actual)
    }

    @Test
    fun anInvalidAccountIsNoAccess() {
        val sut = ApiException(Status(CommonStatusCodes.INVALID_ACCOUNT))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.NoAccess>(actual)
    }

    @Test
    fun aRequiredConsentIsNoAccess() {
        val sut = ApiException(Status(CommonStatusCodes.RESOLUTION_REQUIRED))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.NoAccess>(actual)
    }

    @Test
    fun aCancelledRequestIsNoAccess() {
        val sut = ApiException(Status(CommonStatusCodes.CANCELED))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.NoAccess>(actual)
    }

    @Test
    fun anInternalErrorIsAnUnknownFailure() {
        val sut = ApiException(Status(CommonStatusCodes.INTERNAL_ERROR))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.Unknown>(actual)
    }

    @Test
    fun aWrongAppSetupIsAnUnknownFailure() {
        val sut = ApiException(Status(CommonStatusCodes.DEVELOPER_ERROR))

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.Unknown>(actual)
    }

    @Test
    fun aFailureThatIsNotFromPlayServicesIsAnUnknownFailure() {
        val sut = IllegalStateException("broken")

        val actual = sut.mapPlayServicesFailure()

        assertIs<GoogleException.Unknown>(actual)
    }
}
