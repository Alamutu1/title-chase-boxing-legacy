package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Rivalries (own layout and wording): a gold-outlined challenge
 * button, the count of grudges closed, and a card per rival with
 * your series record, the last fight result and a heat bar.
 *
 * Rivalries never expire — heat only moves, and it falls when a fight
 * settles it. Fights fought against a rival are tracked, so rematches
 * and trilogies show up here. The series record and the last result
 * are read from the player's real fight history (BOXREC), never
 * invented.
 * The Back button is fixed at the bottom, outside the scroll area.
 */
@Composable
fun RivalriesScreen(
    career: CareerState,
    world: WorldState,
    onCallOut: () -> Unit,
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val settled = career.rivalries.count { it.fights > 0 && it.badBlood == 0 }

    ScreenScaffold(
        section = SectionId.FIGHT,
        onBack = onBack,
        hint = "Call out a champion once a month, or settle an old " +
            "score with a rival you already know."
    ) {
        SectionHeader(section = SectionId.FIGHT, title = "Rivalries")

        Spacer(modifier = Modifier.height(16.dp))

        // The big call-out button: gold outline on navy, not a red
        // block — straight to Arrange Fight, where the champion is
        // picked (rank-gated there). One challenge a month: the
        // button greys out with the reason once it is used.
        val calledOutThisMonth = career.lastCallOutMonthKey ==
            career.year * 12 + career.month
        Button(
            onClick = onCallOut,
            enabled = !calledOutThisMonth,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(2.dp, Gold, RoundedCornerShape(12.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavySurface,
                contentColor = Gold
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "👑 CHALLENGE A CHAMPION",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "One challenge a month. Bad blood fattens the " +
                "purse — finish it under the lights.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        if (calledOutThisMonth) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "You already called someone out this month — " +
                    "one challenge a month. Next month, pick your man.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        if (career.rank > 10) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "The champion only answers fighters in the top 10 — " +
                    "you are #${career.rank}. Climb first.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "🏁 Grudges closed: $settled",
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Rivalries last your whole career unless settled in " +
                "the ring — and they can reignite as a rematch or a " +
                "trilogy. Bad Blood falls after a fight, but the " +
                "rivalry never disappears.",
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (career.rivalries.isEmpty()) {
            Text(
                text = "No rivals yet. Win fights, talk trash, and " +
                    "someone will hate you soon enough.",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }
        for (rivalry in career.rivalries.sortedByDescending { it.badBlood }) {
            RivalCard(
                rivalry = rivalry,
                career = career,
                world = world,
                onOpenFighter = onOpenFighter
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RivalCard(
    rivalry: Rivalry,
    career: CareerState,
    world: WorldState,
    onOpenFighter: (String) -> Unit = {}
) {
    val roster = world.fighters.find { it.name == rivalry.opponentName }
    val rosterRank = world.fighters.indexOfFirst {
        it.name == rivalry.opponentName
    } + 1
    val history = career.fightHistory.filter {
        it.opponentName == rivalry.opponentName
    }
    val wins = history.count { it.result == "W" }
    val losses = history.count { it.result == "L" }
    val last = history.lastOrNull()
    val isSettled = rivalry.fights > 0 && rivalry.badBlood == 0
    val record = if (roster != null) {
        val draws = if (roster.draws > 0) "-${roster.draws}" else ""
        "#$rosterRank · ${roster.wins}-${roster.losses}$draws " +
            "(${roster.kos} KO)"
    } else {
        null
    }

    SectionCard(
        section = SectionId.FIGHT,
        modifier = Modifier.clickable { onOpenFighter(rivalry.opponentName) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (roster != null) {
                        Text(
                            text = flagEmoji(roster.countryCode),
                            fontSize = 16.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                    Text(
                        text = rivalry.opponentName,
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (record != null) {
                    Text(
                        text = record,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
            // v2 challenges: this rival has a challenge waiting — the
            // card says so. No signature change: the card already
            // reads career.challenges.
            val hasChallenge = career.challenges.any {
                it.challengerName == rivalry.opponentName
            }
            if (hasChallenge) {
                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFFFF5252),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⚔️ CHALLENGED YOU",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (isSettled) {
                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFF2E7D32),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "🏁 SETTLED",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "YOUR SERIES: $wins - $losses",
                color = Color(0xFFFF5252),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (last != null) {
                Spacer(modifier = Modifier.height(4.dp))
                val outcome = when (last.result) {
                    "W" -> "WIN"
                    "L" -> "LOSS"
                    else -> "DRAW"
                }
                val outcomeColor = when (last.result) {
                    "W" -> Color(0xFF66BB6A)
                    "L" -> Color(0xFFFF5252)
                    else -> Gold
                }
                val method = if (
                    last.method == FightMethod.KO.name ||
                    last.method == FightMethod.TKO.name
                ) {
                    "${last.method} R${last.round}"
                } else {
                    last.method
                }
                Text(
                    text = "$outcome · $method · " +
                        "${monthName(last.month)} ${last.year}",
                    color = outcomeColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = when (rivalry.fights) {
                    0 -> "No fights yet — the grudge is all talk so far."
                    1 -> "One fight fought. A rematch is brewing."
                    2 -> "Two fights fought — this is a trilogy now."
                    else -> "${rivalry.fights} fights fought. A real rivalry."
                },
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "HEAT",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            if (isSettled) {
                Text(
                    text = "—",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(NavySurface, RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(rivalry.badBlood / 100f)
                            .height(6.dp)
                            .background(
                                Color(0xFFFF5252),
                                RoundedCornerShape(3.dp)
                            )
                    )
                }
                Text(
                    text = "${rivalry.badBlood}",
                    color = Color(0xFFFF5252),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (rivalry.badBlood >= 70 && !isSettled) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "This one is personal. The crowd wants to see it " +
                    "settled.",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun monthName(month: Int): String = when (month) {
    1 -> "January"
    2 -> "February"
    3 -> "March"
    4 -> "April"
    5 -> "May"
    6 -> "June"
    7 -> "July"
    8 -> "August"
    9 -> "September"
    10 -> "October"
    11 -> "November"
    else -> "December"
}
