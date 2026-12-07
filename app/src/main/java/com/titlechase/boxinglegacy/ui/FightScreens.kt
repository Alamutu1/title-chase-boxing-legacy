package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CornerChoice
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.WeighInChoice
import com.titlechase.boxinglegacy.model.experienceLabel
import com.titlechase.boxinglegacy.model.managerBadge
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.MenuButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "ARRANGE FIGHT",
            color = Gold,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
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
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(text = "Back to dashboard", color = Gold, fontSize = 14.sp)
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "THE WEIGH-IN",
            color = Gold,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Gym back room, a scale and a handful of onlookers.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${career.fighter.name} — ${career.fighter.weightLbs} lbs",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Camp: Solid",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${opponent.name} — ${opponent.weightLbs} lbs",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Camp: Solid",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle(text = "Bad Blood", modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Bad Blood", color = Color(0xFFE53935), fontSize = 13.sp)
            Text(text = "Cordial", color = Color(0xFF4CAF50), fontSize = 13.sp)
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
        val weightDiff = career.fighter.weightLbs - opponent.weightLbs
        val weightLine = when {
            weightDiff > 5 -> "You outweigh him by $weightDiff lbs and look the stronger man."
            weightDiff < -5 -> "He outweighs you by ${-weightDiff} lbs — you will need your speed tonight."
            else -> "The two of you are near identical on the scales."
        }
        Text(
            text = "The two men step onto the scale in front of the small crowd. $weightLine " +
                "Your trainer watches every move ${opponent.name} makes.",
            color = TextPrimary,
            fontSize = 14.sp
        )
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
                Column(modifier = Modifier.padding(12.dp)) {
                    TextButton(onClick = { selected = choice }) {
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
            "Stay disciplined, touch gloves and fight!"
    }
}

/** Trainer's corner line, shaped by the trainer's personality. */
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "ROUND $round OF ${session.totalRounds} STRATEGY",
            color = Gold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Coach's Corner",
                    color = Gold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = coachAdvice(opponent),
                    color = TextPrimary,
                    fontSize = 14.sp
                )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Your Camp",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Training Camp — Solid",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Opponent Camp",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${opponent.style.displayName} Camp — Solid",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    TextButton(onClick = { onStrategy(strategy) }) {
                        Text(
                            text = strategy.displayName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = strategy.description,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                }
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(text = "Back", color = Gold, fontSize = 14.sp)
        }
    }
}

/** Corner break between rounds: the cutman's three choices. */
@Composable
fun CornerScreen(
    session: FightSession,
    career: CareerState,
    onCorner: (CornerChoice) -> Unit
) {
    val round = session.currentRound
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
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
