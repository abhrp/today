import SwiftUI

struct RootView: View {
	private let services: Services
	@State private var router: Router
	@State private var feed: FeedModel
	@State private var saved: SavedModel
	@SceneStorage("navigation") private var navigationData: Data?
	@State private var restored = false

	init(services: Services) {
		self.services = services
		_router = State(initialValue: Router(links: services.links))
		_feed = State(initialValue: FeedModel(service: services.feed))
		_saved = State(initialValue: SavedModel(service: services.saved))
	}

	var body: some View {
		TabView(selection: Binding(get: { router.selectedTab }, set: { router.select($0) })) {
			ForEach(AppTab.allCases) { tab in
				NavigationStack(path: Binding(get: { router.paths[tab] ?? [] }, set: { router.paths[tab] = $0 })) {
					root(for: tab)
						.toolbar(.hidden, for: .navigationBar)
						.navigationDestination(for: Route.self, destination: destination)
				}
				.tabItem { Label(tab.title, systemImage: tab.icon) }
				.tag(tab)
			}
		}
		.tint(Theme.primary)
		.environment(router)
		.onAppear {
			guard !restored else { return }
			restored = true
			router.restore(from: navigationData)
		}
		.onChange(of: router.encoded) { _, data in navigationData = data }
	}

	@ViewBuilder
	private func root(for tab: AppTab) -> some View {
		switch tab {
		case .home: FeedScreen(model: feed)
		case .saved: SavedScreen(model: saved)
		case .search, .account: ComingSoonView()
		}
	}

	@ViewBuilder
	private func destination(_ route: Route) -> some View {
		switch route {
		case let .article(itemId, articleId):
			ArticleScreen(itemId: itemId, articleId: articleId, services: services)
		case .browser(let url):
			BrowserScreen(url: url, links: services.links)
		}
	}
}
