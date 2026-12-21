import SwiftUI

struct ArticleScreen: View {
	@State private var model: ArticleModel
	@State private var bodyHeight: CGFloat = 1
	@Environment(Router.self) private var router

	init(itemId: String?, articleId: String?, services: Services) {
		_model = State(initialValue: ArticleModel(
			itemId: itemId, articleId: articleId, articles: services.articles, saved: services.saved
		))
	}

	var body: some View {
		Group {
			switch model.phase {
			case .loading:
				ProgressView()
					.frame(maxWidth: .infinity, maxHeight: .infinity)
			case .failed(let error):
				ErrorStateView(error: error) { Task { await model.load() } }
			case .loaded(let article):
				content(article)
			}
		}
		.background(Theme.background)
		.toolbarBackground(Theme.background, for: .navigationBar)
		.navigationBarTitleDisplayMode(.inline)
		.task { await model.loadIfNeeded() }
		.task(id: model.loadedId) { await model.observeSaved() }
	}

	private func content(_ article: ArticleContent) -> some View {
		ScrollView {
			VStack(alignment: .leading, spacing: 0) {
				HStack {
					Text(article.publishedDisplay)
						.font(.subheadline.weight(.semibold))
					Spacer()
					saveToggle
				}
				.padding(.horizontal, 8)

				Text(article.title)
					.font(.title.weight(.regular))
					.padding(.horizontal, 8)
					.padding(.bottom, 8)

				if article.imageURL != nil {
					RemoteImage(url: article.imageURL)
						.aspectRatio(5.0 / 3.0, contentMode: .fit)
						.overlay(alignment: .topTrailing) { SectionTag(text: article.section) }
				}

				if !article.byline.isEmpty {
					Text(article.byline)
						.font(.subheadline.weight(.semibold))
						.padding(8)
				}

				Text("lastUpdated \(ElapsedTime.text(since: article.lastModified))")
					.font(.subheadline.weight(.semibold))
					.frame(maxWidth: .infinity, alignment: .trailing)
					.padding(8)

				Rectangle()
					.fill(Theme.onBackground.opacity(0.5))
					.frame(height: 2)
					.containerRelativeFrame(.horizontal) { width, _ in width / 2 }
					.frame(maxWidth: .infinity)
					.padding(.vertical, 8)

				ArticleBodyView(html: article.bodyHTML, height: $bodyHeight) { router.open($0) }
					.frame(height: bodyHeight)
			}
			.foregroundStyle(Theme.onBackground)
		}
	}

	private var saveToggle: some View {
		Button {
			Task { await model.toggleSaved() }
		} label: {
			Image(systemName: model.isSaved ? "bookmark.fill" : "bookmark")
				.font(.title3)
				.foregroundStyle(model.isSaved ? Theme.primary : Theme.onBackground)
				.frame(width: 44, height: 44)
		}
		// Names the action, so VoiceOver says what a tap will do.
		.accessibilityLabel(model.isSaved ? Text("article.unsave") : Text("article.save"))
		.accessibilityIdentifier("article.saveToggle")
	}
}
