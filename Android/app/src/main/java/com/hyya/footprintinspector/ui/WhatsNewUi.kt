// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hyya.footprintinspector.catalogue.Catalogue
import com.hyya.footprintinspector.model.headline
import com.hyya.footprintinspector.remind.ScanReminder
import com.hyya.footprintinspector.remind.WhatsNew
import com.hyya.footprintinspector.scan.Scanner

/** Lets Settings open the sheet that App() hosts. */
object WhatsNewHost { var open: () -> Unit = {} }

/** R4 (owner, 9 Dec): what this version adds, once after an update, and from Settings. Skippable. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewSheet(scanner: Scanner, onClose: () -> Unit) {
    val notes = WhatsNew.current ?: return
    val go = LocalGoTo.current
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onClose, containerColor = Brand.surface,
        sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Eyebrow("What's new in ${WhatsNew.version}")
            Text("A few things to check again", color = Brand.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 29.sp)
            notes.forEach { line ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 8.dp).size(6.dp).clip(CircleShape).background(Brand.sand))
                    Spacer(Modifier.width(10.dp))
                    Text(line, color = Brand.textMuted, fontSize = 15.sp, lineHeight = 21.sp)
                }
            }
            NewChecksSwitch()
            PrimaryButton("Check again") { onClose(); go(Tab.SCAN); scanner.scan() }
            GhostButton("Not now") { onClose() }
        }
    }
}

/** R5's opt-in: off until turned on. Turning it on asks for notifications first, as the reminder does. */
@Composable
fun NewChecksSwitch() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(WhatsNew.notifyOn(context) && ScanReminder.canNotify(context)) }
    var declined by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) { WhatsNew.setNotify(context, true); on = true; declined = false } else declined = true
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text("Tell me when an update adds checks", color = Brand.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("One quiet notification after such an update. Never anything else.", color = Brand.textSubtle, fontSize = 12.sp, lineHeight = 16.sp)
        }
        androidx.compose.material3.Switch(checked = on, onCheckedChange = { want ->
            if (!want) { WhatsNew.setNotify(context, false); on = false }
            else if (ScanReminder.canNotify(context)) { WhatsNew.setNotify(context, true); on = true }
            else ask.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }, colors = androidx.compose.material3.SwitchDefaults.colors(checkedTrackColor = Tone.FIX.tint))
    }
    if (declined) Text("Notifications are off for this app. Allow them in Settings, then try again.", color = Brand.concern, fontSize = 12.sp)
}

/**
 * R1 (owner, 9 Dec): what changed since the last check, on the Score page. From the saved history: the
 * Footprint score and which things worth a look are new or gone. Names of findings only, never app names.
 */
@Composable
fun SinceLastCheckCard(scanner: Scanner) {
    val go = LocalGoTo.current
    val snaps = scanner.history.snapshots
    val cmp = scanner.comparison
    val (prev, cur) = when {
        cmp != null -> cmp.previous to cmp.current
        snaps.size >= 2 -> snaps[snaps.size - 2] to snaps.last()
        else -> return
    }
    val fixed = (prev.concerningIds - cur.concerningIds.toSet()).mapNotNull { Catalogue.byId[it]?.headline }
    val added = (cur.concerningIds - prev.concerningIds.toSet()).mapNotNull { Catalogue.byId[it]?.headline }
    val now = System.currentTimeMillis()
    val when_ = if (now - prev.date < 60_000) "just now" else android.text.format.DateUtils.getRelativeTimeSpanString(prev.date, now,
        android.text.format.DateUtils.MINUTE_IN_MILLIS).toString().replaceFirstChar { it.lowercase() }
    ToneCard(if (added.isNotEmpty()) Tone.ALERT else Tone.FIX, "Since your last check", Icons.Outlined.History,
        trailing = { Text(when_, color = Brand.textSubtle, fontSize = 12.sp) }) {
        Text("Footprint ${prev.score} → ${cur.score}", color = Brand.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (fixed.isEmpty() && added.isEmpty()) Text("Nothing new to fix, and nothing came back.", color = Brand.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        if (fixed.isNotEmpty()) Text("Fixed: " + fixed.joinToString(", "), color = Tone.FIX.tint, fontSize = 14.sp, lineHeight = 19.sp)
        if (added.isNotEmpty()) Text("New to look at: " + added.joinToString(", "), color = Brand.concern, fontSize = 14.sp, lineHeight = 19.sp)
        Row(Modifier.fillMaxWidth().clickable { go(Tab.SCAN) }.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("See your Footprint", color = Brand.sand, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Brand.sand)
        }
    }
}
