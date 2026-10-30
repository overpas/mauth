package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.qrimage.QrImageReader

class FakeQrImageReader(var result: QrImageReadResult = QrImageReadResult.NoCode) : QrImageReader {

    val readImages: List<PickedImage>
        field = mutableListOf()

    override suspend fun read(image: PickedImage): QrImageReadResult {
        readImages += image
        return result
    }
}
