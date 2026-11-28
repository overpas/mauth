package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.qrimage.QrImageReader
import kotlinx.coroutines.CompletableDeferred

class FakeQrImageReader(var result: QrImageReadResult = QrImageReadResult.NoCode) : QrImageReader {

    var gate: CompletableDeferred<Unit>? = null

    val readImages: List<PickedImage>
        field = mutableListOf()

    override suspend fun read(image: PickedImage): QrImageReadResult {
        readImages += image
        gate?.await()
        return result
    }
}
