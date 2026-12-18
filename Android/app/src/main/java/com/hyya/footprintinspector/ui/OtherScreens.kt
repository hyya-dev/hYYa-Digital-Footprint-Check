// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.hyya.footprintinspector.R
import com.hyya.footprintinspector.remind.ScanReminder
import com.hyya.footprintinspector.catalogue.CheckUp
import com.hyya.footprintinspector.catalogue.TrackerProfile
import com.hyya.footprintinspector.catalogue.TrackerCode
import androidx.compose.runtime.produceState
import com.hyya.footprintinspector.catalogue.Sensitive
import com.hyya.footprintinspector.catalogue.SensitiveApp
import com.hyya.footprintinspector.catalogue.SensitiveCategory
import com.hyya.footprintinspector.scan.Scanner

fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(interactionSource = MutableInteractionSource(), indication = null, onClick = onClick)

private fun prefs(c: Context) = c.getSharedPreferences("app", Context.MODE_PRIVATE)

private tailrec fun Context.findActivity(): android.app.Activity? = when (this) {
    is android.app.Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Set once the person taps through to rate on Google Play; the rating card then never shows again. */
private const val RATED_KEY = "reviewCardTapped"

// MARK: Sensitive apps

@Composable
fun SensitiveScreen(scanner: com.hyya.footprintinspector.scan.Scanner) {
    val context = LocalContext.current
    // Every kind is on until the person turns some off (owner, 2026-11-16). No saved choice means all.
    val allIds = Sensitive.categories.map { it.id }.toSet()
    var chosen by remember { mutableStateOf(if (prefs(context).contains("sensitiveCategories")) prefs(context).getStringSet("sensitiveCategories", emptySet())!!.toSet() else allIds) }
    // Held by the Scanner (memory only), so turning the device keeps the result on screen.
    var results by scanner::sensitiveResults
    var revealed by scanner::sensitiveRevealed

    // Results never outlive the screen: cleared as soon as the app goes to the background (not when it only turns).
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_STOP && context.findActivity()?.isChangingConfigurations != true) { results = null; revealed = false }
        }
        owner.lifecycle.addObserver(obs)
        onDispose {
            owner.lifecycle.removeObserver(obs)
            // Leaving the page clears it too, as before; turning the device doesn't.
            if (context.findActivity()?.isChangingConfigurations != true) { results = null; revealed = false }
        }
    }

    Page(resetOn = "${results != null}-$revealed") {
        HeroCard("Sensitive apps", "Which apps could reveal you?",
            "Any app can ask whether certain apps are installed, one by one, without asking you. Every kind is on; turn off any you'd rather skip.", 104)
        results?.let { r ->
            val found = Sensitive.categories.flatMap { c -> (r[c.id] ?: emptyList()).map { c to it } }
            val checked = Sensitive.categories.filter { it.id in chosen }.sumOf { it.apps.size }
            // The result first and largest (owner, 10 Dec): colour, icon and words.
            ResultHero(
                state = if (found.isEmpty()) ResultState.GOOD else ResultState.LOW,
                title = when (found.size) { 0 -> "Nothing to spot"; 1 -> "1 app could reveal you"; else -> "${found.size} apps could reveal you" },
                line = if (found.isEmpty()) "None of these apps answered. Any app asking the same would find nothing."
                    else "Any app can spot ${if (found.size == 1) "it" else "them"}. See what that says about you, and what to do.",
                caption = "$checked apps checked.",
            )
            if (found.isNotEmpty()) {
                // The names stay hidden until asked for, but the way to see them is always in view.
                if (revealed) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { found.forEach { (c, app) ->
                    if (app.pkg in Sensitive.reported2020) ReportedAppCard(app)
                    FoundAppCard(c, app) } }
                else InfoCard("Hidden for your privacy", Tone.ALERT, Icons.Outlined.VisibilityOff) {
                    Text("The names stay hidden in case someone is looking over your shoulder. Show them when you're ready.",
                        color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                    PrimaryButton("Show the apps") { revealed = true }
                }
                Text("Rarely, a different app answers to the same name.", color = Brand.textSubtle, fontSize = 12.sp)
            }
            OthersCanCheckCard()
        }
        if (results != null) {
            // The result replaces the set-up: one thing on screen, then the way forward.
            GhostButton("Check different kinds") { results = null; revealed = false }
            NextStepCard(Tab.TRACKER)
        } else {
            // U4 (9 Dec): the names are never kept, but the person sees what the score is based on.
            scanner.sensitiveFound?.let { n ->
                InfoCard(if (n == 0) "Last check: no app could be spotted" else if (n == 1) "Last check: 1 app could reveal you" else "Last check: $n apps could reveal you",
                    if (n == 0) Tone.FIX else Tone.ALERT, Icons.Outlined.History) {
                    Text(if (n == 0) "That's what your score counts. Check again whenever you add apps."
                         else "Which ones isn't kept, for your privacy. Check again to see them and what to do.",
                        color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                }
            }
            SectionTitle("Kinds of apps", "${chosen.size} on")
            val all = chosen.size == allIds.size
            Text(if (all) "Clear all" else "Select all", color = Brand.sand, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().clickableNoRipple {
                    chosen = if (all) emptySet() else allIds
                    scanner.saveSensitiveChoice(chosen); results = null; revealed = false
                }.semantics { role = androidx.compose.ui.semantics.Role.Button }.padding(vertical = 4.dp))
            Panel {
                Sensitive.categories.forEachIndexed { i, c ->
                    val on = c.id in chosen
                    RowCard(Icons.Outlined.Visibility, c.title, c.apps.joinToString(", ") { it.name },
                        tint = if (on) Brand.ink else Brand.textSubtle, showDivider = i < Sensitive.categories.lastIndex,
                        state = if (on) "Selected" else "Not selected",
                        onClick = {
                            chosen = if (on) chosen - c.id else chosen + c.id
                            scanner.saveSensitiveChoice(chosen)
                            results = null; revealed = false
                        }) {
                        Icon(if (on) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked, null,
                            tint = if (on) Brand.ink else Brand.textSubtle)
                    }
                }
            }
            Text("Android has no fixed limit: any app can list specific apps in its set-up and check for them. These are the ones that say the most about a person.",
                color = Brand.textSubtle, fontSize = 12.sp, lineHeight = 16.sp)
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Lock, null, tint = Brand.sand, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Runs only on this device and nothing is sent. The result stays hidden until you tap it. For your score, only the number found is kept, never which apps.",
                    color = Brand.textSubtle, fontSize = 12.sp, lineHeight = 16.sp)
            }
            PrimaryButton(if (chosen.isEmpty()) "Pick at least one kind" else "Check ${chosen.size} kind${if (chosen.size == 1) "" else "s"}") {
                if (chosen.isNotEmpty()) { val r = Sensitive.scan(context, chosen); results = r; revealed = false; scanner.recordSensitive(r.values.sumOf { it.size }) }
            }
        }
    }
}

