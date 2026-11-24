package by.overpas.mauth.core.sync.error

enum class SyncError {

    NoConnection,
    NoAccess,
    StorageFull,
    NewerVersion,
    BackupDamaged,
    BackupDeleted,
    Conflict,
    Unknown,
}
