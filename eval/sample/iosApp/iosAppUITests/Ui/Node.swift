import XCTest

struct Node {

    private static let timeoutSeconds: TimeInterval = 10

    private let identifier: String

    private var element: XCUIElement {
        XCUIApplication().descendants(matching: .any).matching(identifier: identifier).firstMatch
    }

    init(_ identifier: String) {
        self.identifier = identifier
    }

    @discardableResult
    func click() -> Node {
        awaitHittable().tap()
        return self
    }

    @discardableResult
    func typeText(_ text: String) -> Node {
        awaitHittable().tap()
        XCUIApplication().typeText(text)
        return self
    }

    @discardableResult
    func replaceText(_ text: String) -> Node {
        let field = awaitHittable()
        field.tap()
        let current = field.value as? String ?? ""
        XCUIApplication().typeText(String(repeating: XCUIKeyboardKey.delete.rawValue, count: current.count))
        XCUIApplication().typeText(text)
        return self
    }

    @discardableResult
    func assertIsDisplayed() -> Node {
        awaitHittable()
        return self
    }

    @discardableResult
    func assertTextIsNotEmpty() -> Node {
        awaitMatching(NSPredicate(format: "label.length > 0"), "never showed a non-empty text")
        return self
    }

    @discardableResult
    private func awaitHittable() -> XCUIElement {
        awaitMatching(NSPredicate(format: "hittable == true"), "never became hittable")
        return element
    }

    private func awaitMatching(_ predicate: NSPredicate, _ failure: String) {
        let expectation = XCTNSPredicateExpectation(predicate: predicate, object: element)
        XCTAssertEqual(
            XCTWaiter().wait(for: [expectation], timeout: Node.timeoutSeconds),
            .completed,
            "Node with identifier \(identifier) \(failure)"
        )
    }
}
