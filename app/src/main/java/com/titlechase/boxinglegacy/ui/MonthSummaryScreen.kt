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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.MonthSummary
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenHint
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle

private val monthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

/**
 * Month summary: what changed when the month advanced — living
 * expenses, condition, ageing, and the newest world headlines.
 */
@Composable
fun MonthSummaryScreen(summary: MonthSummary, onContinue: () -> Unit) {
    val monthName = monthNames.getOrElse(summary.month - 1) { "" }

    // No Back here: the month has advanced, and CONTINUE is the only
    // way forward (to the interview, or the dashboard). The screen
    // still wears the Dashboard section's colours.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.DASHBOARD.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        SectionHeader(
            section = SectionId.DASHBOARD,
            title = "Month $monthName ${summary.year}"
        )

        Spacer(modifier = Modifier.height(16.dp))

        ScreenHint(
            text = "Check what the month cost you and what changed, " +
                "then carry on into the next one."
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val signed = if (summary.moneyChange >= 0) {
                    "+${summary.moneyChange}"
                } else {
                    summary.moneyChange.toString()
                }
                Text(
                    text = "Money: $signed",
                    color = Color.White,
                    fontSize = 16.sp
                )

                // v2 accurate money: every dollar in and out this
                // month, with the running month total alongside —
                // the total starts at $0 and must end on the Money
                // line above.
                if (summary.moneyLines.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SectionTitle(text = "Money breakdown")
                    Spacer(modifier = Modifier.height(4.dp))
                    var running = 0L
                    for (line in summary.moneyLines) {
                        running += line.amount
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = line.label,
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = (if (line.amount >= 0) "+" else "-") +
                                    "$${kotlin.math.abs(line.amount)}",
                                color = if (line.amount >= 0) {
                                    Color(0xFF66BB6A)
                                } else {
                                    Color(0xFFFF8A65)
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = (if (running >= 0) "+" else "-") +
                                    "$${kotlin.math.abs(running)}",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val conditionText = if (summary.conditionChange == 0) {
                    "Condition: unchanged"
                } else {
                    val signed = if (summary.conditionChange > 0) {
                        "+${summary.conditionChange}"
                    } else {
                        summary.conditionChange.toString()
                    }
                    "Condition: $signed"
                }
                Text(
                    text = conditionText,
                    color = Color.White,
                    fontSize = 16.sp
                )

                if (summary.ageChanged) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You turned a year older.",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                // Milestone 4: monthly finance and staff notes.
                for (note in summary.notes) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• $note",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                if (summary.interview != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "A reporter is waiting for you after this — " +
                            "someone wants a word.",
                        color = Gold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                SectionTitle(text = "Headlines")

                Spacer(modifier = Modifier.height(8.dp))

                for (headline in summary.headlines) {
                    Text(
                        text = "• $headline",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        GoldButton(
            text = "CONTINUE",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
