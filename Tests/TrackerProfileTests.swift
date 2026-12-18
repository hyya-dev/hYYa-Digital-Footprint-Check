// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

import Testing
import Foundation
@testable import FootprintInspector

struct TrackerProfileTests {
    /// Every profile is keyed by a name the domain tables actually return, so none is unreachable.
    @Test func everyProfileMatchesACompanyName() {
        let names = Set(SiteKind.adTable.values).union(SiteKind.analyticsTable.values)
        for key in TrackerProfile.byCompany.keys {
            #expect(names.contains(key), "No domain maps to \(key)")
        }
    }

    /// A tracking claim is only made alongside a list of what's collected.
    @Test func trackingClaimsComeWithAList() {
        for (name, p) in TrackerProfile.byCompany where p.tracks {
            #expect(!p.gets.isEmpty, "\(name) claims tracking with no list")
        }
    }

    @Test func sampleAppNamesItsCompanies() {
        let weather = PrivacyReport.sample.apps.first { $0.bundleID == "com.example.weatherplus" }
        #expect(weather?.outsideCompanies == ["AppsFlyer"])
        #expect(TrackerProfile.of("AppsFlyer")?.gets.contains(.ip) == true)
    }
}
