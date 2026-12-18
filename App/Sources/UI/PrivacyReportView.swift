// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

#if os(iOS)
import SwiftUI
import UniformTypeIdentifiers

/// The Tracker tab: the person's own App Privacy Report, opened from Files and read on the device,
/// judged plainly. Only sharing with outside advertising or analytics companies is flagged.
/// Kept only while this screen is open, never saved or sent.
struct PrivacyReportView: View {
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var report: PrivacyReport?
    @State private var importing = false
    @State private var problem: String?
    @State private var opened = 0
    @State private var showNormal = false
    /// Bumped whenever the report is cleared or a new read starts, so a read still running when
    /// the app leaves active can't bring the report back.
    @State private var readGeneration = 0
    @Environment(PrivacyCheck.self) private var check
    /// Apps the person chose to keep: still listed, not counted.
    @State private var kept: Set<String> = LaunchOptions.has("-sampleData") ? [] : KeptApps.load()
    var onNext: (() -> Void)? = nil

    /// The apps that count: shared with outside companies and not kept.
    private func counted(_ r: PrivacyReport) -> [PrivacyReport.AppActivity] { r.sharing.filter { !kept.contains($0.bundleID) } }

    private func setKept(_ keep: Bool, _ id: String) {
        if keep { kept.insert(id); Haptics.success() } else { kept.remove(id) }
        if !LaunchOptions.has("-sampleData") { KeptApps.save(kept) }
    }

    private static let types: [UTType] = [UTType(filenameExtension: "ndjson") ?? .data, .json, .plainText, .data]

    var body: some View {
        NavigationStack {
            Page(resetOn: AnyHashable(opened)) {
                HeroCard(eyebrow: "Tracker",
                         title: report == nil ? "What did your apps do?" : "Here's what they did",
                         subtitle: "Your device keeps a record of which apps used your private data and who they talked to. Open it here and I'll explain it plainly.",
                         mood: report == nil ? .thinking : (counted(report!).isEmpty ? .happy : .concerned),
                         mascotSize: 96)

                if let report {
                    results(report)
                        .transition(reduceMotion ? .opacity : .move(edge: .bottom).combined(with: .opacity))
                } else {
                    howTo
                }

                if let problem {
                    ToneCard(tone: .alert, title: "Couldn't read that file", symbol: "exclamationmark.triangle") {
                        Text(problem).font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
                    }
                }

                // Before a report: the one action. After: a quiet way to open a newer one.
                if report == nil {
                    Button("Analyze my report") { importing = true }
                        .buttonStyle(PrimaryCTAButtonStyle())
                    Label {
                        Text("Read only on this device and never sent. For your score, only the number of apps that shared your data is kept, never the report itself. Apps you choose to keep are remembered by their ID only.")
                            .fixedSize(horizontal: false, vertical: true)
                    } icon: { Image(systemName: "lock.fill").foregroundStyle(Brand.sand) }
                    .font(.brand(.footnote))
                    .foregroundStyle(Brand.textSubtle)
                } else {
                    Button("Analyze a newer report") { importing = true }
                        .buttonStyle(GhostButtonStyle())
                        .frame(maxWidth: .infinity)
                }

                if let onNext, report != nil { NextStepCard(step: .checkup, action: onNext) }
            }
            .navigationTitle("Tracker")
            // The page's own heading names it; no second title bar above it, as on Score,
            // Footprint and Settings.
            .hiddenNavigationBar()
            .fileImporter(isPresented: $importing, allowedContentTypes: Self.types) { result in load(result) }
            .onChange(of: scenePhase) { _, phase in if phase != .active { report = nil; readGeneration += 1 } }
            .onChange(of: report.map { counted($0).count }) { _, n in if let n { check.recordTracker(sharing: n) } }
            .task { if LaunchOptions.has("-sampleData") && report == nil { report = .sample } }
            .sensoryFeedback(trigger: opened) { _, _ in (report.map { counted($0).isEmpty } ?? true) ? .success : .warning }
        }
    }

    private var howTo: some View {
        ToneCard(tone: .explain, title: "Get your report", symbol: "doc.text.magnifyingglass") {
            StepList(steps: [
                "Open Settings and type App Privacy Report in its search bar, or go to Privacy & Security › App Privacy Report. If it's off, turn it on and come back in a few days.",
                "Tap the Share button at the top right to export it, then Save to Files.",
                "Come back here and tap Analyze my report.",
            ], tint: Tone.explain.tint)
            Button("Open Settings") { SettingsLink.openSettingsHome() }
                .buttonStyle(GhostButtonStyle())
                .frame(maxWidth: .infinity)
        }
    }

