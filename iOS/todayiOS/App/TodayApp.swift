import SwiftUI

@main
struct TodayApp: App {
	init() {
		// Room for story images, so thumbnails of saved articles still show offline.
		URLCache.shared = URLCache(memoryCapacity: 32 * 1024 * 1024, diskCapacity: 256 * 1024 * 1024)
	}

	var body: some Scene {
		WindowGroup {
			RootView(services: .shared)
		}
	}
}
