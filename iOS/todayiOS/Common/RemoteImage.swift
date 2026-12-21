import SwiftUI
import UIKit

/// Loads an image preferring the on-disk cache, so story images still show offline (AsyncImage
/// revalidates with the server and shows nothing when that fails).
struct RemoteImage: View {
	let url: URL?
	@State private var image: UIImage?

	var body: some View {
		ZStack {
			Theme.onBackground.opacity(0.08)
			if let image {
				Image(uiImage: image)
					.resizable()
					.scaledToFill()
			}
		}
		.clipped()
		.task(id: url) { image = await ImageLoader.shared.image(for: url) }
		.accessibilityHidden(true)
	}
}

/// Decoded images in memory, bytes in URLCache.shared (sized at launch in TodayApp).
final class ImageLoader {
	static let shared = ImageLoader()
	private let memory = NSCache<NSURL, UIImage>()

	func image(for url: URL?) async -> UIImage? {
		guard let url else { return nil }
		if let cached = memory.object(forKey: url as NSURL) { return cached }
		var request = URLRequest(url: url)
		request.cachePolicy = .returnCacheDataElseLoad
		guard let (data, _) = try? await URLSession.shared.data(for: request),
		      let image = UIImage(data: data) else { return nil }
		memory.setObject(image, forKey: url as NSURL)
		return image
	}
}
