// SPDX-License-Identifier: MPL-2.0
package com.hyya.footprintinspector.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** How a result reads: never by colour alone, always colour + icon + words. */
enum class ResultState { GOOD, FAIR, LOW }

private val ResultState.color: Color @Composable get() = when (this) {
    ResultState.GOOD -> Brand.green; ResultState.FAIR -> Brand.sand; ResultState.LOW -> Brand.concern
}
private val ResultState.icon: ImageVector get() = when (this) {
    ResultState.GOOD -> Icons.Outlined.CheckCircle; ResultState.FAIR -> Icons.Outlined.Info; ResultState.LOW -> Icons.Outlined.WarningAmber
}

/**
 * The result of a check, first on the page and the largest thing on it (10 Dec, owner: a result must be
 * celebrated when good and flagged when low, never small grey text). A card with the state's colour down its
 * leading edge; a ring with the number when there is one; the state in its colour with its icon; one plain line.
 * TalkBack reads it as one sentence.
 */
@Composable
fun ResultHero(
    state: ResultState,
    title: String,
    line: String,
    value: Int? = null,
    caption: String? = null,
    spoken: String = listOfNotNull(value?.let { "$it out of 100" }, title, line, caption).joinToString(". "),
) {
    val tint = state.color
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(RoundedCornerShape(20.dp)).background(Brand.surface)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)), RoundedCornerShape(20.dp))
            .clearAndSetSemantics { contentDescription = spoken; heading() },
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(tint))
        Column(Modifier.weight(1f).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // The ring belongs to the main privacy score alone (MainScore); other pages show a part score as a bar.
            if (value != null) PartScore(value, tint)
            // With no number, the state's icon stands large beside the verdict.
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value != null) Icon(state.icon, null, tint = tint, modifier = Modifier.size(26.dp))
                else Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(state.icon, null, tint = tint, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(if (value != null) 8.dp else 14.dp))
                Text(title, color = tint, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp, modifier = Modifier.weight(1f, fill = false))
            }
            Text(line, color = Brand.ink, fontSize = 17.sp, lineHeight = 23.sp)
            if (caption != null) Text(caption, color = Brand.textSubtle, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

/** A part score: the number with "/ 100" and a bar against the full scale (a value against its target). */
@Composable
private fun PartScore(value: Int, tint: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$value", color = Brand.ink, fontSize = 52.sp, fontWeight = FontWeight.Bold, lineHeight = 54.sp)
            Spacer(Modifier.width(6.dp))
            Text("/ 100", color = Brand.textSubtle, fontSize = 20.sp, modifier = Modifier.padding(bottom = 8.dp))
        }
        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Brand.tile)) {
            Box(Modifier.fillMaxWidth(value.coerceIn(0, 100) / 100f).fillMaxHeight().clip(RoundedCornerShape(6.dp)).background(tint))
        }
    }
}

/**
 * The main privacy score, on the Score page only and never copied on another page (owner, 10 Dec): no card,
 * a large closed ring in the state's colour with a soft glow, the number at display size, the verdict centred
 * under it with its icon, and the mascot beside the ring.
 */
@Composable
fun MainScore(state: ResultState, value: Int, title: String, line: String, caption: String? = null) {
    val tint = state.color
    val track = Brand.tile
    val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 2f)
    val ring = (172 * scale).toInt()
    Column(Modifier.fillMaxWidth().clearAndSetSemantics {
        contentDescription = listOfNotNull("Privacy score $value out of 100", title, line, caption).joinToString(". "); heading()
    }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.size(ring.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                    drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(tint.copy(alpha = 0.16f), Color.Transparent)),
                        radius = size.minDimension * 0.62f)
                    val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(track, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke)
                    drawArc(tint, startAngle = -90f, sweepAngle = 360f * value.coerceIn(0, 100) / 100f, useCenter = false, style = stroke)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$value", color = Brand.ink, fontSize = 64.sp, fontWeight = FontWeight.Bold, lineHeight = 66.sp)
                    Text("of 100", color = Brand.textSubtle, fontSize = 13.sp)
                }
            }
            if (scale < 1.3f) { Spacer(Modifier.width(8.dp)); Mascot(108) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(state.icon, null, tint = tint, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, color = tint, fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp)
        }
        Text(line, color = Brand.ink, fontSize = 17.sp, lineHeight = 23.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (caption != null) Text(caption, color = Brand.textSubtle, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
