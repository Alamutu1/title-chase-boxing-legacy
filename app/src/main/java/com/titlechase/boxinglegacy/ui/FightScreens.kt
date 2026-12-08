package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CornerChoice
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.MatchupDanger
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.PrepChecklistItem
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.StyleMatchup
import com.titlechase.boxinglegacy.model.WeighInChoice
import com.titlechase.boxinglegacy.model.experienceLabel
import com.titlechase.boxinglegacy.model.managerBadge
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.state.GameSettings
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.MenuButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

@Composable
fun HealthBar(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    val color = when {
        value >= 65 -> Color(0xFF4CAF50)
        value >= 35 -> Gold
        else -> Color(0xFFE53935)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextPrimary, fontSize = 13.sp)
            Text(
                text = "$value%",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value.coerceIn(0, 100)) / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = NavySurfaceLight
        )
    }
}

private fun monthName(month: Int): String = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)[(month - 1).coerceIn(0, 11)]

/**
 * Arrange Fight: opponent cards with rank, record, purses and the
 * rank-gated call-out badge. A pre-selected call-out target is highlighted.
 */
@Composable
fun ArrangeFightScreen(
    career: CareerState,
    opponents: List<Opponent>,
    playerRating: Int,
    preselectedName: String?,
    badBloodOf: (String) -> Int,
    onAgree: (Opponent) -> Unit,
    onBack: () -> Unit
) {
    val rounds = roundsForRank(career.rank)
    ScreenScaffold(section = SectionId.FIGHT, onBack = onBack) {
        SectionHeader(section = SectionId.FIGHT, title = "Arrange Fight")

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Next fight date: ${monthName(career.month)} ${career.year}",
            color = TextPrimary,
            fontSize = 14.sp
        )
        Text(
            text = "$rounds rounds • Your rank #${career.rank}",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (opponents.isEmpty()) {
            Text(
                text = "No opponents available right now. Advance the month and check again.",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }
        for (opponent in opponents) {
            var showStats by remember { mutableStateOf(false) }
            val badBlood = badBloodOf(opponent.name)
            val badge = managerBadge(playerRating, opponent.rating, badBlood)
            val selected = opponent.name == preselectedName
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .then(
                        if (selected) {
                            Modifier.border(2.dp, Gold, RoundedCornerShape(8.dp))
                        } else {
                            Modifier
                        }
                    ),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${opponent.rank} ${opponent.name}",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (badge != null) {
                            Text(
                                text = badge,
                                color = Gold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (opponent.nickname.isNotBlank()) {
                        Text(
                            text = "\"${opponent.nickname}\"",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${opponent.country} • ${opponent.age} yrs • " +
                            "${opponent.heightCm} cm • ${opponent.weightLbs} lbs",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Record: ${opponent.recordText()} • " +
                            "${opponent.style.displayName} • ${opponent.stance.displayName}",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = experienceLabel(opponent.wins, opponent.losses),
                        color = Gold,
                        fontSize = 13.sp
                    )
                    if (badBlood > 0) {
                        Text(
                            text = "Bad Blood: $badBlood",
                            color = Color(0xFFE53935),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your purse: \$${purseFor(career.rank, career.followers)}  •  " +
                            "His purse: \$${purseFor(opponent.rank, opponent.wins * 10)}",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    if (showStats) {
                        Spacer(modifier = Modifier.height(8.dp))
                        for ((key, value) in opponent.attributes.toList()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = key.displayName,
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = value.toString(),
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuButton(
                            label = if (showStats) "Hide Stats" else "View Stats",
                            onClick = { showStats = !showStats },
                            modifier = Modifier.weight(1f)
                        )
                        GoldButton(
                            text = "Agree Fight",
                            onClick = { onAgree(opponent) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/** The weigh-in: weights, camp quality, Bad Blood, and the four choices. */
@Composable
fun WeighInScreen(
    career: CareerState,
    session: FightSession,
    difficulty: Difficulty,
    onChoice: (WeighInChoice) -> Unit,
    onContinue: () -> Unit,
    onCancel: () -> Unit
) {
    val opponent = session.opponent
    var selected by remember { mutableStateOf<WeighInChoice?>(null) }
    // The fixed BACK button cancels the fight: leaving the weigh-in
    // means the fight is off, the same as the Cancel button below.
    ScreenScaffold(section = SectionId.FIGHT, onBack = onCancel) {
        SectionHeader(section = SectionId.FIGHT, title = "The Weigh-In")

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "A small room off the gym. One scale, a few " +
                "onlookers, and the whole division watching.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        // The two men, side by side: you in gold, him in red.
        val yourCampLine = if (career.campDoneThisMonth) {
            "Camp went well"
        } else {
            "No camp this month"
        }
        val oppCampLine = when {
            opponent.rating >= 85 -> "Arrived in top shape"
            opponent.rating >= 70 -> "Looked fit at the scales"
            else -> "Looked ordinary at the scales"
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Gold, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "YOU",
                        color = Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = career.fighter.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${career.fighter.weightLbs} lbs",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = yourCampLine,
                        color = Color(0xFF66BB6A),
                        fontSize = 13.sp
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(
                                Color(0xFFFF5252),
                                RoundedCornerShape(2.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "HIM",
                        color = Color(0xFFFF5252),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${flagEmoji(opponent.countryCode)} " +
                            opponent.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${opponent.weightLbs} lbs",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = oppCampLine,
                        color = Color(0xFF66BB6A),
                        fontSize = 13.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "Bad Blood", modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        val heatWord = when {
            session.badBlood < 25 -> "Cordial"
            session.badBlood < 50 -> "Warming up"
            session.badBlood < 75 -> "Heated"
            else -> "Boiling"
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Bad Blood", color = Color(0xFFE53935), fontSize = 13.sp)
            Text(text = heatWord, color = Color(0xFF4CAF50), fontSize = 13.sp)
        }
        LinearProgressIndicator(
            progress = { (session.badBlood.coerceIn(0, 100)) / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = Color(0xFFE53935),
            trackColor = Color(0xFF2E7D32)
        )
        Text(
            text = "Heat: ${session.badBlood}/100",
            color = TextPrimary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        // The room, in a few short lines — all fresh, all from real state.
        val weightDiff = career.fighter.weightLbs - opponent.weightLbs
        val weightLine = when {
            weightDiff > 5 -> "You outweigh him by $weightDiff lbs and look the stronger man."
            weightDiff < -5 -> "He outweighs you by ${-weightDiff} lbs — you will need your speed tonight."
            else -> "The two of you are near identical on the scales."
        }
        val tensionLine = when {
            session.badBlood < 25 -> "The air between you is easy. For now, anyway."
            session.badBlood < 50 -> "Polite nods, but neither man looks away first."
            session.badBlood < 75 -> "You can feel the heat from across the room."
            else -> "One wrong word and this room goes up."
        }
        val youLine = when {
            career.condition >= 80 -> "You step up light on your feet, shoulders loose, eyes forward."
            career.condition >= 50 -> "You step up steady, breathing slow, ready for the noise."
            else -> "You step up tired, and you know he can see it."
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Row(modifier = Modifier.padding(12.dp)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(96.dp)
                        .background(Gold, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = tensionLine,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = youLine,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "He holds your stare a beat too long.",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = weightLine,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }
        if (difficulty == Difficulty.HARD) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Warning: the judges tonight are all local men. " +
                    "A close fight could go against you.",
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "How do you play it?", modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        for (choice in WeighInChoice.entries) {
            val isSelected = selected == choice
            Card(
                onClick = { selected = choice },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .then(
                        if (isSelected) {
                            Modifier.border(2.dp, Gold, RoundedCornerShape(8.dp))
                        } else {
                            Modifier
                        }
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) NavySurfaceLight else NavySurface
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small coloured glyph tile — the colour marks the
                    // mood, the card stays navy (not a full coloured
                    // button).
                    Box(
                        modifier = Modifier
                            .background(
                                weighInGlyphColor(choice),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = weighInGlyph(choice),
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = choice.displayName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = choice.description,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    if (isSelected) {
                        Text(
                            text = "✓",
                            color = Gold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = weighInEffectTag(choice),
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp, bottom = 10.dp)
                )
                // v2.1: telegraphed backfire — a big-hearted opponent
                // feeds off trash talk instead of rattling.
                if (choice == WeighInChoice.TRASH_TALK && isSelected &&
                    opponent.attributes.heart >= 70
                ) {
                    Text(
                        text = "Careful — he has a big heart " +
                            "(${opponent.attributes.heart}). Trash talk " +
                            "fires him up instead of rattling him.",
                        color = Color(0xFFFF5252),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            start = 12.dp, bottom = 10.dp, end = 12.dp
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MenuButton(
                label = "Cancel",
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            )
            GoldButton(
                text = "Continue — Go to Fight",
                onClick = {
                    val choice = selected ?: WeighInChoice.STAY_COMPOSED
                    onChoice(choice)
                    onContinue()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** Glyph, tile colour and effect tag for one weigh-in choice. */
private fun weighInGlyph(choice: WeighInChoice): String = when (choice) {
    WeighInChoice.STAY_COMPOSED -> "🧊"
    WeighInChoice.STARE_DOWN -> "😠"
    WeighInChoice.TRASH_TALK -> "🗣️"
    WeighInChoice.SHOVE -> "🤜"
}

private fun weighInGlyphColor(choice: WeighInChoice): Color = when (choice) {
    WeighInChoice.STAY_COMPOSED -> Color(0xFF4FC3F7)
    WeighInChoice.STARE_DOWN -> Color(0xFFFF8A3D)
    WeighInChoice.TRASH_TALK -> Color(0xFFAB47BC)
    WeighInChoice.SHOVE -> Color(0xFFFF5252)
}

/** What picking this choice does, in one short line. */
private fun weighInEffectTag(choice: WeighInChoice): String {
    if (choice.badBloodDelta == 0 && choice.playerAggression == 0 &&
        choice.oppAggression == 0
    ) {
        return "No change — both men walk in as they are"
    }
    val signed = { v: Int -> if (v > 0) "+$v" else "$v" }
    val parts = mutableListOf("Heat +${choice.badBloodDelta}")
    if (choice.playerAggression != 0) {
        parts += "You ${signed(choice.playerAggression)} aggression"
    }
    if (choice.oppAggression != 0) {
        parts += "Him ${signed(choice.oppAggression)} aggression"
    }
    return parts.joinToString(" · ")
}

/** Coach's advice for the round, built from the opponent's weakest attribute. */
fun coachAdvice(opponent: Opponent): String {
    val weakest = opponent.attributes.toList().minByOrNull { it.second }
    val weakName = weakest?.first?.displayName ?: "defence"
    val weakValue = weakest?.second ?: 50
    return when (weakest?.first) {
        AttributeKey.DEFENCE -> "His defence is poor ($weakValue). Work the jab, " +
            "then let the right hand go — he cannot keep you off him."
        AttributeKey.CHIN -> "His chin is suspect ($weakValue). Touch him early " +
            "and the big shot will find him."
        AttributeKey.STAMINA -> "He fades late ($weakValue stamina). Make him work " +
            "every second and take over in the second half."
        AttributeKey.SPEED -> "He is slow ($weakValue speed). Beat him to the " +
            "punch and do not let him set his feet."
        AttributeKey.POWER -> "He does not hit hard ($weakValue power). Walk him " +
            "down — you can take what he has."
        else -> "His $weakName is his weakness ($weakValue). " +
            "Stay disciplined, stick to the plan, and make him work " +
            "for every inch."
    }
}

/** Corner line, shaped by the trainer's personality. */
fun trainerCornerLine(personality: String, session: FightSession): String {
    val losing = session.playerHealth < session.oppHealth
    return when (personality) {
        "Motivator" -> if (losing) {
            "You are still in this! Breathe, reset, and take it back " +
                "one round at a time!"
        } else {
            "Beautiful work! Keep the pressure on — he is breaking!"
        }
        "Technician" -> if (losing) {
            "Stop reaching. Shorten the punches, step to your left, " +
                "and make him miss first."
        } else {
            "The jab is landing. Double it up and the right hand " +
                "will follow."
        }
        "Taskmaster" -> if (losing) {
            "That was not good enough. You know what to do — now go " +
                "and do it."
        } else {
            "Do not get comfortable. Champions finish fights."
        }
        else -> if (losing) {
            "Calm. Breathe. The fight is still there to be won."
        } else {
            "Stay calm, stay sharp. The fight is yours to lose."
        }
    }
}

/** The doctor's advice on a cut between rounds. */
fun doctorAdvice(doctorLevel: StaffLevel, playerHealth: Int): String {
    val level = when (doctorLevel) {
        StaffLevel.ELITE -> "Your doctor has the cut under control. " +
            "Keep boxing — one more bad round and I stop it."
        StaffLevel.PRO -> "The cut is bleeding but manageable. " +
            "Protect that eye."
        StaffLevel.AMATEUR -> "That cut looks bad. Be careful in there."
        StaffLevel.NONE -> "There is no doctor in your corner. " +
            "That cut could end this fight."
    }
    return if (playerHealth < 30) {
        "$level Your health is low — the doctor is watching closely."
    } else {
        level
    }
}

/** Round strategy: coach advice, health/stamina, camps, the 10 strategies. */
@Composable
fun StrategyScreen(
    career: CareerState,
    session: FightSession,
    onStrategy: (FightStrategy) -> Unit,
    onBack: () -> Unit
) {
    val opponent = session.opponent
    val round = session.currentRound + 1
    var showStats by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    // First-fight coach tip: once only, one tap to dismiss, never
    // shown again. The live fight screen has its own matching tip.
    val context = LocalContext.current
    var showCoachTip by remember {
        mutableStateOf(!GameSettings.hasSeenCoachStrategy(context))
    }
    ScreenScaffold(section = SectionId.FIGHT, onBack = onBack) {
        SectionHeader(
            section = SectionId.FIGHT,
            title = "Round $round of ${session.totalRounds} Strategy"
        )

        // v2.1: the weigh-in result (a trash-talk backfire and the
        // like) carries into the corner.
        if (session.weighInNote != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "⚖️ Weigh-in: ${session.weighInNote}",
                color = Color(0xFFFF8A65),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // v2.1: repeat the last round's plan with one tap, from
        // round 2 on — the corner remembers what worked.
        if (session.lastStrategy != null && round > 1) {
            val last = session.lastStrategy
            Spacer(modifier = Modifier.height(16.dp))
            GoldButton(
                text = "↻ Repeat last: " + last.displayName,
                onClick = { onStrategy(last) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showCoachTip) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                border = BorderStroke(1.dp, Gold)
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
                        text = "Pick how you fight this round — your " +
                            "corner will tell you what works",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    TextButton(
                        onClick = {
                            GameSettings.setCoachStrategySeen(context)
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
        }

        Spacer(modifier = Modifier.height(16.dp))
        // From your corner: the trainer's word, the weak spot, how
        // his style plays, and the rally line — all fresh, all real.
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
                        text = "🔔 FROM YOUR CORNER — " +
                            career.trainerName.uppercase(),
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\"${career.trainer?.quote ?: "Hands up, " +
                            "eyes open. Fight your fight."}\"",
                        color = Color(0xFF66BB6A),
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    // The corner advice quotes the scouting report:
                    // the same plan the trainer wrote up before
                    // fight week, so the two screens never disagree.
                    Text(
                        text = "From the scouting report: " +
                            scoutingPlan(opponent),
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = coachAdvice(opponent),
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = coachStyleLine(opponent.style),
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "The bell is yours. Go and take the round.",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "YOU — Health ${session.playerHealth}% · " +
                            "Gas ${session.playerStamina}%",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "HIM — Health ${session.oppHealth}% · " +
                            "Gas ${session.oppStamina}%",
                        color = Color(0xFFFF8A65),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        HealthBar(label = "Your Health", value = session.playerHealth)
        Spacer(modifier = Modifier.height(8.dp))
        HealthBar(label = "Your Stamina", value = session.playerStamina)
        Spacer(modifier = Modifier.height(8.dp))
        HealthBar(label = "${opponent.name} Health", value = session.oppHealth)
        Spacer(modifier = Modifier.height(8.dp))
        HealthBar(label = "${opponent.name} Stamina", value = session.oppStamina)
        Spacer(modifier = Modifier.height(16.dp))
        // The two camps, side by side — yours gold, his red.
        val yourCampFocus = career.trainer?.specialty?.displayName
            ?: "General"
        val yourCampQuality = if (career.campDoneThisMonth) {
            "Sharp — camp done this month"
        } else {
            "No camp this month — running on natural ability"
        }
        val oppCampQuality = when {
            opponent.rating >= 85 -> "Sharp"
            opponent.rating >= 70 -> "Solid"
            else -> "Ordinary"
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(64.dp)
                            .background(Gold, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "🏋️ YOUR CAMP",
                            color = Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$yourCampFocus focus — " +
                                "+${career.trainer?.tier?.campBonus ?: 0} " +
                                "from ${career.trainerName}",
                            color = TextPrimary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = yourCampQuality,
                            color = Color(0xFF66BB6A),
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(64.dp)
                            .background(
                                Color(0xFFFF5252),
                                RoundedCornerShape(2.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "🏋️ HIS CAMP",
                            color = Color(0xFFFF5252),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${campNameForStyle(opponent.style)} — " +
                                oppCampQuality,
                            color = TextPrimary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Rating ${opponent.rating}",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = { showStats = !showStats }) {
            Text(
                text = if (showStats) "Hide Fighter Stats" else "View Fighter Stats",
                color = Gold,
                fontSize = 14.sp
            )
        }
        if (showStats) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    for ((key, value) in career.fighter.attributes.toList()) {
                        val oppValue = opponent.attributes.value(key)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = key.displayName,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "You $value  •  ${opponent.name} $oppValue",
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        SectionTitle(text = "Choose your strategy", modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        for (strategy in FightStrategy.entries) {
            Card(
                onClick = { onStrategy(strategy) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                NavySurfaceLight,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strategyGlyph(strategy),
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strategy.displayName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strategy.description,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(
                                rememberScrollState()
                            ),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for ((chipText, chipColor) in
                                strategyChips(strategy)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            NavySurfaceLight,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(
                                            horizontal = 8.dp,
                                            vertical = 3.dp
                                        )
                                ) {
                                    Text(
                                        text = chipText,
                                        color = chipColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            onClick = { showGuide = !showGuide },
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (showGuide) {
                        "▼ How each plan plays"
                    } else {
                        "▶ How each plan plays"
                    },
                    color = Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (showGuide) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Power, accuracy and defence shift your " +
                            "punches for the round. Gas is what the plan " +
                            "costs you in stamina — spend it when the " +
                            "moment is right, not every round. Body " +
                            "Attack is different: it drains his gas " +
                            "instead of yours, and it pays off late, " +
                            "when his legs go.",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/** How to play against one style, in one line. */
private fun coachStyleLine(style: Style): String = when (style) {
    Style.SLUGGER -> "He comes straight at you — meet him with the " +
        "jab and make him pay for every step."
    Style.OUT_BOXER -> "He wants distance. Cut the ring off and drag " +
        "him into a fight."
    Style.COUNTER_PUNCHER -> "He waits for your mistakes. Feint, do " +
        "not reach, and make him lead."
    Style.BOXER_PUNCHER -> "He can do it all — stay patient and take " +
        "what he gives you."
}

/** What the opponent's camp is called, from his style. */
private fun campNameForStyle(style: Style): String = when (style) {
    Style.SLUGGER -> "Pressure Camp"
    Style.OUT_BOXER -> "Distance Camp"
    Style.COUNTER_PUNCHER -> "Waiting Camp"
    Style.BOXER_PUNCHER -> "Mixed Camp"
}

/** Glyph for one strategy row. */
private fun strategyGlyph(strategy: FightStrategy): String = when (strategy) {
    FightStrategy.NATURAL -> "⚖️"
    FightStrategy.ALL_OUT_KO -> "💥"
    FightStrategy.JAB_AND_MOVE -> "🥊"
    FightStrategy.GO_FOR_KO -> "🔥"
    FightStrategy.INSIDE_DEF -> "🤝"
    FightStrategy.INSIDE_OFF -> "💪"
    FightStrategy.OUTSIDE_DEF -> "🏃"
    FightStrategy.OUTSIDE_OFF -> "⚡"
    FightStrategy.COVER_UP -> "🛡️"
    FightStrategy.BODY_ATTACK -> "🎯"
}

/** Effect chips for one strategy: the mods, signed and coloured. */
private fun strategyChips(strategy: FightStrategy): List<Pair<String, Color>> {
    val signed = { v: Int -> if (v > 0) "+$v" else "$v" }
    val green = Color(0xFF66BB6A)
    val red = Color(0xFFFF5252)
    val chips = mutableListOf<Pair<String, Color>>()
    if (strategy.powerMod != 0) {
        chips += "Power ${signed(strategy.powerMod)}" to
            if (strategy.powerMod > 0) green else red
    }
    if (strategy.accuracyMod != 0) {
        chips += "Accuracy ${signed(strategy.accuracyMod)}" to
            if (strategy.accuracyMod > 0) green else red
    }
    if (strategy.defenceMod != 0) {
        chips += "Defence ${signed(strategy.defenceMod)}" to
            if (strategy.defenceMod > 0) green else red
    }
    chips += "Gas −${strategy.staminaCost}" to Color(0xFFFF8A3D)
    return chips
}

/** Corner break between rounds: the cutman's three choices. */
@Composable
fun CornerScreen(
    session: FightSession,
    career: CareerState,
    onCorner: (CornerChoice) -> Unit
) {
    val round = session.currentRound
    // No Back here: this is the one-minute break between rounds of a
    // live fight — there is nowhere to go back to. The screen still
    // wears the Fight section's red-tinted background.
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
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your corner has one minute. What do they do?",
            color = TextPrimary,
            fontSize = 14.sp
        )
        // Milestone 4: the trainer's personality shows in the corner.
        val trainer = career.trainer
        if (trainer != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${trainer.name} (${trainer.personality.displayName}): " +
                    trainerCornerLine(trainer.personality.displayName, session),
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
        // Milestone 4: the doctor advises on the cut between rounds.
        if (session.cut) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = doctorAdvice(career.doctorLevel, session.playerHealth),
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        HealthBar(label = "Your Health", value = session.playerHealth)
        Spacer(modifier = Modifier.height(8.dp))
        HealthBar(label = "Your Stamina", value = session.playerStamina)
        Spacer(modifier = Modifier.height(16.dp))
        for (choice in CornerChoice.entries) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    TextButton(onClick = { onCorner(choice) }) {
                        Text(
                            text = choice.displayName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = choice.description,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                }
            }
        }
    }
}

/**
 * The booked fight, in detail: who, when, where, what is on the
 * line, the trainer's scouting report, and — for an ordinary fight
 * in fight week — the choice to simulate it instead of fighting it
 * round by round.
 *
 * SIMULATE RULES (enforced here and again in the ViewModel, so the
 * button can never be the only guard): a fight can be simulated
 * ONLY when it is an ordinary fight — no belts on the line, no real
 * bad blood — and only in fight week, when it is due. Title fights,
 * rivalry fights and mandatory defences are always fought, never
 * simulated: a defence carries belts (beltsAtStake is non-empty),
 * a rivalry carries bad blood of 30 or more, and Champions
 * Tournament fights are never booked as scheduled fights at all —
 * they are settled inside Advance Month. When the option cannot be
 * shown safely, it is hidden, never guessed at.
 */
@Composable
fun FightDetailScreen(
    career: CareerState,
    fight: ScheduledFight,
    opponent: Opponent,
    badBlood: Int,
    onScouting: () -> Unit,
    onSimulate: () -> Unit,
    onFightWeek: () -> Unit,
    onBack: () -> Unit,
    // v2.2: forfeit this fight on purpose, from fight week.
    // Null until the coordinator wires it in MainActivity — the
    // button only shows when a handler is passed.
    onForfeit: (() -> Unit)? = null,
    // v2.3: pre-fight screens. Both optional with defaults so
    // existing callers keep compiling; the sections below are
    // hidden when the data is missing, never guessed at.
    matchup: StyleMatchup? = null,
    checklist: List<PrepChecklistItem> = emptyList()
) {
    // v2.2: fight week is THIS month only. A booking from an
    // earlier month is overdue, and an overdue booking is
    // forfeited when the month advances — it can never be fought,
    // so the weigh-in and simulate buttons can never be offered
    // for it here either.
    val currentKey = career.year * 12 + career.month
    val isFightWeek = fight.monthKey() == currentKey
    val isOverdue = fight.monthKey() < currentKey
    val isTitleFight = fight.beltsAtStake.isNotEmpty()
    val isRivalry = badBlood >= 30
    val canSimulate = !isTitleFight && !isRivalry && isFightWeek &&
        fight.tournamentTag == null
    var confirmSimulate by remember { mutableStateOf(false) }
    var confirmForfeit by remember { mutableStateOf(false) }

    ScreenScaffold(section = SectionId.FIGHT, onBack = onBack) {
        SectionHeader(section = SectionId.FIGHT, title = "Fight Details")

        Spacer(modifier = Modifier.height(16.dp))
        // v2.2: one glance, one state. The player always knows
        // whether this fight is tonight, coming, or already gone —
        // one fight, one week, one result, then it is gone.
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isOverdue) {
                    Color(0xFF4A1518)
                } else if (isFightWeek) {
                    NavySurfaceLight
                } else {
                    NavySurface
                }
            ),
            border = BorderStroke(
                1.dp,
                if (isFightWeek) Gold else Color.Transparent
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                when {
                    isOverdue -> {
                        Text(
                            text = "This fight was missed — it was " +
                                "forfeited and counts as a loss.",
                            color = Color(0xFFFF5252),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "A fight left unfought past its " +
                                "month does not wait around. It is " +
                                "gone from the books.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                    isFightWeek -> {
                        Text(
                            text = "🥊 FIGHT WEEK — tonight",
                            color = Gold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Weigh in, then fight. One fight, " +
                                "one result — afterwards it is gone.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                    else -> {
                        Text(
                            text = fight.countdown(
                                career.month, career.year
                            ),
                            color = Gold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Not yet fight week. Train for it " +
                                "until then — the weigh-in opens " +
                                "when the month arrives.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "vs #${opponent.rank} ${opponent.name}",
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
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Record: ${opponent.recordText()} • " +
                        "${opponent.style.displayName}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = fight.dateLine(),
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isOverdue) {
                        "Missed — forfeited"
                    } else {
                        fight.countdown(career.month, career.year)
                    },
                    color = Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isTitleFight) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "🏆 Belts on the line: " +
                            fight.beltsAtStake.joinToString(", "),
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isRivalry) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "🔥 Grudge fight — bad blood $badBlood",
                        color = Color(0xFFFF5252),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // v2.3: the trainer's read on why this man is dangerous.
        // Hidden when the matchup has not been passed in — the
        // screen never guesses at the numbers.
        if (matchup != null) {
            Spacer(modifier = Modifier.height(16.dp))
            val dangerColor = when (matchup.danger) {
                MatchupDanger.HIGH -> Color(0xFFFF5252)
                MatchupDanger.EVEN -> Gold
                MatchupDanger.LOW -> Color(0xFF66BB6A)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = NavySurface
                ),
                border = BorderStroke(1.dp, dangerColor)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "WHY HE IS DANGEROUS",
                        color = dangerColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "You: ${matchup.playerStyle.displayName} " +
                            "vs Him: ${matchup.opponentStyle.displayName}",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = matchup.danger.label,
                        color = dangerColor,
                        fontSize = 14.sp
                    )
                    for (line in matchup.lines) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• $line",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = matchup.verdict,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // v2.3: what is ready for fight night, and what still
        // needs doing. Hidden when the checklist is empty.
        if (checklist.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            val readyCount = checklist.count { it.ready }
            val allReady = readyCount == checklist.size
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = NavySurface
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "FIGHT PREPARATION",
                        color = Gold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    for (item in checklist) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (item.ready) {
                                "✅ READY"
                            } else {
                                "⚠️ NEEDS ATTENTION"
                            },
                            color = if (item.ready) {
                                Color(0xFF66BB6A)
                            } else {
                                Color(0xFFFFA726)
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.label,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.detail,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (allReady) {
                            "$readyCount of ${checklist.size} ready"
                        } else {
                            "Get the rest ready before fight night."
                        },
                        color = if (allReady) {
                            Gold
                        } else {
                            TextSecondary
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        MenuButton(
            label = "📋 Trainer's Scouting Report",
            onClick = onScouting
        )

        Spacer(modifier = Modifier.height(16.dp))
        if (isTitleFight || isRivalry) {
            Text(
                text = if (isTitleFight) {
                    "A title fight is always fought, never simulated. " +
                        "Belts are won in the ring."
                } else {
                    "A grudge fight is always fought, never " +
                        "simulated. This one is personal."
                },
                color = TextSecondary,
                fontSize = 14.sp
            )
        } else if (!isFightWeek) {
            Text(
                text = "Simulating is offered in fight week, when " +
                    "the fight is due — until then, train for it.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        } else if (canSimulate) {
            if (!confirmSimulate) {
                Text(
                    text = "Short on time? You can choose to simulate " +
                        "this one instead of fighting it round by round.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(
                    label = "⏩ SIMULATE THIS FIGHT",
                    onClick = { confirmSimulate = true }
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = NavySurface
                    ),
                    border = BorderStroke(1.dp, Gold)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Simulate it?",
                            color = Gold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You are choosing to skip fighting " +
                                "this one. The result is worked out " +
                                "from the real numbers — your man and " +
                                "his, round by round, without you " +
                                "picking the plans — and it counts " +
                                "just the same: purse, rank and record.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GoldButton(
                                text = "Yes, simulate it",
                                onClick = onSimulate,
                                modifier = Modifier.weight(1f)
                            )
                            MenuButton(
                                label = "No, I'll fight it",
                                onClick = { confirmSimulate = false },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (isFightWeek) {
            Spacer(modifier = Modifier.height(16.dp))
            GoldButton(
                text = "⚖️ WEIGH IN — FIGHT TONIGHT",
                onClick = onFightWeek,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // v2.2: the explicit way out of fight week. An ordinary
        // fight can be forfeited on purpose — it counts as a loss
        // and pays no purse, the same price as missing it. A
        // tournament bout has no forfeit button here: it is called
        // off from Career, so the competition is marked out too.
        if (isFightWeek && fight.tournamentTag == null &&
            onForfeit != null
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            if (!confirmForfeit) {
                MenuButton(
                    label = "Forfeit this fight",
                    onClick = { confirmForfeit = true }
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = NavySurface
                    ),
                    border = BorderStroke(1.dp, Color(0xFFFF5252))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Forfeit it?",
                            color = Color(0xFFFF5252),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You are choosing not to fight " +
                                "${opponent.name}. It counts as a " +
                                "loss on your record, and there is " +
                                "no purse for a fight that never " +
                                "happens. The booking leaves the " +
                                "books for good.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MenuButton(
                                label = "Yes, forfeit it",
                                onClick = onForfeit,
                                modifier = Modifier.weight(1f)
                            )
                            GoldButton(
                                text = "No, I'll fight",
                                onClick = { confirmForfeit = false },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
