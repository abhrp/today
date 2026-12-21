import SwiftUI
import WebKit

/// Renders the article's HTML body. Scripts are off and a content security policy allows only
/// images, media and embeds over https. Link taps are not followed in place: they go to
/// `onLink`, which applies the shared LinkPolicy. The view reports its content height so it
/// sits inside the screen's scroll view.
struct ArticleBodyView: UIViewRepresentable {
	let html: String
	@Binding var height: CGFloat
	let onLink: (URL) -> Void

	/// Relative links in the body resolve against the Guardian site, as on the web.
	static let baseURL = URL(string: "https://www.theguardian.com/")!

	func makeCoordinator() -> Coordinator {
		Coordinator(height: $height, onLink: onLink)
	}

	func makeUIView(context: Context) -> WKWebView {
		let configuration = WKWebViewConfiguration()
		configuration.defaultWebpagePreferences.allowsContentJavaScript = false
		configuration.allowsInlineMediaPlayback = true
		let webView = WKWebView(frame: .zero, configuration: configuration)
		webView.isOpaque = false
		webView.backgroundColor = .clear
		webView.scrollView.isScrollEnabled = false
		webView.scrollView.bounces = false
		webView.navigationDelegate = context.coordinator
		context.coordinator.observe(webView)
		return webView
	}

	func updateUIView(_ webView: WKWebView, context: Context) {
		context.coordinator.onLink = onLink
		guard context.coordinator.loadedHTML != html else { return }
		context.coordinator.loadedHTML = html
		webView.loadHTMLString(Self.document(body: html), baseURL: Self.baseURL)
	}

	static func document(body: String) -> String {
		"""
		<!DOCTYPE html>
		<html><head>
		<meta charset="utf-8">
		<meta name="viewport" content="width=device-width, initial-scale=1">
		<meta http-equiv="Content-Security-Policy" content="default-src 'none'; img-src https: data:; media-src https:; frame-src https:; style-src 'unsafe-inline'; font-src https:">
		<style>
		:root { color-scheme: light dark; }
		body { margin: 0; padding: 0 8px 24px; font: -apple-system-body; font-size: 112%; line-height: 1.5;
		       letter-spacing: 0.01em; color: #492924; background: transparent; overflow-wrap: break-word; }
		a { color: #C1452D; }
		img, video, iframe, figure { max-width: 100%; height: auto; }
		figure { margin: 16px 0; }
		figcaption { font-size: 80%; opacity: 0.8; }
		blockquote { margin: 16px 0; padding-left: 12px; border-left: 3px solid #C1452D; }
		@media (prefers-color-scheme: dark) {
		  body { color: #E1E3DF; }
		  a { color: #FD2D05; }
		  blockquote { border-left-color: #FD2D05; }
		}
		</style></head>
		<body>\(body)</body></html>
		"""
	}

	final class Coordinator: NSObject, WKNavigationDelegate {
		var height: Binding<CGFloat>
		var onLink: (URL) -> Void
		var loadedHTML: String?
		private var sizeObservation: NSKeyValueObservation?

		init(height: Binding<CGFloat>, onLink: @escaping (URL) -> Void) {
			self.height = height
			self.onLink = onLink
		}

		func observe(_ webView: WKWebView) {
			sizeObservation = webView.scrollView.observe(\.contentSize, options: [.new]) { [weak self] _, change in
				guard let newHeight = change.newValue?.height, newHeight > 0 else { return }
				DispatchQueue.main.async {
					if let self, abs(self.height.wrappedValue - newHeight) > 0.5 {
						self.height.wrappedValue = newHeight
					}
				}
			}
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
			if action.navigationType == .linkActivated {
				decisionHandler(.cancel)
				onLink(url)
				return
			}
			// Embeds (videos, social posts) load in their own frames.
			if let frame = action.targetFrame, !frame.isMainFrame {
				decisionHandler(.allow)
				return
			}
			// The main frame only ever shows the body document itself.
			decisionHandler(url == ArticleBodyView.baseURL ? .allow : .cancel)
		}
	}
}
