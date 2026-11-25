package by.overpas.mauth.core.google.error

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes

internal fun Throwable.mapPlayServicesFailure(): GoogleException =
    if (this is ApiException) mapStatusCode(statusCode) else GoogleException.Unknown()

private fun mapStatusCode(statusCode: Int): GoogleException =
    when (statusCode) {
        CommonStatusCodes.NETWORK_ERROR,
        CommonStatusCodes.TIMEOUT,
        -> GoogleException.NoConnection()

        CommonStatusCodes.SIGN_IN_REQUIRED,
        CommonStatusCodes.INVALID_ACCOUNT,
        CommonStatusCodes.RESOLUTION_REQUIRED,
        CommonStatusCodes.CANCELED,
        -> GoogleException.NoAccess()

        else -> GoogleException.Unknown()
    }
