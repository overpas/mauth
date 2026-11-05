package by.overpas.mauth.core.qrimage

interface QrImageReader {

    suspend fun read(image: PickedImage): QrImageReadResult
}
