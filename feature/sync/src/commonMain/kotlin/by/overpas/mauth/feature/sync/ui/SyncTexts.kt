package by.overpas.mauth.feature.sync.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_error_failed
import by.overpas.mauth.core.strings.sync_error_newer_version
import by.overpas.mauth.core.strings.sync_error_no_access
import by.overpas.mauth.core.strings.sync_error_no_connection
import by.overpas.mauth.core.strings.sync_error_storage_full
import by.overpas.mauth.core.strings.sync_notice_access_not_given
import by.overpas.mauth.core.strings.sync_notice_backup_deleted
import by.overpas.mauth.core.strings.sync_time_date_at
import by.overpas.mauth.core.strings.sync_time_today_at
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.SyncAlert
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SyncAlert.text(): String =
    when (this) {
        SyncAlert.AccessNotGiven -> stringResource(Res.string.sync_notice_access_not_given)
        SyncAlert.BackupDeleted -> stringResource(Res.string.sync_notice_backup_deleted)
        SyncAlert.NoConnection -> stringResource(Res.string.sync_error_no_connection)
        SyncAlert.NoAccess -> stringResource(Res.string.sync_error_no_access)
        SyncAlert.StorageFull -> stringResource(Res.string.sync_error_storage_full)
        SyncAlert.NewerVersion -> stringResource(Res.string.sync_error_newer_version)
        SyncAlert.Failed -> stringResource(Res.string.sync_error_failed)
    }

@Composable
internal fun LastSync.text(): String =
    when (this) {
        is LastSync.Recent -> HumanReadable.timeAgo(instant = time, baseInstant = now)
        is LastSync.Today -> stringResource(Res.string.sync_time_today_at, time)
        is LastSync.Date -> stringResource(Res.string.sync_time_date_at, date, time)
    }
