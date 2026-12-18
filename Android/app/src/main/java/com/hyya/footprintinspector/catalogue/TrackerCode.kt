// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.catalogue

import android.content.Context
import android.content.pm.PackageManager
import java.io.InputStream
import java.util.zip.ZipFile

/**
 * Tracker code inside a found sensitive app (owner, 19 Dec: "design it", after the S25 measurement in
 * internal/docs/TRACKER-CODE-DETECTION-MEASURE-2026-12-19.md). The app's own installed files are read on the device
 * and searched for each company's code names and its own web addresses; nothing is kept or sent. Only apps named in
 * `<queries>` are visible, so only the sensitive catalogue can be looked into.
 *
 * Finding code means the app CAN send that company data, not that it did. Apps that scramble their code can hide it,
 * so finding nothing is never called "no trackers". Signatures are our own, from each SDK's package name and the
 * addresses its own docs name.
 */
object TrackerCode {
    private class Sig(val classes: List<String>, val hosts: List<String> = emptyList())

    /** Company names match TrackerProfiles. Crash reporters are left out: they aren't tracking. */
    private val sigs: Map<String, Sig> = linkedMapOf(
        "Google Ads" to Sig(listOf("Lcom/google/android/gms/ads/MobileAds;", "Lcom/google/android/gms/ads/AdView;"), listOf("googleads.g.doubleclick.net")),
        "Google Analytics" to Sig(listOf("Lcom/google/firebase/analytics/FirebaseAnalytics;", "Lcom/google/android/gms/measurement/AppMeasurement"), listOf("app-measurement.com")),
        // Meta's SDK core, login and sharing log app events by default; apps that shrink their code keep these package
        // names (found missing in an eSIM app, 19 Dec check against apkanalyzer). Not Fresco or React Native (com/facebook/react).
        "Meta" to Sig(listOf("Lcom/facebook/appevents/", "Lcom/facebook/core/", "Lcom/facebook/login/", "Lcom/facebook/share/",
            "Lcom/facebook/applinks/", "Lcom/facebook/gamingservices/")),
        "Meta Ads" to Sig(listOf("Lcom/facebook/ads/")),
        "AppsFlyer" to Sig(listOf("Lcom/appsflyer/"), listOf("appsflyer.com", "appsflyersdk.com")),
        "Adjust" to Sig(listOf("Lcom/adjust/sdk/"), listOf("app.adjust.com")),
        "AppLovin" to Sig(listOf("Lcom/applovin/"), listOf("applovin.com")),
        "Unity Ads" to Sig(listOf("Lcom/unity3d/ads/"), listOf("unityads.unity3d.com")),
        "ironSource" to Sig(listOf("Lcom/ironsource/"), listOf("ironsrc.mobi")),
        "Chartboost" to Sig(listOf("Lcom/chartboost/")),
        "Vungle" to Sig(listOf("Lcom/vungle/")),
        "InMobi" to Sig(listOf("Lcom/inmobi/")),
        "TikTok Ads" to Sig(listOf("Lcom/bytedance/sdk/openadsdk/")),
        "Branch" to Sig(listOf("Lio/branch/referral/"), listOf("api2.branch.io")),
        "Kochava" to Sig(listOf("Lcom/kochava/")),
        "Singular" to Sig(listOf("Lcom/singular/sdk/")),
        "OneSignal" to Sig(listOf("Lcom/onesignal/")),
        "Amplitude" to Sig(listOf("Lcom/amplitude/"), listOf("api2.amplitude.com")),
        "Mixpanel" to Sig(listOf("Lcom/mixpanel/"), listOf("api.mixpanel.com")),
        "Segment" to Sig(listOf("Lcom/segment/analytics/"), listOf("api.segment.io")),
        "Braze" to Sig(listOf("Lcom/braze/", "Lcom/appboy/")),
        "Flurry" to Sig(listOf("Lcom/flurry/"), listOf("data.flurry.com")),
        "Comscore" to Sig(listOf("Lcom/comscore/"), listOf("scorecardresearch.com")),
        "Smaato" to Sig(listOf("Lcom/smaato/")),
    )

    private val patterns: List<Pair<String, ByteArray>> =
        sigs.flatMap { (co, s) -> (s.classes + s.hosts).map { co to it.toByteArray(Charsets.ISO_8859_1) } }
    private val longest = patterns.maxOf { it.second.size }

    /** Companies whose code is in the app's files, or null if they couldn't be read. Slow for big apps: call off the main thread. */
    fun scan(context: Context, pkg: String): Set<String>? = runCatching {
        val ai = context.packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
        val found = mutableSetOf<String>()
        // Only the public copy of the app's code (Play policy check, 19 Dec); its code is read as bytes, never loaded or run.
        for (path in listOfNotNull(ai.publicSourceDir) + ai.splitPublicSourceDirs.orEmpty()) {
            ZipFile(path).use { z ->
                for (e in z.entries()) {
                    if (!DEX.matches(e.name)) continue
                    z.getInputStream(e).use { search(it, found) }
                    if (found.size == sigs.size) return@runCatching found
                }
            }
        }
        found
    }.getOrNull()

    /** Streams the file in 1 MB pieces (overlapping by the longest pattern), so memory stays small for any app. */
    internal fun search(input: InputStream, found: MutableSet<String>) {
        val chunk = ByteArray(CHUNK + longest)
        var carry = 0
        while (true) {
            val n = input.read(chunk, carry, CHUNK)
            if (n <= 0) break
            val len = carry + n
            for ((co, p) in patterns) if (co !in found && indexOf(chunk, len, p) >= 0) found += co
            carry = minOf(longest - 1, len)
            System.arraycopy(chunk, len - carry, chunk, 0, carry)
        }
    }

    private fun indexOf(h: ByteArray, len: Int, p: ByteArray): Int {
        val first = p[0]
        var i = 0
        val last = len - p.size
        while (i <= last) {
            if (h[i] == first) {
                var j = 1
                while (j < p.size && h[i + j] == p[j]) j++
                if (j == p.size) return i
            }
            i++
        }
        return -1
    }

    private val DEX = Regex("classes\\d*\\.dex")
    private const val CHUNK = 1 shl 20

    /** For tests: the companies a signature list covers. */
    internal val companies: Set<String> get() = sigs.keys
}
