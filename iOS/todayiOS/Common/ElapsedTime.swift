import Foundation

/// "3 mins ago"-style labels with the same rules as Android's elapsedTime(): seconds, minutes
/// and hours within a day, "1 day ago", then the date.
enum ElapsedTime {
	static func text(since date: Date, now: Date = .now, timeZone: TimeZone = .current, locale: Locale = .current) -> String {
		let seconds = max(0, Int(now.timeIntervalSince(date)))
		let days = seconds / 86_400
		switch days {
		case 0:
			let hours = seconds / 3_600
			let minutes = seconds / 60
			if hours > 0 { return String(localized: "elapsed.hours \(hours)") }
			if minutes > 0 { return String(localized: "elapsed.minutes \(minutes)") }
			return String(localized: "elapsed.seconds \(seconds)")
		case 1:
			return String(localized: "elapsed.day")
		default:
			return DateText.day(date, timeZone: timeZone, locale: locale)
		}
	}
}

/// Dates as the Android app writes them, e.g. "21 Dec 2026".
enum DateText {
	static func day(_ date: Date, timeZone: TimeZone = .current, locale: Locale = .current) -> String {
		let formatter = DateFormatter()
		formatter.dateFormat = "dd MMM yyyy"
		formatter.timeZone = timeZone
		formatter.locale = locale
		return formatter.string(from: date)
	}
}
