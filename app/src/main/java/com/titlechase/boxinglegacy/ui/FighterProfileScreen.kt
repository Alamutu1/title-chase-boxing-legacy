package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightRecord
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.toOpponent
import com.titlechase.boxinglegacy.ui.theme.AttributeBarCompact
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney

private val Sky = Color(0xFF4FC3F7)

/**
 * A fighter's calling card, in our own layout: a sky-edged identity
 * card with a diamond rank badge, a record strip, a vitals grid, a
 * trait card, belt badges, the twelve attribute bars, a rivalry card
 * when one exists, and the last five bouts. Nothing is invented:
 * roster fighters have no hometown, no career earnings and no rank
 * movement in the data, so those lines are simply left out for them
 * (the player gets his real hometown, earnings and record book).
 * Roster attributes, height and weight come from
 * [RosterFighter.toOpponent], which derives them deterministically
 * from the fighter's rating and style. The Back button is fixed at
 * the bottom, outside the scroll area (ScreenScaffold).
 *
 * @param recentBouts the last bouts on record for THIS fighter,
 * newest first, as [FightRecord]s. For the player this is his own
 * record book; for a roster fighter it comes from the world fight
 * log once that exists — until then it is empty and the screen says
 * so plainly instead of inventing results.
 */
@Composable
fun FighterProfileScreen(
    career: CareerState,
    world: WorldState,
    fighterName: String,
    recentBouts: List<FightRecord> = emptyList(),
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val player = career.fighter
    val isPlayer = fighterName == player.name
    val roster = world.fighters.find { it.name == fighterName }
    val rosterRank = world.fighters.indexOfFirst { it.name == fighterName } + 1

    ScreenScaffold(
        section = SectionId.RANKINGS,
        onBack = onBack,
        hint = "Study the record, the style, and the belts here, " +
            "then tap a name to open another fighter."
    ) {
        when {
            isPlayer -> PlayerProfile(
                career = career,
                onOpenFighter = onOpenFighter
            )
            roster != null -> RosterProfile(
                career = career,
                world = world,
                rosterName = roster.name,
                rank = rosterRank,
                recentBouts = recentBouts,
                onOpenFighter = onOpenFighter
            )
            else -> {
                SectionHeader(section = SectionId.RANKINGS, title = "Fighter Profile")
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No fighter called $fighterName is in the " +
                        "division right now.",
                    color = TextPrimary,
                    fontSize = 15.sp
                )
            }
        }
    }
}

/** Everything both profiles share, resolved to plain values. */
private data class ProfileData(
    val name: String,
    val nickname: String,
    val flag: String,
    val country: String,
    val hometown: String?,
    val age: Int,
    val heightCm: Int,
    val weightLbs: Int,
    val styleName: String,
    val styleBlurb: String,
    val stanceName: String,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val kos: Int,
    val attributes: Attributes,
    /** Real traits for the player; the derived one for a roster man. */
    val traitLines: List<Pair<String, String>>,
    val belts: List<String>,
    val rank: Int,
    val isPlayer: Boolean,
    val retired: Boolean,
    val hallOfFame: Boolean,
    val recordKnown: Boolean,
    val careerEarnings: Long?
)

private fun koPercent(wins: Int, kos: Int): Int =
    if (wins > 0) kos * 100 / wins else 0

private fun heightText(heightCm: Int): String {
    val totalInches = (heightCm / 2.54).toInt()
    return "${totalInches / 12}'${totalInches % 12}\" ($heightCm cm)"
}

/**
 * The roster man's standout skill, read off his best attribute.
 * Every label and line here is written fresh for this game.
 */
