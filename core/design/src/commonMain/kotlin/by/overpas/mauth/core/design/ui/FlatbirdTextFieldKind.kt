package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.TABULAR_NUMBERS

sealed interface FlatbirdTextFieldKind {

    val height: Dp
        get() = Dimens.controlLarge

    val lines: Int
        get() = 1

    val verticalPadding: Dp
        get() = 0.dp

    val alignment: Alignment
        get() = Alignment.CenterStart

    val visualTransformation: VisualTransformation
        get() = VisualTransformation.None

    val fontFeatureSettings: String?
        get() = null

    fun keyboardOptions(imeAction: ImeAction): KeyboardOptions

    data object Plain : FlatbirdTextFieldKind {

        override fun keyboardOptions(imeAction: ImeAction): KeyboardOptions =
            KeyboardOptions(imeAction = imeAction)
    }

    data class Secret(val isRevealed: Boolean) : FlatbirdTextFieldKind {

        override val visualTransformation: VisualTransformation
            get() = if (isRevealed) VisualTransformation.None else PasswordVisualTransformation()

        override fun keyboardOptions(imeAction: ImeAction): KeyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
            )
    }

    data object Number : FlatbirdTextFieldKind {

        override val fontFeatureSettings: String
            get() = TABULAR_NUMBERS

        override fun keyboardOptions(imeAction: ImeAction): KeyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction)
    }

    data class Multiline(override val lines: Int = DEFAULT_LINES) : FlatbirdTextFieldKind {

        override val height: Dp
            get() = Dimens.multilineField

        override val verticalPadding: Dp
            get() = Dimens.space3

        override val alignment: Alignment
            get() = Alignment.TopStart

        override fun keyboardOptions(imeAction: ImeAction): KeyboardOptions =
            KeyboardOptions(imeAction = ImeAction.Default)

        private companion object {

            const val DEFAULT_LINES = 3
        }
    }
}
