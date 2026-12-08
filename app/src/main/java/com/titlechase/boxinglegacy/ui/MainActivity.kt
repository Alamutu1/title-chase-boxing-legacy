package com.titlechase.boxinglegacy

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.titlechase.boxinglegacy.model.ImpromptuScenario
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.PostCareerMode
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.state.CommentarySpeed
import com.titlechase.boxinglegacy.state.FontSizeOption
import com.titlechase.boxinglegacy.state.GameSettings
import com.titlechase.boxinglegacy.state.GameViewModel
import com.titlechase.boxinglegacy.state.MusicManager
import com.titlechase.boxinglegacy.state.NextActionType
import com.titlechase.boxinglegacy.state.nextActionForCareer
import com.titlechase.boxinglegacy.state.SoundEffects
import com.titlechase.boxinglegacy.ui.AmateurScreen
import com.titlechase.boxinglegacy.ui.AssistantCard
import com.titlechase.boxinglegacy.ui.ArrangeFightScreen
import com.titlechase.boxinglegacy.ui.AwardsScreen
import com.titlechase.boxinglegacy.ui.BoxingNewsScreen
import com.titlechase.boxinglegacy.ui.CareerScreen
import com.titlechase.boxinglegacy.ui.ChallengesScreen
import com.titlechase.boxinglegacy.ui.CompetitionsScreen
import com.titlechase.boxinglegacy.ui.CornerScreen
import com.titlechase.boxinglegacy.ui.CreationScreen
import com.titlechase.boxinglegacy.ui.DashboardScreen
import com.titlechase.boxinglegacy.ui.DynastyScreen
import com.titlechase.boxinglegacy.ui.FightResultScreen
import com.titlechase.boxinglegacy.ui.FinanceScreen
import com.titlechase.boxinglegacy.ui.FighterProfileScreen
import com.titlechase.boxinglegacy.ui.GoalsScreen
import com.titlechase.boxinglegacy.ui.ImpromptuInterviewScreen
import com.titlechase.boxinglegacy.ui.InterviewScreen
import com.titlechase.boxinglegacy.ui.LiveFightScreen
import com.titlechase.boxinglegacy.ui.RoundBreakScreen
import com.titlechase.boxinglegacy.ui.MenuDestination
import com.titlechase.boxinglegacy.ui.MonthSummaryScreen
import com.titlechase.boxinglegacy.ui.PersonalNewsScreen
import com.titlechase.boxinglegacy.ui.PlaceholderScreen
import com.titlechase.boxinglegacy.ui.PostersScreen
import com.titlechase.boxinglegacy.ui.PressConferenceScreen
import com.titlechase.boxinglegacy.ui.PromoterScreen
import com.titlechase.boxinglegacy.ui.RankingsScreen
import com.titlechase.boxinglegacy.ui.RingWalkScreen
import com.titlechase.boxinglegacy.ui.RivalriesScreen
import com.titlechase.boxinglegacy.ui.SavesScreen
import com.titlechase.boxinglegacy.ui.SettingsScreen
import com.titlechase.boxinglegacy.ui.SocialFeedScreen
import com.titlechase.boxinglegacy.ui.SplashScreen
import com.titlechase.boxinglegacy.ui.StableScreen
import com.titlechase.boxinglegacy.ui.StartChoicesScreen
import com.titlechase.boxinglegacy.ui.StoryIntroScreen
import com.titlechase.boxinglegacy.ui.StrategyScreen
import com.titlechase.boxinglegacy.ui.TimelineScreen
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.ui.FightDetailScreen
import com.titlechase.boxinglegacy.ui.ScoutingScreen
import com.titlechase.boxinglegacy.ui.TutorialScreen
import com.titlechase.boxinglegacy.ui.TrainingCampScreen
import com.titlechase.boxinglegacy.ui.WeighInScreen
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.TitleChaseTheme
import com.titlechase.boxinglegacy.ui.theme.initOswaldFamily

/**
 * v2 (0.7.0): splash on every launch, intro flow, music + toggle,
 * Continue/Load when saves exist, autosave on pause/stop, Settings
 * and Awards screens, and the six new feature screens.
 *
 * Launch order: Splash (waits for a tap, never auto-advances) ->
 * first launch ever: Story intro -> boxer creation; later launches:
 * Start Choices (Continue / Load / New Career) when saves exist,
 * straight to creation when none exist. The Saves screen is
 * reachable with no career in memory, so a returning player is
 * never forced to create a new career.
 *
 * Fight flow: Arrange Fight -> Weigh-In -> Strategy -> Live Fight ->
 * Round Break -> Corner -> Strategy ... -> Result -> Interview ->
 * Dashboard.
 */
