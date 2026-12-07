package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Challenge
import com.titlechase.boxinglegacy.model.ChallengeKind
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Challenges (own layout and wording): the challenges issued TO the
 * player — a rival calling him out, a contender chasing his belt,
 * or a sanctioning body ordering a mandatory defence. Each card
 * says who, what is at stake, what is on the table, and how long
 * it has waited — and the three answers, with their costs, are
 * right on the card. Accept books the fight. Decline costs fans
 * and goodwill and heats the grudge. Negotiate tries for a bigger
 * purse, once per challenge.
 *
 * Own look: wide rounded cards with a coloured spine on the left
 * (red for a grudge, gold for a contender, purple for a mandatory),
 * not the bordered section cards used elsewhere.
 */
@Composable
fun ChallengesScreen(
    career: CareerState,
    onAccept: (Challenge) -> Unit,
    onDecline: (Challenge) -> Unit,
    onNegotiate: (Challenge) -> Unit,
    onBack: () -> Unit
) {
    val challenges = career.challenges

    ScreenScaffold(
        section = SectionId.FIGHT,
        onBack = onBack,
        hint = "Answer every challenge: accept to book the fight, " +
            "decline if it is not worth it, or push for a bigger purse."
    ) {
        SectionHeader(section = SectionId.FIGHT, title = "Challenges")

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "They came to you. A rival wants revenge, a " +
                "contender wants your belt, or the sanctioning body " +
                "has ordered you to defend it. Answer each one — " +
                "a challenge left hanging does not stay quiet.",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (challenges.isEmpty()) {
            Text(
                text = "Nobody has challenged you yet. Win fights, " +
                    "hold a belt, make an enemy — the challenges " +
                    "will come.",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }
        for (challenge in challenges) {
            ChallengeCard(
                challenge = challenge,
                monthsPending = challenge.monthsPending(
                    career.month, career.year
                ),
                onAccept = { onAccept(challenge) },
                onDecline = { onDecline(challenge) },
                onNegotiate = { onNegotiate(challenge) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ChallengeCard(
    challenge: Challenge,
    monthsPending: Int,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onNegotiate: () -> Unit
) {
    val spine = when (challenge.kind) {
        ChallengeKind.RIVALRY -> Color(0xFFFF5252)
        ChallengeKind.CONTENDER -> Gold
        ChallengeKind.MANDATORY -> Color(0xFFAB47BC)
    }
    val kindLabel = when (challenge.kind) {
        ChallengeKind.RIVALRY -> "⚔️ RIVALRY"
        ChallengeKind.CONTENDER -> "🥊 CONTENDER"
        ChallengeKind.MANDATORY -> "📜 MANDATORY DEFENCE"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(spine, RoundedCornerShape(16.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp)
            ) {
                Text(
                    text = kindLabel,
                    color = spine,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = challenge.challengerName,
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "#${challenge.challengerRank} · " +
                        challenge.challengerRecord,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (challenge.beltOrg != null) {
                    Text(
                        text = "🏆 For the ${challenge.beltOrg} belt",
                        color = Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "No belt at stake — pride and ranking only.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = "Purse on the table: \$${challenge.purseOffer}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = "Issued ${challenge.issuedLine()}" +
                        if (monthsPending <= 0) {
                            " · arrived this month"
                        } else {
                            " · waiting $monthsPending month" +
                                if (monthsPending == 1) "" else "s"
                        },
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                if (challenge.kind == ChallengeKind.MANDATORY) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            challenge.warned ->
                                "⚠️ You have been warned. Answer this " +
                                    "or the belt is taken from you."
                            monthsPending >= 2 ->
                                "⚠️ The sanctioning body is losing " +
                                    "patience. Answer soon."
                            else ->
                                "The sanctioning body ordered this " +
                                    "defence. Put it off too long and " +
                                    "the belt goes vacant."
                        },
                        color = Color(0xFFCE93D8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (challenge.negotiated) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Purse already renegotiated — the offer " +
                            "above is the final one.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                if (challenge.wentPublic) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The failed talks went public — the " +
                            "press is all over it.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "ACCEPT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onDecline,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "DECLINE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFFFF5252)
                        )
                    }
                    OutlinedButton(
                        onClick = onNegotiate,
                        enabled = !challenge.negotiated,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "NEGOTIATE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                    }
                }
                Text(
                    text = "Decline: −100 fans, grudge +15, goodwill −10.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