private fun derivedTrait(attrs: Attributes): Pair<String, String> = when (attrs.highestKey()) {
    AttributeKey.POWER -> "Heavy Hands" to
        "Carries fight-ending power. One clean shot can turn a whole night around."
    AttributeKey.KILLER_INSTINCT -> "Cold Finisher" to
        "Smells blood and does not let go. Hurt him and the fight is as good as over."
    AttributeKey.SPEED -> "Quick Hands" to
        "Hands too fast to track. He lands two before most men throw one."
    AttributeKey.ACCURACY -> "Sharp Shooter" to
        "Picks his spots and rarely misses. Every punch has an address on it."
    AttributeKey.COUNTERPUNCHING -> "Trap Setter" to
        "Lets you come to him, then makes you pay for every step you take."
    AttributeKey.STAMINA -> "Deep Tank" to
        "Still throwing in the twelfth what he threw in the first. He does not fade."
    AttributeKey.DEFENCE -> "Hard To Hit" to
        "Slips, blocks and moves. Clean shots against him are rare and expensive."
    AttributeKey.CHIN -> "Takes A Shot" to
        "Walks through punches that would stop most men. You have to do more than hit him."
    AttributeKey.DURABILITY -> "Built To Last" to
        "Absorbs punishment round after round and keeps coming forward anyway."
    AttributeKey.RECOVERY -> "Bounces Back Fast" to
        "Shaken but never finished. Give him a minute and he is dangerous again."
    AttributeKey.HEART -> "Never Quits" to
        "Down on the cards, hurt, tired — he keeps fighting like the bell never rang."
    AttributeKey.CLINCH -> "Inside Fighter" to
        "Owns the close quarters. Ties you up, leans on you, wears you down."
}

@Composable
private fun PlayerProfile(
    career: CareerState,
    onOpenFighter: (String) -> Unit
) {
    val fighter = career.fighter
    val data = ProfileData(
        name = fighter.name,
        nickname = fighter.nickname,
        flag = flagEmoji(fighter.countryCode),
        country = fighter.country,
        hometown = fighter.hometown,
        age = fighter.age,
        heightCm = fighter.heightCm,
        weightLbs = fighter.weightLbs,
        styleName = fighter.style.displayName,
        styleBlurb = fighter.style.description,
        stanceName = fighter.stance.displayName,
        wins = fighter.record.wins,
        losses = fighter.record.losses,
        draws = fighter.record.draws,
        kos = fighter.record.kos,
        attributes = fighter.attributes,
        traitLines = fighter.traits.map { it.displayName to it.description },
        belts = career.competitions.beltsHeld.map { it.displayName },
        rank = career.rank,
        isPlayer = true,
        retired = career.retired,
        hallOfFame = career.hallOfFame,
        recordKnown = true,
        careerEarnings = career.careerEarnings
    )
    ProfileBody(
        career = career,
        data = data,
        recentBouts = career.fightHistory.takeLast(5).reversed(),
        onOpenFighter = onOpenFighter
    )
}

@Composable
private fun RosterProfile(
    career: CareerState,
    world: WorldState,
    rosterName: String,
    rank: Int,
    recentBouts: List<FightRecord>,
    onOpenFighter: (String) -> Unit
) {
    val roster = world.fighters.first { it.name == rosterName }
    // Attributes, height and weight are derived from rating + style;
    // the roster stores no hometown, earnings or rank movement.
    val opponent = roster.toOpponent(rank, world.year)
    val data = ProfileData(
        name = roster.name,
        nickname = roster.nickname,
        flag = flagEmoji(roster.countryCode),
        country = roster.country,
        hometown = null,
        age = opponent.age,
        heightCm = opponent.heightCm,
        weightLbs = opponent.weightLbs,
        styleName = roster.style.displayName,
        styleBlurb = roster.style.description,
        stanceName = roster.stance.displayName,
        wins = roster.wins,
        losses = roster.losses,
        draws = roster.draws,
        kos = roster.kos,
        attributes = opponent.attributes,
        traitLines = listOf(derivedTrait(opponent.attributes)),
        belts = roster.orgs,
        rank = rank,
        isPlayer = false,
        retired = roster.retired,
        hallOfFame = roster.hallOfFame,
        recordKnown = roster.recordKnown,
        careerEarnings = null
    )
    ProfileBody(
        career = career,
        data = data,
        recentBouts = recentBouts,
        onOpenFighter = onOpenFighter
    )
}