@Composable
private fun FoundAppCard(c: SensitiveCategory, app: SensitiveApp) {
    InfoCard("Any app can see you have ${app.name}", Tone.ALERT, Icons.Outlined.ErrorOutline) {
        Pill("Worth a look", Brand.concern, Brand.concernSoft)
        Text(listOfNotNull(c.tells, c.risk).joinToString(" "), color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        val context = LocalContext.current
        val precise = remember(app.pkg) { !Sensitive.needsPrecise(c, app) && Sensitive.hasPreciseLocation(context, app.pkg) }
        val beyond = remember(app.pkg) { Sensitive.beyondNeeds(context, c.id, app) }
        val ads = remember(app.pkg) { Sensitive.readsAdsId(context, app.pkg) }
        val flag: @Composable (String) -> Unit = { Text(it, color = Brand.concern, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp) }
        if (precise) flag(Sensitive.PRECISE_LINE)
        if (beyond.isNotEmpty()) flag(Sensitive.beyondLine(beyond))
        if (ads) flag(Sensitive.ADS_LINE)
        app.notes.forEach { Text(it, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp) }
        if (c.id == "faith") Text(Sensitive.STREAMING_LINE, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        // Looked for only when the person taps, after saying what it reads (Play's User Data policy: disclosure, then a tap).
        var look by remember(app.pkg) { mutableStateOf(false) }
        // null while reading; Result.failure when the app's code couldn't be read (never shown as "nothing found").
        val code by produceState<Result<List<TrackerCode.Company>>?>(null, app.pkg, look) {
            value = if (!look) null else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val job = coroutineContext[kotlinx.coroutines.Job]
                TrackerCode.scan(context, app.pkg) { job?.isActive != false }?.let { Result.success(it) }
                    ?: Result.failure(IllegalStateException("unreadable"))
            }
        }
        TrackerCodeSection(app.name, look, code) { look = true }
        Eyebrow("What to do")
        StepList(listOfNotNull(
            Sensitive.DATA_SAFETY_STEP.takeIf { !code?.getOrNull().isNullOrEmpty() },
            Sensitive.preciseStep(app.name).takeIf { precise },
            Sensitive.beyondStep(app.name).takeIf { beyond.isNotEmpty() },
            Sensitive.ADS_STEP.takeIf { ads },
        ) + (app.steps ?: c.steps).filterNot { app.pkg in Sensitive.reported2020 && it == Sensitive.REPLACE_STEP } + Sensitive.HIDE_STEP + Sensitive.DELETE_STEP)
    }
}

/** Which tracker companies' code is inside the app, and what each says its kit collects. Never "no trackers". */
@Composable
private fun TrackerCodeSection(name: String, asked: Boolean, result: Result<List<TrackerCode.Company>>?, onLook: () -> Unit) {
    val code = result?.getOrNull()
    var more by remember { mutableStateOf(false) }
    Eyebrow("Tracker code inside it")
    when {
        !asked -> {
            Text("See which ad and analytics companies' code is built into $name. This reads its installed code on this device. Nothing is kept or sent.",
                color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
            GhostButton("Look inside $name") { onLook() }
        }
        result == null -> Text("Looking inside $name\u2026", color = Brand.textSubtle, fontSize = 14.sp, lineHeight = 19.sp)
        code == null -> Text("Couldn't read $name's code on this device, so we can't say which tracker code it has.",
            color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        code.isEmpty() -> {
            Text("No known tracker code found. Some apps hide theirs, so this isn't proof there's none.",
                color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
            ExodusCredit()
        }
        else -> {
            // Companies whose own published list we checked come first; the rest show Exodus's category for them.
            val shown = code.sortedWith(compareBy({ TrackerProfile.byCompany[it.name] == null }, { it.name.lowercase() }))
            val names = shown.map { it.name }
            val joined = if (names.size == 1) names[0] else names.dropLast(1).joinToString(", ") + " and " + names.last()
            Text("It contains code from $joined.", color = Brand.concern, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
            (if (more) shown else shown.take(2)).forEach { CompanyGets(it) }
            if (shown.size > 2) Text(if (more) "Show fewer" else "Show ${shown.size - 2} more", color = Brand.sand, fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.clickableNoRipple { more = !more }
                    .semantics { role = androidx.compose.ui.semantics.Role.Button }.padding(vertical = 4.dp))
            Text("With this code inside, the app can send these companies data. What it actually sends is encrypted, so no app on your device can see it.",
                color = Brand.textSubtle, fontSize = 13.sp, lineHeight = 18.sp)
            ExodusCredit()
        }
    }
}

/** The tracker list's licence (ODbL) asks for this credit wherever the list is used. */
@Composable
private fun ExodusCredit() {
    Text("Tracker list: Exodus Privacy, under the Open Database License.", color = Brand.textSubtle, fontSize = 12.sp, lineHeight = 16.sp)
}

/** One company and what it says its own kit collects. A company that publishes nothing is named as such. */
@Composable
private fun CompanyGets(c: TrackerCode.Company) {
    val company = c.name
    val p = TrackerProfile.byCompany[company]
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text((if (p != null || company in TrackerProfile.publishesNothing) "What $company says it collects" else company).uppercase(),
            color = Brand.textSubtle, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, lineHeight = 16.sp)
        if (p == null && company in TrackerProfile.publishesNothing) Text("$company doesn't publish what its kit collects, so we can't list it.",
            color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        else if (p == null) Text(TrackerCode.describe(c.categories).let { kind ->
                (if (kind == "tracker") "Exodus Privacy lists it as a tracker." else "Exodus Privacy lists it as $kind code.") +
                    " We haven't checked what $company says its code collects." },
            color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        else p.gets.forEach { item ->
            Row(verticalAlignment = Alignment.Top) {
                Text("\u2022", color = Brand.concern, fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
                Text(item.text, color = Brand.ink, fontSize = 14.sp, lineHeight = 19.sp)
            }
        }
        if (p?.tracks == true) Text("By its own account, this is used to track you across other companies' apps and websites.",
            color = Brand.concern, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp)
    }
}

/**
 * A concern about the app itself (owner, 9 Dec: its own alert, apart from "other apps can see it"). Only for apps
 * named in a dated, sourced report; see Sensitive.reported2020.
 */
@Composable
private fun ReportedAppCard(app: SensitiveApp) {
    InfoCard("${app.name} was named in a news report", Tone.ALERT, Icons.Outlined.ErrorOutline) {
        Pill("Worth a look", Brand.concern, Brand.concernSoft)
        Text(Sensitive.REPORTED_LINE, color = Brand.concern, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp)
        Eyebrow("What to do")
        StepList(listOf(Sensitive.REPORTED_STEP, Sensitive.REPORTED_STEP_2))
    }
}

/**
 * Shown after every check: apps people trust with their identity can ask the same question, and
 * the browser is the way out. No organisation is named: we can't see which apps check.
 */
@Composable
private fun OthersCanCheckCard() {
    InfoCard("Who else can check this?", Tone.CONTEXT, Icons.Outlined.AccountBalance) {
        Text(Sensitive.OTHERS_LINE, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        Text(Sensitive.WEBSITE_LINE, color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
    }
}

/**
 * Off, weekly or monthly. Choosing one asks for notification permission first; if declined it
 * stays Off and says how to allow it.
 */
@Composable
private fun ReminderRow() {
    val context = LocalContext.current
    var choice by remember { mutableStateOf(ScanReminder.current(context)) }
    var open by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<ScanReminder?>(null) }
    var declined by remember { mutableStateOf(false) }
    val ask = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        val want = pending ?: return@rememberLauncherForActivityResult
        if (granted) { ScanReminder.apply(context, want); choice = want; declined = false } else declined = true
        pending = null
    }
    // Title and line on top, the choice centred underneath.
    RowCard(Icons.Outlined.NotificationsNone, "Check reminder",
        if (declined) "Notifications are off. Allow them for this app in Settings, then choose again." else "A reminder on this device to check again.",
        showDivider = false)
    Box(Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
        Text("${choice.title}  ▾", color = Brand.sand, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.pressable { open = true }.clip(CircleShape).border(BorderStroke(1.dp, Brand.edge.copy(alpha = 0.55f)), CircleShape)
                .padding(horizontal = 22.dp, vertical = 9.dp))
        androidx.compose.material3.DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            ScanReminder.entries.forEach { r ->
                androidx.compose.material3.DropdownMenuItem(text = { Text(r.title) }, onClick = {
                    open = false
                    if (r == ScanReminder.OFF || ScanReminder.canNotify(context)) { ScanReminder.apply(context, r); choice = r; declined = false }
                    else { pending = r; ask.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
                })
            }
        }
    }
}

// MARK: Tracker

/**
 * Step 3 on Android: who holds the access watching someone needs (read with no permission, see
 * WatchReaders), and the system's own record of what apps used, in Privacy dashboard.
 */
@Composable
fun TrackerScreen(scanner: com.hyya.footprintinspector.scan.Scanner, nav: Nav) {
    val context = LocalContext.current
    val watch = scanner.findings(com.hyya.footprintinspector.model.Section.WATCH)
    Page {
        HeroCard("Tracker", "See what has special access",
            "Some apps hold access that lets them read your screen, every notification, or lock your device. Here's who, and Android's own record of what apps used.", 96)
        if (watch.isEmpty()) {
            InfoCard("Not checked yet", Tone.EXPLAIN, Icons.Outlined.Search) {
                Text("Check 1 also looks at who holds this access, so this fills in once it has run.", color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
                val scanning = scanner.phase == com.hyya.footprintinspector.scan.Phase.SCANNING
                PrimaryButton(if (scanning) "Checking…" else "Check now") { scanner.scan() }
            }
        } else {
            // The result first and largest (owner, 10 Dec): colour, icon and words.
            val look = watch.count { it.isConcerning }
            val knowing = watch.count { !it.isConcerning && it.severity != com.hyya.footprintinspector.model.Severity.LOW }
            ResultHero(
                state = if (look > 0) ResultState.LOW else ResultState.GOOD,
                title = if (look > 0) "$look worth a look" else "Nothing worrying",
                line = if (look > 0) "Something holds access that could read your screen, your notifications or lock your device. Check it below."
                    else "No app holds this kind of access in a way that needs your attention.",
                caption = "${watch.size} checks" + (if (knowing > 0) " · $knowing worth knowing" else "") + " · ${watch.size - look - knowing} all clear.",
            )
            SectionTitle("What has special access", watch.count { it.isConcerning }.takeIf { it > 0 }?.toString())
            Panel { watch.forEachIndexed { i, f -> TrackerRow(f, nav, i < watch.lastIndex) } }
            Text("Apps built into your device, like Google's and the home screen, are listed but not counted. Parental-control and work apps hold this access too.",
                color = Brand.textSubtle, fontSize = 12.sp, lineHeight = 16.sp)
        }
        InfoCard("What apps actually used", Tone.EXPLAIN, Icons.Outlined.VisibilityOff) {
            Text("Android keeps a record of which apps used your location, camera and microphone. Open Privacy dashboard to see it, then turn off anything you didn't expect.",
                color = Brand.textMuted, fontSize = 14.sp, lineHeight = 20.sp)
            Text("It covers the last 24 hours to 7 days, depending on your device. Apps that only send things now and then may not appear.",
                color = Brand.textSubtle, fontSize = 13.sp, lineHeight = 18.sp)
            PrimaryButton("Open Privacy dashboard") {
                openSettings(context, if (android.os.Build.VERSION.SDK_INT >= 31) "android.intent.action.REVIEW_PERMISSION_USAGE" else android.provider.Settings.ACTION_PRIVACY_SETTINGS)
            }
        }
        // "What was sent?" (complaint relayed by the owner, 19 Dec): answered plainly, with where the exact answer
        // lives and what to do. Android keeps no record of what apps send, and no app can read it.
        InfoCard("What did they send?", Tone.CONTEXT, Icons.Outlined.Lock) {
            Text("No app on your device can see what another app sends.", color = Brand.ink, fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
            Text("Android's record shows when an app used your location, camera or microphone, not what it sent or who got it. What apps send over the internet is encrypted.",
                color = Brand.textMuted, fontSize = 14.sp, lineHeight = 20.sp)
            Text("To see what an app says it shares: open its Google Play page › Data safety. \"Data shared\" lists what the developer says it gives other companies, and why.",
                color = Brand.textMuted, fontSize = 14.sp, lineHeight = 20.sp)
            Text("To cut what any app can send about you: turn off access it doesn't need in Privacy dashboard, and delete your advertising ID, the code ad companies use to follow you from app to app.",
                color = Brand.textMuted, fontSize = 14.sp, lineHeight = 20.sp)
            val ads = com.hyya.footprintinspector.catalogue.CheckUp.steps.indexOfFirst { it.id == "ads" }
            if (ads >= 0) GhostButton("Delete my advertising ID") { nav.push(Route.CheckUpRoute(ads)) }
        }
        if (watch.isNotEmpty()) NextStepCard(Tab.CHECKUP)
    }
}

@Composable
private fun TrackerRow(f: com.hyya.footprintinspector.model.Finding, nav: Nav, divider: Boolean) {
    RowCard(Icons.Outlined.Visibility, f.definition.title, f.reading.value,
        tint = if (f.isConcerning) Tone.ALERT.tint else Brand.sand, showDivider = divider,
        onClick = { nav.push(Route.FindingRoute(f.id)) }) {
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.textSubtle)
    }
}

// MARK: Check-up

@Composable
fun CheckUpScreen(nav: Nav) {
    val context = LocalContext.current
    // A restart in the last week is the restart step done: tick it without asking.
    if (restartedRecently()) {
        val set = prefs(context).getStringSet("checkUpDone", emptySet())!!
        if ("restart" !in set) prefs(context).edit().putStringSet("checkUpDone", set + "restart").apply()
    }
    val done = prefs(context).getStringSet("checkUpDone", emptySet())!!
    var showMore by rememberSaveable { mutableStateOf(false) }
    val essentials = CheckUp.essentialIds.mapNotNull { id -> CheckUp.steps.indexOfFirst { it.id == id }.takeIf { it >= 0 } }
    val others = CheckUp.steps.indices.filter { it !in essentials }
    val essentialsDone = essentials.count { CheckUp.steps[it].id in done }
    val total = essentials.size
    Page {
        HeroCard("Check-up", if (essentialsDone == total) "Essentials done!" else "$essentialsDone of $total essentials done",
            "Start with five simple steps. Once all five are done, Check-up counts in your privacy score. Then, if you like, see which apps can reach your location, contacts or notifications.")
        LinearProgressIndicator(progress = { essentialsDone.toFloat() / total }, color = Tone.FIX.tint, trackColor = Brand.tile,
            modifier = Modifier.fillMaxWidth())
        SectionTitle("The essentials", "$essentialsDone of $total")
        StepPanel(essentials, done, nav)
        FoldButton(if (showMore) "Hide the other areas" else "More areas (${others.size})", showMore) { showMore = !showMore }
        if (showMore) StepPanel(others, done, nav)
        BackToScoreCard()
    }
}

@Composable
private fun StepPanel(indices: List<Int>, done: Set<String>, nav: Nav) {
    Panel {
        indices.forEachIndexed { n, i ->
            val s = CheckUp.steps[i]
            RowCard(if (s.id in done) Icons.Outlined.CheckCircle else Icons.Outlined.Security, s.title, s.hint ?: s.path.substringBefore(" (on Samsung").let { if (it.length > 60 && "Permission manager" in it) "Permission manager › " + s.path.substringAfterLast("› ") else it.substringBefore(", then") },
                tint = if (s.id in done) Brand.green else Brand.sand, showDivider = n < indices.lastIndex,
                state = if (s.id in done) "Done" else null,
                onClick = { nav.push(Route.CheckUpRoute(i)) }) {
                Icon(if (s.id in done) Icons.Outlined.CheckCircle else Icons.AutoMirrored.Outlined.KeyboardArrowRight, null,
                    tint = if (s.id in done) Tone.FIX.tint else Brand.textSubtle)
            }
        }
    }
}

@Composable
fun CheckUpStepScreen(index: Int, nav: Nav) {
    val context = LocalContext.current
    val step = CheckUp.steps[index]
    var done by remember { mutableStateOf(step.id in prefs(context).getStringSet("checkUpDone", emptySet())!!) }
    Page {
        BackBar(step.title, nav)
        // Not a number: the list shows the essentials first, so the catalogue position read as the wrong step (1.1.0).
        HeroCard("Check-up", step.title, step.why)
        InfoCard("Where to go", Tone.CONTEXT, Icons.Outlined.Settings) { Text(step.path, color = Tone.CONTEXT.tint, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp) }
        if (step.id == "restart" && restartedRecently()) {
            val days = android.os.SystemClock.elapsedRealtime() / 86_400_000
            InfoCard("Already done", Tone.FIX, Icons.Outlined.CheckCircle) {
                Text("This device last restarted ${if (days == 0L) "today" else if (days == 1L) "yesterday" else "$days days ago"}. That counts, so I've ticked it for you.",
                    color = Brand.ink, fontSize = 15.sp, lineHeight = 21.sp)
            }
        }
        InfoCard("What to do", Tone.FIX, Icons.Outlined.Checklist) {
            StepList(step.actions, Tone.FIX.tint)
            if (step.id == "restart") WeeklyReminderSwitch()
        }
        // Restarting isn't a setting, and Password Checkup is Google's own page.
        when (step.id) {
            "restart" -> {}
            "passwords" -> GhostButton("Open Password Checkup") { openUrl(context, "https://passwords.google.com/checkup") }
            "google-account" -> GhostButton("Open Google Account") { openUrl(context, "https://myaccount.google.com/security") }
            else -> GhostButton("Open Settings") { openSettings(context, step.action) }
        }
        // W7 (9 Dec): ticking is one tap; unticking is a separate, quieter button, so it can't happen by accident.
        fun save(on: Boolean) {
            done = on
            val set = prefs(context).getStringSet("checkUpDone", emptySet())!!.toMutableSet()
            if (on) set.add(step.id) else set.remove(step.id)
            prefs(context).edit().putStringSet("checkUpDone", set).apply()
        }
        if (!done) PrimaryButton("I've checked this") { save(true); nav.pop() }
        else {
            PrimaryButton("Checked ✓", fill = Brand.green) { nav.pop() }
            GhostButton("Mark as not done") { save(false) }
        }
    }
}

// MARK: Settings

object Links {
    private const val PLAY = "https://play.google.com/store/apps/details?id=com.hyya.footprintinspector"
    private const val WEBPAGE = "https://hyya.com/hyya-digital-footprint-check.html"
    private const val GITHUB = "https://github.com/hyya-dev/hYYa-Digital-Footprint-Check"
    private val fdroid = com.hyya.footprintinspector.BuildConfig.FDROID
    /** Where the rating card goes: Google Play, or in the F-Droid edition the source repository. */
    val RATE = if (fdroid) GITHUB else PLAY
    /** The link shared with friends: Google Play, or in the F-Droid edition the app's page on hyya.com. */
    val SHARE_LINK = if (fdroid) WEBPAGE else PLAY
    const val CONTACT = "https://hyya.com/#contact"
    const val PRIVACY = "https://hyya.com/privacypolicy/hyya-digital-footprint-check.html"
    const val SECURITY = "mailto:security@hyya.com?subject=Security%20report%20%E2%80%94%20hYYa%20Digital%20Footprint%20Check"
    const val HYYA = "https://hyya.com"
    val SHARE = "hYYa Digital Footprint Check shows what any app can learn about your device, and how to fix it. Free, open source, nothing leaves your device.\n$SHARE_LINK"
}

@Composable
fun SettingsScreen(scanner: Scanner, nav: Nav) {
    val context = LocalContext.current
    var count by remember { mutableIntStateOf(scanner.history.snapshots.size) }
    var confirmingClear by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    if (confirmingClear) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmingClear = false },
        title = { Text("Clear all saved checks?") },
        text = { Text("Your score history, saved check results and before/after comparisons start over.") },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = {
                scanner.clearSaved(); count = 0; cleared = true; confirmingClear = false
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm)
                android.widget.Toast.makeText(context, "History cleared", android.widget.Toast.LENGTH_SHORT).show()
            }) { Text("Clear history", color = Brand.concern) }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmingClear = false }) { Text("Cancel", color = Brand.ink) } },
        containerColor = Brand.surface, titleContentColor = Brand.ink, textContentColor = Brand.textMuted,
    )
    Page {
        if (nav.stack.isNotEmpty()) BackBar("Settings", nav)
        HeroCard("Settings", "hYYa Digital Footprint Check", "Everything here stays on this device.")
        SectionTitle("Your checks")
        Panel {
            RowCard(Icons.Outlined.History, "Check history") { Text("$count", color = Brand.textSubtle) }
            ReminderRow()
            // R4 and R5 (owner, 9 Dec): what's new in this version, and the opt-in for a note after updates.
            com.hyya.footprintinspector.remind.WhatsNew.current?.let {
                RowCard(Icons.Outlined.NewReleases, "What's new in ${com.hyya.footprintinspector.remind.WhatsNew.version}",
                    onClick = { WhatsNewHost.open() }) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.textSubtle) }
            }
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) { NewChecksSwitch() }
            // As on iOS: ask first, then say it's done, and grey the row out while nothing is saved.
            val nothingSaved = count == 0 && scanner.sensitiveFound == null && checkUpDoneCount(context) == 0 && scanner.history.latest == null
            RowCard(Icons.Outlined.Delete, "Clear history", subtitle = if (cleared) "History cleared" else null,
                tint = if (nothingSaved) Brand.textSubtle else Brand.concern, showDivider = false,
                onClick = if (nothingSaved) null else ({ confirmingClear = true }))
        }
        Text("Only scores and counts are kept, never which apps you have. Clear history removes them too.", color = Brand.textSubtle, fontSize = 12.sp)
        // Rating card, as on iOS: gone for good once the person has tapped through to rate (owner, 2026-11-28).
        // The F-Droid edition's card asks for GitHub feedback instead and stays (owner, 2026-11-28).
        // The whole card opens the link; the pill is its label, centred across the card.
        val fdroid = com.hyya.footprintinspector.BuildConfig.FDROID
        var rated by remember { mutableStateOf(!fdroid && prefs(context).getBoolean(RATED_KEY, false)) }
        if (!rated) ToneCard(Tone.CONTEXT, "Enjoying hYYa Digital Footprint Check?", onClick = {
            openUrl(context, Links.RATE)
            if (!fdroid) { prefs(context).edit().putBoolean(RATED_KEY, true).apply(); rated = true }
        }, paper = Paper.PURPLE) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Mascot(72)
                Spacer(Modifier.width(12.dp))
                Text("Your reviews keep us smiling while coding, and help others find a privacy app they can trust.",
                    color = Brand.textMuted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
            }
            CardPill(if (com.hyya.footprintinspector.BuildConfig.FDROID) "Feedback on GitHub" else "Rate the App")
        }
        SectionTitle("Support hYYa")
        Panel {
            RowCard(Icons.Outlined.Share, "Share", "Help your friends take back their digital privacy.", onClick = {
                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, Links.SHARE), null)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            })
            RowCard(Icons.Outlined.Email, "Contact hYYa", onClick = { openUrl(context, Links.CONTACT) }) { OutIcon() }
            RowCard(Icons.Outlined.PanTool, "Privacy Policy", onClick = { openUrl(context, Links.PRIVACY) }) { OutIcon() }
            RowCard(Icons.Outlined.Security, "Report a Security Issue", showDivider = false, onClick = { openUrl(context, Links.SECURITY) }) { OutIcon() }
        }
        // Not in the F-Droid edition (see FDROID in build.gradle.kts).
        if (!com.hyya.footprintinspector.BuildConfig.FDROID) MoreFromHyya(context)
    }
}

