package by.overpas.mauth.feature.add.importing.ui.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_arrow_right
import by.overpas.mauth.core.design.ic_camera
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Banner
import by.overpas.mauth.core.design.ui.BannerTone
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdIcon
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.FlatbirdTopBar
import by.overpas.mauth.core.design.ui.IllustrationPanel
import by.overpas.mauth.core.design.ui.NumberedStep
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_notice_info_description
import by.overpas.mauth.core.strings.import_steps_back_description
import by.overpas.mauth.core.strings.import_steps_heading
import by.overpas.mauth.core.strings.import_steps_intro
import by.overpas.mauth.core.strings.import_steps_note_message
import by.overpas.mauth.core.strings.import_steps_note_title
import by.overpas.mauth.core.strings.import_steps_scan_label
import by.overpas.mauth.core.strings.import_steps_step_1
import by.overpas.mauth.core.strings.import_steps_step_2
import by.overpas.mauth.core.strings.import_steps_step_3
import by.overpas.mauth.core.strings.import_steps_step_4
import by.overpas.mauth.core.strings.import_steps_title
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun ImportStepsContent(
    onBackClick: () -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdTopBar(
            title = stringResource(Res.string.import_steps_title),
            backDescription = stringResource(Res.string.import_steps_back_description),
            onBackClick = onBackClick,
            backTag = ImportTags.STEPS_BACK_BUTTON,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space6)
                .testTag(ImportTags.STEPS_ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space5),
        ) {
            IllustrationPanel(modifier = Modifier.padding(top = Dimens.space2)) {
                FlatbirdIcon(icon = DesignRes.drawable.ic_qr_code, size = Dimens.iconLarge)
                FlatbirdIcon(icon = DesignRes.drawable.ic_arrow_right, size = Dimens.iconLarge)
                FlatbirdIcon(icon = DesignRes.drawable.ic_camera, size = Dimens.iconLarge)
            }
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.space1)) {
                FlatbirdText(
                    text = stringResource(Res.string.import_steps_heading),
                    style = FlatbirdTheme.typography.title3,
                )
                FlatbirdText(
                    text = stringResource(Res.string.import_steps_intro),
                    style = FlatbirdTheme.typography.bodySmall,
                    tone = FlatbirdTone.Secondary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.space3)) {
                NumberedStep(number = 1, text = stringResource(Res.string.import_steps_step_1))
                NumberedStep(number = 2, text = stringResource(Res.string.import_steps_step_2))
                NumberedStep(number = 3, text = stringResource(Res.string.import_steps_step_3))
                NumberedStep(number = 4, text = stringResource(Res.string.import_steps_step_4))
            }
            Banner(
                title = stringResource(Res.string.import_steps_note_title),
                message = stringResource(Res.string.import_steps_note_message),
                tone = BannerTone.Info,
                toneDescription = stringResource(Res.string.import_notice_info_description),
                textTag = ImportTags.STEPS_NOTE,
            )
        }
        BottomActionBar {
            FlatbirdButton(
                text = stringResource(Res.string.import_steps_scan_label),
                onClick = onScanClick,
                modifier = Modifier.testTag(ImportTags.STEPS_SCAN_BUTTON),
                icon = DesignRes.drawable.ic_qr_code,
            )
        }
    }
}
