import Foundation

protocol FeedService {
	/// One page of the feed; an empty page means there are no more.
	func page(_ pageNo: Int) async throws -> [HeadlineItem]
}

protocol ArticleService {
	/// Prefers `articleId`; otherwise looks up the feed item. Throws `LoadError`.
	func article(itemId: String?, articleId: String?) async throws -> ArticleContent
}

protocol SavedService {
	/// The saved list, newest save first, now and after every change.
	func savedArticles() -> AsyncStream<[SavedItem]>
	/// Whether the article is saved, now and whenever that changes.
	func isSaved(_ articleId: String) -> AsyncStream<Bool>
	func save(_ articleId: String) async throws
	func remove(_ articleId: String) async throws
	/// Undoes a removal, keeping the original save time.
	func restore(_ item: SavedItem) async throws
}

protocol LinkRouting {
	func target(for url: URL) -> LinkTarget
	/// The in-app browser only shows https pages on allowlisted hosts, as on Android.
	func isInAppBrowsable(_ url: URL) -> Bool
}

/// The services the app runs with; tests build their own.
struct Services {
	let feed: FeedService
	let articles: ArticleService
	let saved: SavedService
	let links: LinkRouting
}
