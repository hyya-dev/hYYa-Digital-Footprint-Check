// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hyya.footprintinspector.catalogue.Catalogue
import com.hyya.footprintinspector.model.Finding
import com.hyya.footprintinspector.model.FootprintScore
import com.hyya.footprintinspector.model.Group
import com.hyya.footprintinspector.model.Section
import com.hyya.footprintinspector.model.Severity
import com.hyya.footprintinspector.model.PlainWords
import com.hyya.footprintinspector.model.headline
import com.hyya.footprintinspector.model.brief
import com.hyya.footprintinspector.model.fixTitle
import com.hyya.footprintinspector.scan.Phase
import com.hyya.footprintinspector.scan.PermissionKind
import com.hyya.footprintinspector.scan.Scanner

fun Section.icon(): ImageVector = when (this) {
    Section.WATCH -> Icons.Outlined.PrivacyTip
    Section.IDENTITY -> Icons.Outlined.Smartphone
    Section.SYSTEM -> Icons.Outlined.Refresh
    Section.STORAGE -> Icons.Outlined.Storage
    Section.DISPLAY -> Icons.Outlined.PhoneAndroid
    Section.AUDIO -> Icons.Outlined.Headphones
    Section.LANGUAGE -> Icons.Outlined.Language
    Section.ACCESSIBILITY -> Icons.Outlined.Accessibility
    Section.SENSORS -> Icons.Outlined.Sensors
    Section.NETWORK -> Icons.Outlined.NetworkCheck
    Section.SECURITY -> Icons.Outlined.Lock
    Section.APPS -> Icons.Outlined.Apps
    Section.REINSTALL -> Icons.Outlined.Memory
    Section.LOCATION -> Icons.Outlined.LocationOn
    Section.NEARBY -> Icons.Outlined.Bluetooth
    Section.CONTACTS -> Icons.Outlined.Contacts
    Section.CALENDARS -> Icons.Outlined.CalendarMonth
}

