package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.sim.staminaLabel
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class FightSpeed(val label: String, val delayMs: Long) {
    FF("FF", 120L),
    FAST("Fast", 280L),
    NORMAL("Normal", 550L),
    SLOW("Slow", 1000L),
    SLOWEST("Slowest", 1800L)
}

/**
 * Live fight screen: the round's commentary plays line by line at the
 * chosen speed, with stamina bars at the bottom. When the round is over,
 * Continue hands control back to the flow (corner, next round, or result).
 */
@Composable
fun LiveFightScreen(
    session: FightSession,
    playerName: String,
    playerStyle: Style,
    onRoundFinished: () -> Unit
) {
    val lines = session.currentRoundLines
    var shownCount by remember(session.currentRound) { mutableStateOf(0) }
    var speed by remember { mutableStateOf(FightSpeed.NORMAL) }
    val finished = shownCount >= lines.size

    LaunchedEffect(shownCount, speed) {
        if (!finished) {
            delay(speed.delayMs)
            shownCount++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "ROUND ${session.currentRound} OF ${session.totalRounds}",
            color = Gold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = session.currentStrategy?.displayName ?: "",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (lines.isNotEmpty() && shownCount > 0) {
                    lines[(shownCount - 1).coerceIn(0, lines.size - 1)].time
                } else {
                    "3:00"
                },
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Speed controls.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (option in FightSpeed.entries) {
                androidx.compose.material3.Button(
                    onClick = { speed = option },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = if (speed == option) {
                            Gold
                        } else {
                            com.titlechase.boxinglegacy.ui.theme.NavySurface
                        },
                        contentColor = if (speed == option) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    )
                ) {
                    Text(text = option.label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Milestone 5: the simple 2D fight view — the picture of the fight.
        FightView2D(
            playerHealth = session.playerStamina,
            oppHealth = session.oppStamina,
            lastLine = lines.take(shownCount).lastOrNull(),
            playerName = playerName,
            oppName = session.opponent.name
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            for (index in 0 until shownCount) {
                val line = lines[index]
                val color = when (line.goodForPlayer) {
                    true -> Color(0xFF66BB6A)
                    false -> Color(0xFFFF8A65)
                    null -> TextSecondary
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
        HealthBar(
            label = "Your Stamina — ${staminaLabel(session.playerStamina)}",
            value = session.playerStamina
        )
        Spacer(modifier = Modifier.height(8.dp))
        HealthBar(
            label = "${session.opponent.name} Stamina — " +
                staminaLabel(session.oppStamina),
            value = session.oppStamina
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (finished) {
            GoldButton(
                text = "Continue",
                onClick = onRoundFinished,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
