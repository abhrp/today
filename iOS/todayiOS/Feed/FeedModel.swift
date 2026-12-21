import Foundation

/// The paged feed, like Android's FeedViewModel and NewsItemsSource: pages of 20 loaded as the
/// user nears the end, pull to refresh, and retry for the first page or a later one.
@MainActor
@Observable
final class FeedModel {
	enum Phase: Equatable {
		case idle
		case loading
		case loaded
		/// The first page failed and there is nothing to show.
		case failed(LoadError)
	}

	private(set) var items: [HeadlineItem] = []
	private(set) var phase: Phase = .idle
	private(set) var isLoadingMore = false
	/// A later page failed; the list stays and offers a retry at the bottom.
	private(set) var moreError: LoadError?
	/// A pull to refresh failed while older stories are on screen.
	private(set) var refreshError: LoadError?
	private(set) var endReached = false

	/// Start loading the next page when this many rows are left.
	static let prefetchDistance = 5

	private let service: FeedService
	private var nextPage = 1
	/// Bumped by a refresh, so a page that was loading for the old list is dropped.
	private var generation = 0

	init(service: FeedService) {
		self.service = service
	}

	func loadIfNeeded() async {
		guard phase == .idle else { return }
		phase = .loading
		await loadFirstPage()
	}

	/// Retry from the full-screen error.
	func reload() async {
		phase = .loading
		await loadFirstPage()
	}

	/// Pull to refresh: the current stories stay until page 1 arrives.
	func refresh() async {
		await loadFirstPage()
	}

	func loadMore(after item: HeadlineItem) async {
		guard phase == .loaded, !endReached, !isLoadingMore, moreError == nil,
		      let index = items.firstIndex(of: item),
		      index >= items.count - Self.prefetchDistance else { return }
		await loadNextPage()
	}

	func retryMore() async {
		moreError = nil
		await loadNextPage()
	}

	private func loadFirstPage() async {
		generation += 1
		let current = generation
		do {
			let page = try await service.page(1)
			guard current == generation else { return }
			items = Self.unique(page)
			nextPage = 2
			endReached = page.isEmpty
			moreError = nil
			refreshError = nil
			phase = .loaded
		} catch {
			guard current == generation else { return }
			if items.isEmpty {
				phase = .failed(LoadError(error))
			} else {
				refreshError = LoadError(error)
				phase = .loaded
			}
		}
	}

	private func loadNextPage() async {
		let current = generation
		isLoadingMore = true
		defer { isLoadingMore = false }
		do {
			let page = try await service.page(nextPage)
			guard current == generation else { return }
			if page.isEmpty {
				endReached = true
			} else {
				// The feed moves as stories are published, so a page can repeat earlier items.
				let known = Set(items.map(\.id))
				items += Self.unique(page).filter { !known.contains($0.id) }
				nextPage += 1
			}
		} catch {
			guard current == generation else { return }
			moreError = LoadError(error)
		}
	}

	private static func unique(_ page: [HeadlineItem]) -> [HeadlineItem] {
		var seen = Set<String>()
		return page.filter { seen.insert($0.id).inserted }
	}
}