private sealed interface Screen {
    data object Create : Screen
    data object Tutorial : Screen
    data class FightDetail(val fight: ScheduledFight) : Screen
    data class Scouting(val fight: ScheduledFight) : Screen
    data object Dashboard : Screen
    data object Rankings : Screen
    data class FighterProfile(val fighterName: String) : Screen
    data object Career : Screen
    data object PersonalNews : Screen
    data object BoxingNews : Screen
    data object Awards : Screen
    data object ArrangeFight : Screen
    data object WeighIn : Screen
    data object Strategy : Screen
    data object LiveFight : Screen
    data object RoundBreak : Screen
    data object Corner : Screen
    data object FightResult : Screen
    data object Interview : Screen
    data object TrainingCamp : Screen
    data object Finance : Screen
    data object Rivalries : Screen
    data class ImpromptuInterview(val scenario: ImpromptuScenario) : Screen
    data object PressConference : Screen
    data object Competitions : Screen
    data object Challenges : Screen
    data object Dynasty : Screen
    data object Saves : Screen
    data object Amateur : Screen
    data object RingWalk : Screen
    data object Stable : Screen
    data object Promoter : Screen
    data object Settings : Screen
    data object SocialFeed : Screen
    data object Posters : Screen
    data object Timeline : Screen
    data object Goals : Screen
    data class MonthSummary(val summary: com.titlechase.boxinglegacy.model.MonthSummary) : Screen
    data class Placeholder(val destination: MenuDestination) : Screen
}

/** Where the player is in the launch flow, before the main screens. */
private enum class LaunchStage { SPLASH, STORY, TUTORIAL, CHOICES, MAIN }

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Resolve Oswald before any composition (falls back to the
        // system sans if the font files are not in the build yet).
        initOswaldFamily(this)
        gameViewModel.attach(this)
        // The theme loop starts here, quietly, and swells as the
        // splash name appears. It keeps playing through every tap.
        MusicManager.start(this, swell = true)
        setContent {
            TitleChaseTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TitleChaseApp(gameViewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        MusicManager.resume(this)
    }

    override fun onPause() {
        super.onPause()
        // Music pauses with the app; progress is saved, so the
        // player never loses a career to a phone call.
        MusicManager.pause()
        gameViewModel.autosave()
    }

    override fun onStop() {
        super.onStop()
        gameViewModel.autosave()
    }

    override fun onDestroy() {
        super.onDestroy()
        MusicManager.release()
        SoundEffects.release()
    }
}

@Composable
private fun TitleChaseApp(viewModel: GameViewModel = viewModel()) {
    val context = LocalContext.current
    val career by viewModel.career.collectAsState()
    val world by viewModel.world.collectAsState()
    val fightSession by viewModel.fightSession.collectAsState()
    val preselected by viewModel.preselectedOpponent.collectAsState()
    val saveNotice by viewModel.saveNotice.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    var launchStage by remember { mutableStateOf(LaunchStage.SPLASH) }

    // Player settings, kept in state so every toggle applies at once,
    // with no restart: music on/off, music volume, commentary speed,
    // font size. All persisted in GameSettings.
    var musicEnabled by remember {
        mutableStateOf(GameSettings.isMusicEnabled(context))
    }
    var musicVolumePct by remember {
        mutableStateOf(GameSettings.musicVolumePct(context))
    }
    var commentarySpeed by remember {
        mutableStateOf(GameSettings.commentarySpeed(context))
    }
    var fontScale by remember {
        mutableStateOf(GameSettings.fontScale(context))
    }
    val toggleMusic: () -> Unit = {
        val next = !musicEnabled
        musicEnabled = next
        GameSettings.setMusicEnabled(context, next)
        // Off stops the music at once; on resumes it at once.
        if (next) MusicManager.start(context) else MusicManager.stop()
    }

    // Saves as they stood at launch: what decides whether the player
    // sees the story intro, the start choices, or straight creation.
    val launchSaves = remember { viewModel.listSaves(context) }
    val launchAutosave = remember { viewModel.loadAutosaveInfo(context) }
    val hasSavesAtLaunch =
        launchSaves.isNotEmpty() || launchAutosave != null
    val firstLaunchEver =
        !GameSettings.hasSeenIntro(context) && !hasSavesAtLaunch
    // Re-read when the player comes back to the choices (a save may
    // have been loaded or deleted from the Saves screen meanwhile).
    val choiceSaves = remember(launchStage) { viewModel.listSaves(context) }
    val choiceAutosave = remember(launchStage) {
        viewModel.loadAutosaveInfo(context)
    }

    // Save-file import, picked in Settings. A valid save lands in
    // the autosave slot, so it shows up as Continue on the title
    // screen; an invalid file changes nothing.
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val ok = viewModel.importSave(context, uri)
            if (!ok) {
                viewModel.showNotice("That file is not a Title Chase save")
            }
        }
    }

    // Font size applies live, through the whole app.
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, fontScale)
    ) {
        when (launchStage) {
            LaunchStage.SPLASH -> {
                SplashScreen(
                    musicEnabled = musicEnabled,
                    onToggleMusic = toggleMusic,
                    onDone = {
                        launchStage = when {
                            firstLaunchEver -> LaunchStage.STORY
                            hasSavesAtLaunch -> LaunchStage.CHOICES
                            else -> LaunchStage.MAIN
                        }
                    }
                )
            }
            LaunchStage.STORY -> {
                StoryIntroScreen(
                    musicEnabled = musicEnabled,
                    onToggleMusic = toggleMusic,
                    onStart = {
                        GameSettings.setIntroSeen(context)
                        // Quick tutorial: after the story intro, before
                        // boxer creation. Once only.
                        launchStage = if (GameSettings.hasSeenTutorial(context)) {
                            LaunchStage.MAIN
                        } else {
                            LaunchStage.TUTORIAL
                        }
                    }
                )
            }
            LaunchStage.TUTORIAL -> {
                TutorialScreen(
                    onSkip = {
                        GameSettings.setTutorialSeen(context)
                        launchStage = LaunchStage.MAIN
                    },
                    onDone = {
                        GameSettings.setTutorialSeen(context)
                        launchStage = LaunchStage.MAIN
                    }
                )
            }
            LaunchStage.CHOICES -> {
                StartChoicesScreen(
                    saves = choiceSaves,
                    autosave = choiceAutosave,
                    musicEnabled = musicEnabled,
                    onToggleMusic = toggleMusic,
                    onContinue = { slot ->
                        viewModel.loadGame(context, slot)
                        launchStage = LaunchStage.MAIN
                        screen = Screen.Dashboard
                    },
                    onLoadList = {
                        launchStage = LaunchStage.MAIN
                        screen = Screen.Saves
                    },
                    onNewCareer = {
                        launchStage = LaunchStage.MAIN
                        screen = Screen.Dashboard
                    }
                )
            }
            LaunchStage.MAIN -> {
                MainScreens(
                    viewModel = viewModel,
                    career = career,
                    world = world,
                    fightSession = fightSession,
                    preselected = preselected,
                    saveNotice = saveNotice,
                    screen = screen,
                    onScreenChange = { screen = it },
                    onBackToChoices = { launchStage = LaunchStage.CHOICES },
                    musicEnabled = musicEnabled,
                    onToggleMusic = toggleMusic,
                    musicVolumePct = musicVolumePct,
                    onVolumeChange = { pct ->
                        musicVolumePct = pct
                        GameSettings.setMusicVolumePct(context, pct)
                        MusicManager.applyVolume(context)
                    },
                    commentarySpeed = commentarySpeed,
                    onSpeedChange = { speed ->
                        commentarySpeed = speed
                        GameSettings.setCommentarySpeed(context, speed)
                    },
                    onFontSizeChange = { option ->
                        fontScale = option.scale
                        GameSettings.setFontScale(context, option.scale)
                    },
                    onImportSave = { importLauncher.launch("application/json") }
                )
            }
        }
    }
}

