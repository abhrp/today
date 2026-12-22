import XCTest

/// End-to-end against the live API: feed, article, saving, the Saved tab and Undo.
/// Set TEST_RUNNER_SCREENSHOT_DIR when running xcodebuild to also write screenshots there.
final class SavedFlowUITests: XCTestCase {
	private let app = XCUIApplication()
	private let timeout: TimeInterval = 30

	override func setUp() {
		continueAfterFailure = false
		// Overrides the stored screens for this launch, so each test starts on the feed.
		app.launchArguments = ["-openScreens", "none"]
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

		app.buttons["Navigate up"].tap()
		tab("Saved").tap()
		let rows = app.buttons.matching(identifier: "saved.row")
		XCTAssertTrue(rows.firstMatch.waitForExistence(timeout: timeout), "saved list is empty")
		let count = rows.count
		snapshot("03-saved")

		app.buttons.matching(identifier: "saved.remove").firstMatch.tap()
		let undo = app.buttons["Undo"]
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
		XCTAssertTrue(tab("Home").waitForExistence(timeout: timeout))
		tab("Search").tap()
		XCTAssertTrue(app.staticTexts["Coming soon"].waitForExistence(timeout: 5))
		tab("Account").tap()
		XCTAssertTrue(app.staticTexts["Coming soon"].waitForExistence(timeout: 5))
	}

	func testReselectingTheTabClosesTheArticle() {
		openFirstStory()
		tab("Home").tap()
		XCTAssertTrue(app.buttons.matching(identifier: "feed.row").firstMatch.waitForExistence(timeout: 5))
		XCTAssertFalse(app.buttons["article.saveToggle"].exists)
	}

	func testOpenArticleComesBackAfterTheAppIsEnded() {
		openFirstStory()
		app.terminate()
		app.launchArguments = []
		app.launch()
		XCTAssertTrue(app.buttons["article.saveToggle"].waitForExistence(timeout: timeout), "article was not reopened")
		app.buttons["Navigate up"].tap()
		XCTAssertTrue(app.buttons.matching(identifier: "feed.row").firstMatch.waitForExistence(timeout: timeout))
	}

	func testBrowserShowsThePageAndSwipingFromTheEdgeClosesIt() {
		app.terminate()
		// Starts on a browser page, as if it had been left open. Quoted: arguments are property lists.
		let screens = #"{"tab":"HOME","opened":[{"browser":{"url":"https://www.theguardian.com/uk"}}]}"#
		app.launchArguments = ["-openScreens", "\"" + screens.replacingOccurrences(of: "\"", with: "\\\"") + "\""]
		app.launch()

		XCTAssertTrue(app.webViews.firstMatch.waitForExistence(timeout: timeout), "no web page")
		XCTAssertTrue(app.webViews.links.firstMatch.waitForExistence(timeout: timeout), "page did not load")
		XCTAssertTrue(app.buttons["Open in browser"].exists)
		XCTAssertFalse(app.buttons["Back"].isEnabled)
		snapshot("06-browser")

		let edge = app.coordinate(withNormalizedOffset: CGVector(dx: 0, dy: 0.5))
		edge.press(forDuration: 0.05, thenDragTo: app.coordinate(withNormalizedOffset: CGVector(dx: 0.9, dy: 0.5)))
		XCTAssertTrue(app.buttons.matching(identifier: "feed.row").firstMatch.waitForExistence(timeout: timeout))
		XCTAssertFalse(app.webViews.firstMatch.exists)
	}

	// MARK: Helpers

	private func openFirstStory() {
		let firstStory = app.buttons.matching(identifier: "feed.row").firstMatch
		XCTAssertTrue(firstStory.waitForExistence(timeout: timeout), "feed did not load")
		firstStory.tap()
		XCTAssertTrue(app.buttons["article.saveToggle"].waitForExistence(timeout: timeout), "article did not load")
	}

	private func tab(_ label: String) -> XCUIElement {
		app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", label)).firstMatch
	}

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
