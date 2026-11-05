import CoreImage
import UIKit
import XCTest

enum QrImage {

    private static let moduleScale: CGFloat = 8
    private static let quietZone: CGFloat = 40

    static func write(content: String, named name: String) throws -> URL {
        let generator = try XCTUnwrap(CIFilter(name: "CIQRCodeGenerator"), "No QR code generator")
        generator.setValue(Data(content.utf8), forKey: "inputMessage")
        generator.setValue("M", forKey: "inputCorrectionLevel")
        let code = try XCTUnwrap(generator.outputImage, "The generator made no QR code")
            .transformed(by: CGAffineTransform(scaleX: moduleScale, y: moduleScale))
        let side = code.extent.width + quietZone * 2
        let canvas = CGRect(x: 0, y: 0, width: side, height: side)
        let placed = code.transformed(by: CGAffineTransform(translationX: quietZone, y: quietZone))
        let image = placed.composited(over: CIImage(color: .white).cropped(to: canvas))
        let cgImage = try XCTUnwrap(CIContext().createCGImage(image, from: canvas), "No bitmap for the QR code")
        let data = try XCTUnwrap(UIImage(cgImage: cgImage).pngData(), "No PNG for the QR code")
        let url = FileManager.default.temporaryDirectory.appendingPathComponent(name)
        try data.write(to: url)
        return url
    }
}
