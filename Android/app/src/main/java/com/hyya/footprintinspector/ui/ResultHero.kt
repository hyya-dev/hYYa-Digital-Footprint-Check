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
    mascot: Boolean = true,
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
            // Large text (up to 200%) grows the ring with it; the mascot steps aside so nothing clips.
            val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 2f)
            if (value != null) Row(verticalAlignment = Alignment.CenterVertically) {
                ScoreRing(value, tint, (124 * scale).toInt())
                Spacer(Modifier.weight(1f))
                if (mascot && scale < 1.3f) Mascot(104)
            }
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

/** The number, big, inside an arc that fills to the score in the state's colour. */
@Composable
private fun ScoreRing(value: Int, tint: Color, size: Int = 124) {
    val track = Brand.tile
    Box(Modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(5.dp)) {
            // Arc only: the number and "of 100" sit inside its opening.
            val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            drawArc(track, startAngle = 135f, sweepAngle = 270f, useCenter = false, style = stroke)
            drawArc(tint, startAngle = 135f, sweepAngle = 270f * value.coerceIn(0, 100) / 100f, useCenter = false, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$value", color = Brand.ink, fontSize = 48.sp, fontWeight = FontWeight.Bold, lineHeight = 50.sp)
            Text("of 100", color = Brand.textSubtle, fontSize = 12.sp)
        }
    }
}
