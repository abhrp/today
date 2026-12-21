import SwiftUI
import TodayShared

/// First page of the shared news feed, loaded through the Kotlin `NewsFeed` entry point.
struct ContentView: View {
	private enum LoadState {
		case loading
		case loaded([Headline])
		case failed(String)
	}

	private let feed = NewsFeed()
	@State private var state: LoadState = .loading

	var body: some View {
		NavigationView {
			content
				.navigationTitle("Today")
		}
		.task { await load() }
	}

	@ViewBuilder
	private var content: some View {
		switch state {
		case .loading:
			ProgressView()
		case .loaded(let headlines):
			List(headlines, id: \.itemId) { headline in
				VStack(alignment: .leading, spacing: 4) {
					Text(headline.section)
						.font(.caption)
						.foregroundColor(.secondary)
					Text(headline.title)
						.font(.body)
				}
				.padding(.vertical, 4)
			}
			.refreshable { await load() }
		case .failed(let message):
			VStack(spacing: 12) {
				Text("Oh! Something went wrong.")
				Text(message)
					.font(.footnote)
					.foregroundColor(.secondary)
					.multilineTextAlignment(.center)
				Button("Retry") { Task { await load() } }
			}
			.padding()
		}
	}

	private func load() async {
		do {
			state = .loaded(try await feed.page(pageNo: 1))
		} catch {
			state = .failed(error.localizedDescription)
		}
	}
}

struct ContentView_Previews: PreviewProvider {
	static var previews: some View {
		ContentView()
	}
}
