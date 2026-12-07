package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * The quick tutorial: six cards, one idea per card, one icon and a
 * couple of short lines each. Shown once only, after the splash and
 * the story intro and BEFORE boxer creation; "Replay tutorial" in
 * Settings brings it back any time.
 *
 * Skip is visible on EVERY card and goes straight to the game.
 * Next on the last card goes to boxer creation. Its look is its
 * own: a big gold-ringed icon, a wide rounded card, and a row of
 * progress dots — nothing like the other screens' cards.
 */
private data class TutorialCard(
    val glyph: String,
    val title: String,
    val body: String
)

private val TUTORIAL_CARDS = listOf(
    TutorialCard(
        "🥊",
        "Your dashboard",
        "Your fighter, your money, your rank and your next step " +
            "all live here. Start here every time you open the game."
    ),
    TutorialCard(
        "📅",
        "Arrange a fight",
        "Pick an opponent and the fight is booked weeks ahead, " +
            "so you have time to get ready for it."
    ),
    TutorialCard(
        "🏋️",
        "Train for it",
        "Run a camp, work the drills, and spar against someone " +
            "who fights like your opponent."
    ),
    TutorialCard(
        "🔔",
        "Fight",
        "Pick your plan each round, watch your gas, and listen " +
            "to your corner between rounds."
    ),
    TutorialCard(
        "🏆",
        "Win and climb",
        "Wins move you up the rankings. Climb high enough and " +
            "belts come calling — then defend them when " +
            "challengers come."
    ),
    TutorialCard(
        "💰",
        "Mind your money",
        "Your team takes a cut of every purse, and your monthly " +
            "costs come straight out of your cash."
    )
)

@Composable
fun TutorialScreen(
    onSkip: () -> Unit,
    onDone: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val card = TUTORIAL_CARDS[page]
    val isLast = page == TUTORIAL_CARDS.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Skip is always here, top right, on every card.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onSkip) {
                Text(
                    text = "Skip →",
                    color = Gold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "HOW THE CHASE WORKS",
            color = Gold,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Six things to know before your first bell",
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        // The card: wide, deeply rounded, gold top strip, big icon
        // in a gold ring above the title.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavySurface, RoundedCornerShape(24.dp))
                .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Gold, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(
                            Gold.copy(alpha = 0.12f),
                            CircleShape
                        )
                        .border(2.dp, Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = card.glyph, fontSize = 44.sp)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = card.title,
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = card.body,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Progress dots: gold for the card you are on.
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in TUTORIAL_CARDS.indices) {
                Box(
                    modifier = Modifier
                        .size(if (i == page) 12.dp else 8.dp)
                        .background(
                            if (i == page) Gold else Gold.copy(alpha = 0.35f),
                            CircleShape
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${page + 1} of ${TUTORIAL_CARDS.size}",
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Skip again, down here beside Next, so the player
            // never has to hunt for it.
            TextButton(
                onClick = onSkip,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Skip",
                    color = Gold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            GoldButton(
                text = if (isLast) "CREATE YOUR BOXER" else "Next →",
                onClick = {
                    if (isLast) {
                        onDone()
                    } else {
                        page++
                    }
                },
                modifier = Modifier.weight(2f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
