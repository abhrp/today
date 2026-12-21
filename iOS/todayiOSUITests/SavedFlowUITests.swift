import XCTest

/// End-to-end against the live API: feed, article, saving, the Saved tab and Undo.
/// Set TEST_RUNNER_SCREENSHOT_DIR when running xcodebuild to also write screenshots there.
final class SavedFlowUITests: XCTestCase {
	private let app = XCUIApplication()
	private let timeout: TimeInterval = 30

	override func setUp() {
		continueAfterFailure = false
		app.launch()
	}

	func testSaveFromArticleThenRemoveAndUndoInSaved() throws {
		let firstStory = app.buttons.matching(identifier: "feed.row").firstMatch
		XCTAssertTrue(firstStory.waitForExistence(timeout: timeout), "feed did not load")
		snapshot("01-feed")

		firstStory.tap()
		let toggle = app.buttons["article.saveToggle"]
		XCTAssertTrue(toggle.waitForExistence(timeout: timeout), "article did not load")
		if toggle.label == "Remove from Saved" { toggle.tap() } // left over from an earlier run
		XCTAssertTrue(waitForLabel(toggle, "Save article"))

		toggle.tap()
		XCTAssertTrue(waitForLabel(toggle, "Remove from Saved"))
		snapshot("02-article-saved")

		app.navigationBars.buttons.firstMatch.tap()
		app.tabBars.buttons["Saved"].tap()
		let rows = app.buttons.matching(identifier: "saved.row")
		XCTAssertTrue(rows.firstMatch.waitForExistence(timeout: timeout), "saved list is empty")
		let count = rows.count
		snapshot("03-saved")

		app.buttons.matching(identifier: "saved.remove").firstMatch.tap()
		let undo = app.buttons["saved.undo"]
		XCTAssertTrue(undo.waitForExistence(timeout: 5), "no undo offered")
		XCTAssertTrue(waitFor { rows.count == count - 1 })
		snapshot("04-undo")

		undo.tap()
		XCTAssertTrue(waitFor { rows.count == count }, "undo did not restore the article")

		rows.firstMatch.tap()
		let savedToggle = app.buttons["article.saveToggle"]
		XCTAssertTrue(savedToggle.waitForExistence(timeout: timeout))
		XCTAssertTrue(waitForLabel(savedToggle, "Remove from Saved"))
		snapshot("05-saved-article")
	}

	func testTabsSwitchAndComingSoonTabsShowPlaceholder() {
		XCTAssertTrue(app.tabBars.buttons["Home"].waitForExistence(timeout: timeout))
		app.tabBars.buttons["Search"].tap()
		XCTAssertTrue(app.staticTexts["Coming soon"].waitForExistence(timeout: 5))
		app.tabBars.buttons["Account"].tap()
		XCTAssertTrue(app.staticTexts["Coming soon"].waitForExistence(timeout: 5))
	}

	// MARK: Helpers

	private func waitForLabel(_ element: XCUIElement, _ label: String) -> Bool {
		waitFor { element.label == label }
	}

	private func waitFor(_ condition: @escaping () -> Bool, seconds: TimeInterval = 10) -> Bool {
		let predicate = NSPredicate { _, _ in condition() }
		return XCTWaiter().wait(for: [XCTNSPredicateExpectation(predicate: predicate, object: nil)], timeout: seconds) == .completed
	}

	private func snapshot(_ name: String) {
		let screenshot = app.screenshot()
		let attachment = XCTAttachment(screenshot: screenshot)
		attachment.name = name
		attachment.lifetime = .keepAlways
		add(attachment)
		if let dir = ProcessInfo.processInfo.environment["SCREENSHOT_DIR"] {
			try? screenshot.pngRepresentation.write(to: URL(fileURLWithPath: dir).appendingPathComponent("ios-\(name).png"))
		}
	}
}
