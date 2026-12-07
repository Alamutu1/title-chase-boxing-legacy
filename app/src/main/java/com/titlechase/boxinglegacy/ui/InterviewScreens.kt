package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.ScreenHint
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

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
    // No Back here: the interview must be answered to move on. The
    // screen still wears the News section's colours.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.NEWS.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(section = SectionId.NEWS, title = "A Reporter Catches You")
        ScreenHint(
            text = "Pick the answer that sounds like you, and check " +
                "what each one brings before you say it."
        )
        Text(
            text = scenario.moment.displayName,
            color = TextSecondary,
            fontSize = 14.sp
        )
        Text(
            text = scenario.question,
            color = TextPrimary,
            fontSize = 18.sp
        )
        for (choice in scenario.choices) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onAnswer(choice) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = choice.text,
                        color = TextPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = choice.consequence,
                        color = Gold,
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
            .background(SectionId.FIGHT.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(section = SectionId.FIGHT, title = "Press Conference")
        ScreenHint(
            text = "Choose your words to build hype: more hype means " +
                "a bigger purse."
        )
        Text(
            text = "You and $opponentName face the press before the big " +
                "fight. Hype grows the purse: every 10 hype adds 5% to " +
                "your purse.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Text(
            text = "Hype: $currentHype / 100",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        for (choice in PressChoice.entries) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onChoice(choice) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = choice.displayName,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = choice.description,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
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
                        color = Gold,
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
