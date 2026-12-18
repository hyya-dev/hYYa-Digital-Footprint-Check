// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.catalogue

/**
 * What an outside company says its own kit collects, from its own privacy declaration or disclosure page, in our own
 * words. Same facts and sources as the Apple app (docs/TRACKER-PROFILES.md, read 19 Dec 2026). A company that
 * publishes nothing has no list, and the app says so instead of guessing.
 */
class TrackerProfile(val gets: List<Item>, val tracks: Boolean = false, val note: String? = null) {
    enum class Item(val text: String) {
        DEVICE_ID("An ID for your device"),
        AD_ID("Your advertising ID, unless you've deleted it"),
        IP("Your IP address, which gives away your rough location"),
        ROUGH_LOCATION("Your rough location: city or country"),
        DEVICE("Your device model, system version and language"),
        USAGE("What you do in the app: opens, taps, screens"),
        INSTALLS("When you install and open the app"),
        PURCHASES("What you buy in the app"),
        ADS_SEEN("Which ads you saw and tapped"),
        ACCOUNT_ID("An account ID, if the app gives it one"),
        CRASHES("Crash and speed reports"),
    }

    companion object {
        private fun p(vararg items: Item, tracks: Boolean = false) = TrackerProfile(items.toList(), tracks)

        /** Companies whose kit has no published list of what it collects (checked 19 Dec 2026; docs/TRACKER-PROFILES.md). */
        val publishesNothing = setOf("AppLovin", "Vungle", "InMobi", "AppNexus", "PubMatic")

        val byCompany: Map<String, TrackerProfile> = mapOf(
            "Google Ads" to p(Item.DEVICE_ID, Item.AD_ID, Item.ADS_SEEN, Item.ROUGH_LOCATION, Item.USAGE, Item.CRASHES),
            "Meta Ads" to p(Item.DEVICE_ID, Item.DEVICE, Item.ADS_SEEN),
            "Unity Ads" to p(Item.DEVICE_ID, Item.AD_ID, Item.ACCOUNT_ID, Item.ROUGH_LOCATION, Item.PURCHASES, Item.USAGE, Item.ADS_SEEN, Item.CRASHES, tracks = true),
            "ironSource" to p(Item.DEVICE_ID, Item.AD_ID, Item.ADS_SEEN, Item.CRASHES, tracks = true),
            "Chartboost" to p(Item.DEVICE_ID, Item.ACCOUNT_ID, Item.ROUGH_LOCATION, Item.USAGE, Item.ADS_SEEN),
            "TikTok Ads" to p(Item.DEVICE_ID, Item.ACCOUNT_ID, Item.ADS_SEEN, Item.ROUGH_LOCATION, Item.CRASHES, tracks = true),
            "Smaato" to p(Item.DEVICE_ID, Item.IP, Item.ROUGH_LOCATION, Item.ADS_SEEN, tracks = true),
            "Google Analytics" to p(Item.DEVICE_ID, Item.ROUGH_LOCATION, Item.USAGE, Item.PURCHASES),
            "Meta" to p(Item.DEVICE_ID, Item.AD_ID, Item.INSTALLS, Item.PURCHASES, tracks = true),
            "Adjust" to p(Item.DEVICE_ID, Item.AD_ID, Item.DEVICE, Item.INSTALLS, tracks = true),
            "AppsFlyer" to p(Item.DEVICE_ID, Item.AD_ID, Item.IP, Item.DEVICE, Item.INSTALLS, Item.USAGE, tracks = true),
            "Branch" to p(Item.DEVICE_ID, Item.CRASHES, tracks = true),
            "Kochava" to p(Item.DEVICE_ID, Item.USAGE, tracks = true),
            "Singular" to p(Item.DEVICE_ID, tracks = true),
            "OneSignal" to p(Item.USAGE),
            "Amplitude" to p(Item.DEVICE_ID, Item.IP, Item.ROUGH_LOCATION, Item.DEVICE, Item.USAGE),
            "Mixpanel" to p(Item.DEVICE_ID, Item.ROUGH_LOCATION, Item.DEVICE),
            "Segment" to p(Item.DEVICE_ID, Item.ADS_SEEN),
            "Braze" to p(Item.ACCOUNT_ID, Item.DEVICE_ID, Item.USAGE),
            "Flurry" to p(Item.DEVICE_ID, Item.USAGE),
            "Comscore" to p(Item.DEVICE_ID, Item.IP, Item.ROUGH_LOCATION, Item.DEVICE, tracks = true),
        )
    }
}
