package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.careerGoals
import com.titlechase.boxinglegacy.ui.theme.AttributeBarCompact
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.StatTile
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney
import com.titlechase.boxinglegacy.ui.theme.titleTextStyle
import kotlinx.coroutines.delay

/**
 * Dashboard menu destinations. Each destination names the screen it
 * opens, the milestone in which that screen arrives, and the section
 * whose colour and identity its button (and its screen) carries.
 */
enum class MenuDestination(
    val title: String,
    val milestone: Int,
    val section: SectionId
) {
    PERSONAL_NEWS("Personal News", 2, SectionId.NEWS),
    FINANCE("Finance", 4, SectionId.FINANCE),
    CAREER("Career", 2, SectionId.DASHBOARD),
    RIVALRIES("Rivalries", 4, SectionId.FIGHT),
    BOXING_NEWS("Boxing News", 2, SectionId.NEWS),
    RANKINGS("Rankings", 2, SectionId.RANKINGS),
    ARRANGE_FIGHT("Arrange Fight", 3, SectionId.FIGHT),
    ADVANCE_MONTH("Advance Month", 2, SectionId.DASHBOARD),
    TRAINING_CAMP("Training Camp", 4, SectionId.TRAINING),
    SAVE_LOAD("Save / Load", 5, SectionId.SAVES),
    COMPETITIONS("Competitions", 5, SectionId.COMPETITIONS),
    CHALLENGES("Challenges", 6, SectionId.FIGHT),
    DYNASTY("Dynasty & Legacy", 5, SectionId.DYNASTY),
    AMATEUR("Amateur Career", 5, SectionId.AMATEUR),
    RING_WALK("Ring Walk", 5, SectionId.RING_WALK),
    STABLE("My Stable", 5, SectionId.STABLE),
    PROMOTER("Promoter", 5, SectionId.PROMOTER),
    SOCIAL_FEED("Social Feed", 6, SectionId.FEED),
    POSTERS("Fight Posters", 6, SectionId.POSTERS),
    TIMELINE("My Story", 6, SectionId.TIMELINE),
    GOALS("Career Goals", 6, SectionId.GOALS)
}

/** Menu groups: the dashboard grid is grouped, not one long list. */
private val MENU_GROUPS = listOf(
    "FIGHT NIGHT" to listOf(
        MenuDestination.ARRANGE_FIGHT,
        MenuDestination.TRAINING_CAMP,
        MenuDestination.RING_WALK
    ),
    "YOUR CAREER" to listOf(
        MenuDestination.CAREER,
        MenuDestination.AMATEUR,
        MenuDestination.STABLE,
        MenuDestination.PROMOTER,
        MenuDestination.DYNASTY,
        MenuDestination.COMPETITIONS,
        MenuDestination.POSTERS,
        MenuDestination.TIMELINE,
        MenuDestination.GOALS
    ),
    "THE WORLD" to listOf(
        MenuDestination.BOXING_NEWS,
        MenuDestination.PERSONAL_NEWS,
        MenuDestination.RANKINGS,
        MenuDestination.RIVALRIES,
        MenuDestination.CHALLENGES,
        MenuDestination.SOCIAL_FEED
    ),
    "GAME" to listOf(
        MenuDestination.FINANCE,
        MenuDestination.ADVANCE_MONTH,
        MenuDestination.SAVE_LOAD
    )
)

/**
 * Main dashboard (own layout and wording): gold title with the date,
 * a fighter card, the two-column attributes panel, four stat tiles
 * in a row, and big colourful menu buttons — grouped, each in its
 * section's colour. A Next-step banner tells the player the single
 * most useful thing to do now. The music toggle and Settings gear
 * sit in the header.
 */
