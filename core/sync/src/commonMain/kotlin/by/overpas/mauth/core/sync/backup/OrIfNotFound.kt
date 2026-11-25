package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.google.error.GoogleException

internal fun <T> Result<T>.orIfNotFound(value: T): Result<T> =
    if (exceptionOrNull() is GoogleException.NotFound) Result.success(value) else this
