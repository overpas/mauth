package by.overpas.mauth.feature.add.importing.ui.pick

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_lock
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.NoteBox
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_pick_close_description
import by.overpas.mauth.core.strings.import_pick_intro
import by.overpas.mauth.core.strings.import_pick_note
import by.overpas.mauth.core.strings.import_pick_title
import by.overpas.mauth.feature.add.importing.ui.ImportCloseTopBar
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun ImportPickContent(
    onCloseClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onScanQrClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        ImportCloseTopBar(
            title = stringResource(Res.string.import_pick_title),
            closeDescription = stringResource(Res.string.import_pick_close_description),
            onCloseClick = onCloseClick,
            closeTag = ImportTags.PICK_CLOSE_BUTTON,
            titleTag = ImportTags.PICK_TITLE,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space8)
                .testTag(ImportTags.PICK_ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space6),
        ) {
            FlatbirdText(
                text = stringResource(Res.string.import_pick_intro),
                modifier = Modifier.padding(top = Dimens.space2),
                tone = FlatbirdTone.Secondary,
            )
            ImportSourceSection(onGoogleClick = onGoogleClick)
            OtherAppSection(
                onScanQrClick = onScanQrClick,
                onEnterManuallyClick = onEnterManuallyClick,
            )
            Spacer(modifier = Modifier.weight(1f))
            NoteBox(
                icon = DesignRes.drawable.ic_lock,
                text = stringResource(Res.string.import_pick_note),
                textTag = ImportTags.PICK_NOTE,
            )
        }
    }
}
