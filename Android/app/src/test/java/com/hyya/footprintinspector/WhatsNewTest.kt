// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector

import com.hyya.footprintinspector.remind.WhatsNew
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsNewTest {
    /** Every release that ships has its What's new lines, in calm, device-neutral words. */
    @Test fun thisVersionHasNotes() {
        val notes = WhatsNew.notes[BuildConfig.VERSION_NAME.substringBefore("-")]
        assertTrue("No What's new for ${BuildConfig.VERSION_NAME}", !notes.isNullOrEmpty())
        val banned = Regex("(?i)\\b(iphone|ipad|phone|amazing|spy|spies|detect(s|ed)? spyware)\\b")
        notes!!.forEach { assertTrue("Wording: $it", banned.find(it) == null) }
    }
}
