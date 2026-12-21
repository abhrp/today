import XCTest
@testable import todayiOS

@MainActor
final class ArticleModelTests: XCTestCase {
	private let articles = FakeArticles()
	private let saved = FakeSaved()

	private func model() -> ArticleModel {
		ArticleModel(itemId: "item-1", articleId: "world/story", articles: articles, saved: saved)
	}

	func testLoadsOnceEvenWhenTheScreenReappears() async {
		articles.result = .success(article("world/story"))
		let model = model()

		await model.loadIfNeeded()
		await model.loadIfNeeded()

		XCTAssertEqual(model.phase, .loaded(article("world/story")))
		XCTAssertEqual(articles.calls, 1)
	}

	func testFailureIsShownAndRetryLoadsAgain() async {
		articles.result = .failure(.notFound)
		let model = model()
		await model.loadIfNeeded()
		XCTAssertEqual(model.phase, .failed(.notFound))

		articles.result = .success(article("world/story"))
		await model.load()
		XCTAssertEqual(model.loadedId, "world/story")
	}

	func testToggleSavesTheLoadedArticleAndTheIconFollowsTheStore() async {
		articles.result = .success(article("world/story"))
		let model = model()
		await model.loadIfNeeded()
		let observing = Task { await model.observeSaved() }
		await settle()
		XCTAssertFalse(model.isSaved)

		await model.toggleSaved()
		await settle()
		XCTAssertNotNil(saved.saved["world/story"])
		XCTAssertTrue(model.isSaved)

		await model.toggleSaved()
		await settle()
		XCTAssertNil(saved.saved["world/story"])
		XCTAssertFalse(model.isSaved)
		observing.cancel()
	}

	func testNothingIsSavedWhenTheArticleFailedToLoad() async {
		let model = model() // FakeArticles fails by default
		await model.loadIfNeeded()

		await model.toggleSaved()

		XCTAssertTrue(saved.saved.isEmpty)
	}
}

@MainActor
final class SavedModelTests: XCTestCase {
	private let saved = FakeSaved()

	func testListFollowsTheStore() async {
		let model = SavedModel(service: saved)
		let observing = Task { await model.observe() }
		await settle()
		XCTAssertEqual(model.items, [])

		saved.set("a", Date(timeIntervalSince1970: 10))
		saved.set("b", Date(timeIntervalSince1970: 20))
		await settle()

		XCTAssertEqual(model.items?.map(\.articleId), ["b", "a"])
		observing.cancel()
	}

	func testUndoPutsTheArticleBackWithItsOriginalTime() async {
		let original = Date(timeIntervalSince1970: 10)
		saved.set("a", original)
		let model = SavedModel(service: saved)
		let item = saved.list[0]

		await model.remove(item)
		XCTAssertNil(saved.saved["a"])
		XCTAssertEqual(model.lastRemoved, item)

		await model.undo()
		XCTAssertEqual(saved.saved["a"], original)
		XCTAssertNil(model.lastRemoved)
	}

	func testUndoOfferExpires() async throws {
		saved.set("a", Date(timeIntervalSince1970: 10))
		let model = SavedModel(service: saved, undoDuration: .milliseconds(50))

		await model.remove(saved.list[0])
		XCTAssertNotNil(model.lastRemoved)
		try await Task.sleep(for: .milliseconds(300))

		XCTAssertNil(model.lastRemoved)
	}
}
