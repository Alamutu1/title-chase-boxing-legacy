package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.StatTile
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

private enum class CareerTab(val label: String) {
    FIGHTS("Fights"),
    BOXREC("Boxrec"),
    RIVALS("Rivals")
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

/**
 * Career statistics: fight record and history, an auto-written Boxrec-style
 * bio, and the current rivalries.
 */
@Composable
fun CareerScreen(
    career: CareerState,
    onRetire: () -> Unit = {},
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(CareerTab.FIGHTS) }
    val fighter = career.fighter

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "CAREER",
            color = Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (tab in CareerTab.entries) {
                FilterChip(
                    selected = tab == selectedTab,
                    onClick = { selectedTab = tab },
                    label = { Text(text = tab.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = Color.Black,
                        containerColor = NavySurface,
                        labelColor = TextPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            CareerTab.FIGHTS -> {
                val tiles = listOf(
                    "Record" to fighter.record.display(),
                    "Knockouts" to fighter.record.kos.toString(),
                    "Win Streak" to career.winStreak.toString(),
                    "Titles Won" to "0",
                    "Ranking" to "#${career.rank}"
                )
                for (row in tiles.chunked(2)) {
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

                SectionTitle(text = "Fight History")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No fights yet — arrange your first fight in Milestone 3.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }

            CareerTab.BOXREC -> {
                val nicknamePart = if (fighter.nickname.isNotBlank()) {
                    " \"${fighter.nickname}\""
                } else {
                    ""
                }
                val bio = "${fighter.name}$nicknamePart is a ${fighter.age}-year-old " +
                    "${fighter.style.displayName} from ${fighter.country}, fighting out of " +
                    "${fighter.hometown} in the ${fighter.division.displayName} division. " +
                    "A ${fighter.stance.displayName} with a ${fighter.origin.displayName} " +
                    "background, he is rated a ${fighter.talentLabel} and holds a " +
                    "professional record of ${fighter.record.display()}. He trains under " +
                    "${career.trainerName} and is managed by ${career.managerName}. " +
                    "He begins his professional journey on ${career.difficulty.displayName} " +
                    "difficulty, with everything still to prove and a long road to the top ahead."
                Text(
                    text = bio,
                    color = TextPrimary,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(label = "Date of birth", value = "Born c. ${career.year - fighter.age}")
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(label = "Height", value = "${fighter.heightCm} cm")
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(label = "Weight", value = "${fighter.weightLbs} lbs")
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(label = "Hometown", value = fighter.hometown)
            }

            CareerTab.RIVALS -> {
                if (career.rivalries.isEmpty()) {
                    Text(
                        text = "No rivalries yet — win fights, talk trash, " +
                            "and someone will hate you soon enough.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    for (rivalry in career.rivalries) {
                        Text(
                            text = "${rivalry.opponentName} — Bad Blood " +
                                "${rivalry.badBlood} · " +
                                "${rivalry.fights} fight(s)",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!career.retired) {
            GoldButton(
                text = "RETIRE",
                onClick = onRetire,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))
        } else {
            Text(
                text = "Retired. Your story continues in Milestone 5 — " +
                    "as a trainer or a promoter.",
                color = TextSecondary,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        GoldButton(
            text = "Back",
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
