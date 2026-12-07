package com.titlechase.boxinglegacy.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.ScreenHint
import com.titlechase.boxinglegacy.ui.theme.SectionButton
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Milestone 6 (v2): real training drills. Short timing games — under
 * 30 seconds each, always skippable, never blocking the career. How
 * well the player does decides how much the camp improves his
 * attributes: a perfect drill gives the full camp bonus and a little
 * extra, a poor one gives less. Skipping takes the standard bonus.
 */

enum class DrillKind(val displayName: String, val description: String) {
    HEAVY_BAG(
        "Heavy Bag",
        "Tap HIT when the marker crosses the gold sweet spot. " +
            "Five taps — timing is everything."
    ),
    SPEED_BAG(
        "Speed Bag",
        "Tap in rhythm with the beat. Eight beats — stay on time " +
            "and the score climbs."
    )
}

/** Pick a drill, or skip drills and take the standard camp bonus. */
@Composable
fun DrillPicker(
    onPick: (DrillKind) -> Unit,
    onSkip: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ScreenHint(
            text = "Pick a drill to sharpen your camp, or skip and " +
                "take the standard bonus."
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "🥊 Before camp: run a drill",
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "A quick drill sharpens the camp — how well you " +
                "do decides how much the camp gives you. Drills are " +
                "short, and skipping is always fine.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        for (kind in DrillKind.entries) {
            SectionButton(
                section = SectionId.TRAINING,
                text = "${kind.displayName} — ${kind.description}",
                onClick = { onPick(kind) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
        OutlinedButton(
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = TextPrimary
            )
        ) {
            Text(
                text = "Skip drills — standard camp bonus",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * The heavy bag: a marker sweeps left and right across the bag,
 * about 1.2 seconds per sweep. A gold sweet-spot band sits in the
 * centre. Five taps; each tap scores 100 at dead centre, falling
 * to 0 at the edges. The average is the drill score (0-100).
 */
@Composable
fun HeavyBagDrill(
    onDone: (Int) -> Unit,
    onSkip: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "bag-marker")
    val pos by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bag-pos"
    )
    var taps by remember { mutableStateOf(0) }
    var total by remember { mutableStateOf(0) }
    var lastTapScore by remember { mutableStateOf<Int?>(null) }
    val done = taps >= 5

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🥊 Heavy Bag",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap HIT when the marker is inside the gold band. " +
                "Five taps, best timing wins.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        // The bag: gold sweet-spot band in the centre, marker sweeping.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(NavySurfaceLight)
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(72.dp)
                    .align(Alignment.Center)
                    .background(Gold.copy(alpha = 0.45f))
            )
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val markerSize = 28.dp
                val x = (pos * (maxWidth.value - markerSize.value))
                    .coerceAtLeast(0f).dp
                Box(
                    modifier = Modifier
                        .offset(x = x, y = 22.dp)
                        .size(markerSize)
                        .background(Color.White, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (done) {
                "Drill score: ${total / 5}/100"
            } else {
                "Tap ${taps + 1} of 5" +
                    (lastTapScore?.let { " — last tap: $it" } ?: "")
            },
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (!done) {
            Button(
                onClick = {
                    val distance = kotlin.math.abs(pos - 0.5f)
                    val score = (100 - distance * 200)
                        .toInt().coerceIn(0, 100)
                    total += score
                    lastTapScore = score
                    taps++
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "HIT",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSkip,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary
                )
            ) {
                Text(text = "Skip drills", fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = { onDone(total / 5) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black
                )
            ) {
                Text(text = "Continue to camp", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * The speed bag: a beat pulses every 700ms, eight beats. Tap in
 * rhythm — within 150ms of a beat scores 100, within 300ms scores
 * 50, anything else scores 10. The average is the drill score.
 */
@Composable
fun SpeedBagDrill(
    onDone: (Int) -> Unit,
    onSkip: () -> Unit
) {
    var beat by remember { mutableStateOf(0) }
    var lastBeatMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var flash by remember { mutableStateOf(false) }
    var taps by remember { mutableStateOf(0) }
    var total by remember { mutableStateOf(0) }
    var lastTapScore by remember { mutableStateOf<Int?>(null) }
    val done = taps >= 8

    LaunchedEffect(Unit) {
        while (beat < 8) {
            delay(700)
            beat++
            lastBeatMs = System.currentTimeMillis()
        }
    }
    LaunchedEffect(beat) {
        if (beat > 0) {
            flash = true
            delay(150)
            flash = false
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🥊 Speed Bag",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap in rhythm with the beat. Eight beats — " +
                "on time scores 100, close scores 50.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        // The bag: a circle that flashes gold on every beat, plus a
        // row of dots showing the beats as they pass.
        Box(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterHorizontally)
                .background(
                    if (flash) Gold else NavySurface,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$beat/8",
                color = if (flash) Color.Black else TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (done) {
                "Drill score: ${total / 8}/100"
            } else {
                "Tap ${taps + 1} of 8" +
                    (lastTapScore?.let { " — last tap: $it" } ?: "")
            },
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (!done) {
            Button(
                onClick = {
                    val delta = System.currentTimeMillis() - lastBeatMs
                    val score = when {
                        delta <= 150 -> 100
                        delta <= 300 -> 50
                        else -> 10
                    }
                    total += score
                    lastTapScore = score
                    taps++
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "TAP",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSkip,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary
                )
            ) {
                Text(text = "Skip drills", fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = { onDone(total / 8) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black
                )
            ) {
                Text(text = "Continue to camp", fontWeight = FontWeight.Bold)
            }
        }
    }
}
