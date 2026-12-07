package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.careerGoals
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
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

/** Menu groups: the full menu screen is grouped, not one long list. */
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
 * The eight destinations that stay on the dashboard itself. Everything
 * else lives behind the MORE button, on its own screen.
 */
private val DASHBOARD_ESSENTIALS = listOf(
    MenuDestination.ARRANGE_FIGHT,
    MenuDestination.TRAINING_CAMP,
    MenuDestination.FINANCE,
    MenuDestination.ADVANCE_MONTH,
    MenuDestination.SAVE_LOAD,
    MenuDestination.CAREER,
    MenuDestination.RANKINGS,
    MenuDestination.BOXING_NEWS
)

/**
 * Main dashboard (own layout and wording), rebuilt for one screen
 * with zero scrolling: compact title row, next-step banner with its
 * action inside, next-fight card, fighter card, a six-attribute
 * number grid, four stat tiles, a one-line goals strip, and eight
 * small menu buttons plus MORE. The music toggle and Settings gear
 * sit in the header. "Start a new career" is not here any more —
 * it lives in Settings, behind a warning. The onNewCareer parameter
 * is kept (unused) so the existing caller still compiles.
 *
 * Height budget, roughly 850dp of usable height: title ~40, next
 * step ~60, next fight ~120, fighter ~100, attributes ~110, stats
 * ~68, goals ~28, menu ~130, gaps and padding ~75. The award,
 * record and challenge banners are transient one-liners (~40 each);
 * when any of them is showing, the goals strip is hidden to stay
 * inside the budget.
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
    pressConferenceAvailable: Boolean = false,
    /** Award banner: dismiss the "you won" banner. Wired by the
     * game-logic workstream in MainActivity. */
    onDismissAward: () -> Unit = {},
    /** Record banner: dismiss the "new record" banner. Wired by the
     * game-logic workstream in MainActivity. */
    onClearNewRecords: () -> Unit = {}
) {
    val fighter = career.fighter
    val trainer = career.trainer
    var showMore by remember { mutableStateOf(false) }

    if (saveNotice != null) {
        LaunchedEffect(saveNotice) {
            delay(4000)
            onClearSaveNotice()
        }
    }

    // The full menu is a separate screen, so the dashboard itself
    // never scrolls — even when MORE is tapped.
    if (showMore) {
        MoreMenuScreen(
            onMenu = { destination ->
                showMore = false
                onMenu(destination)
            },
            onBack = { showMore = false }
        )
        return
    }

    val injured = career.injury != null
    val nextFight = career.scheduledFights
        .filter { it.monthKey() >= career.year * 12 + career.month }
        .minByOrNull { it.monthKey() }
        ?: career.scheduledFights.minByOrNull { it.monthKey() }
    val isFightWeek = nextFight != null &&
        nextFight.monthKey() <= career.year * 12 + career.month
    val step = nextStep(
        career = career,
        nextFight = nextFight,
        isFightWeek = isFightWeek,
        pressConferenceAvailable = pressConferenceAvailable,
        onMenu = onMenu,
        onFightWeek = onFightWeek,
        onPressConference = onPressConference
    )
    val pendingChallenge = career.challenges.firstOrNull()
    val openGoalsCount = careerGoals(career, world)
        .count { !it.isComplete }
    // Transient banners take the goals strip's room while showing.
    val showGoalsStrip = pendingChallenge == null &&
        career.latestAward == null && career.newRecords.isEmpty() &&
        openGoalsCount > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Title row: compact gold title + date, music toggle, gear.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TITLE CHASE",
                    style = titleTextStyle(20.sp)
                )
                Text(
                    text = "BOXING LEGACY  ·  " +
                        "${monthName(career.month)} ${career.year}",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily,
                    letterSpacing = 2.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onToggleMusic,
                    modifier = Modifier.size(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavySurface,
                        contentColor = Gold
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (musicEnabled) "🔊" else "🔇",
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavySurface,
                        contentColor = Gold
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "⚙️", fontSize = 16.sp)
                }
            }
        }

        if (saveNotice != null) {
            Text(
                text = saveNotice,
                color = Color(0xFF66BB6A),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Award banner (game-logic workstream owns the field):
        // a fresh honour, dismissible, one line.
        if (career.latestAward != null) {
            BannerRow(
                background = Gold,
                contentColor = Color.Black,
                text = "🏆 You won ${career.latestAward}!",
                onDismiss = onDismissAward
            )
        }

        // Record banner (game-logic workstream owns the field):
        // the first new record entry, dismissible, one line.
        if (career.newRecords.isNotEmpty()) {
            BannerRow(
                background = NavySurfaceLight,
                contentColor = Gold,
                text = "🎉 NEW RECORD! ${career.newRecords.first()}",
                onDismiss = onClearNewRecords
            )
        }

        // Next step FIRST: the one most useful thing to do now, with
        // its action button inside the banner. While injured the
        // single step is always recovery — never camp, never a fight.
        SectionCard(section = SectionId.DASHBOARD) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "➡️ NEXT STEP",
                        color = Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = step.text,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = step.onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(
                        horizontal = 10.dp, vertical = 0.dp
                    ),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = step.buttonLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // v2 scheduling: the next booked fight, compact — opponent,
        // date and countdown on two lines, one row of buttons. While
        // injured there is no START CAMP and no weigh-in: the fight
        // has been moved back, so the card says so instead.
        if (nextFight != null) {
            SectionCard(section = SectionId.FIGHT) {
                Text(
                    text = if (isFightWeek) {
                        "🥊 FIGHT WEEK"
                    } else {
                        "📅 NEXT FIGHT"
                    },
                    color = Color(0xFFFF5252),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "vs ${nextFight.opponentName} " +
                        "(${nextFight.opponentRecord})",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = nextFight.dateLine() + " · " +
                        nextFight.countdown(career.month, career.year),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (injured) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FightCardButton(
                            label = "📋 DETAILS",
                            onClick = onFightDetail,
                            containerColor = Gold,
                            contentColor = Color.Black
                        )
                        Text(
                            text = "Resting — fight moved back",
                            color = Gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FightCardButton(
                            label = "📋 DETAILS",
                            onClick = onFightDetail,
                            containerColor = Gold,
                            contentColor = Color.Black
                        )
                        if (isFightWeek) {
                            FightCardButton(
                                label = "⚖️ WEIGH IN",
                                onClick = onFightWeek,
                                containerColor = Color(0xFFFF5252),
                                contentColor = Color.White
                            )
                        } else {
                            FightCardButton(
                                label = "🏋️ START CAMP",
                                onClick = {
                                    onMenu(MenuDestination.TRAINING_CAMP)
                                },
                                containerColor = Color(0xFFFF8A3D),
                                contentColor = Color.Black
                            )
                            if (pressConferenceAvailable) {
                                FightCardButton(
                                    label = "🎤 PRESS",
                                    onClick = onPressConference,
                                    containerColor = Gold,
                                    contentColor = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fighter card, condensed to four short lines.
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
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fighter.record.display(),
                    color = Color(0xFF66BB6A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${fighter.age} years | ${fighter.style.displayName} | " +
                    "${fighter.stance.displayName} | ${fighter.division.displayName}",
                color = TextPrimary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (career.competitions.beltsHeld.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "🏆 " + career.competitions.beltsHeld.joinToString(", ") {
                        it.displayName
                    },
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "⭐ ${fighter.talentLabel}",
                color = Gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            val trainerName = trainer?.name ?: career.trainerName
            Text(
                text = "🥊 $trainerName · 🤝 ${career.managerName}",
                color = TextPrimary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Attributes condensed: the first six as a 3-column number
        // grid. The full twelve live on the Career screen — the
        // expander navigates there instead of growing this screen.
        SectionCard(section = SectionId.DASHBOARD) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ATTRIBUTES",
                    color = Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onMenu(MenuDestination.CAREER) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Show all 12 →",
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            for (row in fighter.attributes.toList().take(6).chunked(3)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for ((attribute, value) in row) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attribute.displayName.uppercase(),
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = value.toString(),
                                color = TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = OswaldFamily
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Four stat tiles in one row (no glyphs, to keep the row
        // short enough for one screen).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatTile(
                label = "NET WORTH",
                value = compactMoney(career.netWorth),
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "CONDITION",
                value = "${career.condition}%",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "RANK",
                value = "#${career.rank}",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "FOLLOWERS",
                value = compactMoney(career.followers.toLong()),
                modifier = Modifier.weight(1f)
            )
        }

        // v2 challenges: a pending challenge gets one compact line
        // with its answer button — never a tall card.
        if (pendingChallenge != null) {
            SectionCard(section = SectionId.FIGHT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "⚔️ ${pendingChallenge.challengerName} " +
                            "challenged you" +
                            if (pendingChallenge.beltOrg != null) {
                                " for the ${pendingChallenge.beltOrg} belt"
                            } else {
                                ""
                            } + ".",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = { onMenu(MenuDestination.CHALLENGES) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp, vertical = 0.dp
                        ),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "ANSWER",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Goals strip, one line only — and only when no transient
        // banner is taking its room (see showGoalsStrip above).
        if (showGoalsStrip) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🎯 $openGoalsCount goal" +
                        (if (openGoalsCount == 1) "" else "s") +
                        " in reach",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onMenu(MenuDestination.GOALS) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "View →",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Essential menu: eight small buttons in two rows of four.
        for (row in DASHBOARD_ESSENTIALS.chunked(4)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (destination in row) {
                    DashboardMenuButtonCompact(
                        destination = destination,
                        onClick = { onMenu(destination) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Everything else lives behind MORE, on its own screen.
        Button(
            onClick = { showMore = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "☰  MORE — ALL MENU",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * The full menu, on its own screen: every destination grouped, big
 * buttons in each section's colour. ScreenScaffold pins BACK at the
 * bottom, so this screen may scroll while the dashboard never does.
 */
@Composable
private fun MoreMenuScreen(
    onMenu: (MenuDestination) -> Unit,
    onBack: () -> Unit
) {
    ScreenScaffold(section = SectionId.DASHBOARD, onBack = onBack) {
        Text(
            text = "ALL MENU",
            color = Gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Every corner of the chase, in one place.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        for ((groupLabel, destinations) in MENU_GROUPS) {
            Spacer(modifier = Modifier.height(16.dp))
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

/** A small dashboard menu button: section colour, short label. */
@Composable
private fun DashboardMenuButtonCompact(
    destination: MenuDestination,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val section = destination.section
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = section.accent,
            contentColor = section.onAccent
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)
    ) {
        Text(
            text = destination.title.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** One compact button inside the next-fight card. */
@Composable
private fun FightCardButton(
    label: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        modifier = Modifier.height(36.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/** A transient one-line banner with a dismiss button. */
@Composable
private fun BannerRow(
    background: Color,
    contentColor: Color,
    text: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(
            onClick = onDismiss,
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = "✕",
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** One next step: its text and the action that carries it out. */
private data class NextStep(
    val text: String,
    val buttonLabel: String,
    val onAction: () -> Unit
)

/**
 * The single most useful next step for this career, from real state,
 * with the action that does it. Injury is checked FIRST and wins
 * over everything: while injured the only step is recovery, and its
 * action is Advance Month — never camp, never a fight.
 */
private fun nextStep(
    career: CareerState,
    nextFight: ScheduledFight?,
    isFightWeek: Boolean,
    pressConferenceAvailable: Boolean,
    onMenu: (MenuDestination) -> Unit,
    onFightWeek: () -> Unit,
    onPressConference: () -> Unit
): NextStep {
    val injury = career.injury
    if (injury != null) {
        return NextStep(
            text = "Recovering from " +
                "${injury.type.displayName.lowercase()} — " +
                "${injury.monthsLeft} month" +
                (if (injury.monthsLeft == 1) "" else "s") +
                " left. Rest and recover.",
            buttonLabel = "REST THIS MONTH",
            onAction = { onMenu(MenuDestination.ADVANCE_MONTH) }
        )
    }
    // Broke comes next: when the cash cannot cover one month of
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
        return NextStep(
            text = "Money is tight — $${career.cash} in hand against " +
                "$$monthlyTeam due this month. Book a quick fight " +
                "for a purse.",
            buttonLabel = "BOOK A FIGHT",
            onAction = { onMenu(MenuDestination.ARRANGE_FIGHT) }
        )
    }
    if (isFightWeek) {
        return NextStep(
            text = "Fight week is here — weigh in tonight.",
            buttonLabel = "WEIGH IN",
            onAction = onFightWeek
        )
    }
    if (nextFight != null && !career.campDoneThisMonth) {
        return NextStep(
            text = "Run a training camp to sharpen up before your " +
                "next fight.",
            buttonLabel = "START CAMP",
            onAction = { onMenu(MenuDestination.TRAINING_CAMP) }
        )
    }
    if (pressConferenceAvailable) {
        return NextStep(
            text = "A press conference is waiting — build the hype " +
                "before fight week.",
            buttonLabel = "PRESS",
            onAction = onPressConference
        )
    }
    if (nextFight == null) {
        return NextStep(
            text = "No fight booked — arrange your next fight and " +
                "climb the rankings.",
            buttonLabel = "ARRANGE FIGHT",
            onAction = { onMenu(MenuDestination.ARRANGE_FIGHT) }
        )
    }
    if (career.competitions.beltsHeld.isEmpty() && career.rank <= 10) {
        return NextStep(
            text = "You are ranked #${career.rank} — challenge a " +
                "champion for a belt.",
            buttonLabel = "CHALLENGES",
            onAction = { onMenu(MenuDestination.CHALLENGES) }
        )
    }
    return NextStep(
        text = "Arrange your next fight and climb the rankings.",
        buttonLabel = "ARRANGE FIGHT",
        onAction = { onMenu(MenuDestination.ARRANGE_FIGHT) }
    )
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
