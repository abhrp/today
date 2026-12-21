import XCTest
@testable import todayiOS

@MainActor
final class FeedModelTests: XCTestCase {
	private let feed = FakeFeed()
	private lazy var model = FeedModel(service: feed)

	func testLoadsTheFirstPageOnce() async {
		feed.pages[1] = .success([headline(1), headline(2)])

		await model.loadIfNeeded()
		await model.loadIfNeeded()

		XCTAssertEqual(model.phase, .loaded)
		XCTAssertEqual(model.items.map(\.id), ["item-1", "item-2"])
		XCTAssertEqual(feed.requested, [1])
	}

	func testNextPageLoadsNearTheEndAndSkipsRepeatedStories() async {
		feed.pages[1] = .success((1...20).map(headline))
		feed.pages[2] = .success([headline(20), headline(21)])
		await model.loadIfNeeded()

		await model.loadMore(after: headline(3)) // far from the end: nothing
		XCTAssertEqual(feed.requested, [1])

		await model.loadMore(after: headline(16))
		XCTAssertEqual(feed.requested, [1, 2])
		XCTAssertEqual(model.items.count, 21)
		XCTAssertEqual(model.items.last?.id, "item-21")
	}

	func testEmptyPageEndsPaging() async {
		feed.pages[1] = .success([headline(1)])
		feed.pages[2] = .success([])
		await model.loadIfNeeded()

		await model.loadMore(after: headline(1))
		await model.loadMore(after: headline(1))

		XCTAssertTrue(model.endReached)
		XCTAssertEqual(feed.requested, [1, 2])
	}

	func testFirstPageFailureShowsTheErrorAndRetryRecovers() async {
		feed.pages[1] = .failure(.network)
		await model.loadIfNeeded()
		XCTAssertEqual(model.phase, .failed(.network))

		feed.pages[1] = .success([headline(1)])
		await model.reload()

		XCTAssertEqual(model.phase, .loaded)
		XCTAssertEqual(model.items.count, 1)
	}

	func testLaterPageFailureKeepsTheListAndOffersRetry() async {
		feed.pages[1] = .success([headline(1)])
		feed.pages[2] = .failure(.http(503))
		await model.loadIfNeeded()

		await model.loadMore(after: headline(1))
		XCTAssertEqual(model.moreError, .http(503))
		XCTAssertEqual(model.items.count, 1)

		feed.pages[2] = .success([headline(2)])
		await model.retryMore()
		XCTAssertNil(model.moreError)
		XCTAssertEqual(model.items.map(\.id), ["item-1", "item-2"])
	}

	func testFailedRefreshKeepsTheStoriesOnScreen() async {
		feed.pages[1] = .success([headline(1)])
		await model.loadIfNeeded()

		feed.pages[1] = .failure(.network)
		await model.refresh()

		XCTAssertEqual(model.phase, .loaded)
		XCTAssertEqual(model.refreshError, .network)
		XCTAssertEqual(model.items.count, 1)
	}
}
