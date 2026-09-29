import XCTest

func step<T>(_ name: String, _ block: () throws -> T) rethrows -> T {
    try XCTContext.runActivity(named: name) { _ in try block() }
}
