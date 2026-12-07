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
import com.titlechase.boxinglegacy.model.CareerState

/**
 * Milestone 4: the rivalries screen. Rivalries never expire — heat only
 * moves, and it falls when a fight settles it. Fights fought against a
 * rival are tracked, so rematches and trilogies show up here.
 */
@Composable
fun RivalriesScreen(
    career: CareerState,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Rivalries",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Rivalries last your whole career unless settled in the " +
                "ring — and they can reignite as a rematch or a trilogy. " +
                "Bad Blood falls after a fight, but the rivalry never " +
                "disappears.",
            fontSize = 14.sp
        )
        if (career.rivalries.isEmpty()) {
            Text(
                text = "No rivals yet. Win fights, talk trash, and someone " +
                    "will hate you soon enough.",
                fontSize = 14.sp
            )
        }
        for (rivalry in career.rivalries.sortedByDescending { it.badBlood }) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = rivalry.opponentName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Bad Blood: ${rivalry.badBlood} / 100",
                        fontSize = 14.sp
                    )
                    val series = when (rivalry.fights) {
                        0 -> "No fights yet — the grudge is all talk so far."
                        1 -> "One fight fought. A rematch is brewing."
                        2 -> "Two fights fought — this is a trilogy now."
                        else -> "${rivalry.fights} fights fought. A real rivalry."
                    }
                    Text(text = series, fontSize = 14.sp)
                    if (rivalry.badBlood >= 70) {
                        Text(
                            text = "This one is personal. The crowd wants " +
                                "to see it settled.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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
