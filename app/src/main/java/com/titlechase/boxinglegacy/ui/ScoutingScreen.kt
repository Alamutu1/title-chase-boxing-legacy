package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.AttributeBar
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * The trainer's scouting report on the next opponent, read from the
 * fight's detail screen before fight week. Everything here is real:
 * his record, his style, his numbers, the belts on the line, the
 * date and the venue.
 *
 * The division keeps no log of any fighter's last five fights, so
 * this report never invents recent results — it says so plainly
 * instead, and leans on the record and the numbers.
 *
 * Its look is its own: a report sheet with a gold spine, diamond
 * bullets, and the trainer's name on the masthead.
 */
@Composable
fun ScoutingScreen(
    career: CareerState,
    world: WorldState,
    fight: ScheduledFight,
    opponent: Opponent,
    badBlood: Int,
    onBack: () -> Unit
) {
    val strongest = opponent.attributes.toList()
        .sortedByDescending { it.second }.take(2)
    val weakest = opponent.attributes.toList()
        .sortedBy { it.second }.take(2)
    val callingCard = opponent.attributes.highestKey()

    ScreenScaffold(
        section = SectionId.FIGHT,
        onBack = onBack,
        hint = "Read your trainer's notes on your opponent, then " +
            "build your camp around what he found."
    ) {
        SectionHeader(
            section = SectionId.FIGHT,
            title = "Trainer's Scouting Report"
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "${career.trainerName} watched the tape and wrote " +
                "this up. Read it before you step in with him.",
            color = TextSecondary,
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic
        )
        Spacer(modifier = Modifier.height(16.dp))

        // The man himself.
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Row(modifier = Modifier.padding(12.dp)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(120.dp)
                        .background(Gold, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "#${opponent.rank} ${opponent.name}",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (opponent.nickname.isNotBlank()) {
                        Text(
                            text = "\"${opponent.nickname}\"",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${flagEmoji(opponent.countryCode)} " +
                            "${opponent.country} • ${opponent.age} yrs • " +
                            "${opponent.heightCm} cm • ${opponent.weightLbs} lbs",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Record: ${opponent.recordText()} • " +
                            "${opponent.style.displayName} • " +
                            "${opponent.stance.displayName}",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Rating ${opponent.rating}",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "◆ His calling card")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = callingCardLine(callingCard),
            color = TextPrimary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "◆ What he does best")
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((key, value) in strongest) {
                AttributeBar(label = key.displayName, value = value)
                Text(
                    text = strengthLine(key),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "◆ Where he can be got at")
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((key, value) in weakest) {
                AttributeBar(label = key.displayName, value = value)
                Text(
                    text = weaknessLine(key),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "◆ How to beat him")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = scoutingPlan(opponent),
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = styleLine(opponent.style),
            color = TextPrimary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "◆ The fight itself")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = fight.dateLine(),
            color = TextPrimary,
            fontSize = 14.sp
        )
        Text(
            text = fight.countdown(career.month, career.year),
            color = Gold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        if (fight.beltsAtStake.isNotEmpty()) {
            Text(
                text = "Belts on the line: ${fight.beltsAtStake.joinToString(", ")}",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (badBlood >= 30) {
            Text(
                text = "There is real bad blood here ($badBlood). " +
                    "He will come in wild — keep your head.",
                color = Color(0xFFFF5252),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        // His recent bouts, from the living world's real fight log
        // (one entry per bout, winner first): what he actually did,
        // never guessed. Empty early in a career, before he has
        // fought on the world cards.
        val recent = world.fightLog.filter {
            it.fighterName == opponent.name ||
                it.opponentName == opponent.name
        }.take(5)
        Text(
            text = "HIS LAST ${recent.size} FIGHTS",
            color = Gold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (recent.isEmpty()) {
            Text(
                text = "No recent bouts on the world cards yet — " +
                    "judge him on his record and his numbers.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        } else {
            for (entry in recent) {
                val won = entry.fighterName == opponent.name
                val other = if (won) entry.opponentName else entry.fighterName
                val method = if (entry.method == "decision") {
                    "decision"
                } else {
                    "${entry.method} R${entry.round}"
                }
                Text(
                    text = "◆ ${if (won) "W" else "L"} vs $other — " +
                        "$method, ${shortMonth(entry.month)} ${entry.year}",
                    color = TextPrimary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

/** Short month name for the scouting report's recent-bouts lines. */
private fun shortMonth(month: Int): String = when (month) {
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

/**
 * The plan, in one line: built from the opponent's weakest
 * attribute, so it always names a real soft spot. The corner
 * advice on the strategy screen quotes this same line.
 */
fun scoutingPlan(opponent: Opponent): String {
    val weakest = opponent.attributes.toList().minByOrNull { it.second }
    val weakName = weakest?.first?.displayName ?: "defence"
    return when (weakest?.first) {
        AttributeKey.DEFENCE -> "His guard leaks. Jab through it, " +
            "then bring the right hand over the top."
        AttributeKey.CHIN -> "He does not take a clean shot well. " +
            "Touch him early and the big one will land."
        AttributeKey.STAMINA -> "He fades late. Make him work every " +
            "minute and take the fight from him in the second half."
        AttributeKey.SPEED -> "He is slow to the punch. Beat him " +
            "there and never let him plant his feet."
        AttributeKey.POWER -> "He does not carry real power. Walk " +
            "him down — you can take what he throws."
        AttributeKey.HEART -> "He quits when it gets hard. Drag him " +
            "into deep water and keep him there."
        AttributeKey.RECOVERY -> "He does not recover well between " +
            "rounds. Hurt him late in a round and jump on him early " +
            "in the next."
        AttributeKey.DURABILITY -> "He wears down over a fight. Stay " +
            "on him and let the body work add up."
        else -> "His $weakName is the soft spot. Stay patient, " +
            "stick to the plan, and make him earn every inch."
    }
}

/** One line on what his single best attribute means in the ring. */
private fun callingCardLine(key: AttributeKey): String = when (key) {
    AttributeKey.POWER -> "A heavy hitter — his power is the first " +
        "thing you feel."
    AttributeKey.KILLER_INSTINCT -> "A finisher — hurt him and he " +
        "smells it straight away."
    AttributeKey.SPEED -> "Lightning hands — too quick to see coming."
    AttributeKey.ACCURACY -> "A sharpshooter — lands clean and " +
        "wastes nothing."
    AttributeKey.COUNTERPUNCHING -> "A trap-setter — makes you pay " +
        "for every miss."
    AttributeKey.STAMINA -> "An engine — still throwing in the " +
        "last round."
    AttributeKey.DEFENCE -> "A hard target — tough to hit clean."
    AttributeKey.CHIN -> "A granite chin — takes a big shot and " +
        "keeps walking forward."
    AttributeKey.DURABILITY -> "A tough hide — wears punishment " +
        "without slowing down."
    AttributeKey.RECOVERY -> "A quick healer — shakes off a bad " +
        "round between bells."
    AttributeKey.HEART -> "A big heart — refuses to quit, however " +
        "hard it gets."
    AttributeKey.CLINCH -> "A spoiler — ties you up and kills " +
        "your rhythm."
}

/** What one of his best attributes means for you. */
private fun strengthLine(key: AttributeKey): String = when (key) {
    AttributeKey.POWER -> "Hits hard enough to end a night with " +
        "one shot. Respect it."
    AttributeKey.KILLER_INSTINCT -> "Finishes hurt men. Do not let " +
        "him see you wobble."
    AttributeKey.SPEED -> "Hands too quick to see coming. Keep " +
        "your guard tight."
    AttributeKey.ACCURACY -> "Lands clean, wastes nothing. Every " +
        "punch he throws has a purpose."
    AttributeKey.COUNTERPUNCHING -> "Makes you pay for every miss. " +
        "Do not throw wild."
    AttributeKey.STAMINA -> "Still throwing in the last round. " +
        "He will not fade on his own."
    AttributeKey.DEFENCE -> "Hard to hit clean. Set traps instead " +
        "of chasing him."
    AttributeKey.CHIN -> "Takes a big shot and keeps walking " +
        "forward. One punch will not do it."
    AttributeKey.DURABILITY -> "Wears punishment without slowing " +
        "down. The body work has to add up."
    AttributeKey.RECOVERY -> "Shakes off a bad round between " +
        "bells. Hurt him late in the round."
    AttributeKey.HEART -> "Refuses to quit, however hard it gets. " +
        "Expect twelve hard rounds."
    AttributeKey.CLINCH -> "Ties you up and kills your rhythm. " +
        "Work free fast."
}

/** What one of his worst attributes means for you. */
private fun weaknessLine(key: AttributeKey): String = when (key) {
    AttributeKey.POWER -> "Does not carry real power — you can " +
        "walk through what he throws."
    AttributeKey.KILLER_INSTINCT -> "Lets hurt men off the hook. " +
        "He will not finish you."
    AttributeKey.SPEED -> "Slow to the punch — beat him there " +
        "every time."
    AttributeKey.ACCURACY -> "Throws plenty, lands little. Make " +
        "him miss and make him pay."
    AttributeKey.COUNTERPUNCHING -> "Does not punish mistakes — you " +
        "can take chances."
    AttributeKey.STAMINA -> "Fades late — make him work and take " +
        "over in the second half."
    AttributeKey.DEFENCE -> "His guard leaks — the jab goes " +
        "straight through it."
    AttributeKey.CHIN -> "Does not take a clean shot well — " +
        "touch him early."
    AttributeKey.DURABILITY -> "Wears down over a fight — the " +
        "body work adds up."
    AttributeKey.RECOVERY -> "Does not recover well between " +
        "rounds — hurt him late, jump on him early."
    AttributeKey.HEART -> "Quits when it gets hard — drag him " +
        "into deep water."
    AttributeKey.CLINCH -> "Cannot hold you when you get inside " +
        "— stay on his chest."
}

/** How he fights, in one line, from his style. */
private fun styleLine(style: Style): String = when (style) {
    Style.SLUGGER -> "He comes straight at you, head down, " +
        "swinging. Meet him with the jab and make him pay for " +
        "every step forward."
    Style.OUT_BOXER -> "He wants the whole ring to himself. Cut " +
        "it off, corner him, and drag him into a fight."
    Style.COUNTER_PUNCHER -> "He waits for your mistakes. Feint, " +
        "do not reach, and make him lead for once."
    Style.BOXER_PUNCHER -> "He can do a bit of everything. Stay " +
        "patient and take what he gives you."
}
