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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.CampFocus
import com.titlechase.boxinglegacy.model.CampLength
import com.titlechase.boxinglegacy.model.CampResult
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 4: the training camp screen. One camp per month: pick a focus,
 * a length, and a sparring partner who mimics the next opponent. The diary
 * shows what happened in camp, including the trainer's advice.
 *
 * Milestone 6 (v2): before the camp runs, the player gets a drill step —
 * a quick timing drill, or skip for the standard bonus. The drill score
 * travels through [onRunCamp] as the fourth argument (null = skipped).
 */
@Composable
fun TrainingCampScreen(
    career: CareerState,
    opponentStyle: Style?,
    onRunCamp: (CampFocus, CampLength, Style?, Int?) -> CampResult?,
    onBack: () -> Unit,
    /** v2 scheduling: the man this camp is building towards. */
    opponentName: String? = null,
    /** v2.3: projected gains for the current picks. Defaults to no
     * preview so existing callers keep compiling. */
    onPreviewGains: (CampFocus, CampLength, Style?) -> Map<AttributeKey, Pair<Int, Int>> =
        { _, _, _ -> emptyMap() }
) {
    var focus by remember { mutableStateOf(CampFocus.POWER) }
    var length by remember { mutableStateOf(CampLength.FOUR_WEEKS) }
    var sparring by remember { mutableStateOf<Style?>(null) }
    var result by remember { mutableStateOf<CampResult?>(null) }
    var drillStage by remember { mutableStateOf(DrillStage.NONE) }

    ScreenScaffold(
        section = SectionId.TRAINING,
        onBack = onBack,
        hint = "Choose a focus and a camp length, then work through " +
            "each week to get ready for your next fight."
    ) {
        SectionHeader(section = SectionId.TRAINING, title = "Training Camp")

        Spacer(modifier = Modifier.height(16.dp))
        // v2 scheduling: the camp is FOR someone — say who.
        if (opponentName != null) {
            Text(
                text = "🥊 Preparing for $opponentName",
                color = Color(0xFFFF8A3D),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Text(
            text = "One camp per month. Longer camps give more, but tire " +
                "you out and risk injury. A sparring partner who fights " +
                "like your next opponent sharpens your accuracy and defence.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        if (career.trainer != null) {
            Text(
                text = "Trainer: ${career.trainer.name} " +
                    "(${career.trainer.tier.displayName}, " +
                    "${career.trainer.specialty.displayName} specialist)",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }
        Text(
            text = "Your gym: ${career.gymLevel.displayName}",
            color = TextPrimary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(12.dp))
        val shown = result
        if (shown == null && drillStage != DrillStage.NONE) {
            // Milestone 6 (v2): the drill step runs before the camp.
            // A drill result (or a skip) is what starts the camp.
            when (drillStage) {
                DrillStage.PICKER -> DrillPicker(
                    onPick = { kind ->
                        drillStage = if (kind == DrillKind.HEAVY_BAG) {
                            DrillStage.HEAVY_BAG
                        } else {
                            DrillStage.SPEED_BAG
                        }
                    },
                    onSkip = {
                        result = onRunCamp(focus, length, sparring, null)
                        drillStage = DrillStage.NONE
                    }
                )
                DrillStage.HEAVY_BAG -> HeavyBagDrill(
                    onDone = { score ->
                        result = onRunCamp(focus, length, sparring, score)
                        drillStage = DrillStage.NONE
                    },
                    onSkip = {
                        result = onRunCamp(focus, length, sparring, null)
                        drillStage = DrillStage.NONE
                    }
                )
                DrillStage.SPEED_BAG -> SpeedBagDrill(
                    onDone = { score ->
                        result = onRunCamp(focus, length, sparring, score)
                        drillStage = DrillStage.NONE
                    },
                    onSkip = {
                        result = onRunCamp(focus, length, sparring, null)
                        drillStage = DrillStage.NONE
                    }
                )
                DrillStage.NONE -> Unit
            }
        } else if (shown == null) {
            Text(
                text = "Camp focus",
                color = Gold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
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

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Camp length",
                color = Gold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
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

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Sparring partner",
                color = Gold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pick a partner who fights like your next opponent " +
                    "(${opponentStyle?.displayName ?: "no fight arranged"}) " +
                    "for +1 Accuracy and +1 Defence.",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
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

            // v2.3: projected gains for the current picks, before the
            // player commits. The preview includes the trainer-bond
            // bonus but not the drill factor or a camp incident, so
            // the note underneath says so. Gains first, then losses.
            val previewRows = onPreviewGains(focus, length, sparring)
                .entries
                .mapNotNull { (key, values) ->
                    val delta = values.second - values.first
                    if (delta == 0) null else Triple(key, values, delta)
                }
                .sortedByDescending { it.third }
            if (previewRows.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "PROJECTED GAINS",
                    color = Gold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                for ((key, values, delta) in previewRows) {
                    Text(
                        text = "${key.displayName} ${values.first} → " +
                            "${values.second} " +
                            if (delta > 0) {
                                "(+$delta)"
                            } else {
                                "(−${-delta})"
                            },
                        color = if (delta > 0) {
                            Color(0xFF66BB6A)
                        } else {
                            Color(0xFFE53935)
                        },
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Projected before you commit — nail the " +
                        "drills in camp to get the full gain shown " +
                        "here, and a great sparring session can add " +
                        "a little more.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { drillStage = DrillStage.PICKER },
                enabled = !career.campDoneThisMonth &&
                    career.cash >= length.cost,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (career.campDoneThisMonth) {
                        "Camp already done this month"
                    } else if (career.cash < length.cost) {
                        "Can't afford — $${length.cost}"
                    } else {
                        "Start camp — $${length.cost}"
                    }
                )
            }
        } else {
            Text(
                text = "Camp diary",
                color = Gold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            for (entry in shown.diary) {
                Text(
                    text = "• $entry",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Results",
                color = Gold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            for ((key, delta) in shown.deltas) {
                Text(
                    text = "${key.displayName} " +
                        (if (delta >= 0) "+" else "") + delta,
                    color = TextPrimary,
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
                color = TextPrimary,
                fontSize = 14.sp
            )
            if (shown.injury != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Injury: ${shown.injury.displayName} — " +
                        "${shown.injury.monthsLeft} month(s) out. " +
                        "Your doctor will speed recovery.",
                    color = Color(0xFFFF5252),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Back to dashboard")
            }
        }
    }
}

/** Milestone 6 (v2): which step of the pre-camp drills is showing. */
private enum class DrillStage {
    NONE, PICKER, HEAVY_BAG, SPEED_BAG
}
