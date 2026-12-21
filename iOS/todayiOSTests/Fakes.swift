import Foundation
@testable import todayiOS

func headline(_ n: Int) -> HeadlineItem {
	HeadlineItem(
		itemId: "item-\(n)", articleId: "world/story-\(n)", title: "Story \(n)", section: "World",
		imageURL: nil, publishedAt: Date(timeIntervalSince1970: 1_000_000)
	)
}

func article(_ id: String) -> ArticleContent {
	ArticleContent(
		id: id, title: "Title", byline: "A Reporter", bodyHTML: "<p>body</p>", section: "World",
		imageURL: nil, publishedDisplay: "21 Dec 2026 1:09 PM", lastModified: Date(timeIntervalSince1970: 1_000_000)
	)
}

final class FakeFeed: FeedService {
	var pages: [Int: Result<[HeadlineItem], LoadError>] = [:]
	private(set) var requested: [Int] = []

	func page(_ pageNo: Int) async throws -> [HeadlineItem] {
		requested.append(pageNo)
		return try (pages[pageNo] ?? .success([])).get()
	}
}

final class FakeArticles: ArticleService {
	var result: Result<ArticleContent, LoadError> = .failure(.network)
	private(set) var calls = 0

	func article(itemId: String?, articleId: String?) async throws -> ArticleContent {
		calls += 1
		return try result.get()
	}
}

/// Bookmarks in memory; streams emit the current value and every change, like the SQLDelight query.
@MainActor
final class FakeSaved: SavedService {
	private(set) var saved: [String: Date] = [:]
	var titles: [String: String] = [:]
	private var listWatchers: [AsyncStream<[SavedItem]>.Continuation] = []
	private var flagWatchers: [(String, AsyncStream<Bool>.Continuation)] = []
	var now = Date(timeIntervalSince1970: 2_000_000)

	nonisolated func savedArticles() -> AsyncStream<[SavedItem]> {
		let (stream, continuation) = AsyncStream.makeStream(of: [SavedItem].self)
		Task { @MainActor in
			listWatchers.append(continuation)
			continuation.yield(list)
		}
		return stream
	}

	nonisolated func isSaved(_ articleId: String) -> AsyncStream<Bool> {
		let (stream, continuation) = AsyncStream.makeStream(of: Bool.self)
		Task { @MainActor in
			flagWatchers.append((articleId, continuation))
			continuation.yield(saved[articleId] != nil)
		}
		return stream
	}

	nonisolated func save(_ articleId: String) async throws {
		await MainActor.run { set(articleId, now) }
	}

	nonisolated func remove(_ articleId: String) async throws {
		await MainActor.run { set(articleId, nil) }
	}

	nonisolated func restore(_ item: SavedItem) async throws {
		await MainActor.run { set(item.articleId, item.savedAt) }
	}

	var list: [SavedItem] {
		saved.sorted { $0.value > $1.value }.map {
			SavedItem(articleId: $0.key, title: titles[$0.key] ?? $0.key, section: "World", imageURL: nil, savedAt: $0.value)
		}
	}

	func set(_ id: String, _ date: Date?) {
		saved[id] = date
		listWatchers.forEach { $0.yield(list) }
		flagWatchers.filter { $0.0 == id }.forEach { $0.1.yield(date != nil) }
	}
}

final class FakeLinks: LinkRouting {
	func target(for url: URL) -> LinkTarget {
		if url.host == "www.theguardian.com" { return .article(id: String(url.path.dropFirst())) }
		if url.host == "amp.theguardian.com" { return .inAppBrowser(url) }
		return .external(url)
	}

	func isInAppBrowsable(_ url: URL) -> Bool { url.host == "amp.theguardian.com" }
}

/// Lets queued main-actor work (stream deliveries, spawned tasks) run.
@MainActor
func settle() async {
	for _ in 0..<20 { await Task.yield() }
}
