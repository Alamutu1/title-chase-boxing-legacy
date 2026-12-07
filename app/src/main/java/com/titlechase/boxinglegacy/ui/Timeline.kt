package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FightRecord
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney

/** One node on the career timeline. */
data class TimelineNode(
    val title: String,
    val month: Int,
    val year: Int,
    val line: String,
    /** The fight this node is about, when there is one. */
    val record: FightRecord? = null
)

/**
 * Milestone 6 (v2): the player's whole career as a timeline, newest
 * first, from the real record book and the real career state. Nothing
 * is dated by guesswork: the "Champion today" node is dated at the
 * current month and labelled as the present, not a past date.
 */
fun careerTimeline(career: CareerState, world: WorldState): List<TimelineNode> {
    val nodes = mutableListOf<TimelineNode>()
    val history = career.fightHistory
    val playerName = career.fighter.name
    if (history.isEmpty()) return nodes

    fun dateOf(fight: FightRecord): Int = fight.year * 12 + fight.month

    // Debut: the first fight on the record.
    val debut = history.first()
    nodes += TimelineNode(
        title = "The debut",
        month = debut.month,
        year = debut.year,
        line = "$playerName turned professional against " +
            "${debut.opponentName}. The chase began.",
        record = debut
    )

    // First win.
    val firstWin = history.firstOrNull { it.result == "W" }
    if (firstWin != null && firstWin != debut) {
        nodes += TimelineNode(
            title = "First win",
            month = firstWin.month,
            year = firstWin.year,
            line = "The first one in the win column — ${firstWin.opponentName} " +
                "beaten by ${firstWin.method}.",
            record = firstWin
        )
    }

    // First knockout.
    val firstKo = history.firstOrNull {
        it.result == "W" && (it.method == "KO" || it.method == "TKO")
    }
    if (firstKo != null) {
        nodes += TimelineNode(
            title = "First knockout",
            month = firstKo.month,
            year = firstKo.year,
            line = "${firstKo.opponentName} stopped in round " +
                "${firstKo.round}. The power announced itself.",
            record = firstKo
        )
    }

    // First loss.
    val firstLoss = history.firstOrNull { it.result == "L" }
    if (firstLoss != null) {
        nodes += TimelineNode(
            title = "First loss",
            month = firstLoss.month,
            year = firstLoss.year,
            line = "${firstLoss.opponentName} handed ${playerName} " +
                "his first defeat. Every champion has one.",
            record = firstLoss
        )
    }

    // Comeback win: the first win after a loss.
    val lossIndex = history.indexOfFirst { it.result == "L" }
    if (lossIndex >= 0) {
        val comeback = history.drop(lossIndex + 1)
            .firstOrNull { it.result == "W" }
        if (comeback != null) {
            nodes += TimelineNode(
                title = "The comeback",
                month = comeback.month,
                year = comeback.year,
                line = "After the loss, ${playerName} came straight " +
                    "back and beat ${comeback.opponentName}.",
                record = comeback
            )
        }
    }

    // Tenth win.
    val wins = history.filter { it.result == "W" }
    if (wins.size >= 10) {
        val tenth = wins[9]
        nodes += TimelineNode(
            title = "Tenth win",
            month = tenth.month,
            year = tenth.year,
            line = "Ten professional wins. ${playerName} is no " +
                "longer a prospect — he is a contender.",
            record = tenth
        )
    }

    // Rivalries settled: one node per grudge closed, dated at the
    // latest fight against that opponent.
    for (rivalry in career.rivalries) {
        if (rivalry.fights > 0 && rivalry.badBlood == 0) {
            val latest = history
                .filter { it.opponentName == rivalry.opponentName }
                .maxByOrNull { dateOf(it) }
            if (latest != null) {
                nodes += TimelineNode(
                    title = "Rivalry settled: ${rivalry.opponentName}",
                    month = latest.month,
                    year = latest.year,
                    line = "The bad blood with ${rivalry.opponentName} " +
                        "is over — settled in the ring.",
                    record = latest
                )
            }
        }
    }

    // Champion today: the present, not a past date.
    if (career.competitions.beltsHeld.isNotEmpty()) {
        nodes += TimelineNode(
            title = "Champion today",
            month = career.month,
            year = career.year,
            line = "Holding " +
                career.competitions.beltsHeld.joinToString(", ") {
                    it.displayName
                } + " with ${career.competitions.titleDefences} title " +
                "defence" +
                (if (career.competitions.titleDefences == 1) "" else "s") +
                ". The crown is his right now.",
            record = null
        )
    }

    // Undefeated run of five or more, right now.
    if (career.winStreak >= 5) {
        nodes += TimelineNode(
            title = "Undefeated run",
            month = career.month,
            year = career.year,
            line = "${career.winStreak} straight wins and counting. " +
                "Nobody in the division has an answer yet.",
            record = null
        )
    }

    return nodes.sortedByDescending { it.year * 12 + it.month }
}

