package by.overpas.mauth.core.google.error

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes

internal fun Throwable.mapPlayServicesFailure(): GoogleException =
    if (this is ApiException && statusCode == CommonStatusCodes.NETWORK_ERROR) {
        GoogleException.NoConnection()
    } else {
        GoogleException.NoAccess()
    }
