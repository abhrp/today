import Foundation

/// One article and its saved state, like Android's ArticleViewModel.
@MainActor
@Observable
final class ArticleModel {
	enum Phase: Equatable {
		case loading
		case loaded(ArticleContent)
		case failed(LoadError)
	}

	private(set) var phase: Phase = .loading
	/// False until the article has loaded: only a loaded (and so cached) article can be saved.
	private(set) var isSaved = false

	private let itemId: String?
	private let articleId: String?
	private let articles: ArticleService
	private let saved: SavedService
	private var started = false

	init(itemId: String?, articleId: String?, articles: ArticleService, saved: SavedService) {
		self.itemId = itemId
		self.articleId = articleId
		self.articles = articles
		self.saved = saved
	}

	/// The id of the article on screen, once loaded.
	var loadedId: String? {
		if case .loaded(let article) = phase { article.id } else { nil }
	}

	/// Loads once; coming back from a linked article or the browser does not fetch again.
	func loadIfNeeded() async {
		guard !started else { return }
		started = true
		await load()
	}

	func load() async {
		phase = .loading
		do {
			phase = .loaded(try await articles.article(itemId: itemId, articleId: articleId))
		} catch {
			phase = .failed(LoadError(error))
		}
	}

	/// Follows the stored saved state of the loaded article until the calling task is cancelled.
	func observeSaved() async {
		guard let id = loadedId else {
			isSaved = false
			return
		}
		for await value in saved.isSaved(id) {
			isSaved = value
		}
	}

	func toggleSaved() async {
		guard let id = loadedId else { return }
		// On failure nothing changes: the icon keeps showing what is stored.
		if isSaved {
			try? await saved.remove(id)
		} else {
			try? await saved.save(id)
		}
	}
}