/**
 * The timeline screen: a gold spine down the left, a node for every
 * milestone, cards alternating their indent. Tapping a node that has
 * a fight opens that fight's result inline.
 */
@Composable
fun TimelineScreen(
    career: CareerState,
    world: WorldState,
    onBack: () -> Unit
) {
    val nodes = careerTimeline(career, world)
    var expandedIndex by remember { mutableStateOf<Int?>(null) }

    ScreenScaffold(
        section = SectionId.TIMELINE,
        onBack = onBack,
        hint = "Scroll your story from the start, and tap a fight " +
            "node to see how it ended."
    ) {
        SectionHeader(section = SectionId.TIMELINE, title = "Your Story")

        Spacer(modifier = Modifier.height(16.dp))
        if (nodes.isEmpty()) {
            Text(
                text = "Your story starts with your first fight. " +
                    "Arrange one, and the timeline begins.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
        for ((index, node) in nodes.withIndex()) {
            val expanded = expandedIndex == index
            Row(modifier = Modifier.fillMaxWidth()) {
                // The gold spine and the node circle.
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Gold, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(48.dp)
                            .background(Gold.copy(alpha = 0.5f))
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(
                            start = if (index % 2 == 0) 0.dp else 24.dp,
                            bottom = 12.dp
                        )
                ) {
                    SectionCard(section = SectionId.TIMELINE) {
                        Column(
                            modifier = if (node.record != null) {
                                Modifier.clickable {
                                    expandedIndex = if (expanded) {
                                        null
                                    } else {
                                        index
                                    }
                                }
                            } else {
                                Modifier
                            }
                        ) {
                            Text(
                                text = node.title,
                                color = Gold,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${monthName(node.month)} ${node.year}",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = node.line,
                                color = TextPrimary,
                                fontSize = 14.sp
                            )
                            if (node.record != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (expanded) {
                                        "▲ Tap to close the result"
                                    } else {
                                        "▼ Tap to see the fight result"
                                    },
                                    color = SectionId.TIMELINE.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (expanded && node.record != null) {
                        val fight = node.record
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    NavySurfaceLight,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "vs ${fight.opponentName}",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (fight.result) {
                                    "W" -> "Victory"
                                    "L" -> "Defeat"
                                    else -> "Draw"
                                } + " by ${fight.method}" +
                                    if (fight.method == "KO" ||
                                        fight.method == "TKO"
                                    ) {
                                        " R${fight.round}" +
                                            if (fight.rounds > 0) {
                                                "/${fight.rounds}"
                                            } else {
                                                ""
                                            }
                                    } else {
                                        ""
                                    },
                                color = when (fight.result) {
                                    "W" -> Color(0xFF66BB6A)
                                    "L" -> Color(0xFFFF5252)
                                    else -> Gold
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${monthName(fight.month)} ${fight.year}",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            if (fight.purse > 0) {
                                Text(
                                    text = "💰 ${compactMoney(fight.purse)}",
                                    color = Color(0xFF66BB6A),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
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
