package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Personal news: status report, rankings, next fight and the trainer's
 * corner for the player's own career.
 */
@Composable
fun PersonalNewsScreen(career: CareerState, world: WorldState, onBack: () -> Unit) {
    val fighter = career.fighter

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "PERSONAL NEWS",
            color = Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = fighter.name,
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Record: ${fighter.record.display()}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = "Rank #${career.rank}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = "Age ${fighter.age} • ${fighter.hometown}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Status Report")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${fighter.name} is still waiting on a professional debut, but the " +
                "work in the gym is already turning heads. Rated a ${fighter.talentLabel}, " +
                "the young ${fighter.division.displayName} has spent the early weeks " +
                "sharpening the basics under ${career.trainerName}, who reports steady " +
                "progress in conditioning, footwork and ring craft. There is no record " +
                "to judge yet, only the promise of one, and the camp believes the " +
                "debut will come when the fundamentals are ready, not before.",
            color = TextPrimary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Rankings")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "World rank: #${career.rank}",
            color = TextPrimary,
            fontSize = 14.sp
        )
        Text(
            text = "Organisation rank: — (no title fights yet)",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Next Fight")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No fight scheduled — visit Arrange Fight (Milestone 3).",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Trainer's Corner")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = career.trainerName,
            color = Gold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "\"Keep your hands up, work the jab, and let the rest come. " +
                "The fundamentals win fights.\"",
            color = TextPrimary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        GoldButton(
            text = "Back",
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

/**
 * Boxing news: the world feed, newest first.
 */
@Composable
fun BoxingNewsScreen(world: WorldState, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "BOXING NEWS",
            color = Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        val news = world.news.sortedWith(
            compareByDescending<NewsItem> { it.year }.thenByDescending { it.month }
        )
        if (news.isEmpty()) {
            Text(
                text = "No news yet.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        } else {
            for (item in news) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavySurface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = item.headline,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.body,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Month ${item.month}, ${item.year}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GoldButton(
            text = "Back",
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
