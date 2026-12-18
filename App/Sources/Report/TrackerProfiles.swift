// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Foundation

/// What an outside company says its own kit collects when an app or page contacts it.
///
/// Nobody on the device can see what an app actually sent: it's encrypted, and Apple's report
/// records only who was contacted. What we can show, honestly, is each company's own declaration:
/// its Apple privacy manifest (PrivacyInfo.xcprivacy) or its own disclosure page. Only facts read
/// in those primary sources are listed here, in our own words; a company that publishes nothing
/// gets no list, and the page says so. Sources and dates: docs/TRACKER-PROFILES.md.
struct TrackerProfile: Sendable {
    enum Item: Sendable, CaseIterable {
        case deviceID, adID, ip, roughLocation, device, usage, installs, purchases, adsSeen, accountID,
             crashes, pages, cookie, emailOpens, interests

        var text: String {
            switch self {
            case .deviceID: "An ID for your device"
            case .adID: "Your ad ID, only if you allowed this app to track you"
            case .ip: "Your IP address, which gives away your rough location"
            case .roughLocation: "Your rough location: city or country"
            case .device: "Your device model, system version and language"
            case .usage: "What you do in the app: opens, taps, screens"
            case .installs: "When you install and open the app"
            case .purchases: "What you buy in the app"
            case .adsSeen: "Which ads you saw and tapped"
            case .accountID: "An account ID, if the app gives it one"
            case .crashes: "Crash and speed reports"
            case .pages: "The pages you read and the links you follow"
            case .cookie: "A cookie ID that recognises you across websites"
            case .emailOpens: "Whether you opened the email and which links you tapped, with your IP address and the time"
            case .interests: "Interests it works out from what you read"
            }
        }
    }

    /// What the company says its kit collects. Empty when it publishes no list.
    let gets: [Item]
    /// True only when the company's own declaration says the data is used to track you.
    let tracks: Bool
    /// A plain note for special cases (closed down, depends on set-up).
    let note: String?

    init(_ gets: [Item], tracks: Bool = false, note: String? = nil) {
        self.gets = gets; self.tracks = tracks; self.note = note
    }

    /// By the company names `SiteKind.company(for:)` returns.
    static let byCompany: [String: TrackerProfile] = [
        // Advertising
        "Google Ads": .init([.deviceID, .adID, .adsSeen, .roughLocation, .usage, .crashes]),
        "Meta Ads": .init([.deviceID, .device, .adsSeen]),
        "Unity Ads": .init([.deviceID, .adID, .accountID, .roughLocation, .purchases, .usage, .adsSeen, .crashes], tracks: true),
        "ironSource": .init([.deviceID, .adID, .adsSeen, .crashes], tracks: true),
        "Chartboost": .init([.deviceID, .accountID, .roughLocation, .usage, .adsSeen]),
        "AdColony": .init([.deviceID, .adID, .adsSeen, .crashes]),
        "TikTok Ads": .init([.deviceID, .accountID, .adsSeen, .roughLocation, .crashes], tracks: true),
        "X Ads": .init([.adID, .ip, .device, .installs]),
        "Smaato": .init([.deviceID, .ip, .roughLocation, .adsSeen], tracks: true),
        "Criteo": .init([.cookie, .ip, .roughLocation, .device, .pages], tracks: true),
        "Taboola": .init([.cookie, .adID, .ip, .roughLocation, .device, .pages], tracks: true),
        "Outbrain": .init([.cookie, .adID, .roughLocation, .pages, .interests], tracks: true),
        "Magnite": .init([.cookie, .ip, .roughLocation, .pages, .adsSeen], tracks: true),
        "Moat": .init([], note: "Its owner closed this ad business in 2024."),
        // Usage tracking and marketing
        "Google Analytics": .init([.deviceID, .roughLocation, .usage, .purchases]),
        "Google Firebase": .init([.device]),
        "Google Tag Manager": .init([], note: "It passes on whatever the app or site set it up to send, so what it gets depends on them."),
        "Meta": .init([.deviceID, .adID, .installs, .purchases], tracks: true),
        "Adjust": .init([.deviceID, .adID, .device, .installs], tracks: true),
        "AppsFlyer": .init([.deviceID, .adID, .ip, .device, .installs, .usage], tracks: true),
        "Branch": .init([.deviceID, .crashes], tracks: true),
        "Kochava": .init([.deviceID, .usage], tracks: true),
        "Singular": .init([.deviceID], tracks: true),
        "OneSignal": .init([.usage]),
        "Amplitude": .init([.deviceID, .ip, .roughLocation, .device, .usage]),
        "Mixpanel": .init([.deviceID, .roughLocation, .device]),
        "Segment": .init([.deviceID, .adsSeen]),
        "Braze": .init([.accountID, .deviceID, .usage]),
        "TikTok": .init([.deviceID, .adID, .ip, .device], tracks: true),
        "X": .init([.adID, .ip, .device, .installs]),
        "Comscore": .init([.cookie, .deviceID, .ip, .roughLocation, .pages, .device], tracks: true),
        "Flurry": .init([.deviceID, .usage]),
        "Snap": .init([.deviceID, .adID, .ip, .device]),
        "Email click tracking": .init([.emailOpens]),
    ]

    static func of(_ company: String) -> TrackerProfile? { byCompany[company] }
}
