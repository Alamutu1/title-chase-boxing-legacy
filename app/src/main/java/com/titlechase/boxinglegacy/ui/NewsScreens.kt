package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney

/**
 * Personal news (own layout and wording): the fighter's header card,
 * a where-you-stand report written from the real career state,
 * rankings, next fight, word from your corner, the top rivalry, this
 * month's real life events, the last fight from the record book,
 * finances, what the press says, reputation, the count of grudges
 * closed, and condition. Every line is computed from real state —
 * nothing is invented. The Back button is fixed at the bottom,
 * outside the scroll area.
 */
@Composable
fun PersonalNewsScreen(
    career: CareerState,
    world: WorldState,
    upcomingOpponent: String? = null,
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val fighter = career.fighter
    val trainer = career.trainer
    val monthKey = career.year * 12 + career.month

    ScreenScaffold(
        section = SectionId.NEWS,
        onBack = onBack,
        hint = "Read your own headlines, then tap any fighter's name " +
            "to open their profile."
    ) {
        SectionHeader(section = SectionId.NEWS, title = "Personal News")

        Spacer(modifier = Modifier.height(16.dp))

        // Fighter header card: who you are, where you stand.
        SectionCard(section = SectionId.NEWS) {
            val headline = if (fighter.nickname.isNotBlank()) {
                "\"${fighter.nickname}\" ${fighter.name}"
            } else {
                fighter.name
            }
            Text(
                text = headline,
                color = Gold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = fighter.record.display(),
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "World #${career.rank} · " +
                    "${fighter.age} years old · from ${fighter.hometown}",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "📊 WHERE YOU STAND",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = statusReportText(career),
                color = TextPrimary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "📈 RANKINGS",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You sit at #${career.rank} in the world",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (career.competitions.beltsHeld.isNotEmpty()) {
                for (org in career.competitions.beltsHeld) {
                    Text(
                        text = "🏆 ${org.displayName} Champion",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "No title fights yet — climb into the top 10 " +
                        "to challenge for a belt.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "🥊 NEXT FIGHT",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (upcomingOpponent != null) {
                Text(
                    text = "vs $upcomingOpponent — the fight is booked. " +
                        "Head to Fight Night when you are ready.",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "Nothing booked yet. When you want a " +
                        "fight, open Arrange Fight and pick your man.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "🎓 WORD FROM YOUR CORNER",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (trainer != null) {
                    "${trainer.name} ★ · ${trainer.tier.displayName} trainer"
                } else {
                    "${career.trainerName} · No trainer hired"
                },
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"${trainer?.quote ?: "Keep your hands up, work " +
                    "the jab, and let the rest come. The fundamentals " +
                    "win fights."}\"",
                color = TextPrimary,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic
            )
            // Milestone 6 (v2): the trainer journey. The bond only
            // grows — he never won the belt himself, and the player's
            // career is his second chance. When the career ends in
            // the Hall of Fame, he is inducted with the player.
            if (trainer != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (career.retired && career.hallOfFame) {
                        "Inducted together — ${trainer.name} finally " +
                            "gets his Hall of Fame night too."
                    } else {
                        trainerBondLine(career.trainerBond)
                    },
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Top rivalry: the hottest grudge, with its settled badge.
        val topRival = career.rivalries
            .maxByOrNull { it.badBlood }
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "🔥 RIVALRIES",
                color = Color(0xFFFF5252),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (topRival == null) {
                Text(
                    text = "No rivals yet. Win fights, talk trash, and " +
                        "someone will hate you soon enough.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            } else {
                val roster = world.fighters.find {
                    it.name == topRival.opponentName
                }
                val rosterRank = world.fighters.indexOfFirst {
                    it.name == topRival.opponentName
                } + 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (roster != null) {
                                Text(
                                    text = flagEmoji(roster.countryCode),
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                            }
                            Text(
                                text = topRival.opponentName,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    onOpenFighter(topRival.opponentName)
                                }
                            )
                        }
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
                    if (topRival.fights > 0 && topRival.badBlood == 0) {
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
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // This month: only events that really happened this month.
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "📰 THIS MONTH — " +
                    "${monthName(career.month)} ${career.year}",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            val monthFights = career.fightHistory.filter {
                it.month == career.month && it.year == career.year
            }
            var anyEvent = false
            for (fight in monthFights) {
                anyEvent = true
                val won = fight.result == "W"
                MonthEvent(
                    barColor = if (won) Color(0xFF66BB6A)
                    else Color(0xFFFF5252),
                    title = "🥊 Fight night",
                    body = "You fought ${fight.opponentName} — " +
                        "${if (won) "won" else if (fight.result == "L") "lost" else "drew"} " +
                        "by ${fight.method}."
                )
            }
            if (career.campDoneThisMonth) {
                anyEvent = true
                MonthEvent(
                    barColor = Color(0xFF4FC3F7),
                    title = "🏋️ Training camp",
                    body = "You ran a training camp this month and " +
                        "sharpened up for the next fight."
                )
            }
            if (career.familyMonthKey == monthKey) {
                anyEvent = true
                MonthEvent(
                    barColor = Color(0xFF4FC3F7),
                    title = "❤️ Family time",
                    body = "You spent time with family this month — " +
                        "it matters more than the money."
                )
            }
            for (friend in career.friends) {
                if (friend.lastHangoutKey == monthKey) {
                    anyEvent = true
                    MonthEvent(
                        barColor = Color(0xFF4FC3F7),
                        title = "🤝 Time with ${friend.name}",
                        body = "You spent time with ${friend.name} " +
                            "(${friend.role}) this month."
                    )
                }
            }
            if (!anyEvent) {
                MonthEvent(
                    barColor = TextSecondary,
                    title = "A quiet month",
                    body = "A quiet month outside the ring — training, " +
                        "rest, and the road ahead."
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Last fight, from the record book.
        val lastFight = career.fightHistory.lastOrNull()
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "📋 LAST FIGHT",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (lastFight == null) {
                Text(
                    text = "No fight on record yet — your next fight " +
                        "will show here.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            } else {
                val roster = world.fighters.find {
                    it.name == lastFight.opponentName
                }
                val oppRecord = if (roster != null) {
                    "(${roster.wins}-${roster.losses} (${roster.kos}))"
                } else {
                    ""
                }
                val outcome = when (lastFight.result) {
                    "W" -> "VICTORY"
                    "L" -> "DEFEAT"
                    else -> "DRAW"
                }
                val outcomeColor = when (lastFight.result) {
                    "W" -> Color(0xFF66BB6A)
                    "L" -> Color(0xFFFF5252)
                    else -> Gold
                }
                Text(
                    text = outcome,
                    color = outcomeColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "vs ${lastFight.opponentName} $oppRecord",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable {
                        onOpenFighter(lastFight.opponentName)
                    }
                )
                val method = if (
                    lastFight.method == FightMethod.KO.name ||
                    lastFight.method == FightMethod.TKO.name
                ) {
                    "${lastFight.method} R${lastFight.round}" +
                        if (lastFight.rounds > 0) "/${lastFight.rounds}" else ""
                } else {
                    lastFight.method
                }
                Text(
                    text = "$method — " +
                        "${monthName(lastFight.month)} ${lastFight.year}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                if (lastFight.purse > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💰 ${compactMoney(lastFight.purse)}",
                        color = Color(0xFF66BB6A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "💰 FINANCES",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = compactMoney(career.netWorth),
                color = Color(0xFF66BB6A),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Net Worth · Cash ${compactMoney(career.cash)}",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // What the press says: the press view of this career,
        // written from the real form — wins, knockouts, defeats.
        val (pressHeadline, pressBody) = pressBox(career)
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "🥊 WHAT THE PRESS SAYS",
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = pressHeadline,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = pressBody,
                color = TextPrimary,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "📺 The Ringside Press",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reputation: computed from real choices — controversial
        // sponsors and hot rivalries pull toward villain, charity
        // work and family pull toward hero.
        val repScore = reputationScore(career)
        val repLabel = reputationLabel(repScore)
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "😈 REPUTATION",
                color = Color(0xFFFF5252),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = repLabel,
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF5252),
                                Color(0xFFFFD54F),
                                Color(0xFF66BB6A)
                            )
                        ),
                        RoundedCornerShape(5.dp)
                    )
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.weight(repScore.toFloat()))
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(10.dp)
                            .background(Color.White, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.weight((100 - repScore).toFloat()))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "😈 Booed", color = TextSecondary, fontSize = 12.sp)
                Text(text = "😇 Cheered", color = TextSecondary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grudges closed: the red count card.
        val settled = career.rivalries.count {
            it.fights > 0 && it.badBlood == 0
        }
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "🔥 RIVALRIES",
                color = Color(0xFFFF5252),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$settled 🏁",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Grudges closed",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Condition: the energy bar.
        SectionCard(section = SectionId.NEWS) {
            Text(
                text = "⚡ CONDITION",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(NavySurface, RoundedCornerShape(6.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(career.condition / 100f)
                        .height(12.dp)
                        .background(
                            Color(0xFF4CAF50),
                            RoundedCornerShape(6.dp)
                        )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${career.condition}% in the tank — " +
                    when {
                        career.condition >= 80 -> "Good to go"
                        career.condition >= 50 -> "Half full"
                        else -> "Running on fumes"
                    },
                color = Color(0xFF66BB6A),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** One "this month" event: a coloured bar on the left, text right. */
@Composable
private fun MonthEvent(barColor: Color, title: String, body: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(48.dp)
                .background(barColor, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = body,
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
}

/** What the press says, written from the player's real form. */
private fun pressBox(career: CareerState): Pair<String, String> {
    val record = career.fighter.record
    return when {
        record.wins == 0 && record.losses == 0 -> Pair(
            "WHO IS THIS KID?",
            "Nobody knew the name a few months ago. Now the gyms " +
                "are talking and the press wants its first look. The " +
                "debut will tell them everything."
        )
        career.consecutiveLosses >= 2 -> Pair(
            "WHAT NEXT?",
            "Two defeats in a row, and the press wants to know if " +
                "the dream is still alive. The next fight is not " +
                "just a fight — it is an answer."
        )
        record.wins >= 3 && record.kos * 2 >= record.wins -> Pair(
            "THE KNOCKOUT KING?",
            "The press cannot stop talking about the power. Every " +
                "opponent knows the danger now — and every fan " +
                "wants to see the next one end early."
        )
        career.winStreak >= 5 -> Pair(
            "TOO CAREFUL?",
            "Five straight wins, and the crowd is starting to yawn. " +
                "The jab is sharp, the defence is tight, and the " +
                "nights are starting to blur together. The wins keep " +
                "coming — but the fans want a fire, not a maths lesson."
        )
        else -> Pair(
            "THE RISE CONTINUES",
            "The press is watching the climb. Every win moves the " +
                "name up the rankings, and every ranking move " +
                "brings a bigger room, a bigger purse, and a bigger " +
                "target on your back."
        )
    }
}

/** Reputation 0 (villain) to 100 (hero), from real choices. */
private fun reputationScore(career: CareerState): Int {
    var score = 50
    if (career.sponsors.any { it.name == "Youth Boxing Charity" }) {
        score += 10
    }
    score -= career.sponsors.count { it.goodwill < 0 } * 10
    val topBlood = career.rivalries.maxOfOrNull { it.badBlood } ?: 0
    score -= topBlood / 10
    if (career.familySent > 0) score += 5
    if (career.winStreak >= 5) score += 5
    // Milestone 6 (v2): goodwill built on the social feed moves
    // reputation too, up to 10 points either way.
    score += (career.socialGoodwill / 10).coerceIn(-10, 10)
    return score.coerceIn(0, 100)
}

private fun reputationLabel(score: Int): String = when {
    score < 30 -> "Crowd Enemy"
    score < 45 -> "The Heel"
    score <= 55 -> "The Contender"
    score < 70 -> "Crowd Favourite"
    else -> "The People's Champion"
}

/**
 * Milestone 6 (v2): the trainer journey in one line — the bond only
 * grows, and the longer the partnership, the sharper the corner.
 */
private fun trainerBondLine(bond: Int): String = when {
    bond < 25 -> "He never won the belt himself. Your hands are " +
        "his second chance."
    bond < 50 -> "He is learning your style — every camp, the " +
        "advice gets sharper."
    bond < 75 -> "He reads you like a book now. The corner is " +
        "your edge."
    else -> "He has waited his whole life for a fighter like you. " +
        "Finish the story together."
}

/** The where-you-stand report, written from the real career state. */
private fun statusReportText(career: CareerState): String {
    val fighter = career.fighter
    val record = fighter.record
    if (record.wins == 0 && record.losses == 0 && record.draws == 0) {
        return "${fighter.name} is still waiting on a professional " +
            "debut, but the work in the gym is already turning heads. " +
            "Rated a ${fighter.talentLabel}, the young " +
            "${fighter.division.displayName} has spent the early weeks " +
            "in the gym under ${career.trainerName}, putting in the " +
            "rounds nobody sees. There is no record to judge yet, only " +
            "the promise of one — and the camp is in no rush to cash " +
            "it in early."
    }
    val opening = if (career.winStreak >= 2) {
        "${career.winStreak} straight wins, and the division is " +
            "starting to notice. "
    } else {
        "The climb through the rankings goes on. "
    }
    val stage = when {
        career.competitions.beltsHeld.isNotEmpty() ->
            "a champion now, and every contender in the division is " +
                "calling your name. Defend what you hold. "
        career.rank <= 10 ->
            "on the edge of a title shot. One more big win and the " +
                "champions will have to answer. "
        career.rank <= 100 ->
            "climbing fast through the rankings. The top 10 is in sight. "
        else ->
            "still finding your feet in the pro ranks, but the habit " +
                "of winning is already there. "
    }
    return opening + "You sit at #${career.rank} now, $stage" +
        "Keep stacking wins and the rankings will sort themselves out."
}

/**
 * Boxing news: the monthly newspaper. The newest month leads with
 * its own title ("The Fight Paper — Apr 1962"), and every article is a
 * real report from the division's simulated bouts that month — who
 * won, how, and in which round. Older months follow below. The
 * AWARDS button opens The Year in Boxing. Fixed Back button.
 */
@Composable
fun BoxingNewsScreen(
    world: WorldState,
    playerName: String? = null,
    onAwards: () -> Unit,
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit
) {
    ScreenScaffold(
        section = SectionId.NEWS,
        onBack = onBack,
        hint = "Read the month's fight reports, newest first, and tap " +
            "AWARDS to see the year's winners."
    ) {
        val groups = world.news
            .sortedWith(
                compareByDescending<NewsItem> { it.year }
                    .thenByDescending { it.month }
            )
            .groupBy { it.year * 100 + it.month }
            .entries
            .sortedByDescending { it.key }
        val newest = groups.firstOrNull()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📰 The Fight Paper" + if (newest != null) {
                    " — ${shortMonthName(newest.value.first().month)} " +
                        "${newest.value.first().year}"
                } else {
                    ""
                },
                color = Gold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onAwards,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Gold
                )
            ) {
                Text(
                    text = "🏆 AWARDS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (groups.isEmpty()) {
            Text(
                text = "No news yet.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
        for ((_, items) in groups) {
            val first = items.first()
            Text(
                text = "📰 ${monthName(first.month)} ${first.year}",
                color = Gold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            for (item in items) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavySurface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = when (item.kind) {
                                NewsKind.TITLE -> "🛡️ ${shortMonthName(item.month)} ${item.year}"
                                NewsKind.RESULT -> "📋 ${shortMonthName(item.month)} ${item.year}"
                                NewsKind.MONEY -> "💰 ${shortMonthName(item.month)} ${item.year}"
                                else -> "📰 ${shortMonthName(item.month)} ${item.year}"
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.headline,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.body,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        // Name chips: every roster fighter named in
                        // the article, tap to open his profile.
                        FighterNameChips(
                            names = fightersMentioned(item, world, playerName),
                            onOpenFighter = onOpenFighter
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * The Year in Boxing: the year's winners, computed live from the
 * standings — the player included, so a great year can win one.
 * Only categories the game can actually judge are shown: Fighter of
 * the Year, Young Fighter, and KO of the Year. Fight of the Year,
 * Upset, Comeback, Olympic and Amateur awards need fight-by-fight
 * history the game does not track yet, so they stay hidden rather
 * than faked.
 */
private enum class AwardCategory(val label: String, val glyph: String) {
    FIGHTER_OF_YEAR("Fighter of the Year", "🥊"),
    YOUNG_FIGHTER("Young Fighter", "⭐"),
    KO_OF_YEAR("KO of the Year", "💥")
}

private data class AwardWinner(
    val name: String,
    val flag: String,
    val detailLine: String,
    val writeUp: String,
    val isPlayer: Boolean = false
)

@Composable
fun AwardsScreen(
    career: CareerState,
    world: WorldState,
    onBack: () -> Unit
) {
    var category by remember { mutableStateOf(AwardCategory.FIGHTER_OF_YEAR) }
    val year = world.year
    val winner = awardWinner(category, career, world, year)

    ScreenScaffold(
        section = SectionId.NEWS,
        onBack = onBack,
        hint = "Tap a category to see that year's winner, picked from " +
            "the live standings."
    ) {
        Text(
            text = "🏆 The Year in Boxing",
            color = Gold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Winners for $year, computed from the live standings.",
            color = TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Category chips: the selected one is gold.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (option in AwardCategory.entries) {
                Button(
                    onClick = { category = option },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (category == option) {
                            Gold
                        } else {
                            NavySurface
                        },
                        contentColor = if (category == option) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${option.glyph} ${option.label}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${category.glyph} ${category.label}",
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (winner == null) {
            Text(
                text = "No winner yet — the year is still young.",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            SectionCard(section = SectionId.NEWS) {
                Text(
                    text = "🏆 $year",
                    color = Gold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${winner.flag} ${winner.name}" +
                        if (winner.isPlayer) " — YOU" else "",
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = winner.detailLine,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = winner.writeUp,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

/** Picks the winner for one award category, from live standings. */
private fun awardWinner(
    category: AwardCategory,
    career: CareerState,
    world: WorldState,
    year: Int
): AwardWinner? {
    val ranked = world.fighters.withIndex().toList()
    val player = career.fighter
    val playerRank = career.rank
    val playerDetail = "${player.record.display()} · Age ${player.age} · " +
        "${player.style.displayName} · #$playerRank"
    val playerFlag = flagEmoji(player.countryCode)
    return when (category) {
        AwardCategory.FIGHTER_OF_YEAR -> {
            // The #1 rated fighter in the world — or the player, if
            // his record and rating top the division.
            val top = ranked.firstOrNull()?.value ?: return null
            val playerWins = player.record.wins
            if (playerWins >= top.wins &&
                player.record.losses <= top.losses &&
                playerWins > 0
            ) {
                AwardWinner(
                    name = player.name,
                    flag = playerFlag,
                    detailLine = playerDetail,
                    writeUp = "${player.name} owned $year. " +
                        "${player.record.display()} with " +
                        "${player.record.kos} knockouts, ranked " +
                        "#$playerRank in the world — nobody else in " +
                        "the division put a year like that together. " +
                        "The belt runs through him now.",
                    isPlayer = true
                )
            } else {
                val rank = ranked.indexOfFirst { it.value.name == top.name } + 1
                AwardWinner(
                    name = top.name,
                    flag = flagEmoji(top.countryCode),
                    detailLine = "${top.wins}-${top.losses}" +
                        (if (top.draws > 0) "-${top.draws}" else "") +
                        " (${top.kos}) · Age ${year - top.birthYear} · " +
                        "${top.style.displayName} · #$rank",
                    writeUp = "${top.name} ran the division in $year. " +
                        "${top.wins}-${top.losses} (${top.kos}) with " +
                        "${top.kos} knockouts, ranked #$rank in the " +
                        "world — the clearest pick of the year. Every " +
                        "challenger knows whose name is on the door."
                )
            }
        }
        AwardCategory.YOUNG_FIGHTER -> {
            // Youngest fighter aged 25 or under with a real record.
            val young = ranked.map { it.value }
                .filter { year - it.birthYear <= 25 && it.wins >= 5 }
                .minByOrNull { year - it.birthYear }
            val playerAge = player.age
            val playerYoung = playerAge <= 25 && player.record.wins >= 5
            if (playerYoung && (young == null ||
                    playerAge < year - young.birthYear)
            ) {
                AwardWinner(
                    name = player.name,
                    flag = playerFlag,
                    detailLine = playerDetail,
                    writeUp = "At $playerAge, ${player.name} is the " +
                        "division's next big thing. " +
                        "${player.record.display()} already, and the " +
                        "${player.style.displayName} style has every " +
                        "gym talking. Young fighter of $year — and a " +
                        "champion in the making.",
                    isPlayer = true
                )
            } else if (young != null) {
                val rank = ranked.indexOfFirst { it.value.name == young.name } + 1
                AwardWinner(
                    name = young.name,
                    flag = flagEmoji(young.countryCode),
                    detailLine = "${young.wins}-${young.losses}" +
                        (if (young.draws > 0) "-${young.draws}" else "") +
                        " (${young.kos}) · Age ${year - young.birthYear} · " +
                        "${young.style.displayName} · #$rank",
                    writeUp = "At ${year - young.birthYear}, " +
                        "${young.name} is the division's next big " +
                        "thing. ${young.wins}-${young.losses} " +
                        "(${young.kos}) already, and the " +
                        "${young.style.displayName} style has every " +
                        "gym talking. Young fighter of $year — and a " +
                        "champion in the making."
                )
            } else {
                null
            }
        }
        AwardCategory.KO_OF_YEAR -> {
            // Highest KO percentage, minimum 10 wins.
            val best = ranked.map { it.value }
                .filter { it.wins >= 10 }
                .maxByOrNull { it.kos.toDouble() / it.wins }
            val playerPct = if (player.record.wins >= 10) {
                player.record.kos.toDouble() / player.record.wins
            } else {
                -1.0
            }
            val bestPct = if (best != null) {
                best.kos.toDouble() / best.wins
            } else {
                -1.0
            }
            if (playerPct >= 0 && playerPct >= bestPct) {
                val pct = (playerPct * 100).toInt()
                AwardWinner(
                    name = player.name,
                    flag = playerFlag,
                    detailLine = playerDetail,
                    writeUp = "${player.name} stops people. $pct% of " +
                        "${player.record.wins} wins have come inside " +
                        "the distance — nobody in the division finishes " +
                        "fights like this. KO of the Year, $year.",
                    isPlayer = true
                )
            } else if (best != null) {
                val pct = (bestPct * 100).toInt()
                val rank = ranked.indexOfFirst { it.value.name == best.name } + 1
                AwardWinner(
                    name = best.name,
                    flag = flagEmoji(best.countryCode),
                    detailLine = "${best.wins}-${best.losses}" +
                        (if (best.draws > 0) "-${best.draws}" else "") +
                        " (${best.kos}) · Age ${year - best.birthYear} · " +
                        "${best.style.displayName} · #$rank",
                    writeUp = "${best.name} stops people. $pct% of " +
                        "${best.wins} wins have come inside the " +
                        "distance — nobody in the division finishes " +
                        "fights like this. KO of the Year, $year."
                )
            } else {
                null
            }
        }
    }
}

/** Roster fighters named in one news article, by full name. */
private fun fightersMentioned(
    item: NewsItem,
    world: WorldState,
    playerName: String?
): List<String> {
    val text = item.headline + " " + item.body
    val found = world.fighters
        .filter { text.contains(it.name) }
        .map { it.name }
    return if (playerName != null && text.contains(playerName) &&
        playerName !in found
    ) {
        found + playerName
    } else {
        found
    }
}

/** Tappable name chips under a news article. */
@Composable
private fun FighterNameChips(
    names: List<String>,
    onOpenFighter: (String) -> Unit
) {
    if (names.isEmpty()) return
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (name in names) {
            Box(
                modifier = Modifier
                    .clickable { onOpenFighter(name) }
                    .border(
                        1.dp,
                        Color(0xFF4FC3F7),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = name,
                    color = Color(0xFF4FC3F7),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun shortMonthName(month: Int): String = when (month) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "May"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Aug"
    9 -> "Sep"
    10 -> "Oct"
    11 -> "Nov"
    else -> "Dec"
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