@Composable
fun DashboardScreen(
    career: CareerState,
    world: WorldState,
    onMenu: (MenuDestination) -> Unit,
    onNewCareer: () -> Unit,
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    saveNotice: String?,
    onClearSaveNotice: () -> Unit,
    /** v2 scheduling: fight week has arrived — start the weigh-in. */
    onFightWeek: () -> Unit = {},
    /** Fight detail: the booked fight's scouting + simulate screen. */
    onFightDetail: () -> Unit = {},
    /** v2 scheduling: a press conference is available for the next
     * booked fight — hold it during the gap, before fight week. */
    onPressConference: () -> Unit = {},
    pressConferenceAvailable: Boolean = false
) {
    val fighter = career.fighter
    val trainer = career.trainer

    if (saveNotice != null) {
        LaunchedEffect(saveNotice) {
            delay(4000)
            onClearSaveNotice()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        // Title row: gold title + date, music toggle, Settings gear.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TITLE CHASE",
                    style = titleTextStyle(26.sp)
                )
                Text(
                    text = "BOXING LEGACY",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "${monthName(career.month)} ${career.year}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onToggleMusic,
                    modifier = Modifier.size(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavySurface,
                        contentColor = Gold
                    ),
                    shape = CircleShape,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (musicEnabled) "🔊" else "🔇",
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavySurface,
                        contentColor = Gold
                    ),
                    shape = CircleShape,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Text(text = "⚙️", fontSize = 18.sp)
                }
            }
        }

        if (saveNotice != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = saveNotice,
                color = Color(0xFF66BB6A),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // v2 scheduling: the next booked fight, with its countdown
        // and what to do about it — camp, press, or weigh in.
        val nextFight = career.scheduledFights
            .filter { it.monthKey() >= career.year * 12 + career.month }
            .minByOrNull { it.monthKey() }
            ?: career.scheduledFights.minByOrNull { it.monthKey() }
        if (nextFight != null) {
            val isFightWeek = nextFight.monthKey() <=
                career.year * 12 + career.month
            SectionCard(section = SectionId.FIGHT) {
                Text(
                    text = if (isFightWeek) {
                        "🥊 FIGHT WEEK"
                    } else {
                        "📅 NEXT FIGHT"
                    },
                    color = Color(0xFFFF5252),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "vs ${nextFight.opponentName} " +
                        "(${nextFight.opponentRecord}) — " +
                        nextFight.dateLine(),
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nextFight.countdown(career.month, career.year) +
                        if (isFightWeek) {
                            " Time to weigh in."
                        } else if (career.campDoneThisMonth) {
                            " — camp done this month."
                        } else {
                            " — camp not started."
                        },
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onFightDetail,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(text = "📋 FIGHT DETAILS")
                    }
                    if (isFightWeek) {
                        Button(
                            onClick = onFightWeek,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF5252),
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = "⚖️ WEIGH IN")
                        }
                    } else {
                        Button(
                            onClick = {
                                onMenu(MenuDestination.TRAINING_CAMP)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF8A3D),
                                contentColor = Color.Black
                            )
                        ) {
                            Text(text = "🏋️ START CAMP")
                        }
                        if (pressConferenceAvailable) {
                            Button(
                                onClick = onPressConference,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text(text = "🎤 PRESS CONFERENCE")
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Next step: the one most useful thing to do now.
        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "➡️ NEXT STEP",
                color = Gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = nextStepText(career),
                color = TextPrimary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fighter card.
        SectionCard(section = SectionId.DASHBOARD) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                val headline = if (fighter.nickname.isNotBlank()) {
                    "\"${fighter.nickname}\" ${fighter.name}"
                } else {
                    fighter.name
                }
                Text(
                    text = headline,
                    color = Gold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = fighter.record.display(),
                    color = Color(0xFF66BB6A),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${fighter.age} years | ${fighter.style.displayName} | " +
                    "${fighter.stance.displayName} | ${fighter.division.displayName}",
                color = TextPrimary,
                fontSize = 13.sp
            )
            if (career.competitions.beltsHeld.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "🏆 " + career.competitions.beltsHeld.joinToString(", ") {
                        it.displayName
                    },
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "⭐ ${fighter.talentLabel}",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (trainer != null) {
                Text(
                    text = "🥊 ${trainer.name} · Camp bonus " +
                        "+${trainer.tier.campBonus} ${trainer.specialty.displayName}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "🥊 ${career.trainerName}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            Text(
                text = "🤝 ${career.managerName}",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Attributes panel: two columns of compact bars.
        SectionCard(section = SectionId.DASHBOARD) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ATTRIBUTES",
                    color = Gold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (trainer != null) {
                    Text(
                        text = "🥊 +${trainer.tier.campBonus} " +
                            "${trainer.specialty.displayName} in camp",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            for (row in fighter.attributes.toList().chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    for ((attribute, value) in row) {
                        AttributeBarCompact(
                            label = attribute.displayName,
                            value = value,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Four stat tiles in one row.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatTile(
                label = "NET WORTH",
                value = compactMoney(career.netWorth),
                modifier = Modifier.weight(1f),
                glyph = "💰"
            )
            StatTile(
                label = "CONDITION",
                value = "${career.condition}%",
                modifier = Modifier.weight(1f),
                glyph = "⚡"
            )
            StatTile(
                label = "RANK",
                value = "#${career.rank}",
                modifier = Modifier.weight(1f),
                glyph = "⭐"
            )
            StatTile(
                label = "FOLLOWERS",
                value = compactMoney(career.followers.toLong()),
                modifier = Modifier.weight(1f),
                glyph = "👥"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // v2 challenges: a pending challenge gets a banner, so the
        // player never misses one — tap it to answer.
        val pendingChallenge = career.challenges.firstOrNull()
        if (pendingChallenge != null) {
            SectionCard(section = SectionId.FIGHT) {
                Text(
                    text = "⚔️ CHALLENGED!",
                    color = Color(0xFFFF5252),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${pendingChallenge.challengerName} has " +
                        "challenged you" +
                        if (pendingChallenge.beltOrg != null) {
                            " for the ${pendingChallenge.beltOrg} belt"
                        } else {
                            ""
                        } + ".",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onMenu(MenuDestination.CHALLENGES) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "ANSWER THE CHALLENGE",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Milestone 6 (v2): career goals strip — the top 3 incomplete
        // goals, with their progress, and a way into the full list.
        val openGoals = careerGoals(career, world)
            .filter { !it.isComplete }
            .take(3)
        if (openGoals.isNotEmpty()) {
            SectionCard(section = SectionId.GOALS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎯 CAREER GOALS",
                        color = SectionId.GOALS.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { onMenu(MenuDestination.GOALS) }
                    ) {
                        Text(
                            text = "View all →",
                            color = Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                for (goal in openGoals) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = goal.title,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = goal.progressText,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { goal.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = SectionId.GOALS.accent,
                        trackColor = NavySurfaceLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Grouped menu: big colourful buttons, each in its section's colour.
        for ((groupLabel, destinations) in MENU_GROUPS) {
            Text(
                text = groupLabel,
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            for (row in destinations.chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (destination in row) {
                        DashboardMenuButton(
                            destination = destination,
                            onClick = { onMenu(destination) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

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

/** A big menu button in the destination section's own colour. */
@Composable
private fun DashboardMenuButton(
    destination: MenuDestination,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val section = destination.section
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = section.accent,
            contentColor = section.onAccent
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(
                        section.onAccent.copy(alpha = 0.22f),
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = section.glyph,
                    color = section.onAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = destination.title.uppercase(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** The single most useful next step for this career, from real state. */
private fun nextStepText(career: CareerState): String {
    // Broke comes first: when the cash cannot cover one month of
    // bills, nothing else matters until the money is fixed.
    val monthlyTeam = 200L + (career.trainer?.monthlyFee ?: 0L) +
        (if (career.cutmanLevel != StaffLevel.NONE) {
            career.cutmanLevel.monthlyFee
        } else {
            0L
        }) +
        (if (career.doctorLevel != StaffLevel.NONE) {
            career.doctorLevel.monthlyFee
        } else {
            0L
        }) +
        career.gymLevel.monthlyFee
    if (career.cash < monthlyTeam) {
        return "Money is tight — $${career.cash} in hand against " +
            "$$monthlyTeam due this month. Book a quick fight for a " +
            "purse, or switch to a cheaper team on the Finance tab."
    }
    val injury = career.injury
    if (injury != null) {
        return "Recovering from " +
            "${injury.type.displayName.lowercase()} — " +
            "${injury.monthsLeft} month" +
            (if (injury.monthsLeft == 1) "" else "s") +
            " left. Rest up, champ."
    }
    if (!career.campDoneThisMonth) {
        return "Run a training camp to sharpen up before your next fight."
    }
    if (career.competitions.beltsHeld.isEmpty() && career.rank <= 10) {
        return "You are ranked #${career.rank} — challenge a champion " +
            "for a belt."
    }
    return "Arrange your next fight and climb the rankings."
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
