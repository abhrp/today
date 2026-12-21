import Foundation

// Swift value types for the UI. The Kotlin types stay behind the services in this folder, so
// views and models can be tested with plain Swift fakes.

struct HeadlineItem: Identifiable, Hashable {
	let itemId: String
	let articleId: String
	let title: String
	let section: String
	let imageURL: URL?
	let publishedAt: Date

	var id: String { itemId }
}

struct ArticleContent: Equatable {
	let id: String
	let title: String
	let byline: String
	let bodyHTML: String
	let section: String
	let imageURL: URL?
	/// Formatted by the shared code, like Android's article header.
	let publishedDisplay: String
	let lastModified: Date
}

struct SavedItem: Identifiable, Hashable {
	let articleId: String
	let title: String
	let section: String
	let imageURL: URL?
	/// Nil for bookmarks made before save times were recorded.
	let savedAt: Date?

	var id: String { articleId }
}

/// Why a load failed; mirrors the shared DomainError.
enum LoadError: Error, Equatable {
	case network
	case http(Int)
	case parsing
	case notFound
	case unknown
}

/// Where a tapped link opens; decided by the shared LinkPolicy.
enum LinkTarget: Equatable {
	case article(id: String)
	case inAppBrowser(URL)
	case external(URL)
}

extension URL {
	/// Nil for the empty strings the API sends when there is no image.
	init?(nonEmpty string: String) {
		guard !string.isEmpty else { return nil }
		self.init(string: string)
	}
}