@Composable
fun BackBar(title: String, nav: Nav) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = Brand.ink,
            modifier = Modifier.padding(end = 12.dp).clickableNoRipple { nav.pop() })
        Text(title, color = Brand.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ScanScreen(scanner: Scanner, nav: Nav) {
    when (scanner.phase) {
        Phase.IDLE -> Page {
            // Sideways the mascot shrinks, so the scan button stays on screen.
            val short = androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
            Spacer(Modifier.padding(top = if (short) 0.dp else 16.dp))
            if (!short) Mascot(170, Modifier.align(Alignment.CenterHorizontally))
            Eyebrow("Check 1 · Footprint")
            AccentRule()
            Text("What can any app read about this device?", color = Brand.ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
            Text("A quick check reads only what any app could, without asking you. Then I'll help you fix what you can.",
                color = Brand.textMuted, fontSize = 15.sp, lineHeight = 21.sp)
            PrimaryButton("Start with check 1") { scanner.scan() }
            Text("Nothing leaves your device · Open source", color = Brand.textSubtle, fontSize = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Phase.SCANNING -> Page {
            Spacer(Modifier.padding(top = 60.dp))
            Mascot(180, Modifier.align(Alignment.CenterHorizontally))
            Text("Looking for fingerprints…", color = Brand.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            LinearProgressIndicator(progress = { scanner.progress }, color = Brand.sand, trackColor = Brand.tile, modifier = Modifier.fillMaxWidth())
            Text("Reading only what any app could. Nothing is sent anywhere.", color = Brand.textSubtle, fontSize = 13.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Phase.DONE -> Results(scanner, nav)
    }
}

@Composable
private fun Results(scanner: Scanner, nav: Nav) {
    val score = scanner.score
    // Special access is the Tracker's to show and score (9 Dec), so Footprint leaves it out.
    val concerning = scanner.concerning.filter { it.definition.section.group != Group.WATCH }
    Page {
        // Simple by default (1.1.0, tester feedback): what you can fix comes first, in plain words;
        // everything an app can read is one tap away.
        val fixes = fixesOf(scanner)
        var showAll by rememberSaveable { mutableStateOf(false) }
        Spacer(Modifier.padding(top = 8.dp))
        Eyebrow("Check 1 · Footprint")
        // The result first and largest (owner, 10 Dec): celebrated when good, flagged when low.
        ResultHero(
            state = when (score.level) { com.hyya.footprintinspector.model.FootprintScore.Level.LIGHT -> ResultState.GOOD
                com.hyya.footprintinspector.model.FootprintScore.Level.MODERATE -> ResultState.FAIR
                com.hyya.footprintinspector.model.FootprintScore.Level.HEAVY -> ResultState.LOW },
            title = score.level.title,
            line = when (fixes.size) { 0 -> "Nothing here for you to fix."; 1 -> "1 thing you can fix, in a few minutes."
                else -> "${fixes.size} things you can fix, in a few minutes." },
            value = score.value,
            caption = "Footprint is one of the four parts of your privacy score.",
        )
        if (fixes.isNotEmpty()) {
            SectionTitle("What you can fix", "${fixes.size}")
            Panel {
                fixes.forEachIndexed { i, f ->
                    RowCard(f.definition.section.icon(), PlainWords.text[f.id]?.action ?: f.definition.title, f.definition.headline,
                        tint = Brand.concern, showDivider = i < fixes.lastIndex, onClick = { nav.push(Route.FindingRoute(f.id)) }) {
                        Text("+${FootprintScore.points(f)}", color = Tone.FIX.tint, fontSize = 14.sp)
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.textSubtle)
                    }
                }
            }
            PrimaryButton("Fix them with me") { nav.push(Route.FixRoute) }
        }
        GhostButton("Check again") { scanner.scan() }
        // Only a real change earns a card (owner, 10 Dec): values that move by themselves, like free space or the
        // last restart, are not news. The full "since last check" lives on the Score page.
        scanner.comparison?.takeIf { it.current.score != it.previous.score }?.let { cmp ->
            val up = cmp.current.score > cmp.previous.score
            InfoCard("Since your last check", if (up) Tone.FIX else Tone.ALERT, Icons.Outlined.History) {
                Text("Footprint ${cmp.previous.score} → ${cmp.current.score}", color = Brand.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(if (up) "Your fixes are working." else "Something new is worth a look. It's in the list above.",
                    color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                if (up) ProgressShare(scanner, cmp)
            }
        }

        // U3 (9 Dec): what only Google or the maker can fix is never folded away, only its detail is.
        val makerOnly = concerning.count { c -> fixes.none { it.id == c.id } }
        if (makerOnly > 0 && !showAll) Row(Modifier.fillMaxWidth().clickableNoRipple { showAll = true }
                .semantics { role = androidx.compose.ui.semantics.Role.Button }.padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, null, tint = Brand.concern, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (makerOnly == 1) "1 more thing worth a look that only Google or the device maker can fix"
                 else "$makerOnly more things worth a look that only Google or the device maker can fix",
                color = Brand.concern, fontSize = 14.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.textSubtle)
        }
        // Everything any app can read, for anyone who wants it.
        FoldButton(if (showAll) "Hide the full list" else "See everything apps can read (${scanner.findings.size})", showAll) { showAll = !showAll }
        if (showAll) {
            val seen = scanner.findings
            SummaryRing(listOf(
                Slice("worth a look", seen.count { it.isConcerning }, SliceKind.ALERT),
                Slice("worth knowing", seen.count { !it.isConcerning && it.severity != Severity.LOW }, SliceKind.AMBER),
                Slice("minor", seen.count { it.severity == Severity.LOW }, SliceKind.FINE),
            ), "things")
            ScoreGuide(scanner, nav, showFixButton = false)
            Text("How the score works", color = Brand.sand, fontSize = 13.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickableNoRipple { nav.push(Route.ScoreRoute) })
            val fixIds = fixes.map { it.id }.toSet()
            val onlyMaker = concerning.filter { it.id !in fixIds }
            if (onlyMaker.isNotEmpty()) {
                SectionTitle("Only Google or the maker can fix", onlyMaker.size.toString())
                Panel { onlyMaker.forEachIndexed { i, f -> ClueRow(f, nav, i < onlyMaker.lastIndex) } }
            }
            for ((group, title) in listOf(Group.PASSIVE to "Seen without asking", Group.ADVANCED to "Clever tricks", Group.PERMISSION to "Seen once you allow it")) {
                val sections = Section.entries.filter { it.group == group }
                SectionTitle(title)
                Panel {
                    sections.forEachIndexed { i, s ->
                        val fs = scanner.findings(s)
                        val worth = fs.count { it.isConcerning }
                        RowCard(s.icon(), s.title, showDivider = i < sections.lastIndex, onClick = { nav.push(Route.SectionRoute(s)) }) {
                            Text(if (fs.isEmpty() && group == Group.PERMISSION) "Show me" else "${fs.size}", color = Brand.textSubtle, fontSize = 13.sp)
                            if (worth > 0) { Spacer(Modifier.width(6.dp)); SeverityDot(Severity.HIGH) }
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.textSubtle)
                        }
                    }
                }
            }
        }
        NextStepCard(Tab.SENSITIVE)
    }
}

/** A fold-out toggle: one outlined pill, chevron at the end, its state read out by TalkBack. */
@Composable
fun FoldButton(text: String, open: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).border(0.75.dp, Brand.edge.copy(alpha = 0.45f), RoundedCornerShape(50))
        .pressable(onClick).padding(horizontal = 18.dp, vertical = 14.dp)
        .semantics(mergeDescendants = true) { stateDescription = if (open) "Expanded" else "Collapsed" },
        verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = Brand.sand, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Icon(if (open) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = Brand.sand)
    }
}

/** Check-up essentials ticked, out of five. */
fun checkUpDoneCount(context: android.content.Context): Int =
    context.getSharedPreferences("app", android.content.Context.MODE_PRIVATE).getStringSet("checkUpDone", emptySet())!!
        .intersect(com.hyya.footprintinspector.catalogue.CheckUp.essentialIds.toSet()).size

@Composable
private fun ClueRow(f: Finding, nav: Nav, divider: Boolean) {
    RowCard(f.definition.section.icon(), f.definition.headline,
        subtitle = if (f.definition.fix.fixable) "You can fix this" else "Only Google or the device maker can fix this",
        tint = if (f.isConcerning) Brand.concern else Brand.sand, showDivider = divider,
        onClick = { nav.push(Route.FindingRoute(f.id)) }) {
        SeverityDot(f.severity)
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.textSubtle)
    }
}

@Composable
fun SectionScreen(scanner: Scanner, section: Section, nav: Nav) {
    val context = LocalContext.current
    val kind = PermissionKind.of(section)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { scanner.refresh() }
    val findings = scanner.findings(section)
    Page {
        BackBar(section.title, nav)
        HeroCard(when (section.group) { Group.PERMISSION -> "Needs your permission"; Group.ADVANCED -> "Clever trick"; Group.WATCH -> "What has special access"; else -> "Seen without asking" },
            section.title,
            when {
                kind != null && !kind.granted(context) -> "Here's what any app you allow gets to see."
                findings.isEmpty() -> "Nothing to read here on this device."
                section.group == Group.PERMISSION -> "${findings.size} thing${if (findings.size == 1) "" else "s"} an app gets once you allow it. Advice for deciding what to allow, not in your score."
                else -> "${findings.size} thing${if (findings.size == 1) "" else "s"} apps can see, ${findings.count { it.isConcerning }.let { if (it == 0) "nothing alarming" else "$it worth a look" }}."
            })
        if (kind != null && !kind.granted(context)) {
            InfoCard("See it for yourself", Tone.EXPLAIN, Icons.Outlined.PanTool) {
                Text("Tap below and I'll ask for the same permission an app would, then show you exactly what it gets. Nothing is saved or sent.",
                    color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                PrimaryButton("Show me") { launcher.launch(kind.permissions.toTypedArray()) }
            }
            SectionTitle("What an app would get")
            val defs = Catalogue.definitions(section)
            Panel { defs.forEachIndexed { i, d -> RowCard(section.icon(), d.headline, d.brief, showDivider = i < defs.lastIndex) } }
        } else if (findings.isNotEmpty()) {
            SectionTitle("On this device")
            Panel { findings.forEachIndexed { i, f -> FindingRow(f, nav, i < findings.lastIndex) } }
        }
    }
}

@Composable
private fun FindingRow(f: Finding, nav: Nav, divider: Boolean) {
    Column(Modifier.clickableNoRipple { nav.push(Route.FindingRoute(f.id)) }.padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(f.definition.headline, color = Brand.textMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
            val advisory = f.advisory
            if (advisory != null) Text(advisory.badge, color = Brand.textSubtle, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            else SeverityDot(f.severity)
        }
        Text(f.reading.value, color = Brand.ink, fontSize = 15.sp)
        f.reading.note?.let { Text(it, color = if (f.isConcerning) Brand.concern else Brand.textSubtle, fontSize = 11.sp) }
    }
    if (divider) androidx.compose.material3.HorizontalDivider(color = Brand.rule, thickness = 0.5.dp)
}

@Composable
fun FindingScreen(scanner: Scanner, id: String, nav: Nav) {
    val context = LocalContext.current
    val f = scanner.findings.firstOrNull { it.id == id } ?: return
    val d = f.definition
    val head = if (f.isConcerning) Tone.ALERT else Tone.CONTEXT
    var showDetails by rememberSaveable { mutableStateOf(false) }
    Page {
        BackBar(d.title, nav)
        var showMore by rememberSaveable { mutableStateOf(false) }
        // The clue itself.
        ToneCard(head) {
            val advisory = f.advisory
            if (advisory != null) ToneBadge(advisory.badge, Tone.CONTEXT, Icons.Outlined.Info)
            else ToneBadge(if (f.isConcerning) "Worth a look" else f.severity.label, head, Icons.Outlined.ErrorOutline)
            Text(d.headline, color = Brand.ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 33.sp)
            Text(d.brief, color = Brand.ink, fontSize = 16.sp, lineHeight = 22.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(Brand.upper("On your device"), color = Brand.textSubtle, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.3.sp)
                Text(f.reading.value, color = Brand.ink, fontSize = 20.sp, fontWeight = FontWeight.Light, lineHeight = 26.sp)
            }
            f.reading.note?.let { Text(it, color = if (f.isConcerning) Tone.ALERT.tint else Brand.textMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp) }
        }
        // How serious: a level, who can read it, how long it lasts and what it lets someone do.
        val seriousCard: @Composable () -> Unit = {
            val sTone = when { f.isConcerning -> Tone.ALERT; f.severity == com.hyya.footprintinspector.model.Severity.LOW -> Tone.LIMIT; else -> Tone.CONTEXT }
            ToneCard(sTone, "How serious", Icons.Outlined.Speed, trailing = { ToneBadge(f.advisory?.badge ?: com.hyya.footprintinspector.model.Impact.level(f.severity), sTone) }) {
                com.hyya.footprintinspector.model.Impact.inPractice[d.id]?.let { Text(it, color = Brand.ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 21.sp) }
                ImpactRow(Icons.Outlined.Visibility, "Who can read it", if (d.section.group == Group.PERMISSION) "Only apps you've given this permission." else "Any app on this device, without asking you.")
                ImpactRow(Icons.Outlined.Schedule, "How long it lasts", com.hyya.footprintinspector.model.Impact.lasting(d.persistence))
                ImpactRow(Icons.Outlined.Link, "What it lets them do", com.hyya.footprintinspector.model.Impact.reach(f.severity))
            }
        }
        val fixTone = if (d.fix.fixable) Tone.FIX else Tone.LIMIT
        ToneCard(fixTone, if (d.fix.fixable) (PlainWords.text[d.id]?.action ?: "How to fix it") else "Only Google or the device maker can fix this",
            if (d.fix.fixable) Icons.Outlined.Build else Icons.Outlined.Lock,
            trailing = if (FootprintScore.points(f) > 0) ({ ToneBadge("+${FootprintScore.points(f)} points", Tone.FIX) }) else null) {
            f.advisory?.let { Text(it.line, color = Brand.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp) }
            Text(d.fix.summary, color = Brand.textMuted, fontSize = 15.sp, lineHeight = 21.sp)
            if (d.fix.steps.isNotEmpty()) StepList(d.fix.steps, fixTone.tint)
            // A restart isn't a setting, so there's no Settings page to open.
            if (d.id == "boot-time") WeeklyReminderSwitch()
            else if (d.fix.fixable) PrimaryButton("Open Settings") { openSettings(context, d.fix.settingsAction) }
            // Keep it as it is: shown, but no longer counted. Undo puts it back in the score.
            if (f.canKeep) GhostButton("Keep it: I trust this") { scanner.setKept(d.id, true) }
            else if (f.advisory == com.hyya.footprintinspector.model.Advisory.KEPT) GhostButton("Undo: count it again") { scanner.setKept(d.id, false) }
        }
        // A finding worth a look keeps "How serious" in view; calm ones fold it, with the rest, under
        // "More about this" (simple by default, 1.1.0).
        if (f.isConcerning) seriousCard()
        FoldButton("More about this", showMore) { showMore = !showMore }
        if (showMore) {
            if (!f.isConcerning) seriousCard()
            ToneCard(Tone.EXPLAIN) {
                Text("What it tells an app", color = Brand.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(d.reveals, color = Brand.textMuted, fontSize = 15.sp, lineHeight = 21.sp)
                Text("Why the system allows it", color = Brand.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(d.why, color = Brand.textMuted, fontSize = 15.sp, lineHeight = 21.sp)
                BadgeRow {
                    ToneBadge(d.persistence.label, Tone.LIMIT, Icons.Outlined.Schedule)
                    ToneBadge(if (d.section.group == Group.PERMISSION) "Needs permission" else "No permission needed", Tone.LIMIT, Icons.Outlined.Visibility)
                }
                if (f.reading.items.isNotEmpty()) {
                    androidx.compose.material3.HorizontalDivider(color = Tone.EXPLAIN.tint.copy(alpha = 0.2f), thickness = 0.5.dp)
                    Row(Modifier.fillMaxWidth().pressable { showDetails = !showDetails }
                        .semantics(mergeDescendants = true) { stateDescription = if (showDetails) "Expanded" else "Collapsed" }, verticalAlignment = Alignment.CenterVertically) {
                        Text("All the details (${f.reading.items.size})", color = Tone.EXPLAIN.tint, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(if (showDetails) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = Tone.EXPLAIN.tint)
                    }
                    if (showDetails) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        f.reading.items.take(60).forEach { item ->
                            Row(verticalAlignment = Alignment.Top) {
                                Box(Modifier.padding(top = 7.dp).size(5.dp).clip(CircleShape).background(Tone.EXPLAIN.tint.copy(alpha = 0.7f)))
                                Spacer(Modifier.width(8.dp))
                                Text(item, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImpactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = Brand.textSubtle, modifier = Modifier.padding(top = 2.dp).size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Brand.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(text, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
fun ScoreScreen(nav: Nav) {
    Page {
        BackBar("How the score works", nav)
        MascotSays("No secret maths. Here's exactly how I score.", tone = Tone.CONTEXT)
        InfoCard("Your privacy score", Tone.CONTEXT) { Text(com.hyya.footprintinspector.model.OverallScore.explanation, color = Brand.textMuted, fontSize = 15.sp, lineHeight = 22.sp) }
        InfoCard("The footprint score in detail", Tone.CONTEXT) { Text(FootprintScore.explanation, color = Brand.textMuted, fontSize = 15.sp, lineHeight = 22.sp) }
    }
}

/** The clues you can fix, most points first. */
private fun fixesOf(scanner: Scanner) =
    scanner.concerning.filter { FootprintScore.points(it) > 0 }.sortedByDescending { FootprintScore.points(it) }

/** What the score means and how to raise it, as on iOS. */
@Composable
private fun ScoreGuide(scanner: Scanner, nav: Nav, showFixButton: Boolean = true) {
    val score = scanner.score
    val fixes = fixesOf(scanner)
    val reach = FootprintScore.of(scanner.findings.filter { f -> fixes.none { it.id == f.id } }).value
    val meaning = when (score.level) {
        FootprintScore.Level.LIGHT -> "Higher is better, and you're in good shape: apps learn little that could single out this device."
        FootprintScore.Level.MODERATE -> "Higher is better. You're in the middle: a few details together could single out this device."
        FootprintScore.Level.HEAVY -> "Higher is better. A low score means apps can easily tell this device apart from others and recognise you."
    }
    ToneCard(if (fixes.isEmpty()) Tone.FIX else Tone.CONTEXT, "What the footprint score means", Icons.Outlined.Speed) {
        Text(meaning, color = Brand.ink, fontSize = 14.sp, lineHeight = 20.sp)
        Row(Modifier.fillMaxWidth().height(10.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.weight(50f).fillMaxHeight().clip(CircleShape).background(Tone.ALERT.tint.copy(alpha = if (score.value < 50) 0.9f else 0.35f)))
            Box(Modifier.weight(25f).fillMaxHeight().clip(CircleShape).background(Brand.sand.copy(alpha = if (score.value in 50..74) 0.9f else 0.35f)))
            Box(Modifier.weight(25f).fillMaxHeight().clip(CircleShape).background(Tone.FIX.tint.copy(alpha = if (score.value >= 75) 0.9f else 0.35f)))
        }
        Row(Modifier.fillMaxWidth()) {
            Text("Easy to track · 0–49", color = Tone.ALERT.tint, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("Partly protected · 50–74", color = Brand.sand, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("Well protected · 75+", color = Tone.FIX.tint, fontSize = 11.sp)
        }
        if (fixes.isEmpty()) {
            Text("Nothing left that you can fix. What remains is up to Google or the device maker.", color = Tone.FIX.tint, fontSize = 14.sp, lineHeight = 19.sp)
        } else {
            Text("Fix ${if (fixes.size == 1) "this one thing" else "these ${fixes.size} things"} and your score could reach $reach:",
                color = Brand.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp)
            fixes.take(5).forEach { f ->
                Row { Text("+${FootprintScore.points(f)}", color = Tone.FIX.tint, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(38.dp))
                    Text(f.definition.fixTitle, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp) }
            }
            if (showFixButton) PrimaryButton("Fix them with me") { nav.push(Route.FixRoute) }
        }
    }
}

/** "Fix them with me": one clue at a time, each with a button to the exact Settings page. */
@Composable
fun FixScreen(scanner: Scanner, nav: Nav) {
    val context = LocalContext.current
    // The fixes when the walk-through opened, by id, and the step reached: both survive Android
    // stopping the app while the person is in Settings, and a fix that took effect doesn't shift
    // the steps.
    var ids by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(fixesOf(scanner).map { it.id }) }
    if (ids.isEmpty() && scanner.findings.isNotEmpty()) ids = fixesOf(scanner).map { it.id }
    val fixes = ids.mapNotNull { id -> scanner.findings.firstOrNull { it.id == id } }
    var index by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }
    var done by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }
    var doneIds by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(listOf<String>()) }
    Page {
        BackBar(if (index < fixes.size) "Fix ${index + 1} of ${fixes.size}" else "All done", nav)
        if (index < fixes.size) {
            val f = fixes[index]
            androidx.compose.material3.LinearProgressIndicator(progress = { index.toFloat() / fixes.size }, color = Tone.FIX.tint, trackColor = Brand.tile, modifier = Modifier.fillMaxWidth())
            val gone = doneIds + f.id
            val reach = FootprintScore.of(scanner.findings.filter { it.id !in gone }).value
            MascotNote("This one is worth ${FootprintScore.points(f)} points. Do it and your Footprint score could reach $reach.", Tone.CONTEXT)
            Text("Apps can't change these settings for you, so I'll open each page. Come back here after each change.", color = Brand.textSubtle, fontSize = 12.sp, lineHeight = 16.sp)
            ToneCard(Tone.FIX, f.definition.fixTitle, Icons.Outlined.Build, trailing = { ToneBadge("+${FootprintScore.points(f)} points", Tone.FIX) }) {
                Text(f.definition.fix.summary, color = Brand.ink, fontSize = 15.sp, lineHeight = 21.sp)
                if (f.definition.fix.steps.isNotEmpty()) StepList(f.definition.fix.steps, Tone.FIX.tint)
                if (f.id == "boot-time") WeeklyReminderSwitch()
                else PrimaryButton("Open Settings") { openSettings(context, f.definition.fix.settingsAction) }
            }
            GhostButton("Done, next") { done++; doneIds = doneIds + f.id; index++ }
            GhostButton("Skip this one") { index++ }
        } else {
            // W4 (9 Dec): count what the re-read shows fixed, not taps. Coming back from Settings re-reads by itself.
            val stillOpen = scanner.concerning.map { it.id }.toSet()
            val fixedNow = ids.count { it !in stillOpen }
            MascotNote(when {
                fixedNow > 0 -> "Nice work: ${if (fixedNow == 1) "1 thing is" else "$fixedNow things are"} fixed. Your Footprint is now ${scanner.score.value} out of 100."
                done > 0 -> "I don't see a change yet. If you changed a setting, I'll pick it up when I check again."
                else -> "No changes this time. You can come back whenever you like."
            }, Tone.FIX)
            val goHome = LocalGoTo.current
            PrimaryButton("See my privacy score") { scanner.scan(quietly = true); goHome(Tab.HOME) }
        }
    }
}

/**
 * The home page: one privacy score for all four checks, each check's own part, and the way to
 * share it. The score is kept between launches and moves as soon as any check changes
 *.
 */
@Composable
fun HomeScreen(scanner: Scanner, nav: Nav) {
    val context = LocalContext.current
    val go = LocalGoTo.current
    val overall = scanner.overall(context)
    // W6 (9 Dec): starting over clears the Sensitive apps result (owner, 2026-11-16), so say so first.
    var confirmRound by remember { mutableStateOf(false) }
    if (confirmRound) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmRound = false },
        title = { Text("Check everything again?") },
        text = { Text("Footprint and Tracker run again now. Sensitive apps starts over, so run it again to count it in your score.") },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { confirmRound = false; scanner.startNewRound(); go(Tab.SCAN) }) { Text("Check again", color = Brand.sand) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmRound = false }) { Text("Cancel", color = Brand.ink) } },
        containerColor = Brand.surface, titleContentColor = Brand.ink, textContentColor = Brand.textMuted,
    )
    Page {
        val value = overall.value
        if (value == null) {
            val short = androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
            if (!short) Mascot(180, Modifier.align(Alignment.CenterHorizontally))
            Eyebrow("hYYa Digital Footprint Check")
            AccentRule()
            Text("What do your apps know about you?", color = Brand.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
            Text("Four quick checks show what apps can learn about you, then help you fix it.",
                color = Brand.textMuted, fontSize = 15.sp, lineHeight = 21.sp)
            PrimaryButton("Start with check 1") { go(Tab.SCAN); scanner.scan() }
            Text("Nothing leaves your device · Open source", color = Brand.textSubtle, fontSize = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        } else {
            val left = overall.total - overall.doneCount
            Eyebrow(if (left == 0) "Your privacy score" else "Your privacy score so far")
            // The score first and largest, in its state's colour, icon and words (owner, 10 Dec).
            MainScore(
                state = when (overall.level) { com.hyya.footprintinspector.model.OverallScore.Level.GOOD -> ResultState.GOOD
                    com.hyya.footprintinspector.model.OverallScore.Level.FAIR, null -> ResultState.FAIR
                    com.hyya.footprintinspector.model.OverallScore.Level.WEAK -> ResultState.LOW },
                title = overall.level?.title ?: "",
                line = if (left == 0) "All ${overall.total} checks done." else "${overall.doneCount} of ${overall.total} checks done.",
                value = value,
                caption = "Higher is better.",
            )
            // How fresh the score is, and a quiet nudge to come back after each update or weekly (owner, 10 Dec):
            // gold and tappable only when an update arrived since the last check, or a week has passed.
            var nudgeDue = false
            scanner.history.latest?.date?.let { last ->
                val now = System.currentTimeMillis()
                val updated = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime }.getOrDefault(0L)
                val ago = if (now - last < 60_000) "just now" else android.text.format.DateUtils.getRelativeTimeSpanString(last, now,
                    android.text.format.DateUtils.MINUTE_IN_MILLIS).toString().replaceFirstChar { it.lowercase() }
                val days = ((now - last) / 86_400_000L).toInt()
                val (due, text) = when {
                    updated > last -> true to "The app was updated since your last check. Check again for new concerns and alerts."
                    days >= 7 -> true to "Last checked $ago. Check again for new concerns and alerts."
                    else -> false to "Checked $ago. Check again after each update, or weekly: new checks and alerts keep coming."
                }
                nudgeDue = due
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()
                    .then(if (due) Modifier.clickableNoRipple { if (scanner.sensitiveFound != null) confirmRound = true else { scanner.startNewRound(); go(Tab.SCAN) } }
                        .semantics(mergeDescendants = true) { role = androidx.compose.ui.semantics.Role.Button } else Modifier.semantics(mergeDescendants = true) {})) {
                    Icon(if (due) Icons.Outlined.NewReleases else Icons.Outlined.History, null,
                        tint = if (due) Brand.sand else Brand.textSubtle, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(text, color = if (due) Brand.sand else Brand.textSubtle, fontSize = if (due) 14.sp else 13.sp,
                        fontWeight = if (due) FontWeight.SemiBold else FontWeight.Normal, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                // While the gold line above shows, it is the way to check again; no second link.
                if (overall.doneCount > 0 && !nudgeDue) Text("↻  Check everything again", color = Brand.sand, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickableNoRipple { if (scanner.sensitiveFound != null) confirmRound = true else { scanner.startNewRound(); go(Tab.SCAN) } }
                        .semantics { role = androidx.compose.ui.semantics.Role.Button; contentDescription = "Check everything again" }
                        .padding(vertical = 6.dp))
                Text("How the score works", color = Brand.textSubtle, fontSize = 13.sp, modifier = Modifier.clickableNoRipple { nav.push(Route.ScoreRoute) })
            }
            // Until every check is done, the next check is the one obvious step; sharing waits.
            val next = com.hyya.footprintinspector.model.OverallScore.Part.entries.firstOrNull { overall.parts[it] == null }
            if (next != null) {
                val tab = when (next) {
                    com.hyya.footprintinspector.model.OverallScore.Part.FOOTPRINT -> Tab.SCAN
                    com.hyya.footprintinspector.model.OverallScore.Part.SENSITIVE -> Tab.SENSITIVE
                    com.hyya.footprintinspector.model.OverallScore.Part.TRACKER -> Tab.TRACKER
                    com.hyya.footprintinspector.model.OverallScore.Part.CHECKUP -> Tab.CHECKUP
                }
                PrimaryButton("Do check ${next.ordinal + 1}: ${tab.label}") {
                    go(tab); if (tab == Tab.SCAN) scanner.scan()
                }
                GhostButton("Share my result") { shareResult(context, overall) }
            } else {
                PrimaryButton("Share my result") { shareResult(context, overall) }
            }
        }
        if (value != null) SinceLastCheckCard(scanner)
        SectionTitle("Your checks", "${overall.doneCount} of ${overall.total}")
        ChecksPanel(overall, scanner, checkUpDoneCount(context))
        if (value != null) {
            InfoCard("Stay on top of it", Tone.CONTEXT, Icons.Outlined.Schedule) {
                Text("A restart once a week clears some kinds of spyware and gives apps a new restart time. I can remind you.",
                    color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                WeeklyReminderSwitch()
            }
            WidgetOfferCard()
        }
    }
}

/** "Add the widget": one tap opens the launcher's own Add sheet. Only where that works, once, and never in
 *  sample-data runs, so the store screenshots stay as they are. */
@Composable
private fun WidgetOfferCard() {
    val context = LocalContext.current
    var show by remember { mutableStateOf(!com.hyya.footprintinspector.scan.Sample.on &&
        com.hyya.footprintinspector.widget.WidgetOffer.shouldOffer(context)) }
    if (!show) return
    InfoCard("Your score on your home screen", Tone.CONTEXT, Icons.Outlined.Widgets) {
        Text("Add the widget to see your privacy score and your last check at a glance.",
            color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        GhostButton("Add the widget") { if (com.hyya.footprintinspector.widget.WidgetOffer.pin(context)) show = false }
        GhostButton("Not now") { com.hyya.footprintinspector.widget.WidgetOffer.dismiss(context); show = false }
    }
}

/** The score and each check's part as text: no values from this device, no app names. */
private fun shareResult(context: android.content.Context, overall: com.hyya.footprintinspector.model.OverallScore) {
    val p = overall.parts
    fun line(name: String, part: com.hyya.footprintinspector.model.OverallScore.Part) = "• $name: ${p[part]?.toString() ?: "not done yet"}"
    val text = listOf(
        "My privacy score: ${overall.value}/100 (${overall.level?.title})",
        line("Footprint", com.hyya.footprintinspector.model.OverallScore.Part.FOOTPRINT),
        line("Sensitive apps", com.hyya.footprintinspector.model.OverallScore.Part.SENSITIVE),
        line("Tracker", com.hyya.footprintinspector.model.OverallScore.Part.TRACKER),
        line("Check-up", com.hyya.footprintinspector.model.OverallScore.Part.CHECKUP),
        "",
        "Check yours with hYYa Digital Footprint Check. Free, open source, and nothing leaves your device.",
        Links.SHARE_LINK,
    ).joinToString("\n")
    context.startActivity(android.content.Intent.createChooser(
        android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, text), null)
        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
}

/** "Remind me every week": the same reminder as Settings, offered where a weekly restart is suggested. */
@Composable
fun WeeklyReminderSwitch() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(com.hyya.footprintinspector.remind.ScanReminder.current(context) != com.hyya.footprintinspector.remind.ScanReminder.OFF) }
    var declined by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) { com.hyya.footprintinspector.remind.ScanReminder.apply(context, com.hyya.footprintinspector.remind.ScanReminder.WEEKLY); on = true; declined = false } else declined = true
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("Remind me every week", color = Brand.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        androidx.compose.material3.Switch(checked = on, onCheckedChange = { want ->
            if (!want) { com.hyya.footprintinspector.remind.ScanReminder.apply(context, com.hyya.footprintinspector.remind.ScanReminder.OFF); on = false }
            else if (com.hyya.footprintinspector.remind.ScanReminder.canNotify(context)) { com.hyya.footprintinspector.remind.ScanReminder.apply(context, com.hyya.footprintinspector.remind.ScanReminder.WEEKLY); on = true }
            else ask.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }, colors = androidx.compose.material3.SwitchDefaults.colors(checkedTrackColor = Tone.FIX.tint))
    }
    if (declined) Text("Notifications are off for this app. Allow them in Settings, then try again.", color = Brand.concern, fontSize = 12.sp)
}

/** After a scan that raised the score: an offer to share the progress. Never in the same moment as the
 *  rating prompt, which asks after the same kind of scan (App.kt marks the scan it asked on). */
@Composable
private fun ProgressShare(scanner: Scanner, cmp: com.hyya.footprintinspector.scan.Comparison) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", android.content.Context.MODE_PRIVATE)
    val ratingMoment = com.hyya.footprintinspector.rate.RatingPrompt.AVAILABLE && !com.hyya.footprintinspector.scan.Sample.on && (
        prefs.getLong(com.hyya.footprintinspector.rate.RatingMoment.ASKED_SCAN_KEY, 0L) == cmp.current.date ||
            com.hyya.footprintinspector.rate.RatingMoment.shouldAsk(cmp.current.score - cmp.previous.score,
                scanner.history.snapshots.map { it.date }, prefs.getString(com.hyya.footprintinspector.rate.RatingMoment.ASKED_KEY, null),
                com.hyya.footprintinspector.BuildConfig.VERSION_NAME))
    if (ratingMoment) return
    GhostButton("Share your progress") {
        val text = "My Footprint score went from ${cmp.previous.score} to ${cmp.current.score} with hYYa Digital Footprint Check. " +
            "Free, open source, nothing leaves the device.\n${Links.SHARE_LINK}"
        context.startActivity(android.content.Intent.createChooser(
            android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, text), null)
            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