/** The hYYa website, laid out like the rating card at the top. */
@Composable
private fun ColumnScope.MoreFromHyya(context: android.content.Context) {
        SectionTitle("More from hYYa")
        ToneCard(Tone.CONTEXT, "hYYa ✨", onClick = { openUrl(context, Links.HYYA) }, paper = Paper.BLUE) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.promo_hyya_dev), null,
                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(20.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                Spacer(Modifier.width(14.dp))
                Text("Companions you can trust: private apps that keep everything on your device.", color = Brand.textMuted, fontSize = 13.sp, lineHeight = 18.sp,
                    modifier = Modifier.weight(1f))
            }
            CardPill("Visit hyya.com")
        }
}

/** The white pill inside a tappable card: it looks like the primary button, but the card is the button. */
@Composable
private fun ColumnScope.CardPill(text: String) {
    Text(text, color = Brand.onCta, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        modifier = Modifier.align(Alignment.CenterHorizontally).clip(CircleShape).background(Brand.cta).padding(vertical = 15.dp, horizontal = 22.dp))
}

@Composable
private fun OutIcon() = Icon(Icons.AutoMirrored.Outlined.OpenInNew, "Opens outside the app", tint = Brand.textSubtle, modifier = Modifier.size(16.dp))

/** Restarted within the last week. */
fun restartedRecently() = com.hyya.footprintinspector.scan.RecentRestart.isRecent(android.os.SystemClock.elapsedRealtime())
