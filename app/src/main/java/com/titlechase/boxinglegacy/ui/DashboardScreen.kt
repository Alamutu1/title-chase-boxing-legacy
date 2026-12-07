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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.ui.theme.AttributeBar
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.MenuButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.StatTile

/**
 * Dashboard menu destinations. Each destination names the screen it opens
 * and the milestone in which that screen arrives.
 */
enum class MenuDestination(val title: String, val milestone: Int) {
    PERSONAL_NEWS("Personal News", 2),
    FINANCE("Finance", 4),
    CAREER("Career", 2),
    RIVALRIES("Rivalries", 4),
    BOXING_NEWS("Boxing News", 2),
    RANKINGS("Rankings", 2),
    ARRANGE_FIGHT("Arrange Fight", 3),
    ADVANCE_MONTH("Advance Month", 2),
    TRAINING_CAMP("Training Camp", 4),
    SAVE_LOAD("Save / Load", 5),
    COMPETITIONS("Competitions", 5),
    DYNASTY("Dynasty & Legacy", 5),
    AMATEUR("Amateur Career", 5),
    RING_WALK("Ring Walk", 5),
    STABLE("My Stable", 5),
    PROMOTER("Promoter", 5)
}

/**
 * Main dashboard: boxer header card, the 12 attribute bars, stat tiles,
 * and the menu grid. Vertically scrollable on a dark navy background.
 */
@Composable
fun DashboardScreen(
    career: CareerState,
    onMenu: (MenuDestination) -> Unit,
    onNewCareer: () -> Unit
) {
    val fighter = career.fighter
    val menuDestinations = MenuDestination.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "TITLE CHASE",
            color = Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Boxer header card.
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = fighter.name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                if (fighter.nickname.isNotBlank()) {
                    Text(
                        text = "\"${fighter.nickname}\"",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${fighter.age} • ${fighter.style.displayName} • " +
                        "${fighter.stance.displayName} • ${fighter.division.displayName}",
                    color = Color.White,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Record: ${fighter.record.wins}-${fighter.record.losses}-" +
                        "${fighter.record.draws} (${fighter.record.kos} KOs)",
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    text = fighter.talentLabel,
                    color = Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Rank #${career.rank}",
                    color = Color.White,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Trainer: ${career.trainerName} (+3 in fights)",
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    text = "Manager: ${career.managerName}",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Attributes", modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(8.dp))

        for ((attribute, value) in fighter.attributes.toList()) {
            AttributeBar(
                label = attribute.displayName,
                value = value,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stat tiles in a 2-column grid.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "Net Worth",
                value = "$${"%,d".format(career.netWorth)}",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Condition",
                value = "${career.condition}%",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "Rank",
                value = "#${career.rank}",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Followers",
                value = career.followers.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle(text = "Menu", modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(8.dp))

        // Menu buttons in a 2-column grid.
        for (row in menuDestinations.chunked(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (destination in row) {
                    MenuButton(
                        label = destination.title,
                        onClick = { onMenu(destination) },
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
                // Keep the grid aligned if a row ever has an odd item.
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onNewCareer,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "Start a new career",
                color = Gold,
                fontSize = 14.sp
            )
        }
    }
}
