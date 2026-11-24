package by.overpas.mauth.feature.sync.ui.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.TextAction
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_error_backup_damaged
import by.overpas.mauth.core.strings.sync_error_failed
import by.overpas.mauth.core.strings.sync_error_newer_version
import by.overpas.mauth.core.strings.sync_error_no_access
import by.overpas.mauth.core.strings.sync_error_no_connection
import by.overpas.mauth.core.strings.sync_error_storage_full
import by.overpas.mauth.core.strings.sync_month_april_short
import by.overpas.mauth.core.strings.sync_month_august_short
import by.overpas.mauth.core.strings.sync_month_december_short
import by.overpas.mauth.core.strings.sync_month_february_short
import by.overpas.mauth.core.strings.sync_month_january_short
import by.overpas.mauth.core.strings.sync_month_july_short
import by.overpas.mauth.core.strings.sync_month_june_short
import by.overpas.mauth.core.strings.sync_month_march_short
import by.overpas.mauth.core.strings.sync_month_may_short
import by.overpas.mauth.core.strings.sync_month_november_short
import by.overpas.mauth.core.strings.sync_month_october_short
import by.overpas.mauth.core.strings.sync_month_september_short
import by.overpas.mauth.core.strings.sync_notice_access_not_given
import by.overpas.mauth.core.strings.sync_notice_backup_deleted
import by.overpas.mauth.core.strings.sync_notice_sign_in_failed
import by.overpas.mauth.core.strings.sync_sign_in_again_button
import by.overpas.mauth.core.strings.sync_status_last_good_sync
import by.overpas.mauth.core.strings.sync_status_last_sync
import by.overpas.mauth.core.strings.sync_status_not_synced
import by.overpas.mauth.core.strings.sync_time_date_at
import by.overpas.mauth.core.strings.sync_time_today_at
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.SyncErrorMessage
import by.overpas.mauth.feature.sync.SyncNotice
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncTags
import by.overpas.mauth.feature.sync.ui.SyncAlertLine
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val LAST_GOOD_SYNC_ERRORS = setOf(SyncErrorMessage.NoConnection, SyncErrorMessage.Failed)

private val hoursAndMinutes = LocalTime.Format {
    hour()
    char(':')
    minute()
}

@Composable
internal fun CardStatus(
    lastSync: LastSync?,
    modifier: Modifier = Modifier,
) {
    FlatbirdText(
        text = if (lastSync == null) {
            stringResource(Res.string.sync_status_not_synced)
        } else {
            stringResource(Res.string.sync_status_last_sync, lastSync.text())
        },
        modifier = modifier.testTag(GoogleDriveSyncTags.STATUS),
        tone = FlatbirdTone.Secondary,
    )
}

@Composable
internal fun CardError(
    error: SyncErrorMessage,
    lastSync: LastSync?,
    onSignInAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.space2),
    ) {
        SyncAlertLine(text = error.text(), tag = GoogleDriveSyncTags.ERROR)
        if (error in LAST_GOOD_SYNC_ERRORS && lastSync != null) {
            FlatbirdText(
                text = stringResource(Res.string.sync_status_last_good_sync, lastSync.text()),
                modifier = Modifier.testTag(GoogleDriveSyncTags.LAST_GOOD_SYNC),
                tone = FlatbirdTone.Secondary,
            )
        }
        if (error == SyncErrorMessage.NoAccess) {
            TextAction(
                text = stringResource(Res.string.sync_sign_in_again_button),
                onClick = onSignInAgainClick,
                modifier = Modifier.testTag(GoogleDriveSyncTags.SIGN_IN_AGAIN_BUTTON),
            )
        }
    }
}

@Composable
internal fun SyncNotice.text(): String =
    when (this) {
        SyncNotice.AccessNotGiven -> stringResource(Res.string.sync_notice_access_not_given)
        SyncNotice.SignInFailed -> stringResource(Res.string.sync_notice_sign_in_failed)
        SyncNotice.BackupDeleted -> stringResource(Res.string.sync_notice_backup_deleted)
    }

@Composable
private fun SyncErrorMessage.text(): String =
    when (this) {
        SyncErrorMessage.NoConnection -> stringResource(Res.string.sync_error_no_connection)
        SyncErrorMessage.NoAccess -> stringResource(Res.string.sync_error_no_access)
        SyncErrorMessage.StorageFull -> stringResource(Res.string.sync_error_storage_full)
        SyncErrorMessage.NewerVersion -> stringResource(Res.string.sync_error_newer_version)
        SyncErrorMessage.BackupDamaged -> stringResource(Res.string.sync_error_backup_damaged)
        SyncErrorMessage.Failed -> stringResource(Res.string.sync_error_failed)
    }

@Composable
private fun LastSync.text(): String =
    when (this) {
        is LastSync.Recent -> HumanReadable.timeAgo(instant = time, baseInstant = now)

        is LastSync.Today -> stringResource(
            Res.string.sync_time_today_at,
            time.format(hoursAndMinutes),
        )

        is LastSync.Earlier -> stringResource(
            Res.string.sync_time_date_at,
            dateTime.day,
            stringResource(dateTime.month.shortName()),
            dateTime.time.format(hoursAndMinutes),
        )
    }

private fun Month.shortName(): StringResource =
    when (this) {
        Month.JANUARY -> Res.string.sync_month_january_short
        Month.FEBRUARY -> Res.string.sync_month_february_short
        Month.MARCH -> Res.string.sync_month_march_short
        Month.APRIL -> Res.string.sync_month_april_short
        Month.MAY -> Res.string.sync_month_may_short
        Month.JUNE -> Res.string.sync_month_june_short
        Month.JULY -> Res.string.sync_month_july_short
        Month.AUGUST -> Res.string.sync_month_august_short
        Month.SEPTEMBER -> Res.string.sync_month_september_short
        Month.OCTOBER -> Res.string.sync_month_october_short
        Month.NOVEMBER -> Res.string.sync_month_november_short
        Month.DECEMBER -> Res.string.sync_month_december_short
    }
