// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector

import com.hyya.footprintinspector.catalogue.Catalogue
import com.hyya.footprintinspector.model.Finding
import com.hyya.footprintinspector.model.FootprintScore
import com.hyya.footprintinspector.model.Group
import com.hyya.footprintinspector.model.OverallScore
import com.hyya.footprintinspector.model.Reading
import com.hyya.footprintinspector.model.Severity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FootprintScoreTest {
    /** Special access is scored once, in the Tracker part; the Footprint score leaves it out (9 Dec). */
    @Test fun specialAccessCountsOnlyInTracker() {
        val watch = Catalogue.list.filter { it.section.group == Group.WATCH && it.fix.fixable }
        assertTrue("No special-access findings to test", watch.isNotEmpty())
        val findings = watch.map { Finding(it, Reading(it.id, "1 app", severityOverride = Severity.HIGH)) }
        findings.forEach { assertEquals(0, FootprintScore.points(it)) }
        assertEquals(100, FootprintScore.of(findings).value)
        assertTrue(OverallScore.trackerPart(findings.count { it.isConcerning }) < 100)
    }

    /** Both scores use the same three level names, at the same thresholds. */
    @Test fun oneSetOfLevelWords() {
        for (v in listOf(20, 49, 50, 74, 75, 100)) {
            assertEquals(OverallScore(mapOf(OverallScore.Part.FOOTPRINT to v)).level!!.title, FootprintScore(v, 0, 0).level.title)
        }
    }
}
