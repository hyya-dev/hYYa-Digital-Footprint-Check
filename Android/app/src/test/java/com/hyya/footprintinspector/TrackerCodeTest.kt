// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector

import com.hyya.footprintinspector.catalogue.TrackerCode
import com.hyya.footprintinspector.catalogue.TrackerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File

/** The real list the app ships (assets/exodus-trackers.tsv, from Exodus Privacy). */
class TrackerCodeTest {
    private val m = TrackerCode.parse(File("src/main/assets/${TrackerCode.LIST}").readText())
    private fun scan(text: String, own: String? = null) = scan(text.toByteArray(Charsets.ISO_8859_1), own)
    private fun scan(bytes: ByteArray, own: String? = null) =
        mutableSetOf<Int>().also { m.search(ByteArrayInputStream(bytes), own, it) }.map { m.companies[it].name }.toSet()

    @Test fun findsClassNames() =
        assertEquals(setOf("AppsFlyer", "Google Analytics"), scan("xx Lcom/appsflyer/AppsFlyerLib; yy Lcom/google/firebase/analytics/FirebaseAnalytics; zz"))

    /** A name split across two read buffers (64 KB) is still found. */
    @Test fun findsAcrossBufferEdges() {
        val name = "Lcom/adjust/sdk/Adjust;".toByteArray(Charsets.ISO_8859_1)
        val bytes = ByteArray((1 shl 16) + 64).also { System.arraycopy(name, 0, it, (1 shl 16) - 5, name.size) }
        assertEquals(setOf("Adjust"), scan(bytes))
    }

    /** Names end at a boundary: TuneIn's own code isn't the Tune tracker. */
    @Test fun packageNamesEndAtABoundary() {
        assertTrue(scan("Lcom/tunein/player/X;").isEmpty())
        assertEquals(setOf("Tune"), scan("Lcom/tune/TuneEvent;"))
    }

    /** Code under the app's own package name is the app itself (WeChat's location plugin); other Google code in a
     *  Google app still counts, as Exodus counts it (Firebase in Google Lens, 19 Dec). */
    @Test fun onlyTheAppsOwnPackageIsSkipped() =
        assertEquals(setOf("Google Analytics"), scan("Lcom/google/firebase/analytics/FirebaseAnalytics;", TrackerCode.ownOf("com.google.ar.lens")))

    /** A company's own code in its own app isn't an outside company (WeChat's location plugin). */
    @Test fun ownCompanyCodeIsNotCounted() {
        val wechat = "Lcom/tencent/mm/plugin/location/X;"
        assertTrue(scan(wechat, TrackerCode.ownOf("com.tencent.mm")).isEmpty())
        assertTrue(scan(wechat).isNotEmpty())
    }

    /** Web addresses alone aren't code: Google's analytics carries the ad server's address (Galaxy Watch plugin, 19 Dec). */
    @Test fun addressAloneIsNotAds() = assertTrue(scan("https://googleads.g.doubleclick.net/x app-measurement.com").isEmpty())

    /** Google's ad-ID helper alone isn't AdMob. */
    @Test fun adIdHelperIsNotAds() = assertTrue(scan("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;").isEmpty())

    /** Meta's SDK in a shrunk app; React Native and Fresco (also com/facebook) are not Meta tracking. */
    @Test fun metaSdkButNotReactNative() {
        assertEquals(setOf("Meta"), scan("Lcom/facebook/login/LoginManager; Lcom/facebook/core/X;"))
        assertTrue(scan("Lcom/facebook/react/ReactActivity; Lcom/facebook/imagepipeline/core/X; Lcom/facebook/flipper/X;").isEmpty())
    }

    /** Leaving the page stops the read at the next piece (security review, 19 Dec). */
    @Test fun stopsWhenAskedTo() {
        var pieces = 0
        val bytes = ByteArray(10 shl 16)
        val read = m.search(ByteArrayInputStream(bytes), null, mutableSetOf()) { pieces++ < 2 }
        assertEquals(2L shl 16, read)
    }

    /** Crash reporters are left out of the list on purpose. */
    @Test fun crashReportersLeftOut() = assertTrue(scan("Lio/sentry/Sentry; Lcom/bugsnag/android/Bugsnag;").isEmpty())

    /** Every company we sourced a list for, or found publishing none, is a name the list can show. */
    @Test fun profilesMatchListNames() {
        val names = m.companies.map { it.name }.toSet()
        for (c in TrackerProfile.byCompany.keys + TrackerProfile.publishesNothing) assertTrue(c, c in names)
    }
}
