# core:qr-image

Holds the choice of one image and the reading of QR codes in a still image: the
`rememberQrImagePicker` launcher, which opens the system picker for one image, and the
`QrImageReader` service, which reads the texts of all QR codes in a picked image.

Android uses the Photo Picker, `BitmapFactory` and the ZXing core decoder. iOS uses
`PHPickerViewController`, Vision and the Core Image `CIDetector` as a fallback. Desktop uses the
FileKit open-file dialog, Skia and ZXing. The image stays in memory: the module keeps, copies and sends nothing, and it decides nothing about the
texts that it reads.