    @ViewBuilder private func results(_ r: PrivacyReport) -> some View {
        let ranked = r.ranked
        let worth = ranked.filter { ($0.verdict == .sharesOutside && !kept.contains($0.bundleID)) || $0.verdict == .contentTrackers }
        let keptApps = ranked.filter { $0.verdict == .sharesOutside && kept.contains($0.bundleID) }
        let sharing = counted(r)
        let used = ranked.filter { $0.verdict == .usedData }
        let calm = ranked.filter { $0.verdict == .normal || $0.verdict == .crashReports }

        SummaryRing(slices: [
            .alert(worth.count, "worth a look"),
            .amber(used.count, "used data, nothing shared"),
            .fine(calm.count, "nothing unusual"),
        ], caption: "apps")

        ToneCard(tone: sharing.isEmpty ? .fix : .alert, title: "In short", symbol: "text.magnifyingglass") {
            VStack(alignment: .leading, spacing: 10) {
                summaryLine(sharing.count, one: "app shared data with outside advertising or analytics companies",
                            many: "apps shared data with outside advertising or analytics companies", tone: sharing.isEmpty ? .fix : .alert)
                if !keptApps.isEmpty { summaryLine(keptApps.count, one: "app you keep: you trust it, so it's not in your score",
                            many: "apps you keep: you trust them, so they're not in your score", tone: .context) }
                if !used.isEmpty { summaryLine(used.count, one: "app used your private data without sharing it",
                            many: "apps used your private data without sharing it", tone: .explain) }
                if !calm.isEmpty { summaryLine(calm.count, one: "app did nothing unusual", many: "apps did nothing unusual", tone: .fix) }
            }
        }

        limitsCard(r)
        appListCard(r)

        if !worth.isEmpty {
            SectionTitle(title: "Worth a look", trailing: "\(worth.count)")
            ForEach(worth) { app in AppActivityCard(app: app, kept: false) { setKept($0, app.bundleID) } }
        }
        if !keptApps.isEmpty {
            SectionTitle(title: "Kept: you trust these", trailing: "\(keptApps.count)")
            ForEach(keptApps) { app in AppActivityCard(app: app, kept: true) { setKept($0, app.bundleID) } }
        }
        if !used.isEmpty {
            SectionTitle(title: "Used your data, nothing shared", trailing: "\(used.count)")
            ForEach(used) { app in AppActivityCard(app: app) }
        }
        if !calm.isEmpty {
            ToneCard(tone: .fix, title: "Nothing unusual", symbol: "checkmark.seal") {
                Text("\(calm.count) apps only talked to their own servers, Apple, or the sign-in and hosting services apps are built on. Some send crash reports, which is usually harmless.")
                    .font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
                Button(showNormal ? "Hide them" : "Show them") {
                    withAnimation(reduceMotion ? nil : .snappy) { showNormal.toggle() }
                    Haptics.selection()
                }
                .font(.brand(.subheadline, .semibold))
                .foregroundStyle(Tone.fix.tint)
            }
            if showNormal {
                ForEach(calm) { app in AppActivityCard(app: app).transition(.opacity) }
            }
        }

        ToneCard(tone: .fix, title: "Take access back", symbol: "wrench.and.screwdriver") {
            StepList(steps: [
                "Open Settings › Apps and pick an app from the list above.",
                "Turn off anything it doesn't need: Location, Photos, Contacts, Microphone, Camera.",
                "Turn off Allow Tracking for apps that share with advertising companies, or delete apps you no longer use.",
            ], tint: Tone.fix.tint)
            Button("Open Settings") { SettingsLink.openSettingsHome() }
                .buttonStyle(PrimaryCTAButtonStyle())
        }
    }

