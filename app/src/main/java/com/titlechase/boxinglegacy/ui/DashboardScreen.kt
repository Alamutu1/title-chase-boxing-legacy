package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.titlechase.boxinglegacy.model.ChampionshipRoadmap
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.careerGoals
import com.titlechase.boxinglegacy.state.MailboxItem
import com.titlechase.boxinglegacy.state.NextAction
import com.titlechase.boxinglegacy.state.NextActionType
import com.titlechase.boxinglegacy.state.nextActionForCareer
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.StatTile
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney
import com.titlechase.boxinglegacy.ui.theme.compactNumber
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

/**
 * The five dashboard hubs. Each hub opens its own grouped menu
 * screen, so the dashboard shows five choices instead of twenty —
 * and the player always knows where a section lives. MENU opens
 * the full menu (every group, plus Settings).
 */
private enum class Hub(
    val title: String,
    val subtitle: String,
    val section: SectionId,
    val groupLabel: String,
    val destinations: List<MenuDestination>
) {
    FIGHT(
        "Fight",
        "Book it, train for it, fight it.",
        SectionId.FIGHT,
        "FIGHT NIGHT",
        listOf(
            MenuDestination.ARRANGE_FIGHT,
            MenuDestination.TRAINING_CAMP,
            MenuDestination.CHALLENGES,
            MenuDestination.RIVALRIES,
            MenuDestination.COMPETITIONS,
            MenuDestination.RING_WALK
        )
    ),
    CAREER(
        "Career",
        "Your fighter, your story, your legacy.",
        SectionId.DASHBOARD,
        "YOUR CAREER",
        listOf(
            MenuDestination.CAREER,
            MenuDestination.AMATEUR,
            MenuDestination.DYNASTY,
            MenuDestination.POSTERS,
            MenuDestination.TIMELINE,
            MenuDestination.GOALS
        )
    ),
    WORLD(
        "World",
        "News, rankings and the division.",
        SectionId.NEWS,
        "THE WORLD",
        listOf(
            MenuDestination.BOXING_NEWS,
            MenuDestination.PERSONAL_NEWS,
            MenuDestination.RANKINGS,
            MenuDestination.SOCIAL_FEED
        )
    ),
    MONEY_TEAM(
        "Money & Team",
        "Purses, staff and the business.",
        SectionId.FINANCE,
        "MONEY & TEAM",
        listOf(
            MenuDestination.FINANCE,
            MenuDestination.STABLE,
            MenuDestination.PROMOTER
        )
    ),
    MENU(
        "Menu",
        "Everything else, in one place.",
        SectionId.SAVES,
        "MENU",
        emptyList()
    )
}

/** Menu groups: the full menu screen is grouped, not one long list. */
private val MENU_GROUPS = listOf(
    Hub.FIGHT.groupLabel to Hub.FIGHT.destinations,
    Hub.CAREER.groupLabel to Hub.CAREER.destinations,
    Hub.WORLD.groupLabel to Hub.WORLD.destinations,
    Hub.MONEY_TEAM.groupLabel to Hub.MONEY_TEAM.destinations,
    "GAME" to listOf(MenuDestination.SAVE_LOAD)
)

