package by.overpas.mauth.feature.sync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_warning
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdIcon
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.feature.sync.SyncAlert
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun SyncAlertLine(
    alert: SyncAlert,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
        verticalAlignment = Alignment.Top,
    ) {
        FlatbirdIcon(
            icon = DesignRes.drawable.ic_warning,
            tone = FlatbirdTone.Error,
        )
        FlatbirdText(
            text = alert.text(),
            modifier = Modifier.testTag(tag),
            tone = FlatbirdTone.Error,
        )
    }
}
