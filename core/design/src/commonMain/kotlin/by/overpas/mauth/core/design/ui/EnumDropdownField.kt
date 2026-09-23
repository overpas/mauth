package by.overpas.mauth.core.design.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> EnumDropdownField(
    selectedItem: T,
    allItems: List<T>,
    fieldTag: String,
    menuTag: String,
    itemTag: (T) -> String,
    modifier: Modifier = Modifier,
    toText: @Composable (T) -> String = { it.toString() },
    onSelectItem: (T) -> Unit = {},
) {
    var isExpanded by remember { mutableStateOf(false) }
    val iconRotation by animateFloatAsState(if (isExpanded) 180f else 0f)
    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { isExpanded = it },
        modifier = modifier,
    ) {
        TextField(
            value = toText(selectedItem),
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
                .fillMaxWidth()
                .testTag(fieldTag),
        )
        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            modifier = Modifier
                .testTag(menuTag)
                .semantics {
                    if (isExpanded) {
                        collapse {
                            isExpanded = false
                            true
                        }
                    } else {
                        expand {
                            isExpanded = true
                            true
                        }
                    }
                },
        ) {
            allItems.forEach { otpType ->
                DropdownMenuItem(
                    onClick = {
                        onSelectItem(otpType)
                        isExpanded = false
                    },
                    text = {
                        Text(toText(otpType))
                    },
                    modifier = Modifier.testTag(itemTag(otpType)),
                )
            }
        }
    }
}