/**
 * Main dashboard (own layout and wording), rebuilt for one screen
 * with zero scrolling: compact title row, ONE primary-action card
 * (the assistant, merged with the next fight — instruction, why,
 * opponent and date, one button), a condensed fighter identity,
 * a one-line attributes link, four stat tiles, a one-line goals
 * strip, five hub tiles, and Advance Month pinned at the bottom.
 * The music toggle and Settings gear sit in the header. "Start a
 * new career" is not here — it lives in Settings, behind a
 * warning. The onNewCareer parameter is kept (unused) so the
 * existing caller still compiles.
 *
 * Height budget, roughly 570dp of usable height on a 360x640dp
 * phone at the default font size: title ~40, primary card ~110,
 * identity ~64, attributes link ~26, stats ~60, goals ~24, hubs
 * ~102, Advance Month 48, gaps and padding ~48. The award, record
 * and save banners are transient one-liners (~30 each); when any
 * of them is showing, the goals strip is hidden to stay inside
 * the budget. Worst case — both banners up at once — runs a few
 * dp over until one is dismissed; at larger font sizes the pinned
 * Advance Month can also sit below the fold. Zero scrolling is
 * promised at the default font on phones at least 360x640dp.
 *
 * v2.3 (item 56) height note: the journey card (~76dp) and the
 * mailbox card (~44dp empty, ~36dp per item when full) sit between
 * the stats and the hubs, on top of the budget above. The goals
 * strip now hides while the mailbox has items, which buys back
 * one line — but with 3+ mailbox items the dashboard still runs
 * over on a 360x640dp phone at the default font, and Advance
 * Month can sit below the fold until items are answered. That is
 * the honest trade: the mailbox only grows when things genuinely
 * need the player, and answering them shrinks it again. Nothing
 * here scrolls, by design.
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
    /** Fight detail: the booked fight's scouting + simulate screen. */
    onFightDetail: () -> Unit = {},
    /** v2 scheduling: a press conference is available for the next
     * booked fight — the assistant offers it when it is the next
     * step. Kept so the caller can still pass it. */
    pressConferenceAvailable: Boolean = false,
    /** Award banner: dismiss the "you won" banner. Wired by the
     * game-logic workstream in MainActivity. */
    onDismissAward: () -> Unit = {},
    /** Record banner: dismiss the "new record" banner. Wired by the
     * game-logic workstream in MainActivity. */
    onClearNewRecords: () -> Unit = {},
    /** v2.2: the one next action, computed by MainActivity from the
     * live career state. Null falls back to computing it here, so
     * the dashboard never shows stale advice. */
    nextAction: NextAction? = null,
    /** v2.2: carries the next action out. MainActivity maps each
     * action type to its screen — the same mapping the persistent
     * assistant bar uses, so card and bar always agree. */
    onNextAction: (NextActionType) -> Unit = {},
    /** v2.3 (item 56): the championship journey, computed by
     * MainActivity. Null hides the journey card, so the dashboard
     * still works before the roadmap is wired. */
    roadmap: ChampionshipRoadmap? = null,
    /** v2.3 (item 56): the coach's mailbox, computed by
     * MainActivity from the live career state. */
    mailbox: List<MailboxItem> = emptyList(),
    /** v2.3 (item 56): a mailbox row's button jumps straight to
     * the right screen — MainActivity maps each action type, the
     * same mapping the coach card uses. */
    onMailboxAction: (NextActionType) -> Unit = {},
    /** v2.3 (item 56): tapping the journey card opens the
     * Competitions screen, where the full roadmap lives. */
    onJourneyClick: () -> Unit = {}
) {
    val fighter = career.fighter
    val trainer = career.trainer
    var hub by remember { mutableStateOf<Hub?>(null) }

    if (saveNotice != null) {
        LaunchedEffect(saveNotice) {
            delay(4000)
            onClearSaveNotice()
        }
    }

    // A hub is its own screen, so the dashboard itself never
    // scrolls — even when a hub is open.
    if (hub != null) {
        val currentHub = hub!!
        if (currentHub == Hub.MENU) {
            HubMenuScreen(
                title = "ALL MENU",
                subtitle = "Every corner of the chase, in one place.",
                groups = MENU_GROUPS,
                onMenu = { destination ->
                    hub = null
                    onMenu(destination)
                },
                onBack = { hub = null },
                onOpenSettings = onOpenSettings
            )
        } else {
            HubMenuScreen(
                title = currentHub.title.uppercase(),
                subtitle = currentHub.subtitle,
                groups = listOf(
                    currentHub.groupLabel to currentHub.destinations
                ),
                onMenu = { destination ->
                    hub = null
                    onMenu(destination)
                },
                onBack = { hub = null }
            )
        }
        return
    }

    val nextFight = career.scheduledFights
        .filter { it.monthKey() >= career.year * 12 + career.month }
        .minByOrNull { it.monthKey() }
        ?: career.scheduledFights.minByOrNull { it.monthKey() }
    // The one next action: from MainActivity when supplied, else
    // computed here from the same inputs (the due fight is the
    // earliest booking whose month has arrived, as in
    // dueScheduledFight).
    val action = nextAction ?: nextActionForCareer(
        career = career,
        dueFight = career.scheduledFights
            .filter { it.monthKey() <= career.year * 12 + career.month }
            .minByOrNull { it.monthKey() },
        nextFight = nextFight,
        pressConferenceAvailable = pressConferenceAvailable
    )
    val pendingChallenge = career.challenges.firstOrNull()
    val openGoalsCount = careerGoals(career, world)
        .count { !it.isComplete }
    // Transient banners take the goals strip's room while showing.
    // The mailbox takes it too when it has items: the strip is one
    // line, and the two new cards below already cost height on a
    // small phone (see the v2.3 note in the header comment).
    val showGoalsStrip = pendingChallenge == null &&
        career.latestAward == null && career.newRecords.isEmpty() &&
        openGoalsCount > 0 && mailbox.isEmpty()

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

        // ONE primary-action card: the assistant merged with the
        // next fight. The instruction, the reason, the opponent and
        // date, and the one button that does it — so the player
        // always knows what to do next for the fight. Tapping the
        // opponent line opens the fight detail.
        AssistantCard(
            action = action,
            onAction = { onNextAction(action.action) },
            contextLine = nextFight?.let {
                "vs ${it.opponentName} (${it.opponentRecord}) · " +
                    "${it.dateLine()} · " +
                    it.countdown(career.month, career.year)
            },
            onContextClick = if (nextFight != null) {
                onFightDetail
            } else {
                null
            }
        )

        // Fighter identity, condensed to three short lines — no
        // card, no attributes grid. The 12 attributes live on the
        // Career profile, where they matter (link below).
        Column(modifier = Modifier.fillMaxWidth()) {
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
            Text(
                text = "${fighter.age} years | " +
                    "${fighter.style.displayName} | " +
                    "${fighter.stance.displayName} | " +
                    "${fighter.division.displayName} · " +
                    "⭐ ${fighter.talentLabel}",
                color = TextPrimary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (career.competitions.beltsHeld.isNotEmpty()) {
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
            val trainerName = trainer?.name ?: career.trainerName
            Text(
                text = "🥊 $trainerName · 🤝 ${career.managerName}",
                color = TextPrimary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Attributes are off the dashboard: one line to the Career
        // profile, where all 12 live with their bars.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📊 ATTRIBUTES",
                color = Gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = { onMenu(MenuDestination.CAREER) },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "See all 12 on your Career profile →",
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Four stat tiles in one row. Followers are people, not
        // money — plain grouped number, never a $ sign.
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
                value = compactNumber(career.followers.toLong()),
                modifier = Modifier.weight(1f)
            )
        }

        // v2.3 (item 56): the career as a journey, then the
        // coach's mailbox — below the coach card, above the hubs.
        // Both are compact and never scroll internally.
        if (roadmap != null) {
            JourneyCard(roadmap = roadmap, onClick = onJourneyClick)
        }
        CoachMailboxCard(
            mailbox = mailbox,
            onAction = onMailboxAction
        )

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

        // Five hub tiles, in two rows — the whole menu in five
        // choices. A pending challenge that is not yet urgent does
        // not get its own card any more; it is one tap away under
        // the Fight hub, and the assistant surfaces it the month
        // it starts expiring.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HubTile(
                hub = Hub.FIGHT,
                onClick = { hub = Hub.FIGHT },
                modifier = Modifier.weight(1f)
            )
            HubTile(
                hub = Hub.CAREER,
                onClick = { hub = Hub.CAREER },
                modifier = Modifier.weight(1f)
            )
            HubTile(
                hub = Hub.WORLD,
                onClick = { hub = Hub.WORLD },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HubTile(
                hub = Hub.MONEY_TEAM,
                onClick = { hub = Hub.MONEY_TEAM },
                modifier = Modifier.weight(1f)
            )
            HubTile(
                hub = Hub.MENU,
                onClick = { hub = Hub.MENU },
                modifier = Modifier.weight(1f)
            )
        }

        // Advance Month pinned at the bottom: the most frequent
        // action, always visible, never below the fold at the
        // default font size.
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = { onMenu(MenuDestination.ADVANCE_MONTH) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "⏭  ADVANCE MONTH",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * One hub's menu, on its own screen: its destinations grouped,
 * big buttons in each section's colour. ScreenScaffold pins BACK
 * at the bottom, so this screen may scroll while the dashboard
 * never does. The full menu (MENU hub) also carries a Settings
 * button, so every destination stays reachable.
 */
@Composable
private fun HubMenuScreen(
    title: String,
    subtitle: String,
    groups: List<Pair<String, List<MenuDestination>>>,
    onMenu: (MenuDestination) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: (() -> Unit)? = null
) {
    ScreenScaffold(section = SectionId.DASHBOARD, onBack = onBack) {
        Text(
            text = title,
            color = Gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OswaldFamily
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 13.sp
        )
        for ((groupLabel, destinations) in groups) {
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
        if (onOpenSettings != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "GAME",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurfaceLight,
                    contentColor = Gold
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "⚙️  SETTINGS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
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

/** One dashboard hub tile: section colour, short label. */
@Composable
private fun HubTile(
    hub: Hub,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val section = hub.section
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = section.accent,
            contentColor = section.onAccent
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
    ) {
        Text(
            text = hub.title.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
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

/** v2.3 (item 56): the career as a simple journey — three lines
 * maximum, Gold title, the whole card tappable to the full
 * roadmap on the Competitions screen. */
@Composable
private fun JourneyCard(
    roadmap: ChampionshipRoadmap,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(
            containerColor = NavySurface
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = "🗺️ YOUR JOURNEY",
                color = Gold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rank #${roadmap.rank} · ${roadmap.record} · " +
                    "Belts ${roadmap.beltsHeld.size}/4",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Next: ${roadmap.nextTargetNote}",
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = roadmap.undisputedNote,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** v2.3 (item 56): the coach's mailbox — always shown. A Gold
 * count badge while anything is pending; one compact row per
 * item (bold title, smaller WHY, small jump button), or a single
 * all-clear line when empty. No scrolling inside the card. */
@Composable
private fun CoachMailboxCard(
    mailbox: List<MailboxItem>,
    onAction: (NextActionType) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(
            containerColor = NavySurface
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "📬 COACH'S MAILBOX",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (mailbox.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Gold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mailbox.size}",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (mailbox.isEmpty()) {
                Text(
                    text = "All clear — nothing needs you right now.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                for (item in mailbox) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.why,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onAction(item.action) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(
                                horizontal = 8.dp, vertical = 0.dp
                            ),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(
                                text = item.actionLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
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
