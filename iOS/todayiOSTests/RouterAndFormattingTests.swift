import XCTest
@testable import todayiOS

@MainActor
final class RouterTests: XCTestCase {
	private var opened: [URL] = []
	private lazy var router = Router(links: FakeLinks()) { [unowned self] in opened.append($0) }

	func testLinksOpenNativelyInTheBrowserOrExternally() {
		router.open(URL(string: "https://www.theguardian.com/world/story")!)
		router.open(URL(string: "https://amp.theguardian.com/x")!)
		router.open(URL(string: "https://example.com/")!)

		XCTAssertEqual(router.paths[.home], [
			.article(itemId: nil, articleId: "world/story"),
			.browser(URL(string: "https://amp.theguardian.com/x")!),
		])
		XCTAssertEqual(opened, [URL(string: "https://example.com/")!])
	}

	func testReselectingTheCurrentTabReturnsToItsRoot() {
		router.push(.article(itemId: "1", articleId: nil))
		router.select(.saved)
		XCTAssertEqual(router.paths[.home]?.count, 1, "other tabs keep their stack")

		router.select(.home)
		router.select(.home)
		XCTAssertEqual(router.paths[.home], [])
	}

	func testNavigationSurvivesBeingSavedAndRestored() {
		router.select(.saved)
		router.push(.article(itemId: nil, articleId: "world/story"))

		let restored = Router(links: FakeLinks())
		restored.restore(from: router.encoded)

		XCTAssertEqual(restored.selectedTab, .saved)
		XCTAssertEqual(restored.paths[.saved], [.article(itemId: nil, articleId: "world/story")])
	}
}

final class FormattingTests: XCTestCase {
	private let now = Date(timeIntervalSince1970: 1_800_000_000)
	private let utc = TimeZone(identifier: "UTC")!
	private let english = Locale(identifier: "en_GB")

	private func text(secondsAgo: Int) -> String {
		ElapsedTime.text(since: now.addingTimeInterval(-TimeInterval(secondsAgo)), now: now, timeZone: utc, locale: english)
	}

	func testElapsedTimeMatchesAndroid() {
		XCTAssertEqual(text(secondsAgo: 1), "1 sec ago")
		XCTAssertEqual(text(secondsAgo: 30), "30 secs ago")
		XCTAssertEqual(text(secondsAgo: 60), "1 min ago")
		XCTAssertEqual(text(secondsAgo: 5 * 60), "5 mins ago")
		XCTAssertEqual(text(secondsAgo: 3 * 3600), "3 hours ago")
		XCTAssertEqual(text(secondsAgo: 30 * 3600), "1 day ago")
		XCTAssertEqual(text(secondsAgo: 3 * 86_400), "12 Jan 2027")
	}

	func testFutureTimesDoNotGoNegative() {
		XCTAssertEqual(text(secondsAgo: -20), "0 secs ago")
	}

	func testErrorMessagesMatchAndroid() {
		XCTAssertEqual(LoadError.network.message, "You seem to be offline. Check your connection and try again.")
		XCTAssertEqual(LoadError.http(503).message, "The server returned an error (HTTP 503).")
		XCTAssertEqual(LoadError.notFound.message, "This article is no longer available. Go back and refresh the feed.")
	}
}
