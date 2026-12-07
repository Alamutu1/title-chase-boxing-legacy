package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.FightPoster
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 6 (v2): fight posters. Every big fight — title fights and
 * grudge fights — gets a poster in gold and navy: both fighters, their
 * records, the date, the hall, and the belts at stake. Posters are
 * saved in a collection the player can look back through. A scheduled
 * but unfought big fight shows UPCOMING.
 */
@Composable
fun PostersScreen(
    posters: List<FightPoster>,
    onBack: () -> Unit
) {
    ScreenScaffold(section = SectionId.POSTERS, onBack = onBack) {
        SectionHeader(section = SectionId.POSTERS, title = "Fight Posters")

        Spacer(modifier = Modifier.height(16.dp))
        if (posters.isEmpty()) {
            Text(
                text = "No posters yet. Book a big fight — a title " +
                    "fight or a grudge fight — and its poster will " +
                    "hang here.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
        for (poster in posters) {
            PosterCard(poster = poster)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PosterCard(poster: FightPoster) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(2.dp, Gold),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "★ TITLE CHASE ★",
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when (poster.kind) {
                    "TITLE" -> "CHAMPIONSHIP FIGHT"
                    "FINAL" -> "TOURNAMENT FINAL"
                    else -> "GRUDGE FIGHT"
                },
                color = SectionId.POSTERS.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = poster.playerName,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily
                    )
                    Text(
                        text = poster.playerRecord,
                        color = Gold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "VS",
                    color = Gold,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = poster.opponentName,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = poster.opponentRecord,
                        color = Gold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${monthName(poster.month)} ${poster.year} · ${poster.venue}",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (poster.belts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    for (belt in poster.belts) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .background(
                                    Gold,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🏆 $belt",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (poster.result != null) {
                            Color(0xFF2E7D32)
                        } else {
                            SectionId.POSTERS.accent
                        },
                        RoundedCornerShape(6.dp)
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = poster.result ?: "UPCOMING",
                    color = if (poster.result != null) {
                        Color.White
                    } else {
                        Color.Black
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily
                )
            }
        }
    }
}

private fun monthName(month: Int): String = when (month) {
    1 -> "January"
    2 -> "February"
    3 -> "March"
    4 -> "April"
    5 -> "May"
    6 -> "June"
    7 -> "July"
    8 -> "August"
    9 -> "September"
    10 -> "October"
    11 -> "November"
    else -> "December"
}
