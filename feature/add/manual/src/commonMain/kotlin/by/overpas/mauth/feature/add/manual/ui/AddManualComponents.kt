package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import by.overpas.mauth.core.otp.OtpType

val OtpType.text: String
    @ReadOnlyComposable
    get() =
        when (this) {
            // TODO: string res
            OtpType.HOTP -> "HOTP"
            OtpType.TOTP -> "TOTP"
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
    var expanded by remember { mutableStateOf(false) }
    val iconRotation by animateFloatAsState(if (expanded) 180f else 0f)
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        TextField(
            value = selectedItem.text,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                Text(
                    text = "▼",
                    modifier = Modifier.graphicsLayer {
                        rotationZ = iconRotation
                    },
                )
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .testTag(Tags.TYPE_MENU)
                .semantics {
                    if (expanded) {
                        collapse {
                            expanded = false
                            true
                        }
                    } else {
                        expand {
                            expanded = true
                            true
                        }
                    }
                },
        ) {
            allItems.forEach { otpType ->
                DropdownMenuItem(
                    onClick = {
                        onSelectItem(otpType)
                        expanded = false
                    },
                    text = {
                        Text(otpType.text)
                    },
                    modifier = Modifier.testTag(Tags.typeMenuItem(otpType)),
                )
            }
        }
    }
}
