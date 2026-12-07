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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.MenuButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenHint
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.StatTile
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

private fun resultTitle(outcome: FightOutcome): String = when {
    outcome.draw -> "DRAW"
    outcome.playerWon -> "VICTORY!"
    else -> "DEFEAT"
}

private fun resultLine(
    outcome: FightOutcome,
    playerName: String,
    opponentName: String
): String = when {
    outcome.draw -> "After ${outcome.totalRounds} rounds, the judges " +
        "could not separate the two men. A draw."
    outcome.method == FightMethod.KO || outcome.method == FightMethod.TKO ->
        if (outcome.playerWon) {
            "After a count of ten, your winner by ${outcome.method.displayName}... $playerName!"
        } else {
            "After a count of ten, your winner by ${outcome.method.displayName}... $opponentName!"
        }
    outcome.playerWon -> "Your winner by ${outcome.method.displayName}... $playerName!"
    else -> "Your winner by ${outcome.method.displayName}... $opponentName!"
}

private fun narrativeQuote(outcome: FightOutcome, opponentName: String): String =
    when {
        outcome.draw -> "Neither man gave an inch, and the crowd is on its " +
            "feet for both of them."
        outcome.playerWon && (outcome.method == FightMethod.KO ||
            outcome.method == FightMethod.TKO) ->
            "The noise hits you like a physical force! What an EXPLOSIVE " +
                "finish in just ${outcome.endRound} rounds!"
        outcome.playerWon -> "You boxed beautifully tonight — the crowd " +
            "knows it watched a real fighter."
        else -> "A hard night. $opponentName was the better man tonight, " +
            "but the crowd knows you will be back."
    }

/**
 * v2: the fight's story, one line per real event — only when it
 * happened, and only from the outcome's own numbers. Never invents
 * a count that did not happen. The rise count quoted is the last
 * beaten count of the fight (lastRiseAt); when both men were dropped,
 * both lines quote that same last rise.
 */
private fun fightStoryLines(outcome: FightOutcome, opponentName: String): List<String> {
    val story = mutableListOf<String>()
    if (outcome.countOut) {
        story += "Counted out at 10 in round ${outcome.endRound}."
    } else if (outcome.oppKnockdowns > 0) {
        val times = when (outcome.oppKnockdowns) {
            1 -> "once"
            2 -> "twice"
            else -> "${outcome.oppKnockdowns} times"
        }
        val beaten = if (outcome.lastRiseAt > 0) {
            " — beaten at the count of ${outcome.lastRiseAt}."
        } else {
            "."
        }
        story += "Dropped $opponentName $times$beaten"
    }
    if (outcome.playerCountOut) {
        story += "You were counted out at 10 in round ${outcome.endRound}."
    } else if (outcome.playerKnockdowns > 0) {
        val times = when (outcome.playerKnockdowns) {
            1 -> "once"
            2 -> "twice"
            else -> "${outcome.playerKnockdowns} times"
        }
        val beaten = if (outcome.lastRiseAt > 0) {
            " and beat the count at ${outcome.lastRiseAt}."
        } else {
            "."
        }
        story += "You were dropped $times$beaten"
    }
    if (outcome.oppCut) story += "Cut $opponentName over the eye."
    if (outcome.playerCut) story += "Cut over the left eye."
    if (outcome.oppSwelling) story += "His eye swelled shut."
    if (outcome.playerSwelling) story += "Your eye swelled shut."
    if (outcome.lingeringInjury != null) {
        story += "You picked up a ${outcome.lingeringInjury} that will " +
            "need a month to heal."
    }
    return story
}

private fun fanReactions(outcome: FightOutcome, playerName: String): List<String> {
    return if (outcome.controversial && !outcome.playerWon) {
        // Robbed: the fans are angry at the judges, not at him.
        listOf(
            "\"ROBBERY! $playerName won that fight and everyone here knows it!\"",
            "\"Those judges should never work again. Run it back!\"",
            "\"We are with you, champ — the rematch settles it!\""
        )
    } else if (outcome.playerWon) {
        listOf(
            "\"$playerName is the real deal. That finish was unreal!\"",
            "\"I was there the night he arrived. Remember the name!\"",
            "\"Give him the champion next — he is ready!\""
        )
    } else if (outcome.draw) {
        listOf(
            "\"A draw? Nobody in this arena agrees with that.\"",
            "\"Run it back! We need a rematch!\""
        )
    } else {
        listOf(
            "\"Tough night for $playerName, but he showed heart.\"",
            "\"He will learn from this. The climb continues.\""
        )
    }
}

/**
 * Victory/defeat screen: narrative, result line, trainer and manager
 * quotes, Compubox table, purse split, career totals, ranking climb,
 * rivalry heat preview, fan reactions, and the highlight-reel hook.
 */
