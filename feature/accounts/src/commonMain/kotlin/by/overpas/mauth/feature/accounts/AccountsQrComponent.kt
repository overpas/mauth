package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.qrimage.PickedImage

interface AccountsQrComponent {

    fun onChooseImageClick()

    fun onImagePicked(image: PickedImage?)

    fun onImageProblemDismiss()

    fun onChooseAnotherImageClick()
}
