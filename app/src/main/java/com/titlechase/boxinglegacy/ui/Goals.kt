package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.careerGoals
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 6 (v2): career goals. Each goal is generated from the
 * real career state — an "avenge a loss" goal only appears after a
 * real loss, naming the real opponent. Completed goals are gold with
 * a check; incomplete ones show their progress. Every completed goal
 * is worth +10 legacy.
 */
@Composable
fun GoalsScreen(
    career: CareerState,
    world: WorldState,
    onBack: () -> Unit
) {
    val goals = careerGoals(career, world)
    val completed = goals.count { it.isComplete }

    ScreenScaffold(
        section = SectionId.GOALS,
        onBack = onBack,
        hint = "Chase the goals on this list: every one you finish " +
            "adds to your legacy."
    ) {
        SectionHeader(section = SectionId.GOALS, title = "Career Goals")

        Spacer(modifier = Modifier.height(16.dp))
        SectionCard(section = SectionId.GOALS) {
            Text(
                text = "🏆 Legacy +${completed * 10} from goals",
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$completed of ${goals.size} goals complete. " +
                    "Every goal finished adds 10 to your legacy.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        for (goal in goals) {
            SectionCard(section = SectionId.GOALS) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (goal.isComplete) {
                            "✓ ${goal.title}"
                        } else {
                            goal.title
                        },
                        color = if (goal.isComplete) {
                            Gold
                        } else {
                            TextPrimary
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = goal.description,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (goal.isComplete) {
                        Text(
                            text = "COMPLETE — ${goal.progressText}",
                            color = Color(0xFF66BB6A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = goal.progressText,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { goal.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SectionId.GOALS.accent,
                            trackColor = NavySurfaceLight
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