@Composable
private fun ProfileBody(
    career: CareerState,
    data: ProfileData,
    recentBouts: List<FightRecord>,
    onOpenFighter: (String) -> Unit
) {
    var compareWithMe by remember { mutableStateOf(false) }
    val player = career.fighter

    SectionHeader(section = SectionId.RANKINGS, title = "Fighter Profile")

    Spacer(modifier = Modifier.height(16.dp))

    // Identity card: sky left bar, diamond rank badge, name, badges.
    Card(
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(Sky, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Sky, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "#${data.rank}",
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = OswaldFamily
                        )
                    }
                    if (data.isPlayer) {
                        Box(
                            modifier = Modifier
                                .background(Gold, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "YOU",
                                color = Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (data.hallOfFame) {
                        Text(text = "🏛 HALL OF FAME", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    if (data.retired) {
                        Text(text = "RETIRED", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (data.nickname.isNotBlank()) {
                        "\"${data.nickname}\" ${data.name}"
                    } else {
                        data.name
                    },
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${data.flag} ${data.country}" +
                        if (data.hometown != null) " · ${data.hometown}" else "",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${data.styleName} · ${data.stanceName} · Age ${data.age}",
                    color = Sky,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Record strip: wins, losses, draws, KO rate.
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RecordTile(label = "WINS", value = data.wins.toString(), color = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
        RecordTile(label = "LOSSES", value = data.losses.toString(), color = Color(0xFFC62828), modifier = Modifier.weight(1f))
        RecordTile(label = "DRAWS", value = data.draws.toString(), color = Color(0xFF616161), modifier = Modifier.weight(1f))
        RecordTile(
            label = "KO %",
            value = "${koPercent(data.wins, data.kos)}%",
            color = Sky,
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "${data.wins}-${data.losses}" +
            (if (data.draws > 0) "-${data.draws}" else "") +
            " (${data.kos} KOs)" +
            if (!data.recordKnown) " · sim record" else "",
        color = TextSecondary,
        fontSize = 13.sp
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Vitals grid.
    SectionTitle(text = "The Vital Signs", color = Sky)
    Spacer(modifier = Modifier.height(8.dp))
    val vitals = listOf(
        "Age" to "${data.age} years",
        "Height" to heightText(data.heightCm),
        "Weight" to "${data.weightLbs} lbs",
        "Stance" to data.stanceName,
        "Style" to data.styleName,
        "From" to (data.hometown ?: data.country)
    )
    for (row in vitals.chunked(2)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for ((label, value) in row) {
                VitalTile(label = label, value = value, modifier = Modifier.weight(1f))
            }
            if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
    Text(
        text = data.styleBlurb,
        color = TextSecondary,
        fontSize = 13.sp
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Traits: the player's real ones, the roster man's derived one.
    SectionTitle(text = if (data.isPlayer) "Your Traits" else "Calling Card", color = Sky)
    Spacer(modifier = Modifier.height(8.dp))
    for ((name, blurb) in data.traitLines) {
        SectionCard(section = SectionId.RANKINGS) {
            Text(text = name, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = blurb, color = TextPrimary, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    // Belts held.
    if (data.belts.isNotEmpty()) {
        SectionTitle(text = "Belts Held", color = Sky)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (org in data.belts) {
                Box(
                    modifier = Modifier
                        .background(Gold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "🏆 $org",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Career earnings: real for the player only. Roster fighters have
    // no earnings in the data, so the line is left out for them.
    if (data.careerEarnings != null) {
        SectionCard(section = SectionId.RANKINGS) {
            Text(text = "CAREER EARNINGS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = compactMoney(data.careerEarnings),
                color = Color(0xFF66BB6A),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily
            )
            Text(
                text = "Purses banked across the career, after team cuts.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Compare with me: side-by-side bars, stronger side in gold.
    if (!data.isPlayer) {
        Button(
            onClick = { compareWithMe = !compareWithMe },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (compareWithMe) Sky else NavySurface,
                contentColor = if (compareWithMe) Color.Black else Sky
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (compareWithMe) "✓ COMPARE WITH ME — ON" else "COMPARE WITH ME",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    } else {
        Text(
            text = "This is you — your numbers, your record, your story so far.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    SectionTitle(
        text = if (compareWithMe) "Head To Head — Attributes" else "Attributes",
        color = Sky
    )
    Spacer(modifier = Modifier.height(8.dp))
    if (compareWithMe) {
        var subjectWins = 0
        var playerWins = 0
        for (key in AttributeKey.entries) {
            val subjectValue = data.attributes.value(key)
            val playerValue = player.attributes.value(key)
            if (subjectValue > playerValue) subjectWins++ else if (playerValue > subjectValue) playerWins++
            CompareAttributeRow(
                label = key.displayName,
                subjectValue = subjectValue,
                playerValue = playerValue,
                subjectName = data.name.split(" ").lastOrNull() ?: data.name,
                playerName = player.name.split(" ").firstOrNull() ?: "You"
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text = "Stronger in $subjectWins of 12 — you lead in $playerWins. " +
                if (subjectWins == playerWins) "Dead even on paper." else "",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    } else {
        for ((key, value) in data.attributes.toList()) {
            AttributeBarCompact(label = key.displayName, value = value)
            Spacer(modifier = Modifier.height(8.dp))
        }
        val best = data.attributes.highestKey()
        Text(
            text = "Best weapon: ${best.displayName} " +
                "(${data.attributes.value(best)}).",
            color = TextSecondary,
            fontSize = 13.sp
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Rivalry vs the player, when one exists.
    val rivalry = career.rivalries.find { it.opponentName == data.name }
    if (rivalry != null && !data.isPlayer) {
        SectionTitle(text = "Your Rivalry", color = Sky)
        Spacer(modifier = Modifier.height(8.dp))
        val history = career.fightHistory.filter { it.opponentName == data.name }
        val h2hWins = history.count { it.result == "W" }
        val h2hLosses = history.count { it.result == "L" }
        SectionCard(section = SectionId.RANKINGS) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HEAD-TO-HEAD: $h2hWins - $h2hLosses",
                    color = Color(0xFFFF5252),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (rivalry.fights > 0 && rivalry.badBlood == 0) {
                    Text(text = "🏁 SETTLED", color = Color(0xFF66BB6A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${rivalry.fights} fight(s) against each other.",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "HEAT", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(NavySurfaceLight, RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(rivalry.badBlood / 100f)
                            .height(6.dp)
                            .background(Color(0xFFFF5252), RoundedCornerShape(3.dp))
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
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Last five bouts.
    SectionTitle(text = "Last Five Bouts", color = Sky)
    Spacer(modifier = Modifier.height(8.dp))
    if (recentBouts.isEmpty()) {
        Text(
            text = "No recent bouts recorded yet. The division keeps " +
                "no bout-by-bout log for this fighter so far — once " +
                "the world fight log lands, his last five will show here.",
            color = TextSecondary,
            fontSize = 14.sp
        )
    } else {
        for (fight in recentBouts.take(5)) {
            RecentBoutRow(fight = fight, onOpenFighter = onOpenFighter)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RecordTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 24.sp,
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Bold
            )
            Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VitalTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = label, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** One attribute, two bars: the subject in sky, the player in gold. */
@Composable
private fun CompareAttributeRow(
    label: String,
    subjectValue: Int,
    playerValue: Int,
    subjectName: String,
    playerName: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "$subjectValue vs $playerValue",
                color = if (subjectValue > playerValue) Sky
                else if (playerValue > subjectValue) Gold
                else TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        CompareBar(value = subjectValue, color = Sky, stronger = subjectValue >= playerValue)
        Spacer(modifier = Modifier.height(3.dp))
        CompareBar(value = playerValue, color = Gold, stronger = playerValue >= subjectValue)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = subjectName, color = TextSecondary, fontSize = 11.sp)
            Text(text = playerName, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun CompareBar(value: Int, color: Color, stronger: Boolean) {
    val clamped = value.coerceIn(0, 100)
    LinearProgressIndicator(
        progress = { clamped / 100f },
        modifier = Modifier
            .fillMaxWidth()
            .height(if (stronger) 8.dp else 6.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(
                width = if (stronger) 1.dp else 0.dp,
                color = if (stronger) color else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            ),
        color = color,
        trackColor = NavySurfaceLight
    )
}

@Composable
private fun RecentBoutRow(fight: FightRecord, onOpenFighter: (String) -> Unit) {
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
                text = "vs ${fight.opponentName}",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onOpenFighter(fight.opponentName) }
            )
            Text(
                text = "$method · ${profileMonthName(fight.month)} ${fight.year}",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Text(
            text = when (fight.result) {
                "W" -> "WIN"
                "L" -> "LOSS"
                else -> "DRAW"
            },
            color = resultColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
    }
}

private fun profileMonthName(month: Int): String = when (month) {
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
