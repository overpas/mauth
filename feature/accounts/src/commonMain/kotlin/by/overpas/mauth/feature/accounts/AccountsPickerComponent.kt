package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.qrimage.PickedImage

interface AccountsPickerComponent {

    fun onChooseImageClick()

    fun onImagePicked(image: PickedImage?)

    fun onImageProblemDismiss()

    fun onChooseAnotherImageClick()
}