    private func summaryLine(_ n: Int, one: String, many: String, tone: Tone) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 10) {
            Text("\(n)").font(.brand(.title3, .bold).monospacedDigit()).foregroundStyle(tone.tint).frame(minWidth: 28, alignment: .leading)
            Text(n == 1 ? one : many).font(.brand(.subheadline)).foregroundStyle(Brand.ink).fixedSize(horizontal: false, vertical: true)
        }
    }

    /// What the report can't show, said up front so nobody reads silence as all-clear.
    private func limitsCard(_ r: PrivacyReport) -> some View {
        ToneCard(tone: .limit, title: "What this report can't show", symbol: "calendar.badge.exclamationmark") {
            VStack(alignment: .leading, spacing: 8) {
                if let accessFrom = r.accessFrom, let from = r.from {
                    bullet("Who apps talked to covers only the last 7 days, from \(from.formatted(date: .abbreviated, time: .omitted)). Their use of your data goes back further, to \(accessFrom.formatted(date: .abbreviated, time: .omitted)). Apps that send things when first installed, or only now and then, may not appear.")
                } else {
                    bullet("It covers only the last 7 days\(r.from.map { ", from \($0.formatted(date: .abbreviated, time: .omitted))" } ?? ""). Apps that send things when first installed, or only now and then, may not appear.")
                }
                bullet("It shows who an app talked to, not what it sent. Where a company publishes what its kit collects, each app below lists it.")
                bullet("Sites are named by their address. We explain the ones we know; the rest are usually the app's own content.")
            }
        }
    }

    private func bullet(_ text: String) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 8) {
            Circle().fill(Tone.limit.tint.opacity(0.7)).frame(width: 5, height: 5)
            Text(text).font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
        }
    }

    /// The question people most want answered, answered honestly.
    private func appListCard(_ r: PrivacyReport) -> some View {
        ToneCard(tone: .explain, title: "Did any app send my list of apps?", symbol: "questionmark.app") {
            Text("Nothing on your device records that: the system doesn't log when an app checks which other apps you have, and this report can't see inside what apps send.")
                .font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
            if r.sharing.isEmpty {
                Text("No app here shared data with an outside advertising or analytics company, so there's nowhere obvious it could have gone.")
                    .font(.brand(.subheadline, .semibold)).foregroundStyle(Tone.fix.tint).fixedSize(horizontal: false, vertical: true)
            } else {
                Text("What it does show: \(r.sharing.count == 1 ? "one app" : "\(r.sharing.count) apps") shared data with outside advertising or analytics companies. That's where details like that usually end up:")
                    .font(.brand(.subheadline, .semibold)).foregroundStyle(Brand.ink).fixedSize(horizontal: false, vertical: true)
                FlowRow {
                    ForEach(r.sharing.prefix(12)) { app in ToneBadge(text: app.name, tone: .alert) }
                }
            }
        }
    }

    private func load(_ result: Result<URL, Error>) {
        problem = nil
        guard case .success(let url) = result else { return }
        readGeneration += 1
        let generation = readGeneration
        Task {
            do {
                // Off the main thread: a very large file must not freeze the app.
                let r = try await Task.detached(priority: .userInitiated) { try Self.readReport(at: url) }.value
                guard generation == readGeneration, scenePhase == .active else { return }
                withAnimation(reduceMotion ? nil : .spring(response: 0.45, dampingFraction: 0.85)) { report = r; showNormal = false }
                opened += 1
            } catch {
                problem = (error as? LocalizedError)?.errorDescription ?? PrivacyReport.ReadError.notAReport.errorDescription
                Haptics.warning()
            }
        }
    }

    private nonisolated static func readReport(at url: URL) throws -> PrivacyReport {
        let scoped = url.startAccessingSecurityScopedResource()
        defer { if scoped { url.stopAccessingSecurityScopedResource() } }
        // Reads one byte past the limit rather than trusting the size the file reports.
        let handle = try FileHandle(forReadingFrom: url)
        defer { try? handle.close() }
        let data = try handle.read(upToCount: PrivacyReport.maxBytes + 1) ?? Data()
        guard data.count <= PrivacyReport.maxBytes else { throw PrivacyReport.ReadError.tooBig }
        return try PrivacyReport.read(data)
    }
}

/// One outside company and what it says its own kit collects, in plain words. A company that
/// publishes nothing is named as such rather than guessed at.
private struct CompanyGets: View {
    let company: String
    let tone: Tone

