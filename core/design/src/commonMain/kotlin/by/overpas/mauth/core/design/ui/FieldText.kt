package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class FieldText(initialText: String) {

    private var sentTexts by mutableStateOf(emptyList<String>())

    var text by mutableStateOf(initialText)
        private set

    fun onInput(input: String) {
        text = input
        sentTexts = sentTexts + input
    }

    fun onValue(value: String) {
        val sentIndex = sentTexts.indexOf(value)
        if (sentIndex == -1) {
            text = value
            sentTexts = emptyList()
        } else {
            sentTexts = sentTexts.drop(sentIndex + 1)
        }
    }
}
