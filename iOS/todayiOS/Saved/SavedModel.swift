import Foundation

/// Saved articles, like Android's SavedViewModel, plus the undo offer after a removal.
@MainActor
@Observable
final class SavedModel {
	/// Nil until the first list arrives.
	private(set) var items: [SavedItem]?
	/// The last removed article, while its Undo is offered.
	private(set) var lastRemoved: SavedItem?

	private let service: SavedService
	private let undoDuration: Duration
	private var undoExpiry: Task<Void, Never>?

	/// Undo is offered for 4 seconds, Android's short snackbar duration.
	init(service: SavedService, undoDuration: Duration = .seconds(4)) {
		self.service = service
		self.undoDuration = undoDuration
	}

	/// Follows the stored list until the calling task is cancelled.
	func observe() async {
		for await list in service.savedArticles() {
			items = list
		}
	}

	func remove(_ item: SavedItem) async {
		lastRemoved = item
		undoExpiry?.cancel()
		undoExpiry = Task { [weak self, undoDuration] in
			try? await Task.sleep(for: undoDuration)
			guard !Task.isCancelled, let self, self.lastRemoved == item else { return }
			self.lastRemoved = nil
		}
		// On failure the list, which shows what is stored, simply keeps the article.
		try? await service.remove(item.articleId)
	}

	/// Saves the removed article again with its original time, so it returns to its place.
	func undo() async {
		guard let item = lastRemoved else { return }
		lastRemoved = nil
		undoExpiry?.cancel()
		try? await service.restore(item)
	}
}