@Composable
private fun MainScreens(
    viewModel: GameViewModel,
    career: com.titlechase.boxinglegacy.model.CareerState?,
    world: com.titlechase.boxinglegacy.model.WorldState,
    fightSession: com.titlechase.boxinglegacy.model.FightSession?,
    preselected: String?,
    saveNotice: String?,
    screen: Screen,
    onScreenChange: (Screen) -> Unit,
    onBackToChoices: () -> Unit,
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    musicVolumePct: Int,
    onVolumeChange: (Int) -> Unit,
    commentarySpeed: CommentarySpeed,
    onSpeedChange: (CommentarySpeed) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onImportSave: () -> Unit
) {
    val context = LocalContext.current
    val currentCareer = career
    // v2.2 assistant: the one next action, from the live career
    // state. The bar above every screen and the dashboard's primary
    // card both run off this single result, so they can never
    // contradict each other — or the fight card.
    val nextAction = currentCareer?.let {
        nextActionForCareer(
            career = it,
            dueFight = viewModel.dueScheduledFight(),
            nextFight = viewModel.nextScheduledFight(),
            pressConferenceAvailable = viewModel.pressConferenceAvailable()
        )
    }
    // Carries a next action out: the same mapping the dashboard's
    // primary button uses, so the bar and the card always do the
    // same thing for the same advice.
    val handleNextAction: (NextActionType) -> Unit = { type ->
        when (type) {
            NextActionType.WEIGH_IN -> {
                if (viewModel.startDueFight()) {
                    onScreenChange(Screen.WeighIn)
                }
            }
            NextActionType.START_CAMP ->
                onScreenChange(Screen.TrainingCamp)
            NextActionType.PRESS_CONFERENCE ->
                onScreenChange(Screen.PressConference)
            NextActionType.ARRANGE_FIGHT, NextActionType.BOOK_FIGHT ->
                onScreenChange(Screen.ArrangeFight)
            NextActionType.ANSWER_CHALLENGE ->
                onScreenChange(Screen.Challenges)
            NextActionType.ANSWER_TOURNAMENT,
            NextActionType.ANSWER_NATIONS ->
                onScreenChange(Screen.Competitions)
            NextActionType.ADVANCE_MONTH ->
                onScreenChange(Screen.MonthSummary(viewModel.advanceMonth()))
        }
    }
    // Fighter profile: opened from any tappable fighter name.
    // profileReturn remembers where the tap came from, so Back
    // goes back there instead of always to the Dashboard.
    var profileReturn by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    val openFighterProfile: (String) -> Unit = { name ->
        profileReturn = screen
        onScreenChange(Screen.FighterProfile(name))
    }
    var showTutorial by remember { mutableStateOf(false) }
    // Tutorial replay from Settings: covers the whole screen until
    // the player skips it or finishes it.
    if (showTutorial) {
        TutorialScreen(
            onSkip = { showTutorial = false },
            onDone = { showTutorial = false }
        )
        return
    }
    // v2.2 assistant bar: above every screen with a career in
    // memory, except the dashboard (it carries the full card) and
    // the in-fight sequence, where the fight itself is the next
    // step and the bar's advice would be stale. The bar sits ABOVE
    // the content, never over it, so every button on every screen
    // stays tappable and the player can always do something
    // different from what the assistant suggests.
    val showAssistantBar = nextAction != null &&
        screen !is Screen.Dashboard &&
        screen !is Screen.WeighIn &&
        screen !is Screen.Strategy &&
        screen !is Screen.LiveFight &&
        screen !is Screen.RoundBreak &&
        screen !is Screen.Corner &&
        screen !is Screen.FightResult &&
        screen !is Screen.Interview &&
        screen !is Screen.PressConference
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        if (showAssistantBar && nextAction != null) {
            AssistantCard(
                action = nextAction,
                onAction = { handleNextAction(nextAction.action) },
                compact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 8.dp)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
    // v2.3 item 53 (top-10 crash hunt): every null-state redirect
    // in the screens below goes through LaunchedEffect, never a
    // bare onScreenChange during composition. Mutating navigation
    // state while composing can crash or loop recomposition — the
    // redirect fires as a side effect after the frame commits,
    // with the same destination and condition as before.
    when {
        // Saves is reachable with no career in memory: a returning
        // player with a save is never forced to create a new career.
        screen is Screen.Saves -> {
            var savesVersion by remember { mutableStateOf(0) }
            // Re-read the slots whenever the screen is re-entered or a
            // save/load/delete happens.
            @Suppress("UNUSED_VARIABLE")
            val version = savesVersion
            SavesScreen(
                saves = viewModel.listSaves(context),
                onSave = { slot ->
                    viewModel.saveGame(context, slot)
                    savesVersion++
                },
                onLoad = { slot ->
                    viewModel.loadGame(context, slot)
                    onScreenChange(Screen.Dashboard)
                },
                onDelete = { slot ->
                    viewModel.deleteSave(context, slot)
                    savesVersion++
                },
                onBack = {
                    if (currentCareer == null) {
                        onBackToChoices()
                    } else {
                        onScreenChange(Screen.Dashboard)
                    }
                }
            )
        }
        currentCareer == null -> {
            CreationScreen(
                onCareerCreated = { fighter, difficulty ->
                    viewModel.createCareer(fighter, difficulty)
                    onScreenChange(Screen.Dashboard)
                },
                onQuickStartCreated = { fighter, difficulty ->
                    viewModel.createCareer(fighter, difficulty)
                    onScreenChange(Screen.ArrangeFight)
                }
            )
        }
        screen is Screen.Placeholder -> {
            val destination = (screen as Screen.Placeholder).destination
            PlaceholderScreen(
                title = destination.title,
                milestone = destination.milestone,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Rankings -> {
            RankingsScreen(
                world = world,
                playerName = currentCareer.fighter.name,
                playerRank = currentCareer.rank,
                playerFighter = currentCareer.fighter,
                onOpenFighter = openFighterProfile,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.FighterProfile -> {
            val profileName = (screen as Screen.FighterProfile).fighterName
            FighterProfileScreen(
                career = currentCareer,
                world = world,
                fighterName = profileName,
                // Last 5 from the world fight log (living world): the
                // log stores one entry per bout, winner first, so a
                // bout where he is the loser reads as a loss for him.
                recentBouts = world.fightLog
                    .filter {
                        it.fighterName == profileName ||
                            it.opponentName == profileName
                    }
                    .take(5)
                    .map { entry ->
                        val won = entry.fighterName == profileName
                        com.titlechase.boxinglegacy.model.FightRecord(
                            opponentName = if (won) {
                                entry.opponentName
                            } else {
                                entry.fighterName
                            },
                            result = if (won) "W" else "L",
                            method = if (entry.method == "decision") {
                                "UD"
                            } else {
                                entry.method
                            },
                            round = entry.round,
                            month = entry.month,
                            year = entry.year
                        )
                    },
                onOpenFighter = openFighterProfile,
                onBack = { onScreenChange(profileReturn) }
            )
        }
        screen is Screen.Career -> {
            CareerScreen(
                career = currentCareer,
                world = world,
                onOpenFighter = openFighterProfile,
                onRetire = { onScreenChange(Screen.Dynasty) },
                onRetireAndCreateNew = {
                    viewModel.retireToDynasty(PostCareerMode.SON)
                    onScreenChange(Screen.Dashboard)
                },
                onCallOffFight = { viewModel.callOffFight(it) },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Competitions -> {
            CompetitionsScreen(
                career = currentCareer,
                world = world,
                roadmap = viewModel.championshipRoadmap(),
                brackets = viewModel.competitionBrackets(),
                onBack = { onScreenChange(Screen.Dashboard) },
                onEnterCup = { viewModel.enterCup() },
                onAcceptTournament = { viewModel.acceptTournamentInvite() },
                onDeclineTournament = { viewModel.declineTournamentInvite() },
                onAcceptNations = { viewModel.acceptNationsCallUp() },
                onDeclineNations = { viewModel.declineNationsCallUp() },
                onArrangeVacantBelt = { viewModel.arrangeVacantBeltFight(it) }
            )
        }
        screen is Screen.Challenges -> {
            ChallengesScreen(
                career = currentCareer,
                onAccept = { viewModel.acceptChallenge(it) },
                onDecline = { viewModel.declineChallenge(it) },
                onNegotiate = { viewModel.negotiateChallenge(it) },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Dynasty -> {
            DynastyScreen(
                career = currentCareer,
                onRetireToDynasty = { mode ->
                    viewModel.retireToDynasty(mode)
                    onScreenChange(Screen.Dashboard)
                },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Amateur -> {
            AmateurScreen(
                career = currentCareer,
                onBout = { focus ->
                    viewModel.fightAmateurBout(focus)?.text
                },
                onOlympics = { viewModel.fightOlympics() },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.RingWalk -> {
            RingWalkScreen(
                career = currentCareer,
                onSetEntrance = { music, style ->
                    viewModel.setEntrance(music, style)
                },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Stable -> {
            StableScreen(
                career = currentCareer,
                candidates = viewModel.stableCandidates(),
                onSign = { fighter -> viewModel.signStableFighter(fighter) },
                onRelease = { name -> viewModel.releaseStableFighter(name) },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Promoter -> {
            PromoterScreen(
                career = currentCareer,
                promoters = viewModel.availablePromoters(),
                onSign = { promoter -> viewModel.signPromoter(promoter) },
                onLeave = { viewModel.leavePromoter() },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.PersonalNews -> {
            // v2 scheduling: the next fight is the next booked one,
            // with its date and venue — not the live session.
            val nextFight = viewModel.nextScheduledFight()
            PersonalNewsScreen(
                career = currentCareer,
                world = world,
                upcomingOpponent = nextFight?.let {
                    "${it.opponentName} · ${it.dateLine()}"
                } ?: fightSession?.opponent?.name,
                onOpenFighter = openFighterProfile,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.BoxingNews -> {
            BoxingNewsScreen(
                world = world,
                playerName = currentCareer.fighter.name,
                onOpenFighter = openFighterProfile,
                onAwards = { onScreenChange(Screen.Awards) },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Awards -> {
            AwardsScreen(
                career = currentCareer,
                world = world,
                onBack = { onScreenChange(Screen.BoxingNews) }
            )
        }
        screen is Screen.SocialFeed -> {
            SocialFeedScreen(
                career = currentCareer,
                world = world,
                onOpenFighter = openFighterProfile,
                onReply = { id, reply ->
                    viewModel.applyFeedReply(id, reply)
                },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Posters -> {
            PostersScreen(
                posters = currentCareer.posters,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Timeline -> {
            TimelineScreen(
                career = currentCareer,
                world = world,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Goals -> {
            GoalsScreen(
                career = currentCareer,
                world = world,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Settings -> {
            SettingsScreen(
                musicEnabled = musicEnabled,
                onToggleMusic = onToggleMusic,
                musicVolumePct = musicVolumePct,
                onVolumeChange = onVolumeChange,
                commentarySpeed = commentarySpeed,
                onSpeedChange = onSpeedChange,
                fontSize = FontSizeOption.fromScale(
                    GameSettings.fontScale(context)
                ),
                onFontSizeChange = onFontSizeChange,
                onNewFighter = {
                    viewModel.abandonCareer()
                    onScreenChange(Screen.Dashboard)
                },
                // v2.1: the settings workstream adds this parameter
                // with a default; it starts a new career the same way
                // the dashboard's button does.
                onNewCareer = {
                    viewModel.abandonCareer()
                    onScreenChange(Screen.Dashboard)
                },
                onExportSave = {
                    val uri = viewModel.prepareExport(context)
                    if (uri == null) {
                        viewModel.showNotice("No save file to share yet")
                    } else {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(
                            Intent.createChooser(intent, "Share save file")
                        )
                    }
                },
                onImportSave = onImportSave,
                saveNotice = saveNotice,
                onReplayTutorial = { showTutorial = true },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.MonthSummary -> {
            val summary = (screen as Screen.MonthSummary).summary
            MonthSummaryScreen(
                summary = summary,
                onContinue = {
                    onScreenChange(
                        if (summary.interview != null) {
                            Screen.ImpromptuInterview(summary.interview)
                        } else {
                            Screen.Dashboard
                        }
                    )
                }
            )
        }
        screen is Screen.TrainingCamp -> {
            // v2 scheduling: the camp prepares for the next booked
            // fight — its style for the sparring bonus, its name for
            // the diary. Falls back to the live session in fight week.
            val nextFight = viewModel.nextScheduledFight()
            TrainingCampScreen(
                career = currentCareer,
                opponentStyle = nextFight?.opponentStyle
                    ?: fightSession?.opponent?.style,
                onPreviewGains = { focus, length, sparring ->
                    viewModel.previewCampGains(focus, length, sparring)
                },
                onRunCamp = { focus, length, sparring, drillScore ->
                    viewModel.runTrainingCamp(
                        focus, length, sparring, drillScore
                    )
                },
                onBack = { onScreenChange(Screen.Dashboard) },
                opponentName = nextFight?.opponentName
                    ?: fightSession?.opponent?.name
            )
        }
        screen is Screen.Finance -> {
            FinanceScreen(
                career = currentCareer,
                world = world,
                buzz = viewModel.buzzTier(),
                hireableTrainers = viewModel.hireableTrainers(),
                availableSponsors = viewModel.availableSponsors(),
                onHireTrainer = { trainer -> viewModel.hireTrainer(trainer) },
                onFireTrainer = { viewModel.fireTrainer() },
                onHireManager = { name -> viewModel.hireManager(name) },
                onHireCutman = { level -> viewModel.hireCutman(level) },
                onHireDoctor = { level -> viewModel.hireDoctor(level) },
                onBuyGym = { level -> viewModel.buyGym(level) },
                onSignSponsor = { sponsor -> viewModel.signSponsor(sponsor) },
                onBuyMarket = { id, shares -> viewModel.buyMarket(id, shares) },
                onSellMarket = { id, shares ->
                    viewModel.sellMarket(id, shares)
                },
                onBuyBusiness = { id -> viewModel.buyBusiness(id) },
                onUpgradeBusiness = { id -> viewModel.upgradeBusiness(id) },
                onSellBusiness = { id -> viewModel.sellBusiness(id) },
                onBuyHome = { id -> viewModel.buyHome(id) },
                onSellHome = { viewModel.sellHome() },
                onBuyLuxury = { id -> viewModel.buyLuxury(id) },
                onSellLuxury = { id -> viewModel.sellLuxury(id) },
                onBuyBigBuy = { id -> viewModel.buyBigBuy(id) },
                onSellBigBuy = { id -> viewModel.sellBigBuy(id) },
                onFamilyTime = { viewModel.familyTime() },
                onSendMoneyHome = { amount ->
                    viewModel.sendMoneyHome(amount)
                },
                onHangOut = { name -> viewModel.hangOut(name) },
                onDeposit = { amount -> viewModel.depositSavings(amount) },
                onWithdraw = { amount -> viewModel.withdrawSavings(amount) },
                onBorrow = { amount -> viewModel.borrowLoan(amount) },
                onRepay = { amount -> viewModel.repayLoan(amount) },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.Rivalries -> {
            RivalriesScreen(
                career = currentCareer,
                world = world,
                onCallOut = { onScreenChange(Screen.ArrangeFight) },
                onOpenFighter = openFighterProfile,
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.ImpromptuInterview -> {
            ImpromptuInterviewScreen(
                scenario = (screen as Screen.ImpromptuInterview).scenario,
                onAnswer = { choice ->
                    viewModel.applyImpromptu(
                        choice,
                        fightSession?.opponent?.name
                    )
                    onScreenChange(Screen.Dashboard)
                }
            )
        }
        screen is Screen.PressConference -> {
            // v2 scheduling: the press conference happens in the gap
            // before the fight, on the next booked fight — not on
            // fight night. It works off the booking, no session yet.
            val nextFight = viewModel.nextScheduledFight()
            val session = fightSession
            when {
                nextFight != null -> {
                    PressConferenceScreen(
                        opponentName = nextFight.opponentName,
                        currentHype = nextFight.hype,
                        onChoice = { choice ->
                            viewModel.applyPress(choice)
                            onScreenChange(Screen.Dashboard)
                        },
                        onSkip = { onScreenChange(Screen.Dashboard) }
                    )
                }
                session != null -> {
                    PressConferenceScreen(
                        opponentName = session.opponent.name,
                        currentHype = session.hype,
                        onChoice = { choice ->
                            viewModel.applyPress(choice)
                            onScreenChange(Screen.WeighIn)
                        },
                        onSkip = { onScreenChange(Screen.WeighIn) }
                    )
                }
                else -> {
                    // v2.3 item 53: redirect in a side effect, never
                    // during composition.
                    LaunchedEffect(Unit) {
                        onScreenChange(Screen.Dashboard)
                    }
                }
            }
        }
        screen is Screen.ArrangeFight -> {
            ArrangeFightScreen(
                career = currentCareer,
                opponents = viewModel.availableOpponents(),
                playerRating = viewModel.playerRating(),
                preselectedName = preselected,
                badBloodOf = { name -> viewModel.badBloodWith(name) },
                onAgree = { opponent ->
                    viewModel.scheduleFight(opponent)
                    // v2 scheduling: the fight is booked for a future
                    // date, not fought today. The press conference —
                    // if the fight is big enough — happens now, in
                    // the gap. Otherwise straight to the dashboard,
                    // where the booked fight waits with its countdown.
                    onScreenChange(
                        if (viewModel.pressConferenceAvailable()) {
                            Screen.PressConference
                        } else {
                            Screen.Dashboard
                        }
                    )
                },
                onBack = { onScreenChange(Screen.Dashboard) }
            )
        }
        screen is Screen.FightDetail -> {
            val fight = (screen as Screen.FightDetail).fight
            val opponent = viewModel.opponentForScheduled(fight)
            if (opponent == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                FightDetailScreen(
                    career = currentCareer,
                    fight = fight,
                    opponent = opponent,
                    badBlood = viewModel.badBloodWith(fight.opponentName),
                    matchup = viewModel.styleMatchup(opponent),
                    checklist = viewModel.fightChecklist(fight, opponent),
                    onScouting = {
                        onScreenChange(Screen.Scouting(fight))
                    },
                    onSimulate = {
                        val outcome = viewModel.simulateFight(fight)
                        if (outcome != null) {
                            onScreenChange(Screen.FightResult)
                        } else {
                            onScreenChange(Screen.Dashboard)
                        }
                    },
                    onFightWeek = {
                        if (viewModel.startDueFight()) {
                            onScreenChange(Screen.WeighIn)
                        }
                    },
                    onForfeit = {
                        viewModel.forfeitFight(fight)
                        onScreenChange(Screen.Dashboard)
                    },
                    onBack = { onScreenChange(Screen.Dashboard) }
                )
            }
        }
        screen is Screen.Scouting -> {
            val fight = (screen as Screen.Scouting).fight
            val opponent = viewModel.opponentForScheduled(fight)
            if (opponent == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                ScoutingScreen(
                    career = currentCareer,
                    world = world,
                    fight = fight,
                    opponent = opponent,
                    badBlood = viewModel.badBloodWith(fight.opponentName),
                    onBack = { onScreenChange(Screen.FightDetail(fight)) }
                )
            }
        }
        screen is Screen.WeighIn -> {
            val session = fightSession
            if (session == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                WeighInScreen(
                    career = currentCareer,
                    session = session,
                    difficulty = currentCareer.difficulty,
                    onChoice = { choice -> viewModel.applyWeighIn(choice) },
                    onContinue = { onScreenChange(Screen.Strategy) },
                    onCancel = {
                        viewModel.cancelFight()
                        onScreenChange(Screen.Dashboard)
                    }
                )
            }
        }
        screen is Screen.Strategy -> {
            val session = fightSession
            if (session == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                StrategyScreen(
                    career = currentCareer,
                    session = session,
                    onStrategy = { strategy ->
                        viewModel.playRound(strategy)
                        onScreenChange(Screen.LiveFight)
                    },
                    onBack = { onScreenChange(Screen.Dashboard) }
                )
            }
        }
        screen is Screen.LiveFight -> {
            val session = fightSession
            if (session == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                LiveFightScreen(
                    session = session,
                    playerName = currentCareer.fighter.name,
                    playerStyle = currentCareer.fighter.style,
                    onGoAllOut = { viewModel.instinctGoAllOut() },
                    onStayPatient = { viewModel.dismissInstinctPrompt() },
                    onRoundFinished = {
                        if (session.outcome != null) {
                            viewModel.finishFight()
                            onScreenChange(Screen.FightResult)
                        } else {
                            // v2.3 idea 1: between rounds the player
                            // picks the next round's plan first.
                            onScreenChange(Screen.RoundBreak)
                        }
                    }
                )
            }
        }
        screen is Screen.RoundBreak -> {
            val session = fightSession
            if (session == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                RoundBreakScreen(
                    session = session,
                    playerName = currentCareer.fighter.name,
                    onPlanChosen = { plan ->
                        viewModel.applyRoundPlan(plan)
                        onScreenChange(Screen.Corner)
                    },
                    onNoChange = { onScreenChange(Screen.Corner) }
                )
            }
        }
        screen is Screen.Corner -> {
            val session = fightSession
            if (session == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                CornerScreen(
                    session = session,
                    career = currentCareer,
                    onCorner = { choice ->
                        viewModel.applyCorner(choice)
                        onScreenChange(Screen.Strategy)
                    }
                )
            }
        }
        screen is Screen.FightResult -> {
            val session = fightSession
            val outcome = session?.outcome
            if (session == null || outcome == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                FightResultScreen(
                    career = currentCareer,
                    outcome = outcome,
                    session = session,
                    onContinue = {
                        if (outcome.playerWon && !outcome.draw) {
                            onScreenChange(Screen.Interview)
                        } else {
                            viewModel.clearFight()
                            onScreenChange(Screen.Dashboard)
                        }
                    },
                    onRematch = {
                        // v2.3 idea 8: the rematch is booked right
                        // here — no preselect, no extra screen.
                        viewModel.scheduleRematch(session.opponent.name)
                        viewModel.clearFight()
                        onScreenChange(Screen.Dashboard)
                    }
                )
            }
        }
        screen is Screen.Interview -> {
            val session = fightSession
            if (session == null) {
                // v2.3 item 53: redirect in a side effect, never
                // during composition.
                LaunchedEffect(Unit) {
                    onScreenChange(Screen.Dashboard)
                }
            } else {
                InterviewScreen(
                    career = currentCareer,
                    session = session,
                    callOutOptions = viewModel.availableOpponents().map { opponent ->
                        opponent to if (
                            currentCareer.lastCallOutMonthKey ==
                            currentCareer.year * 12 + currentCareer.month
                        ) {
                            "Already called someone out this month — one challenge a month."
                        } else {
                            callOutBlockedReason(
                                currentCareer.rank, opponent.rank
                            )
                        }
                    },
                    onInterview = { choice ->
                        viewModel.applyInterview(choice)
                        viewModel.clearFight()
                        onScreenChange(Screen.Dashboard)
                    },
                    onCallOut = { opponent ->
                        viewModel.applyInterview(InterviewChoice.CALL_OUT)
                        viewModel.callOut(opponent)
                        viewModel.clearFight()
                        onScreenChange(Screen.ArrangeFight)
                    },
                    onSkip = {
                        viewModel.clearFight()
                        onScreenChange(Screen.Dashboard)
                    }
                )
            }
        }
        else -> {
            DashboardScreen(
                career = currentCareer,
                world = world,
                onMenu = { destination ->
                    onScreenChange(
                        when (destination) {
                            MenuDestination.PERSONAL_NEWS -> Screen.PersonalNews
                            MenuDestination.CAREER -> Screen.Career
                            MenuDestination.BOXING_NEWS -> Screen.BoxingNews
                            MenuDestination.RANKINGS -> Screen.Rankings
                            MenuDestination.ADVANCE_MONTH ->
                                Screen.MonthSummary(viewModel.advanceMonth())
                            MenuDestination.ARRANGE_FIGHT -> Screen.ArrangeFight
                            MenuDestination.FINANCE -> Screen.Finance
                            MenuDestination.RIVALRIES -> Screen.Rivalries
                            MenuDestination.TRAINING_CAMP -> Screen.TrainingCamp
                            MenuDestination.SAVE_LOAD -> Screen.Saves
                            MenuDestination.COMPETITIONS -> Screen.Competitions
                            MenuDestination.CHALLENGES -> Screen.Challenges
                            MenuDestination.DYNASTY -> Screen.Dynasty
                            MenuDestination.AMATEUR -> Screen.Amateur
                            MenuDestination.RING_WALK -> Screen.RingWalk
                            MenuDestination.STABLE -> Screen.Stable
                            MenuDestination.PROMOTER -> Screen.Promoter
                            MenuDestination.SOCIAL_FEED -> Screen.SocialFeed
                            MenuDestination.POSTERS -> Screen.Posters
                            MenuDestination.TIMELINE -> Screen.Timeline
                            MenuDestination.GOALS -> Screen.Goals
                            else -> Screen.Placeholder(destination)
                        }
                    )
                },
                onNewCareer = {
                    viewModel.abandonCareer()
                    onScreenChange(Screen.Dashboard)
                },
                // v2.1: the dashboard workstream renders the award and
                // new-records banners from the career and clears them
                // through these callbacks.
                onDismissAward = { viewModel.dismissAwardBanner() },
                onClearNewRecords = { viewModel.clearNewRecords() },
                musicEnabled = musicEnabled,
                onToggleMusic = onToggleMusic,
                onOpenSettings = { onScreenChange(Screen.Settings) },
                saveNotice = saveNotice,
                onClearSaveNotice = { viewModel.clearSaveNotice() },
                // v2 scheduling: the press conference happens in the
                // gap before fight week, and fight week starts the
                // weigh-in — both now run through the assistant's
                // single next action, not separate callbacks.
                onFightDetail = {
                    viewModel.nextScheduledFight()?.let { fight ->
                        onScreenChange(Screen.FightDetail(fight))
                    }
                },
                pressConferenceAvailable = viewModel.pressConferenceAvailable(),
                nextAction = nextAction,
                onNextAction = handleNextAction,
                // v2.3 item 56: the journey card and the coach's
                // mailbox live on the dashboard; the mailbox jumps
                // reuse the assistant's own action mapping.
                roadmap = viewModel.championshipRoadmap(),
                mailbox = viewModel.coachMailbox(),
                onMailboxAction = handleNextAction,
                onJourneyClick = { onScreenChange(Screen.Competitions) }
            )
        }
        }
    }
    }
}
