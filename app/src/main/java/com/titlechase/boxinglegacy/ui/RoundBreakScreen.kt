package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.RoundPlan
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * v2.3 (item 2): the minute between rounds. The round just fought is
 * scored in plain language — who landed what, and who took the round
 * — and then the player picks the plan for the NEXT round only. One
 * tap on a plan card chooses it and moves on, the same one-tap
 * pattern as the Corner screen; "No change" fights on with no plan.
 * The engine applies the chosen plan to the player for one round
 * only, then clears it.
 */
@Composable
fun RoundBreakScreen(
    session: FightSession,
    playerName: String,
    onPlanChosen: (RoundPlan) -> Unit,
    onNoChange: () -> Unit
) {
    val result = session.lastRoundResult
    val oppName = session.opponent.name
    // The round just fought; falls back to the current round when no
    // result was recorded (defensive — never a blank header).
    val round = result?.round ?: session.currentRound

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.FIGHT.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "END OF ROUND $round",
            color = Gold,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (result == null) {
            Text(
                text = "Round over — catch your breath.",
                color = TextPrimary,
                fontSize = 14.sp
            )
        } else {
            Text(
                text = when (result.roundWinner) {
                    1 -> "You took the round"
                    -1 -> "$oppName took the round"
                    else -> "An even round"
                },
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily
            )
            Spacer(modifier = Modifier.height(12.dp))
            PunchStatRow(
                name = playerName,
                landed = result.playerLandedThisRound,
                thrown = result.playerThrownThisRound
            )
            Spacer(modifier = Modifier.height(8.dp))
            PunchStatRow(
                name = oppName,
                landed = result.oppLandedThisRound,
                thrown = result.oppThrownThisRound
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "WHAT IS THE PLAN FOR THE NEXT ROUND?",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
        Spacer(modifier = Modifier.height(12.dp))
        for (plan in RoundPlan.entries) {
            Card(
                onClick = { onPlanChosen(plan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = BorderStroke(1.dp, Gold)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = plan.displayName,
                        color = Gold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = plan.description,
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                }
            }
        }
        TextButton(
            onClick = onNoChange,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "No change — fight on",
                color = Gold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** One man's round in plain language: landed, thrown, accuracy. */
@Composable
private fun PunchStatRow(name: String, landed: Int, thrown: Int) {
    Column {
        Text(
            text = name,
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$landed landed of $thrown thrown " +
                "(${accuracyText(landed, thrown)})",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Accuracy as a whole percent; "—" when nothing was thrown. */
private fun accuracyText(landed: Int, thrown: Int): String =
    if (thrown == 0) "—" else "${landed * 100 / thrown}%"