    var body: some View {
        let profile = TrackerProfile.of(company)
        VStack(alignment: .leading, spacing: 6) {
            Text(Brand.brandUppercased("What \(company) says it collects"))
                .font(.brand(.caption, .semibold)).tracking(1.1).foregroundStyle(Brand.textSubtle)
                .fixedSize(horizontal: false, vertical: true)
            if let profile, !profile.gets.isEmpty {
                ForEach(profile.gets, id: \.self) { item in
                    HStack(alignment: .firstTextBaseline, spacing: 8) {
                        Circle().fill(tone.tint.opacity(0.8)).frame(width: 5, height: 5)
                        Text(item.text).font(.brand(.subheadline)).foregroundStyle(Brand.ink).fixedSize(horizontal: false, vertical: true)
                    }
                }
            }
            if let note = profile?.note {
                Text(note).font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
            } else if profile == nil || profile!.gets.isEmpty {
                Text("\(company) doesn't publish what its kit collects, so we can't list it.")
                    .font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
            }
            if profile?.tracks == true {
                Text("By its own account, this is used to track you across other companies' apps and websites.")
                    .font(.brand(.footnote, .semibold)).foregroundStyle(Tone.alert.tint).fixedSize(horizontal: false, vertical: true)
            }
        }
        .accessibilityElement(children: .combine)
    }
}

/// One app, judged plainly: a verdict and why, what it used, and who it talked to, grouped by
/// what each site is. Raw addresses sit behind a tap.
private struct AppActivityCard: View {
    let app: PrivacyReport.AppActivity
    /// Kept by the person: listed, not counted.
    var kept = false
    /// "Keep: I trust this" or Undo, for apps that shared with outside companies.
    var onKeep: ((Bool) -> Void)? = nil
    @State private var showSites = false
    @State private var showAllCompanies = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    /// The companies to explain: the ones the app itself reached, or, for content, the trackers in it.
    private var profiled: [String] {
        switch app.verdict {
        case .sharesOutside: app.outsideCompanies
        case .contentTrackers: app.contentCompanies
        default: []
        }
    }

    /// The card's answer, first and largest.
    private var headline: String {
        let c = app.outsideCompanies
        let who = c.count <= 2 ? c.joined(separator: " and ") : "\(c[0]), \(c[1]) and \(c.count - 2) more"
        return "Sent data to \(who)"
    }

    /// Said once per card, where the question comes up: why the content itself can't be shown,
    /// and where the exact answer lives.
    private var cantSee: some View {
        VStack(alignment: .leading, spacing: 6) {
            Label {
                Text("What was actually sent is encrypted. Apple's report records who an app contacted, never what it sent, so no app on your device can read it.")
                    .fixedSize(horizontal: false, vertical: true)
            } icon: { Image(systemName: "lock").foregroundStyle(Brand.textSubtle) }
            if app.verdict == .sharesOutside {
                Label {
                    Text("To see what \(app.name) says it collects, open its App Store page and scroll to App Privacy. You can also ask the company for a copy of your data.")
                        .fixedSize(horizontal: false, vertical: true)
                } icon: { Image(systemName: "doc.text.magnifyingglass").foregroundStyle(Brand.textSubtle) }
            }
        }
        .font(.brand(.footnote))
        .foregroundStyle(Brand.textMuted)
    }

    private var tone: Tone {
        if kept { return .context }
        return switch app.verdict {
        case .sharesOutside: .alert
        case .contentTrackers, .usedData: .explain
        case .crashReports, .normal: .fix
        }
    }

    private var why: String {
        switch app.verdict {
        case .sharesOutside:
            "It talked to \(app.outsideCompanies.prefix(3).joined(separator: ", "))\(app.outsideCompanies.count > 3 ? " and others" : ""): companies outside the app that record how you use it, for measuring and marketing."
        case .contentTrackers:
            "Something you opened inside it, like an email's images or a web page, loaded a tracker. That's the sender's doing, not the app's."
        case .usedData:
            app.isThisApp ? "That's us: the moments you tapped Show me to see a permission for yourself."
                : app.sites.values.contains(where: { app.kind(of: $0) == .publicData })
                ? "It used your data and asked public services for answers, like the weather or a place name. They get the location they answer for, but don't track you. No advertising or analytics company was contacted."
                : "It used private data, but didn't talk to any outside advertising or analytics company in this report."
        case .crashReports:
            "Besides its own service, it only sends error reports when it crashes. Usually harmless."
        case .normal:
            "It only talked to its own servers, Apple, or the sign-in and hosting services apps are built on."
        }
    }

