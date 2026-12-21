import SwiftUI

/// The Android theme's colors (see android/core theme/Color.kt), from the asset catalog so they
/// follow light and dark mode.
enum Theme {
	static let primary = Color.accentColor
	static let background = Color("Background")
	static let onBackground = Color("OnBackground")
	static let secondaryText = Color("OnBackground").opacity(0.8)
}

extension LoadError {
	/// The localized explanation shown under "Oh! Something went wrong."
	var message: String {
		switch self {
		case .network: String(localized: "error.network")
		case .http(let code): String(localized: "error.http \(code)")
		case .parsing: String(localized: "error.parsing")
		case .notFound: String(localized: "error.notFound")
		case .unknown: String(localized: "error.unknown")
		}
	}
}
