package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import by.overpas.mauth.core.design.ui.EnumDropdownField
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha1_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha256_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha512_label
import by.overpas.mauth.core.strings.add_manual_type_hotp_label
import by.overpas.mauth.core.strings.add_manual_type_totp_label
import org.jetbrains.compose.resources.stringResource

val OtpType.text: String
    @Composable
    get() =
        when (this) {
            OtpType.HOTP -> stringResource(Res.string.add_manual_type_hotp_label)
            OtpType.TOTP -> stringResource(Res.string.add_manual_type_totp_label)
        }

val HashingAlgorithm.text: String
    @Composable
    get() =
        when (this) {
            HashingAlgorithm.SHA1 -> stringResource(Res.string.add_manual_hashing_algorithm_sha1_label)
            HashingAlgorithm.SHA256 -> stringResource(Res.string.add_manual_hashing_algorithm_sha256_label)
            HashingAlgorithm.SHA512 -> stringResource(Res.string.add_manual_hashing_algorithm_sha512_label)
        }

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun TypeField(
    selectedItem: OtpType = OtpType.TOTP,
    allItems: List<OtpType> = OtpType.entries,
    onSelectItem: (OtpType) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    EnumDropdownField(
        selectedItem = selectedItem,
        allItems = allItems,
        menuTag = Tags.TYPE_MENU,
        itemTag = Tags::typeMenuItem,
        toText = { it.text },
        onSelectItem = onSelectItem,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun HashingAlgorithmField(
    selectedItem: HashingAlgorithm = HashingAlgorithm.SHA1,
    allItems: List<HashingAlgorithm> = HashingAlgorithm.entries,
    onSelectItem: (HashingAlgorithm) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    EnumDropdownField(
        selectedItem = selectedItem,
        allItems = allItems,
        menuTag = Tags.HASHING_ALGORITHM_MENU,
        itemTag = Tags::hashingAlgorithmMenuItem,
        toText = { it.text },
        onSelectItem = onSelectItem,
        modifier = modifier,
    )
}