    var body: some View {
        ToneCard(tone: tone, title: app.name, symbol: app.verdict == .sharesOutside ? "exclamationmark.bubble" : "app") {
            ToneBadge(text: kept ? "Kept · not in your score" : app.verdict.label, tone: tone)
            if !app.isThisApp && AppNames.knownName(for: app.bundleID) == nil {
                // Not a widely used app: the name comes from its ID, so say so instead of guessing.
                Text("Name worked out from the app's ID\(AppNames.maker(ofUnnamed: app.bundleID).map { ", made by \($0)" } ?? ""). It may look different on your Home Screen.")
                    .font(.brand(.footnote)).foregroundStyle(Brand.textSubtle).fixedSize(horizontal: false, vertical: true)
            }
            if app.verdict == .sharesOutside && !kept {
                Text(headline)
                    .font(.brand(.title3, .bold)).foregroundStyle(Tone.alert.tint)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityAddTraits(.isHeader)
            } else {
                Text(why).font(.brand(.subheadline)).foregroundStyle(Brand.textMuted).fixedSize(horizontal: false, vertical: true)
            }
            // What each outside company says it collects: the closest honest answer to "what did they get?".
            ForEach(profiled.prefix(showAllCompanies ? profiled.count : 2), id: \.self) { company in
                CompanyGets(company: company, tone: tone)
            }
            if profiled.count > 2 {
                Button(showAllCompanies ? "Show fewer companies" : "Show \(profiled.count - 2) more \(profiled.count - 2 == 1 ? "company" : "companies")") {
                    withAnimation(reduceMotion ? nil : .snappy) { showAllCompanies.toggle() }
                    Haptics.selection()
                }
                .font(.brand(.footnote, .semibold)).foregroundStyle(Brand.sand)
            }
            if !profiled.isEmpty { cantSee }
            if app.verdict == .contentTrackers {
                Text("Turn on Settings › Apps › Mail › Privacy Protection to block email trackers.")
                    .font(.brand(.footnote)).foregroundStyle(Tone.fix.tint).fixedSize(horizontal: false, vertical: true)
            }
            if !app.uses.isEmpty {
                Text(Brand.brandUppercased("Used"))
                    .font(.brand(.caption, .semibold)).tracking(1.1).foregroundStyle(Brand.textSubtle)
                FlowRow {
                    ForEach(app.sortedUses, id: \.0) { kind, count in
                        ToneBadge(text: count > 1 ? "\(kind.title) ×\(count)" : kind.title, symbol: kind.symbol, tone: .explain)
                    }
                }
                if app.verdict == .sharesOutside, let first = app.outsideCompanies.first {
                    Text("The report can't show whether any of this went to \(app.outsideCompanies.count == 1 ? first : "these companies").")
                        .font(.brand(.footnote)).foregroundStyle(Brand.textSubtle).fixedSize(horizontal: false, vertical: true)
                }
            }
            if !app.sites.isEmpty {
                Text(Brand.brandUppercased("Talked to"))
                    .font(.brand(.caption, .semibold)).tracking(1.1).foregroundStyle(Brand.textSubtle)
                VStack(alignment: .leading, spacing: 10) {
                    ForEach(app.groups, id: \.0) { kind, sites in
                        HStack(alignment: .firstTextBaseline, spacing: 10) {
                            Image(systemName: kind.symbol)
                                .font(.brand(.subheadline))
                                .foregroundStyle(kind.isOutsideTracking ? Tone.alert.tint : Brand.textSubtle)
                                .frame(width: 20)
                            VStack(alignment: .leading, spacing: 2) {
                                Text("\(kind.title) · \(sites.count)")
                                    .font(.brand(.subheadline, .semibold))
                                    .foregroundStyle(kind.isOutsideTracking ? Tone.alert.tint : Brand.ink)
                                Text(kind.meaning).font(.brand(.footnote)).foregroundStyle(Brand.textSubtle).fixedSize(horizontal: false, vertical: true)
                                if showSites {
                                    ForEach(sites) { site in
                                        Text(SiteKind.company(for: site.domain).map { "\($0) · \(site.domain)" } ?? site.domain)
                                            .font(.brand(.footnote).monospaced())
                                            .foregroundStyle(Brand.textMuted)
                                            .fixedSize(horizontal: false, vertical: true)
                                            .textSelection(.enabled)
                                    }
                                }
                            }
                        }
                    }
                }
                Button(showSites ? "Hide addresses" : "Show addresses") {
                    withAnimation(reduceMotion ? nil : .snappy) { showSites.toggle() }
                    Haptics.selection()
                }
                .font(.brand(.footnote, .semibold))
                .foregroundStyle(Brand.sand)
            }
            if let onKeep, app.verdict == .sharesOutside {
                Button(kept ? "Undo: count it again" : "Keep it: I trust this") { onKeep(!kept) }
                    .buttonStyle(GhostButtonStyle())
                    .frame(maxWidth: .infinity)
            }
        }
    }
}
#endif
