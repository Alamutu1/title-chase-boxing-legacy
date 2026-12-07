package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.ImpromptuChoice
import com.titlechase.boxinglegacy.model.ImpromptuScenario
import com.titlechase.boxinglegacy.model.PressChoice

/**
 * Milestone 4: media screens.
 *
 * The impromptu interview is short and unexpected: one screen, two or
 * three choices, then back to the dashboard. Each choice shows its
 * consequences before the player picks it. The press conference runs
 * before big fights and moves a hype meter that grows the purse.
 */
@Composable
fun ImpromptuInterviewScreen(
    scenario: ImpromptuScenario,
    onAnswer: (ImpromptuChoice) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "A reporter catches you",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = scenario.moment.displayName,
            fontSize = 14.sp
        )
        Text(
            text = scenario.question,
            fontSize = 18.sp
        )
        for (choice in scenario.choices) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onAnswer(choice) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = choice.text, fontSize = 15.sp)
                    Text(
                        text = choice.consequence,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PressConferenceScreen(
    opponentName: String,
    currentHype: Int,
    onChoice: (PressChoice) -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Press Conference",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "You and $opponentName face the press before the big " +
                "fight. Hype grows the purse: every 10 hype adds 5% to " +
                "your purse.",
            fontSize = 14.sp
        )
        Text(text = "Hype: $currentHype / 100", fontSize = 18.sp)
        for (choice in PressChoice.entries) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onChoice(choice) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = choice.displayName, fontWeight = FontWeight.Bold)
                    Text(text = choice.description, fontSize = 13.sp)
                    Text(
                        text = "Hype +${choice.hypeDelta} · " +
                            if (choice.bloodDelta > 0) {
                                "Bad Blood +${choice.bloodDelta} · "
                            } else if (choice.bloodDelta < 0) {
                                "Bad Blood ${choice.bloodDelta} · "
                            } else {
                                ""
                            } +
                            "+${choice.followersDelta} fans",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        OutlinedButton(
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Skip the press conference")
        }
    }
}
