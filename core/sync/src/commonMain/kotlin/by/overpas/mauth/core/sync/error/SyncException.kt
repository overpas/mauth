package by.overpas.mauth.core.sync.error

internal class SyncException(val error: SyncError) : Exception(error.name)
