import SwiftUI

struct SavedScreen: View {
	let model: SavedModel
	@Environment(Router.self) private var router

	var body: some View {
		VStack(spacing: 0) {
			HeaderView()
				.padding(.horizontal, 16)
			content
		}
		.background(Theme.background)
		.overlay(alignment: .bottom) { undoBar }
		.animation(.default, value: model.lastRemoved)
		.task { await model.observe() }
	}

	@ViewBuilder
	private var content: some View {
		if let items = model.items {
			if items.isEmpty {
				SavedEmptyView()
			} else {
				List {
					ForEach(items) { item in
						SavedRow(
							item: item,
							// Opened by article id: the saved copy is cached, so it opens offline too.
							onOpen: { router.push(.article(itemId: nil, articleId: item.articleId)) },
							onRemove: { Task { await model.remove(item) } }
						)
						.swipeActions {
							Button(role: .destructive) {
								Task { await model.remove(item) }
							} label: {
								Label("article.unsave", systemImage: "bookmark.slash")
							}
						}
						.listRowBackground(Theme.background)
						// Dividers only between rows, as on Android.
						.listRowSeparator(item == items.first ? .hidden : .visible, edges: .top)
						.listRowSeparator(item == items.last ? .hidden : .visible, edges: .bottom)
						.listRowSeparatorTint(Theme.onBackground.opacity(0.2))
					}
				}
				.listStyle(.plain)
				.scrollContentBackground(.hidden)
			}
		} else {
			ProgressView()
				.frame(maxWidth: .infinity, maxHeight: .infinity)
		}
	}

	@ViewBuilder
	private var undoBar: some View {
		if model.lastRemoved != nil {
			HStack {
				Text("saved.removed")
					.foregroundStyle(.white)
				Spacer()
				Button("undo") { Task { await model.undo() } }
					.fontWeight(.semibold)
					.tint(Color(red: 0.95, green: 0.75, blue: 0.70))
					.accessibilityIdentifier("saved.undo")
			}
			.padding()
			.background(Color(red: 0.42, green: 0.31, blue: 0.29), in: RoundedRectangle(cornerRadius: 8))
			.padding()
			.transition(.move(edge: .bottom).combined(with: .opacity))
		}
	}
}

/// Two sibling buttons, open and remove, so each is its own control for VoiceOver.
private struct SavedRow: View {
	let item: SavedItem
	let onOpen: () -> Void
	let onRemove: () -> Void

	var body: some View {
		HStack(spacing: 12) {
			Button(action: onOpen) {
				HStack(spacing: 12) {
					RemoteImage(url: item.imageURL)
						.frame(width: 104, height: 78)
						.clipShape(RoundedRectangle(cornerRadius: 8))
					VStack(alignment: .leading, spacing: 2) {
						Text(item.section)
							.font(.caption)
							.foregroundStyle(Theme.primary)
						Text(item.title)
							.font(.body)
							.foregroundStyle(Theme.onBackground)
							.lineLimit(3)
							.multilineTextAlignment(.leading)
						if let savedAt = item.savedAt {
							Text("saved.at \(ElapsedTime.text(since: savedAt))")
								.font(.caption)
								.foregroundStyle(Theme.secondaryText)
						}
					}
					.frame(maxWidth: .infinity, alignment: .leading)
				}
				.contentShape(Rectangle())
			}
			.buttonStyle(.borderless)
			.accessibilityIdentifier("saved.row")

			Button(action: onRemove) {
				Image(systemName: "bookmark.fill")
					.foregroundStyle(Theme.primary)
					.frame(width: 44, height: 44)
			}
			.buttonStyle(.borderless)
			.accessibilityLabel(Text("article.unsave"))
			.accessibilityIdentifier("saved.remove")
		}
		.padding(.vertical, 4)
	}
}

private struct SavedEmptyView: View {
	var body: some View {
		VStack(spacing: 12) {
			Image(systemName: "bookmark")
				.font(.system(size: 56))
				.foregroundStyle(Theme.onBackground.opacity(0.4))
				.accessibilityHidden(true)
			Text("saved.empty.title")
				.font(.title3.weight(.medium))
				.foregroundStyle(Theme.onBackground)
			Text("saved.empty.message")
				.font(.subheadline)
				.foregroundStyle(Theme.secondaryText)
				.multilineTextAlignment(.center)
		}
		.padding(.horizontal, 32)
		.frame(maxWidth: .infinity, maxHeight: .infinity)
	}
}