@Composable
fun FightResultScreen(
    career: CareerState,
    outcome: FightOutcome,
    session: FightSession,
    onContinue: () -> Unit,
    onRematch: () -> Unit = {}
) {
    val opponent = session.opponent
    val playerName = career.fighter.name
    // No Back here: the fight is over and CONTINUE is the only way
    // forward (to the interview, or the dashboard). The screen still
    // wears the Fight section's red-tinted background.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.FIGHT.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SectionHeader(section = SectionId.FIGHT, title = resultTitle(outcome))
        ScreenHint(
            text = "Look over the result and the scorecards, then carry " +
                "on, or call for the rematch."
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Month ${career.month}, ${career.year}",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = narrativeQuote(outcome, opponent.name),
            color = TextPrimary,
            fontSize = 15.sp,
            fontStyle = FontStyle.Italic
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = resultLine(outcome, playerName, opponent.name),
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        if (outcome.method != FightMethod.KO &&
            outcome.method != FightMethod.TKO
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Scorecards: ${outcome.scorecardTexts.joinToString(", ")}",
                color = TextPrimary,
                fontSize = 14.sp
            )
            // v2 scoring fix: every judge's card, round by round, so
            // the player can see exactly how each round was scored —
            // and which judge got one wrong.
            if (outcome.scorecards.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                SectionTitle(
                    text = "The Judges' Cards — Round by Round",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                for (card in outcome.scorecards) {
                    val totalP = card.playerScores.sum()
                    val totalO = card.oppScores.sum()
                    Text(
                        text = "${card.judgeName}: $totalP-$totalO",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = card.playerScores.indices.joinToString(" · ") { r ->
                            "R${r + 1} ${card.playerScores[r]}-${card.oppScores[r]}"
                        },
                        color = TextPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
        }
        if (outcome.controversial) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "CONTROVERSIAL DECISION — most ringside observers " +
                    "scored it the other way. The press is calling it a " +
                    "robbery, the fans are furious at the judges, and the " +
                    "rematch writes itself.",
                color = Color(0xFFE53935),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        // v2: the fight story — knockdowns, counts, cuts, swelling.
        val story = fightStoryLines(outcome, opponent.name)
        if (story.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            SectionTitle(text = "The Fight Story", modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            for (line in story) {
                Text(
                    text = "• $line",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${career.trainerName} (Trainer):",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (outcome.playerWon) {
                        "\"A good night's work. I like what I'm seeing — " +
                            "we're going to do big things together.\""
                    } else {
                        "\"We learn from this and we come back stronger. " +
                            "Back to the gym on Monday.\""
                    },
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${career.managerName} (Manager):",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (outcome.playerWon) {
                        "\"WOW! That was SPECTACULAR! The highlight reels " +
                            "are going to be playing this for WEEKS!\""
                    } else {
                        "\"Tough one. We regroup, we rebuild, and we get " +
                            "you the right fight next.\""
                    },
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Compubox", modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val stats = outcome.stats
                @Composable
                fun compuRow(
                    label: String,
                    playerValue: String,
                    oppValue: String
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = playerValue, color = TextPrimary, fontSize = 13.sp)
                        Text(text = label, color = TextSecondary, fontSize = 13.sp)
                        Text(text = oppValue, color = TextPrimary, fontSize = 13.sp)
                    }
                }
                compuRow(
                    "Total Punches",
                    "${stats.playerLanded}/${stats.playerThrown}",
                    "${stats.oppLanded}/${stats.oppThrown}"
                )
                compuRow(
                    "Jabs",
                    stats.playerJabs.toString(),
                    stats.oppJabs.toString()
                )
                compuRow(
                    "Power Punches",
                    stats.playerPower.toString(),
                    stats.oppPower.toString()
                )
                compuRow(
                    "Counters Landed",
                    stats.playerCounters.toString(),
                    stats.oppCounters.toString()
                )
                compuRow(
                    "Knockdowns",
                    stats.playerKnockdowns.toString(),
                    stats.oppKnockdowns.toString()
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Purse", modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        // The real split from the fight, never a guessed percentage:
        // gross in, each cut out, and what the fighter kept.
        val gross = if (outcome.purseGross > 0) {
            outcome.purseGross
        } else {
            outcome.playerPurse
        }
        val net = if (outcome.purseNet > 0) {
            outcome.purseNet
        } else {
            outcome.playerPurse
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                @Composable
                fun purseRow(
                    label: String,
                    value: String,
                    bold: Boolean = false,
                    valueColor: Color = TextPrimary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = if (bold) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )
                        Text(
                            text = value,
                            color = valueColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                purseRow("Gross purse", "$${gross}")
                if (outcome.trainerCut > 0) {
                    purseRow(
                        "Trainer cut (${outcome.trainerCutPct}%)",
                        "-$${outcome.trainerCut}",
                        valueColor = Color(0xFFFF8A65)
                    )
                }
                if (outcome.managerCut > 0) {
                    purseRow(
                        "Manager cut (${outcome.managerCutPct}%)",
                        "-$${outcome.managerCut}",
                        valueColor = Color(0xFFFF8A65)
                    )
                }
                if (outcome.promoterCut > 0) {
                    purseRow(
                        "Promoter cut" +
                            (outcome.promoterName?.let { " — $it" } ?: ""),
                        "-$${outcome.promoterCut}",
                        valueColor = Color(0xFFFF8A65)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                purseRow(
                    "You keep",
                    "$${net}",
                    bold = true,
                    valueColor = Color(0xFF66BB6A)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "${opponent.name} purse",
                value = "$${outcome.oppPurse}",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "Net Worth",
                value = "$${career.netWorth}",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "New Ranking",
                value = "#${outcome.newRank} (was #${outcome.oldRank})",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                HighlightReel2D(
                    bestPunch = outcome.bestPunch,
                    playerName = playerName,
                    oppName = opponent.name
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val settledBlood = (session.badBlood - 20).coerceAtLeast(0)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "RIVALRY HEAT",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bad Blood with ${opponent.name} now sits at " +
                        "$settledBlood/100. The rivalry lives on — " +
                        "a rematch can reignite it any time.",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "FAN REACTIONS",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                for (reaction in fanReactions(outcome, playerName)) {
                    Text(
                        text = reaction,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (outcome.controversial) {
            GoldButton(
                text = "🥊 DEMAND A REMATCH",
                onClick = onRematch,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        GoldButton(
            text = "Continue",
            onClick = onContinue,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

private fun interviewConsequence(choice: InterviewChoice): String = when (choice) {
    InterviewChoice.HUMBLE -> "+40 followers"
    InterviewChoice.BRASH -> "+120 followers"
    InterviewChoice.MILK_KO -> "+80 followers"
    InterviewChoice.TRASH_RIVAL -> "+30 followers, +15 Bad Blood with the beaten rival"
    InterviewChoice.CALL_OUT -> "+20 followers, then pick who to call out"
}

/**
 * Post-fight interview: the five mic choices with real consequences shown
 * as numbers. Call Out shows the rank-gated list; blocked targets are
 * greyed out with the reason.
 */
@Composable
fun InterviewScreen(
    career: CareerState,
    session: FightSession,
    callOutOptions: List<Pair<Opponent, String?>>,
    onInterview: (InterviewChoice) -> Unit,
    onCallOut: (Opponent) -> Unit,
    onSkip: () -> Unit
) {
    val opponent = session.opponent
    val outcome = session.outcome
    var showCallOuts by remember { mutableStateOf(false) }
    // No Back here: the interview must be answered or skipped to move
    // on. The screen still wears the Fight section's colours.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.FIGHT.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SectionHeader(section = SectionId.FIGHT, title = "The Winner Speaks")
        ScreenHint(
            text = "Pick what to say on the mic, then call out your " +
                "next opponent if you want one."
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "You beat ${opponent.name} by " +
                "${outcome?.method?.displayName ?: "decision"}. The mic is yours.",
            color = TextPrimary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        for (choice in InterviewChoice.entries) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    TextButton(
                        onClick = {
                            if (choice == InterviewChoice.CALL_OUT) {
                                showCallOuts = !showCallOuts
                            } else {
                                onInterview(choice)
                            }
                        }
                    ) {
                        Text(
                            text = choice.displayName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${choice.description} (${interviewConsequence(choice)})",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                }
            }
        }
        if (showCallOuts) {
            Spacer(modifier = Modifier.height(8.dp))
            SectionTitle(text = "Call out who's next", modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You can only call out a fighter near your rank — " +
                    "about 50 places above, one tier up.",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            for ((target, blockedReason) in callOutOptions) {
                val blocked = blockedReason != null
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (blocked) {
                            NavySurface
                        } else {
                            com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "#${target.rank} ${target.name} " +
                                "(${target.recordText()})",
                            color = if (blocked) TextSecondary else TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (blocked) {
                            Text(
                                text = blockedReason ?: "",
                                color = Color(0xFFE53935),
                                fontSize = 12.sp
                            )
                        } else {
                            TextButton(onClick = { onCallOut(target) }) {
                                Text(
                                    text = "Call him out",
                                    color = Gold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onSkip, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(text = "Skip the interview", color = Gold, fontSize = 14.sp)
        }
    }
}
