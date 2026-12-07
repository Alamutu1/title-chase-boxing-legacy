package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.AuthorKind
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.FeedReply
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.socialFeedPosts
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 6 (v2): the living social feed. Short posts from rivals,
 * fans and the press, generated from the real career state. The player
 * answers a post once — respectful, confident, trash talk, or silence —
 * and the reply moves heat, reputation, fans and sponsors. The feed
 * lives in its own indigo section.
 */
@Composable
fun SocialFeedScreen(
    career: CareerState,
    world: WorldState,
    onReply: (String, FeedReply) -> Unit,
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val posts = socialFeedPosts(career, world)

    ScreenScaffold(
        section = SectionId.FEED,
        onBack = onBack,
        hint = "Read what the fight world is saying, then answer each " +
            "post once, the way you want to be seen."
    ) {
        SectionHeader(section = SectionId.FEED, title = "Social Feed")

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "The fight world is talking about you. Answer how " +
                "you want — every reply is remembered.",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))
        for (post in posts) {
            val answered = post.id in career.feedReplies
            SectionCard(section = SectionId.FEED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (post.authorKind) {
                            AuthorKind.FIGHTER -> "🥊"
                            AuthorKind.FAN -> "👤"
                            AuthorKind.PRESS -> "📰"
                        },
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = post.author,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${post.authorKind.label} · " +
                                "${shortMonthName(post.month)} ${post.year}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // The fighter this post is about: tap the chip to
                // open his profile (set on the post in Social.kt).
                if (post.fighterName != null) {
                    val fighterName = post.fighterName
                    Box(
                        modifier = Modifier
                            .clickable { onOpenFighter(fighterName) }
                            .border(
                                1.dp,
                                Color(0xFF4FC3F7),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = fighterName,
                            color = Color(0xFF4FC3F7),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = post.text,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (answered) {
                    Text(
                        text = "✓ You answered this one.",
                        color = SectionId.FEED.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Your reply:",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    for (reply in FeedReply.entries) {
                        Button(
                            onClick = { onReply(post.id, reply) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SectionId.FEED.accent,
                                contentColor = SectionId.FEED.onAccent
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${reply.displayName} — ${reply.hint}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun shortMonthName(month: Int): String = when (month) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "May"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Aug"
    9 -> "Sep"
    10 -> "Oct"
    11 -> "Nov"
    else -> "Dec"
}
