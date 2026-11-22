package by.overpas.mauth.core.sync.error

internal class SyncFailure(val error: SyncError) : Exception(error.name)
