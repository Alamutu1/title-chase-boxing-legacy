package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.FightRecord
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.ScreenHint
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.StatTile
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney
import com.titlechase.boxinglegacy.ui.theme.compactNumber

private enum class CareerTab(val label: String) {
    FIGHTS("Fights"),
    BOXREC("Boxrec"),
    RIVALS("Rivals")
}

/**
 * Career statistics (own layout and wording): the record in big
 * coloured boxes, the career stats grid, the belts held, and three
 * tabs — FIGHTS (upcoming and recent fights), BOXREC (the player's
 * full record book: every fight, with opponent, result, method,
 * date and round), RIVALS (the rivalry list). The footer is fixed
 * at the bottom with BACK, RETIRE (red) and RETIRE & NEW FIGHTER
 * (purple, starts the dynasty son).
 * Never a ScreenScaffold here: the three-button footer is custom.
 */
@Composable
fun CareerScreen(
    career: CareerState,
    world: WorldState,
    onRetire: () -> Unit,
    onRetireAndCreateNew: () -> Unit,
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit,
    onCallOffFight: (ScheduledFight) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(CareerTab.FIGHTS) }
    val fighter = career.fighter
    val record = fighter.record

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionHeader(section = SectionId.DASHBOARD, title = "Career")

            Spacer(modifier = Modifier.height(16.dp))

            ScreenHint(
                text = "Switch between the tabs to check your upcoming " +
                    "fights, your full record book, and your rivals."
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Record card: wins green, losses red, draws grey.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecordBox(
                    label = "WINS",
                    value = record.wins.toString(),
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
                RecordBox(
                    label = "LOSSES",
                    value = record.losses.toString(),
                    color = Color(0xFFC62828),
                    modifier = Modifier.weight(1f)
                )
                RecordBox(
                    label = "DRAWS",
                    value = record.draws.toString(),
                    color = Color(0xFF616161),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Your full profile: attributes, traits, earnings, last five.
            Button(
                onClick = { onOpenFighter(fighter.name) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurface,
                    contentColor = Gold
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "VIEW MY FULL PROFILE →",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Career stats grid: every number is real.
            val born = career.year - fighter.age
            val totalInches = (fighter.heightCm / 2.54).toInt()
            val heightText = "${totalInches / 12}'${totalInches % 12}\""
            val stats = listOf(
                "Knockouts" to record.kos.toString(),
                "Win Streak" to career.winStreak.toString(),
                "Titles Held" to career.competitions.beltsHeld.size.toString(),
                "Ranking" to "#${career.rank}",
                "Born" to born.toString(),
                "Height" to heightText,
                "Weight" to "${fighter.weightLbs} lbs",
                "Hometown" to fighter.hometown,
                "Net Worth" to compactMoney(career.netWorth),
                "Fans" to compactNumber(career.followers.toLong())
            )
            for (row in stats.chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for ((label, value) in row) {
                        StatTile(
                            label = label,
                            value = value,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Belts held.
            SectionCard(section = SectionId.DASHBOARD) {
                Text(
                    text = "🏆 Titles Held",
                    color = Gold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (career.competitions.beltsHeld.isEmpty()) {
                    Text(
                        text = "No belts yet — climb into the top 10 to " +
                            "challenge for one.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    for (org in career.competitions.beltsHeld) {
                        Text(
                            text = "🏆 ${org.displayName} Champion",
                            color = Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${career.competitions.titleDefences} " +
                            "successful defence(s).",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tabs: FIGHTS / BOXREC / RIVALS. The selected tab is gold.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (tab in CareerTab.entries) {
                    Button(
                        onClick = { selectedTab = tab },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedTab == tab) {
                                Gold
                            } else {
                                NavySurface
                            },
                            contentColor = if (selectedTab == tab) {
                                Color.Black
                            } else {
                                TextPrimary
                            }
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                CareerTab.FIGHTS -> {
                    // v2 scheduling: the booked fights, earliest
                    // first, each with its date, venue and countdown.
                    // A fight is never today — it is always ahead.
                    Text(
                        text = "📅 SCHEDULED FIGHTS",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val booked = career.scheduledFights
                        .sortedBy { it.monthKey() }
                    if (booked.isEmpty()) {
                        Text(
                            text = "No fight scheduled — arrange one from " +
                                "the dashboard.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    } else {
                        for (fight in booked) {
                            val isWeek = fight.monthKey() <=
                                career.year * 12 + career.month
                            Text(
                                text = "vs ${fight.opponentName} " +
                                    "(${fight.opponentRecord})",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    onOpenFighter(fight.opponentName)
                                }
                            )
                            Text(
                                text = fight.dateLine() + " · " +
                                    fight.countdown(
                                        career.month, career.year
                                    ) +
                                    if (fight.beltsAtStake.isNotEmpty()) {
                                        " · 🏆 " +
                                            fight.beltsAtStake.joinToString(", ")
                                    } else {
                                        ""
                                    } +
                                    if (fight.tournamentTag != null) {
                                        " · 🏆 TOURNAMENT BOUT"
                                    } else {
                                        ""
                                    },
                                color = if (isWeek) Gold else TextSecondary,
                                fontSize = 13.sp
                            )
                            // v2: call a booked fight off. Fight week
                            // is fought, not called off — the
                            // weigh-in handles that. Calling off a
                            // tournament bout forfeits the competition.
                            if (!isWeek) {
                                OutlinedButton(
                                    onClick = { onCallOffFight(fight) }
                                ) {
                                    Text(
                                        text = "Call off",
                                        fontSize = 13.sp,
                                        color = Color(0xFFFF5252)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🕐 RECENT FIGHTS",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val recent = career.fightHistory.takeLast(5).reversed()
                    if (recent.isEmpty()) {
                        Text(
                            text = "No fights yet — arrange your first " +
                                "fight from the dashboard.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    } else {
                        for (fight in recent) {
                            FightHistoryRow(fight = fight, onOpenFighter = onOpenFighter)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
                CareerTab.BOXREC -> {
                    // The record book: every fight, newest first.
                    Text(
                        text = "📖 BOXREC — ${fighter.name}",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your full boxing record: every fight, " +
                            "with opponent, result, method, date and round.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (career.fightHistory.isEmpty()) {
                        Text(
                            text = "No fights on record yet. Your record " +
                                "book fills up as you fight — wins, " +
                                "losses, knockouts, all of it.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    } else {
                        for (fight in career.fightHistory.reversed()) {
                            FightHistoryRow(fight = fight, onOpenFighter = onOpenFighter)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    val nicknamePart = if (fighter.nickname.isNotBlank()) {
                        " \"${fighter.nickname}\""
                    } else {
                        ""
                    }
                    val bio = "${fighter.name}$nicknamePart is a " +
                        "${fighter.age}-year-old " +
                        "${fighter.style.displayName} from " +
                        "${fighter.country}, fighting out of " +
                        "${fighter.hometown} in the " +
                        "${fighter.division.displayName} division. " +
                        "A ${fighter.stance.displayName} with a " +
                        "${fighter.origin.displayName} background, he is " +
                        "rated a ${fighter.talentLabel} and holds a " +
                        "professional record of " +
                        "${fighter.record.display()}. He trains under " +
                        "${career.trainerName} and is managed by " +
                        "${career.managerName}."
                    Text(text = bio, color = TextPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    InfoRow(label = "Born", value = "c. $born")
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow(label = "Height", value = heightText)
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow(label = "Weight", value = "${fighter.weightLbs} lbs")
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow(label = "Hometown", value = fighter.hometown)
                }
                CareerTab.RIVALS -> {
                    if (career.rivalries.isEmpty()) {
                        Text(
                            text = "No rivalries yet — win fights, talk " +
                                "trash, and someone will hate you soon " +
                                "enough.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    } else {
                        for (rivalry in career.rivalries
                            .sortedByDescending { it.badBlood }
                        ) {
                            val roster = world.fighters.find {
                                it.name == rivalry.opponentName
                            }
                            val rosterRank = world.fighters.indexOfFirst {
                                it.name == rivalry.opponentName
                            } + 1
                            SectionCard(
                                section = SectionId.DASHBOARD,
                                modifier = Modifier.clickable {
                                    onOpenFighter(rivalry.opponentName)
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (roster != null) {
                                        Text(
                                            text = flagEmoji(roster.countryCode),
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rivalry.opponentName,
                                            color = TextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (roster != null) {
                                            Text(
                                                text = "#$rosterRank · " +
                                                    "${roster.wins}-${roster.losses} " +
                                                    "(${roster.kos})",
                                                color = TextSecondary,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                    Text(
                                        text = "🔥 ${rivalry.badBlood}",
                                        color = Color(0xFFFF5252),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${rivalry.fights} fight(s) · " +
                                        if (rivalry.fights > 0 &&
                                            rivalry.badBlood == 0
                                        ) {
                                            "Settled 🏁"
                                        } else {
                                            "Settle it in the ring."
                                        },
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            if (career.retired) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Retired. Your story continues in the Dynasty " +
                        "screen — as a trainer or a promoter, or through " +
                        "your son.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        // Fixed footer: BACK + RETIRE + RETIRE & CREATE NEW FIGHTER.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBackground)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "← BACK",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            if (!career.retired) {
                Button(
                    onClick = onRetire,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "RETIRE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Button(
                    onClick = onRetireAndCreateNew,
                    modifier = Modifier.weight(1.4f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "RETIRE & NEW FIGHTER",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color, RoundedCornerShape(12.dp))
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 28.sp,
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FightHistoryRow(
    fight: FightRecord,
    onOpenFighter: (String) -> Unit = {}
) {
    val resultColor = when (fight.result) {
        "W" -> Color(0xFF66BB6A)
        "L" -> Color(0xFFFF5252)
        else -> Gold
    }
    val method = if (
        fight.method == FightMethod.KO.name ||
        fight.method == FightMethod.TKO.name
    ) {
        "${fight.method} R${fight.round}" +
            if (fight.rounds > 0) "/${fight.rounds}" else ""
    } else {
        fight.method
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fight.opponentName,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    onOpenFighter(fight.opponentName)
                }
            )
            Text(
                text = "$method · ${monthName(fight.month)} ${fight.year}",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Text(
            text = fight.result,
            color = resultColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 14.sp)
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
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
