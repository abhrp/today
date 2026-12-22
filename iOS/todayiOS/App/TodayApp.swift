import SwiftUI
import TodayShared

/// Hosts the Compose Multiplatform UI, which Android shares. Screens live in the Gradle `ui` modules.
@main
struct TodayApp: App {
	init() {
		MainViewControllerKt.startToday()
	}

	var body: some Scene {
		WindowGroup {
			// Compose keeps its content clear of the notch, home indicator and keyboard itself.
			ComposeView().ignoresSafeArea()
		}
	}
}

private struct ComposeView: UIViewControllerRepresentable {
	func makeUIViewController(context: Context) -> UIViewController {
		MainViewControllerKt.MainViewController()
	}

	func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
