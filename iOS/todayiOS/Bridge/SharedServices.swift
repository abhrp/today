import Foundation
import TodayShared

// Implementations backed by the Kotlin `Today` entry point. Kotlin suspend functions arrive as
// async functions; their only declared failure is AppError, read from the NSError.

extension Services {
	static let shared = Services(
		feed: SharedFeedService(),
		articles: SharedArticleService(),
		saved: SharedSavedService(),
		links: SharedLinkRouting()
	)
}

struct SharedFeedService: FeedService {
	func page(_ pageNo: Int) async throws -> [HeadlineItem] {
		do {
			let page = try await Today.shared.feed.page(pageNo: Int32(pageNo))
			return page.headlines.map(HeadlineItem.init)
		} catch {
			throw LoadError(error)
		}
	}
}

struct SharedArticleService: ArticleService {
	func article(itemId: String?, articleId: String?) async throws -> ArticleContent {
		do {
			return ArticleContent(try await Today.shared.articles.article(itemId: itemId, articleId: articleId))
		} catch {
			throw LoadError(error)
		}
	}
}

struct SharedSavedService: SavedService {
	private var saved: SavedArticles { Today.shared.saved }

	func savedArticles() -> AsyncStream<[SavedItem]> {
		AsyncStream { continuation in
			let watch = saved.watchAll { list in continuation.yield(list.map(SavedItem.init)) }
			continuation.onTermination = { _ in watch.cancel() }
		}
	}

	func isSaved(_ articleId: String) -> AsyncStream<Bool> {
		AsyncStream { continuation in
			let watch = saved.watchIsSaved(articleId: articleId) { value in continuation.yield(value.boolValue) }
			continuation.onTermination = { _ in watch.cancel() }
		}
	}

	func save(_ articleId: String) async throws {
		do { try await saved.save(articleId: articleId) } catch { throw LoadError(error) }
	}

	func remove(_ articleId: String) async throws {
		do { try await saved.remove(articleId: articleId) } catch { throw LoadError(error) }
	}

	func restore(_ item: SavedItem) async throws {
		let headline = SavedHeadline(
			articleId: item.articleId,
			title: item.title,
			section: item.section,
			imageUrl: item.imageURL?.absoluteString ?? "",
			savedAtMillis: item.savedAt.map { Int64($0.timeIntervalSince1970 * 1000) } ?? 0
		)
		do { try await saved.restore(item: headline) } catch { throw LoadError(error) }
	}
}

struct SharedLinkRouting: LinkRouting {
	func target(for url: URL) -> LinkTarget {
		let destination = Today.shared.links.destination(url: url.absoluteString)
		switch destination.kind {
		case .article:
			return .article(id: destination.value)
		case .inAppBrowser:
			return URL(string: destination.value).map(LinkTarget.inAppBrowser) ?? .external(url)
		default:
			return .external(url)
		}
	}

	func isInAppBrowsable(_ url: URL) -> Bool {
		Today.shared.links.isInAppBrowsable(url: url.absoluteString)
	}
}

// MARK: - Mapping from Kotlin types

extension LoadError {
	/// Reads the Kotlin AppError behind an NSError; anything else is `.unknown`.
	init(_ error: Error) {
		if let loadError = error as? LoadError {
			self = loadError
			return
		}
		guard let appError = (error as NSError).kotlinException as? AppError else {
			self = .unknown
			return
		}
		switch appError.kind {
		case .network: self = .network
		case .http: self = .http(Int(appError.httpCode))
		case .parsing: self = .parsing
		case .notFound: self = .notFound
		default: self = .unknown
		}
	}
}

private extension Date {
	init(millis: Int64) {
		self.init(timeIntervalSince1970: TimeInterval(millis) / 1000)
	}
}

extension HeadlineItem {
	init(_ headline: Headline) {
		self.init(
			itemId: headline.itemId,
			articleId: headline.articleId,
			title: headline.title,
			section: headline.section,
			imageURL: URL(nonEmpty: headline.imageUrl),
			publishedAt: Date(millis: headline.publishedAtMillis)
		)
	}
}

extension ArticleContent {
	init(_ details: ArticleDetails) {
		self.init(
			id: details.id,
			title: details.title,
			byline: details.byline,
			bodyHTML: details.bodyHtml,
			section: details.section,
			imageURL: URL(nonEmpty: details.imageUrl),
			publishedDisplay: details.publishedDisplay,
			lastModified: Date(millis: details.lastModifiedMillis)
		)
	}
}

extension SavedItem {
	init(_ saved: SavedHeadline) {
		self.init(
			articleId: saved.articleId,
			title: saved.title,
			section: saved.section,
			imageURL: URL(nonEmpty: saved.imageUrl),
			savedAt: saved.savedAtMillis > 0 ? Date(millis: saved.savedAtMillis) : nil
		)
	}
}
