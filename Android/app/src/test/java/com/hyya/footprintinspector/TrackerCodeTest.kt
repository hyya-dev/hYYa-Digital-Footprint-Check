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

class TrackerCodeTest {
    private fun scan(bytes: ByteArray) = mutableSetOf<String>().also { TrackerCode.search(ByteArrayInputStream(bytes), it) }

    @Test fun findsClassNames() {
        val dex = "xx Lcom/appsflyer/AppsFlyerLib; yy Lcom/google/firebase/analytics/FirebaseAnalytics; zz".toByteArray(Charsets.ISO_8859_1)
        assertEquals(setOf("AppsFlyer", "Google Analytics"), scan(dex))
    }

    /** A name split across two 1 MB pieces is still found. */
    @Test fun findsAcrossPieceBoundaries() {
        val name = "Lcom/adjust/sdk/Adjust;".toByteArray(Charsets.ISO_8859_1)
        val bytes = ByteArray((1 shl 20) + 64)
        System.arraycopy(name, 0, bytes, (1 shl 20) - 5, name.size)
        assertEquals(setOf("Adjust"), scan(bytes))
    }

    /** Meta's SDK in a shrunk app; React Native (also com/facebook) is not Meta tracking. */
    @Test fun metaSdkButNotReactNative() {
        assertEquals(setOf("Meta"), scan("Lcom/facebook/login/LoginManager;".toByteArray()))
        assertTrue(scan("Lcom/facebook/react/ReactActivity; Lcom/facebook/imagepipeline/core/X;".toByteArray()).isEmpty())
    }

    /** Web addresses alone aren't code: Google's analytics carries the ad server's address (Galaxy Watch plugin, 19 Dec). */
    @Test fun addressAloneIsNotAds() {
        assertTrue(scan("https://googleads.g.doubleclick.net/x app-measurement.com".toByteArray()).isEmpty())
    }

    /** Google's ad-ID helper alone isn't AdMob. */
    @Test fun adIdHelperIsNotAds() {
        assertTrue(scan("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;".toByteArray()).isEmpty())
    }

    @Test fun everyDetectedCompanyIsKnownOrSaidToPublishNothing() {
        val noList = setOf("AppLovin", "Vungle", "InMobi")
        for (c in TrackerCode.companies) assertTrue(c, c in TrackerProfile.byCompany || c in noList)
    }
}
