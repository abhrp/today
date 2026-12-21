import XCTest
@testable import todayiOS

/// Runs the real shared LinkPolicy through the Kotlin bridge, so the two stay in step.
final class SharedLinkRoutingTests: XCTestCase {
	private let links = SharedLinkRouting()

	func testGuardianArticlesOpenNatively() {
		let url = URL(string: "https://www.theguardian.com/world/2026/dec/21/story")!
		XCTAssertEqual(links.target(for: url), .article(id: "world/2026/dec/21/story"))
	}

	func testGuardianPagesThatAreNotArticlesOpenInTheBrowser() {
		// Opening these natively used to show "The server returned an error (HTTP 400)".
		for path in ["profile/jamiegrierson", "world/ukraine", "uk"] {
			let url = URL(string: "https://www.theguardian.com/\(path)")!
			XCTAssertEqual(links.target(for: url), .inAppBrowser(url), path)
		}
	}

	func testOtherSitesOpenExternally() {
		let url = URL(string: "https://x.com/someone/status/1")!
		XCTAssertEqual(links.target(for: url), .external(url))
	}
}
