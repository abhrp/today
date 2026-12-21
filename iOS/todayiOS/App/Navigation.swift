import SwiftUI
import UIKit

/// Screens pushed onto a tab's stack. Codable, so the stacks survive the app being terminated.
enum Route: Hashable, Codable {
	/// Opened from the feed (both ids) or from Saved and links (article id only).
	case article(itemId: String?, articleId: String?)
	case browser(URL)
}

enum AppTab: String, CaseIterable, Codable, Identifiable {
	case home, search, saved, account

	var id: String { rawValue }

	var title: LocalizedStringKey {
		switch self {
		case .home: "tab.home"
		case .search: "tab.search"
		case .saved: "tab.saved"
		case .account: "tab.account"
		}
	}

	var icon: String {
		switch self {
		case .home: "house.fill"
		case .search: "magnifyingglass"
		case .saved: "bookmark.fill"
		case .account: "person.crop.circle.fill"
		}
	}
}

/// The selected tab and each tab's own back stack, as Android keeps per-tab state.
@MainActor
@Observable
final class Router {
	var selectedTab: AppTab = .home
	var paths: [AppTab: [Route]] = [:]

	private let links: LinkRouting
	private let openExternally: (URL) -> Void

	init(links: LinkRouting, openExternally: @escaping (URL) -> Void = { UIApplication.shared.open($0) }) {
		self.links = links
		self.openExternally = openExternally
	}

	func push(_ route: Route) {
		paths[selectedTab, default: []].append(route)
	}

	/// Selecting the tab that is already selected returns it to its root, as iOS users expect.
	func select(_ tab: AppTab) {
		if tab == selectedTab {
			paths[tab] = []
		} else {
			selectedTab = tab
		}
	}

	/// A link tapped in article content: native article, in-app browser or another app.
	func open(_ url: URL) {
		switch links.target(for: url) {
		case .article(let id): push(.article(itemId: nil, articleId: id))
		case .inAppBrowser(let url): push(.browser(url))
		case .external(let url): openExternally(url)
		}
	}

	// MARK: State restoration

	private struct Snapshot: Codable {
		var selectedTab: AppTab
		var paths: [AppTab: [Route]]
	}

	var encoded: Data? {
		try? JSONEncoder().encode(Snapshot(selectedTab: selectedTab, paths: paths))
	}

	func restore(from data: Data?) {
		guard let data, let snapshot = try? JSONDecoder().decode(Snapshot.self, from: data) else { return }
		selectedTab = snapshot.selectedTab
		paths = snapshot.paths
	}
}
