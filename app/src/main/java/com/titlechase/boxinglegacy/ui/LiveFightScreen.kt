package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.FightAction
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.sim.staminaLabel
import com.titlechase.boxinglegacy.state.CommentarySpeed
import com.titlechase.boxinglegacy.state.GameSettings
import com.titlechase.boxinglegacy.state.Haptics
import com.titlechase.boxinglegacy.state.SoundEffects
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Live fight screen: the round's commentary plays line by line at the
 * chosen speed, and the log AUTO-SCROLLS to the newest line by itself —
 * one event stream drives both the text and the 2D view above it, so
 * the picture always shows what the line says. Pause holds the fight
 * still; speed is remembered (Settings > Commentary Speed). When the
 * round is over, Continue hands control back to the flow (corner,
 * next round, or result).
 */
@Composable
fun LiveFightScreen(
    session: FightSession,
    playerName: String,
    playerStyle: Style,
    onRoundFinished: () -> Unit,
    /** v2.1 instinct moment: GO ALL OUT — next round is All Out KO. */
    onGoAllOut: () -> Unit = {},
    /** v2.1 instinct moment: stay patient — dismisses the prompt. */
    onStayPatient: () -> Unit = {}
) {
    val context = LocalContext.current
    val lines = session.currentRoundLines
    var shownCount by remember(session.currentRound) { mutableStateOf(0) }
    var speed by remember {
        mutableStateOf(GameSettings.commentarySpeed(context))
    }
    var paused by remember { mutableStateOf(false) }
    val finished = shownCount >= lines.size
    val listState = rememberLazyListState()

    LaunchedEffect(shownCount, speed, paused) {
        if (!finished && !paused) {
            delay(speed.delayMs)
            shownCount++
        }
    }
    // Auto-scroll: every new line pulls the log to the latest line.
    LaunchedEffect(shownCount) {
        if (shownCount > 0) {
            listState.animateScrollToItem(shownCount - 1)
        }
    }
    // v2: the bell rings when a BELL line is revealed — opening bell,
    // every round start, every round end, the final bell. The sound
    // follows the same event stream as the text, so it can never
    // ring out of step; and it rings with music off (SoundEffects
    // reads the sound volume, not the music toggle).
    LaunchedEffect(shownCount) {
        if (shownCount > 0 && shownCount <= lines.size) {
            val line = lines[shownCount - 1]
            when (line.action) {
                FightAction.BELL -> {
                    SoundEffects.playBell(context)
                    Haptics.bell(context)
                }
                FightAction.KNOCKDOWN -> Haptics.knockdown(context)
                FightAction.KNOCKOUT, FightAction.TKO ->
                    Haptics.knockout(context)
                FightAction.HOOK, FightAction.UPPERCUT, FightAction.CROSS,
                FightAction.COMBINATION, FightAction.COUNTER,
                FightAction.BODY_SHOT -> {
                    if (line.big) Haptics.heavyPunch(context)
                }
                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.FIGHT.background)
            .padding(16.dp)
    ) {
        // Header: round on the left, the round clock big on the right.
        // The clock is the time of the newest line shown, so it ticks
        // down as the round plays — it never runs on its own timer.
        val clock = if (lines.isNotEmpty() && shownCount > 0) {
            lines[(shownCount - 1).coerceIn(0, lines.size - 1)].time
        } else {
            "3:00"
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🔔 ROUND ${session.currentRound} OF ${session.totalRounds}",
                color = SectionId.FIGHT.accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily
            )
            Text(
                text = clock,
                color = Gold,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily
            )
        }
        // Styles on show: what each man is in the ring.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "YOU · ${playerStyle.displayName}",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${session.opponent.name} · " +
                    session.opponent.style.displayName,
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (session.currentStrategy != null) {
            Text(
                text = "Plan: ${session.currentStrategy.displayName}",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        // v2.3 (item 1): the plan picked at the round break, for the
        // next round only — the engine clears it after it is applied.
        if (session.roundPlan != null) {
            Text(
                text = "Round plan: ${session.roundPlan.displayName}",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

    // First-fight coach tip: once only, one tap to dismiss, never
    // shown again. The strategy screen has its own matching tip.
    var showCoachTip by remember {
        mutableStateOf(!GameSettings.hasSeenCoachFight(context))
    }
    if (showCoachTip) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "🥊 COACH'S FIRST WORD",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Watch the log and your stamina — the crowd " +
                        "roars when something big lands",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                TextButton(
                    onClick = {
                        GameSettings.setCoachFightSeen(context)
                        showCoachTip = false
                    }
                ) {
                    Text(
                        text = "Got it",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

        // Speed controls (remembered) and pause/resume. Compact
        // labels fit all six speeds on one row mid-fight.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (option in CommentarySpeed.entries) {
                Button(
                    onClick = {
                        speed = option
                        GameSettings.setCommentarySpeed(context, option)
                    },
                    modifier = Modifier.weight(1f),
                    // Six pills share one row, so each is only ~50dp
                    // wide: the default 24dp of button padding left
                    // "Slowest" and "Normal" no room and Compose broke
                    // the words mid-word. Slim padding plus one line
                    // with ellipsis keeps every label whole.
                    contentPadding = PaddingValues(
                        horizontal = 2.dp, vertical = 0.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (speed == option) {
                            Gold
                        } else {
                            NavySurface
                        },
                        contentColor = if (speed == option) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    )
                ) {
                    Text(
                        text = speedPillLabel(option),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { paused = !paused },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavySurface,
                contentColor = Gold
            )
        ) {
            Text(
                text = if (paused) "▶ Resume" else "⏸ Pause",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // The 2D fight view: driven by the same lines as the log below.
        // v2: during a count, a big number overlays the canvas. The
        // digit is parsed from the very line the log is showing at
        // this moment (lines[shownCount - 1]), so the number and the
        // log can never disagree. It stays up through the RISING
        // lines too (the man trying to get up is still being counted),
        // and disappears on the next non-count line, and grows as the
        // count climbs: gold when the opponent is down, red when the
        // player is down.
        val lastLine = lines.take(shownCount).lastOrNull()
        Box(modifier = Modifier.fillMaxWidth()) {
            FightView2D(
                playerHealth = session.playerHealth,
                oppHealth = session.oppHealth,
                lastLine = lastLine,
                playerName = playerName,
                oppName = session.opponent.name,
                // v2 visuals: the round strategy sets the distance,
                // and stamina moves the men (a tired man backs away).
                strategy = session.currentStrategy,
                playerStamina = session.playerStamina,
                oppStamina = session.oppStamina
            )
            if (lastLine?.action == FightAction.COUNT ||
                lastLine?.action == FightAction.RISING
            ) {
                val countNumber = lastLine.text
                    .filter { it.isDigit() }.toIntOrNull() ?: 0
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "THE COUNT",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily
                    )
                    Text(
                        text = "$countNumber",
                        color = if (lastLine.goodForPlayer == true) {
                            Gold
                        } else {
                            Color(0xFFFF5252)
                        },
                        fontSize = (64 + countNumber * 6).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f)
        ) {
            items(shownCount) { index ->
                val line = lines[index]
                // Colour-coded: big good moments shine gold, big bad
                // moments burn red, good green, bad orange, the rest grey.
                val color = when {
                    line.big && line.goodForPlayer == true -> Gold
                    line.big && line.goodForPlayer == false ->
                        Color(0xFFFF5252)
                    line.goodForPlayer == true -> Color(0xFF66BB6A)
                    line.goodForPlayer == false -> Color(0xFFFF8A65)
                    else -> TextSecondary
                }
                Text(
                    text = "[${line.time}] ${line.text}",
                    color = color,
                    fontSize = if (line.big) 16.sp else 14.sp,
                    fontWeight = if (line.big) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Stamina tiles: percent big, a thin bar, and the stamina word.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StaminaTile(
                label = "YOUR STAMINA",
                value = session.playerStamina,
                health = session.playerHealth,
                barColor = Color(0xFF2ECC71),
                modifier = Modifier.weight(1f)
            )
            StaminaTile(
                label = "OPP STAMINA",
                value = session.oppStamina,
                health = session.oppHealth,
                barColor = Color(0xFFFF8A3D),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        // v2.1 instinct moment: he is badly hurt — one tap to go all
        // out, or stay patient. Shown once per hurt episode, from
        // the fight session, never spammed.
        if (session.instinctPrompt && session.outcome == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(2.dp, Gold)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "💥 HE'S HURT — GO ALL OUT?",
                        color = Gold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${session.opponent.name} is wobbling. " +
                            "Pour it on now, or stay patient and pick " +
                            "your shots?",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onGoAllOut,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = "GO ALL OUT",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onStayPatient,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavySurface,
                                contentColor = TextPrimary
                            )
                        ) {
                            Text(
                                text = "Stay patient",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        if (finished) {
            GoldButton(
                text = "Continue",
                onClick = onRoundFinished,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

/** Compact speed label for the fight screen's one-row controls. */
private fun speedPillLabel(speed: CommentarySpeed): String = when (speed) {
    CommentarySpeed.FASTEST -> "⚡ FF"
    CommentarySpeed.FASTER -> "⚡ FR"
    CommentarySpeed.FAST -> "Fast"
    CommentarySpeed.NORMAL -> "Normal"
    CommentarySpeed.SLOW -> "Slow"
    CommentarySpeed.SLOWEST -> "Slowest"
}

/** One stamina tile: label, big percent, thin bar, stamina word. */
@Composable
private fun StaminaTile(
    label: String,
    value: Int,
    health: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(NavySurface, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = barColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$value%",
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
        LinearProgressIndicator(
            progress = { (value.coerceIn(0, 100)) / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = Color(0xFF2A2A4A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "👊 ${staminaLabel(value)}",
            color = barColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        // v2 stamina status words: a man at 30 health or less is
        // STUNNED; a man under 40 stamina is TIRING.
        val status = when {
            health <= 30 -> "💫 STUNNED" to Color(0xFFFF5252)
            value < 40 -> "😮 TIRING" to Color(0xFFFFA726)
            else -> null
        }
        if (status != null) {
            Text(
                text = status.first,
                color = status.second,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
