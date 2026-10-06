import XCTest

func step<T>(_ name: String, _ block: () throws -> T) rethrows -> T {
    try XCTContext.runActivity(named: name) { activity in
        let result = try block()
        let screenshot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        screenshot.name = name
        screenshot.lifetime = .keepAlways
        activity.add(screenshot)
        return result
    }
}
