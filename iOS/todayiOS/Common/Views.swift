import SwiftUI

/// "Today" and the current date, as at the top of every Android tab.
struct HeaderView: View {
	var body: some View {
		// Re-evaluated every minute so the date changes at midnight.
		TimelineView(.everyMinute) { context in
			VStack(alignment: .leading, spacing: 2) {
				Text("app.name")
					.font(.largeTitle.weight(.semibold))
					.foregroundStyle(Theme.onBackground)
				Text(DateText.day(context.date))
					.font(.subheadline.weight(.medium))
					.foregroundStyle(Theme.secondaryText)
					.padding(.leading, 4)
			}
			.frame(maxWidth: .infinity, alignment: .leading)
			.accessibilityElement(children: .combine)
			.accessibilityAddTraits(.isHeader)
		}
	}
}

struct ErrorStateView: View {
	let error: LoadError
	var onRetry: (() -> Void)?

	var body: some View {
		VStack(spacing: 12) {
			Text("error.title")
				.font(.headline)
				.foregroundStyle(Theme.onBackground)
			Text(error.message)
				.font(.subheadline)
				.foregroundStyle(Theme.secondaryText)
				.multilineTextAlignment(.center)
			if let onRetry {
				Button("retry", action: onRetry)
					.buttonStyle(.borderedProminent)
					.accessibilityIdentifier("error.retry")
			}
		}
		.padding(32)
		.frame(maxWidth: .infinity, maxHeight: .infinity)
	}
}

struct ComingSoonView: View {
	var body: some View {
		VStack {
			HeaderView().padding(.horizontal)
			Spacer()
			Text("comingSoon")
				.font(.title3.weight(.medium))
				.foregroundStyle(Theme.onBackground)
			Spacer()
		}
		.background(Theme.background)
	}
}

/// The section label drawn over the top-right corner of a story image, as on Android.
struct SectionTag: View {
	let text: String

	var body: some View {
		Text(text)
			.font(.callout)
			.foregroundStyle(.white)
			.padding(.horizontal, 16)
			.padding(.vertical, 10)
			.background(Theme.primary, in: UnevenRoundedRectangle(bottomLeadingRadius: 8, topTrailingRadius: 8))
	}
}
