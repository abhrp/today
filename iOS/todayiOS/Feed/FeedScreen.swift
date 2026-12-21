import SwiftUI

struct FeedScreen: View {
	let model: FeedModel
	@Environment(Router.self) private var router

	var body: some View {
		Group {
			switch model.phase {
			case .idle, .loading:
				ProgressView()
					.frame(maxWidth: .infinity, maxHeight: .infinity)
			case .failed(let error):
				ErrorStateView(error: error) { Task { await model.reload() } }
			case .loaded:
				list
			}
		}
		.background(Theme.background)
		.task { await model.loadIfNeeded() }
	}

	private var list: some View {
		ScrollView {
			LazyVStack(alignment: .leading, spacing: 0) {
				HeaderView()
					.padding(.bottom, 16)
				if let error = model.refreshError {
					InlineError(title: "feed.refreshFailed", error: error) { Task { await model.refresh() } }
				}
				ForEach(model.items) { item in
					Button {
						router.push(.article(itemId: item.itemId, articleId: item.articleId))
					} label: {
						FeedRow(item: item, showsDivider: item != model.items.last)
					}
					.buttonStyle(.plain)
					.accessibilityIdentifier("feed.row")
					.task { await model.loadMore(after: item) }
				}
				footer
			}
			.padding(.horizontal, 16)
		}
		.refreshable { await model.refresh() }
	}

	@ViewBuilder
	private var footer: some View {
		if model.isLoadingMore {
			ProgressView()
				.frame(maxWidth: .infinity)
				.padding()
		} else if let error = model.moreError {
			InlineError(title: "feed.moreFailed", error: error) { Task { await model.retryMore() } }
		}
	}
}

struct FeedRow: View {
	let item: HeadlineItem
	let showsDivider: Bool

	var body: some View {
		VStack(alignment: .leading, spacing: 4) {
			RemoteImage(url: item.imageURL)
				.aspectRatio(2, contentMode: .fit)
				.overlay(alignment: .topTrailing) { SectionTag(text: item.section) }
				.clipShape(RoundedRectangle(cornerRadius: 8))
			Text(item.title)
				.font(.body)
				.foregroundStyle(Theme.onBackground)
				.multilineTextAlignment(.leading)
				.padding(.top, 4)
			Text(ElapsedTime.text(since: item.publishedAt))
				.font(.caption)
				.foregroundStyle(Theme.secondaryText)
				.padding(.vertical, 4)
			if showsDivider {
				Rectangle()
					.fill(Theme.onBackground.opacity(0.5))
					.frame(height: 2)
					.padding(.top, 4)
					.padding(.bottom, 12)
			}
		}
		.contentShape(Rectangle())
		.accessibilityElement(children: .combine)
	}
}

/// A failed refresh or next page, shown in the list with a retry.
struct InlineError: View {
	let title: LocalizedStringKey
	let error: LoadError
	let retry: () -> Void

	var body: some View {
		VStack(spacing: 6) {
			Text(title)
				.font(.subheadline.weight(.semibold))
				.foregroundStyle(Theme.onBackground)
			Text(error.message)
				.font(.footnote)
				.foregroundStyle(Theme.secondaryText)
				.multilineTextAlignment(.center)
			Button("retry", action: retry)
				.accessibilityIdentifier("feed.retryInline")
		}
		.frame(maxWidth: .infinity)
		.padding()
	}
}
