package com.titlechase.boxinglegacy.ui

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CampFocus
import com.titlechase.boxinglegacy.model.CampLength
import com.titlechase.boxinglegacy.model.CampResult
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Style

/**
 * Milestone 4: the training camp screen. One camp per month: pick a focus,
 * a length, and a sparring partner who mimics the next opponent. The diary
 * shows what happened in camp, including the trainer's advice.
 */
@Composable
fun TrainingCampScreen(
    career: CareerState,
    opponentStyle: Style?,
    onRunCamp: (CampFocus, CampLength, Style?) -> CampResult?,
    onBack: () -> Unit
) {
    var focus by remember { mutableStateOf(CampFocus.POWER) }
    var length by remember { mutableStateOf(CampLength.FOUR_WEEKS) }
    var sparring by remember { mutableStateOf<Style?>(null) }
    var result by remember { mutableStateOf<CampResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Training Camp",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "One camp per month. Longer camps give more, but tire " +
                "you out and risk injury. A sparring partner who fights " +
                "like your next opponent sharpens your accuracy and defence.",
            fontSize = 14.sp
        )
        if (career.trainer != null) {
            Text(
                text = "Trainer: ${career.trainer.name} " +
                    "(${career.trainer.tier.displayName}, " +
                    "${career.trainer.specialty.displayName} specialist)",
                fontSize = 14.sp
            )
        }
        Text(
            text = "Your gym: ${career.gymLevel.displayName}",
            fontSize = 14.sp
        )

        val shown = result
        if (shown == null) {
            Text(text = "Camp focus", fontWeight = FontWeight.Bold)
            for (candidate in CampFocus.entries) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { focus = candidate }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = (if (candidate == focus) "● " else "○ ") +
                                candidate.displayName,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = candidate.description, fontSize = 13.sp)
                        Text(
                            text = candidate.deltas.entries.joinToString(", ") {
                                "${it.key.displayName} " +
                                    (if (it.value >= 0) "+" else "") + it.value
                            },
                            fontSize = 13.sp
                        )
                        if (career.trainer != null &&
                            candidate.specialty == career.trainer.specialty
                        ) {
                            Text(
                                text = "Trainer bonus: +" +
                                    career.trainer.tier.campBonus +
                                    " to gains in this focus",
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Text(text = "Camp length", fontWeight = FontWeight.Bold)
            for (candidate in CampLength.entries) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { length = candidate }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = (if (candidate == length) "● " else "○ ") +
                                candidate.displayName,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gains x${candidate.gainMult} · " +
                                "Fatigue -${candidate.fatigue} condition · " +
                                "Injury risk ${candidate.injuryChance * 100}% · " +
                                "Cost $${candidate.cost}",
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Text(text = "Sparring partner", fontWeight = FontWeight.Bold)
            Text(
                text = "Pick a partner who fights like your next opponent " +
                    "(${opponentStyle?.displayName ?: "no fight arranged"}) " +
                    "for +1 Accuracy and +1 Defence.",
                fontSize = 13.sp
            )
            for (candidate in Style.entries) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { sparring = candidate }
                ) {
                    Text(
                        text = (if (candidate == sparring) "● " else "○ ") +
                            candidate.displayName,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { result = onRunCamp(focus, length, sparring) },
                enabled = !career.campDoneThisMonth &&
                    career.cash >= length.cost,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (career.campDoneThisMonth) {
                        "Camp already done this month"
                    } else if (career.cash < length.cost) {
                        "Not enough cash ($${length.cost} needed)"
                    } else {
                        "Run camp — $${length.cost}"
                    }
                )
            }
        } else {
            Text(text = "Camp diary", fontWeight = FontWeight.Bold)
            for (entry in shown.diary) {
                Text(text = "• $entry", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Results", fontWeight = FontWeight.Bold)
            for ((key, delta) in shown.deltas) {
                Text(
                    text = "${key.displayName} " +
                        (if (delta >= 0) "+" else "") + delta,
                    fontSize = 14.sp
                )
            }
            Text(
                text = "Condition ${shown.conditionDelta} · " +
                    if (shown.followersDelta > 0) {
                        "+${shown.followersDelta} fans"
                    } else {
                        "No new fans"
                    },
                fontSize = 14.sp
            )
            if (shown.injury != null) {
                Text(
                    text = "Injury: ${shown.injury.displayName} — " +
                        "${shown.injury.monthsLeft} month(s) out. " +
                        "Your doctor will speed recovery.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Back to dashboard")
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }
}
