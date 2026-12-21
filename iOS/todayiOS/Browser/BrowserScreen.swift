import SwiftUI
import WebKit

/// In-app browser for allowlisted https pages, like Android's BrowserView. A navigation to any
/// other page is handed to Safari instead.
struct BrowserScreen: View {
	let url: URL
	let links: LinkRouting
	@State private var state = BrowserState()
	@Environment(\.openURL) private var openURL

	var body: some View {
		Group {
			if links.isInAppBrowsable(url) {
				BrowserWebView(url: url, links: links, state: state) { openURL($0) }
					.overlay(alignment: .top) {
						if state.progress < 1 {
							ProgressView(value: state.progress)
								.progressViewStyle(.linear)
						}
					}
			} else {
				// Not expected: links are checked before they get here. Never show such a page.
				ErrorStateView(error: .notFound)
			}
		}
		.navigationTitle(state.title)
		.navigationBarTitleDisplayMode(.inline)
		.toolbar {
			ToolbarItemGroup(placement: .bottomBar) {
				Button { state.webView?.goBack() } label: { Image(systemName: "chevron.backward") }
					.disabled(!state.canGoBack)
					.accessibilityLabel(Text("browser.back"))
				Button { state.webView?.goForward() } label: { Image(systemName: "chevron.forward") }
					.disabled(!state.canGoForward)
					.accessibilityLabel(Text("browser.forward"))
				Spacer()
				Button { openURL(state.webView?.url ?? url) } label: { Image(systemName: "safari") }
					.accessibilityLabel(Text("browser.openExternally"))
			}
		}
	}
}

@MainActor
@Observable
final class BrowserState {
	var title = ""
	var progress = 0.0
	var canGoBack = false
	var canGoForward = false
	@ObservationIgnored weak var webView: WKWebView?
}

private struct BrowserWebView: UIViewRepresentable {
	let url: URL
	let links: LinkRouting
	let state: BrowserState
	let openExternally: (URL) -> Void

	func makeCoordinator() -> Coordinator {
		Coordinator(links: links, openExternally: openExternally)
	}

	func makeUIView(context: Context) -> WKWebView {
		let webView = WKWebView(frame: .zero, configuration: WKWebViewConfiguration())
		webView.allowsBackForwardNavigationGestures = true
		webView.navigationDelegate = context.coordinator
		state.webView = webView
		context.coordinator.observations = [
			webView.observe(\.title) { view, _ in Task { @MainActor in state.title = view.title ?? "" } },
			webView.observe(\.estimatedProgress) { view, _ in Task { @MainActor in state.progress = view.estimatedProgress } },
			webView.observe(\.canGoBack) { view, _ in Task { @MainActor in state.canGoBack = view.canGoBack } },
			webView.observe(\.canGoForward) { view, _ in Task { @MainActor in state.canGoForward = view.canGoForward } },
		]
		webView.load(URLRequest(url: url))
		return webView
	}

	func updateUIView(_ webView: WKWebView, context: Context) {}

	final class Coordinator: NSObject, WKNavigationDelegate {
		let links: LinkRouting
		let openExternally: (URL) -> Void
		var observations: [NSKeyValueObservation] = []

		init(links: LinkRouting, openExternally: @escaping (URL) -> Void) {
			self.links = links
			self.openExternally = openExternally
		}

		func webView(
			_ webView: WKWebView,
			decidePolicyFor action: WKNavigationAction,
			decisionHandler: @escaping @MainActor (WKNavigationActionPolicy) -> Void
		) {
			guard let url = action.request.url else {
				decisionHandler(.cancel)
				return
			}
			// Sub-frames (ads, embeds) are the page's business; the page itself must stay allowlisted.
			if let frame = action.targetFrame, !frame.isMainFrame {
				decisionHandler(.allow)
				return
			}
			if links.isInAppBrowsable(url) {
				decisionHandler(.allow)
			} else {
				decisionHandler(.cancel)
				if action.navigationType == .linkActivated { openExternally(url) }
			}
		}
	}
}
