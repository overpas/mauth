package by.overpas.mauth.core.sync

internal class SyncFailure(val error: SyncError) : Exception(error.name)
