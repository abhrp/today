import CoreLocation
import XCTest

/// End-to-end against the live API: feed, article, saving, search, local news and settings.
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

	func testSearchFindsArticles() {
		tab("Search").tap()
		let field = app.descendants(matching: .any)["search.field"].firstMatch
		XCTAssertTrue(field.waitForExistence(timeout: timeout), "no search field")
		field.tap()
		field.typeText("climate\n")
		XCTAssertTrue(app.buttons.matching(identifier: "feed.row").firstMatch.waitForExistence(timeout: timeout), "no results")
		snapshot("06-search")
	}

	func testLocalNewsIsShownWhileTurnedOnInSettings() {
		XCUIDevice.shared.location = XCUILocation(location: CLLocation(latitude: 52.52, longitude: 13.405))
		app.resetAuthorizationStatus(for: .location) // Ends the app.
		app.launch()

		tab("Settings").tap()
		let localNews = app.descendants(matching: .any)["settings.localNews"].firstMatch
		XCTAssertTrue(localNews.waitForExistence(timeout: timeout), "no settings")
		// Left on by an earlier run, but no longer allowed.
		if app.buttons["Open system settings"].waitForExistence(timeout: 2) { localNews.tap() }
		snapshot("07-settings")
		localNews.tap()
		let allow = XCUIApplication(bundleIdentifier: "com.apple.springboard").buttons["Allow While Using App"]
		XCTAssertTrue(allow.waitForExistence(timeout: 10), "no location prompt")
		allow.tap()

		// Berlin has no topic of its own, so the server answers with the country's.
		tab("Home").tap()
		XCTAssertTrue(element("News for Germany").waitForExistence(timeout: timeout), "no local news")
		snapshot("08-local-news")
		app.buttons["See all"].tap()
		XCTAssertTrue(app.buttons.matching(identifier: "feed.row").firstMatch.waitForExistence(timeout: timeout))
		XCTAssertTrue(element("News for Germany").waitForExistence(timeout: 5))
		snapshot("09-local-news-all")

		tab("Settings").tap()
		XCTAssertTrue(localNews.waitForExistence(timeout: 5))
		localNews.tap()
		tab("Home").tap()
		app.buttons["Navigate up"].tap()
		XCTAssertTrue(app.buttons["Most viewed"].waitForExistence(timeout: timeout))
		XCTAssertFalse(element("News for Germany").exists)
	}

	func testReselectingTheTabClosesTheArticle() {
		openFirstStory()
		// Another tab and back: the article is still open and Home is the selected tab.
		tab("Saved").tap()
		XCTAssertTrue(waitFor { !self.app.buttons["Navigate up"].exists })
		tab("Home").tap()
		XCTAssertTrue(app.buttons["article.saveToggle"].waitForExistence(timeout: 5))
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
		snapshot("10-browser")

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

	private func tab(_ label: String) -> XCUIElement { element(label) }

	/// Compose reports headings and tabs with types of its own choosing, so any type matches.
	private func element(_ label: String) -> XCUIElement {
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
