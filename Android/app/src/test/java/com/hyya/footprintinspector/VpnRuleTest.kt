// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector

import com.hyya.footprintinspector.scan.COULD_NOT_CHECK
import com.hyya.footprintinspector.scan.VpnRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VpnRuleTest {
    /** (b) Any VPN network, or an active network without NOT_VPN, counts as a VPN. */
    @Test fun vpnSeenEitherWay() {
        assertTrue(VpnRule.isOn(anyVpnTransport = true, activeHasNotVpn = true))
        assertTrue(VpnRule.isOn(anyVpnTransport = false, activeHasNotVpn = false))
        assertFalse(VpnRule.isOn(anyVpnTransport = false, activeHasNotVpn = true))
        assertFalse(VpnRule.isOn(anyVpnTransport = false, activeHasNotVpn = null))
    }

    /** (a) A failure while reading shows "Couldn't check", never "No VPN detected". */
    @Test fun failureIsNotNoVpn() {
        assertEquals(COULD_NOT_CHECK, VpnRule.reading { throw SecurityException("odd device") }.value)
        assertEquals("VPN detected", VpnRule.reading { true }.value)
        assertEquals("No VPN detected", VpnRule.reading { false }.value)
    }
}
