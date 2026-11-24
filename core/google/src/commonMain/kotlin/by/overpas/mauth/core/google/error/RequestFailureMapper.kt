package by.overpas.mauth.core.google.error

import by.overpas.mauth.core.network.NetworkException

private const val UNAUTHORIZED = 401
private const val FORBIDDEN = 403
private const val NOT_FOUND = 404
private const val QUOTA_EXCEEDED_REASON = "storageQuotaExceeded"

internal fun Throwable.mapRequestFailure(): GoogleException =
    when (this) {
        is GoogleException -> this

        is NetworkException.NoConnection,
        is NetworkException.Timeout,
        -> GoogleException.NoConnection()

        is NetworkException.Http -> when (status) {
            UNAUTHORIZED -> GoogleException.NoAccess()

            FORBIDDEN -> if (QUOTA_EXCEEDED_REASON in
                body
            ) {
                GoogleException.StorageFull()
            } else {
                GoogleException.NoAccess()
            }

            NOT_FOUND -> GoogleException.NotFound()

            else -> GoogleException.Unknown()
        }

        else -> GoogleException.Unknown()
    }

internal fun <T> Result<T>.mapRequestFailure(): Result<T> =
    exceptionOrNull()?.let { Result.failure(it.mapRequestFailure()) } ?: this
