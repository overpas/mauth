package by.overpas.mauth.feature.sync

enum class SyncProblem {

    NoConnection,
    NoAccess,
    StorageFull,
    NewerVersion,
    BackupDamaged,
    Failed,
}
