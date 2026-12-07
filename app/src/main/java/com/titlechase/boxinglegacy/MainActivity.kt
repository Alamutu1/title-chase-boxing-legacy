package com.titlechase.boxinglegacy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.titlechase.boxinglegacy.model.ImpromptuScenario
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.state.GameViewModel
import com.titlechase.boxinglegacy.ui.AmateurScreen
import com.titlechase.boxinglegacy.ui.ArrangeFightScreen
import com.titlechase.boxinglegacy.ui.BoxingNewsScreen
import com.titlechase.boxinglegacy.ui.CareerScreen
import com.titlechase.boxinglegacy.ui.CompetitionsScreen
import com.titlechase.boxinglegacy.ui.CornerScreen
import com.titlechase.boxinglegacy.ui.CreationScreen
import com.titlechase.boxinglegacy.ui.DashboardScreen
import com.titlechase.boxinglegacy.ui.DynastyScreen
import com.titlechase.boxinglegacy.ui.FightResultScreen
import com.titlechase.boxinglegacy.ui.FinanceScreen
import com.titlechase.boxinglegacy.ui.ImpromptuInterviewScreen
import com.titlechase.boxinglegacy.ui.InterviewScreen
import com.titlechase.boxinglegacy.ui.LiveFightScreen
import com.titlechase.boxinglegacy.ui.MenuDestination
import com.titlechase.boxinglegacy.ui.MonthSummaryScreen
import com.titlechase.boxinglegacy.ui.PersonalNewsScreen
import com.titlechase.boxinglegacy.ui.PlaceholderScreen
import com.titlechase.boxinglegacy.ui.PressConferenceScreen
import com.titlechase.boxinglegacy.ui.PromoterScreen
import com.titlechase.boxinglegacy.ui.RankingsScreen
import com.titlechase.boxinglegacy.ui.RingWalkScreen
import com.titlechase.boxinglegacy.ui.RivalriesScreen
import com.titlechase.boxinglegacy.ui.SavesScreen
import com.titlechase.boxinglegacy.ui.StableScreen
import com.titlechase.boxinglegacy.ui.StrategyScreen
import com.titlechase.boxinglegacy.ui.TrainingCampScreen
import com.titlechase.boxinglegacy.ui.WeighInScreen
import com.titlechase.boxinglegacy.ui.theme.TitleChaseTheme

/**
 * Milestone 3: fights wired into the navigation state machine.
 * Fight flow: Arrange Fight -> Weigh-In -> Strategy -> Live Fight ->
 * Corner -> Strategy ... -> Result -> Interview -> Dashboard.
 */
private sealed interface Screen {
    data object Create : Screen
    data object Dashboard : Screen
    data object Rankings : Screen
    data object Career : Screen
    data object PersonalNews : Screen
    data object BoxingNews : Screen
    data object ArrangeFight : Screen
    data object WeighIn : Screen
    data object Strategy : Screen
    data object LiveFight : Screen
    data object Corner : Screen
    data object FightResult : Screen
    data object Interview : Screen
    data object TrainingCamp : Screen
    data object Finance : Screen
    data object Rivalries : Screen
    data class ImpromptuInterview(val scenario: ImpromptuScenario) : Screen
    data object PressConference : Screen
    data object Competitions : Screen
    data object Dynasty : Screen
    data object Saves : Screen
    data object Amateur : Screen
    data object RingWalk : Screen
    data object Stable : Screen
    data object Promoter : Screen
    data class MonthSummary(val summary: com.titlechase.boxinglegacy.model.MonthSummary) : Screen
    data class Placeholder(val destination: MenuDestination) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TitleChaseTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TitleChaseApp()
                }
            }
        }
    }
}

@Composable
private fun TitleChaseApp(viewModel: GameViewModel = viewModel()) {
    val career by viewModel.career.collectAsState()
    val world by viewModel.world.collectAsState()
    val fightSession by viewModel.fightSession.collectAsState()
    val preselected by viewModel.preselectedOpponent.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Create) }

    val currentCareer = career
    when {
        currentCareer == null -> {
            CreationScreen(
                onCareerCreated = { fighter, difficulty ->
                    viewModel.createCareer(fighter, difficulty)
                    screen = Screen.Dashboard
                }
            )
        }
        screen is Screen.Placeholder -> {
            val destination = (screen as Screen.Placeholder).destination
            PlaceholderScreen(
                title = destination.title,
                milestone = destination.milestone,
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Rankings -> {
            RankingsScreen(
                world = world,
                playerName = currentCareer.fighter.name,
                playerRank = currentCareer.rank,
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Career -> {
            CareerScreen(
                career = currentCareer,
                onRetire = { screen = Screen.Dynasty },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Competitions -> {
            CompetitionsScreen(
                career = currentCareer,
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Dynasty -> {
            DynastyScreen(
                career = currentCareer,
                onRetireToDynasty = { mode ->
                    viewModel.retireToDynasty(mode)
                    screen = Screen.Dashboard
                },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Saves -> {
            val context = LocalContext.current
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
                    screen = Screen.Dashboard
                },
                onDelete = { slot ->
                    viewModel.deleteSave(context, slot)
                    savesVersion++
                },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Amateur -> {
            AmateurScreen(
                career = currentCareer,
                onBout = { focus ->
                    viewModel.fightAmateurBout(focus)?.text
                },
                onOlympics = { viewModel.fightOlympics() },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.RingWalk -> {
            RingWalkScreen(
                career = currentCareer,
                onSetEntrance = { music, style ->
                    viewModel.setEntrance(music, style)
                },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Stable -> {
            StableScreen(
                career = currentCareer,
                candidates = viewModel.stableCandidates(),
                onSign = { fighter -> viewModel.signStableFighter(fighter) },
                onRelease = { name -> viewModel.releaseStableFighter(name) },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Promoter -> {
            PromoterScreen(
                career = currentCareer,
                promoters = viewModel.availablePromoters(),
                onSign = { promoter -> viewModel.signPromoter(promoter) },
                onLeave = { viewModel.leavePromoter() },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.PersonalNews -> {
            PersonalNewsScreen(
                career = currentCareer,
                world = world,
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.BoxingNews -> {
            BoxingNewsScreen(
                world = world,
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.MonthSummary -> {
            val summary = (screen as Screen.MonthSummary).summary
            MonthSummaryScreen(
                summary = summary,
                onContinue = {
                    screen = if (summary.interview != null) {
                        Screen.ImpromptuInterview(summary.interview)
                    } else {
                        Screen.Dashboard
                    }
                }
            )
        }
        screen is Screen.TrainingCamp -> {
            TrainingCampScreen(
                career = currentCareer,
                opponentStyle = fightSession?.opponent?.style,
                onRunCamp = { focus, length, sparring ->
                    viewModel.runTrainingCamp(focus, length, sparring)
                },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Finance -> {
            FinanceScreen(
                career = currentCareer,
                buzz = viewModel.buzzTier(),
                hireableTrainers = viewModel.hireableTrainers(),
                availableSponsors = viewModel.availableSponsors(),
                onHireTrainer = { trainer -> viewModel.hireTrainer(trainer) },
                onFireTrainer = { viewModel.fireTrainer() },
                onHireCutman = { level -> viewModel.hireCutman(level) },
                onHireDoctor = { level -> viewModel.hireDoctor(level) },
                onBuyGym = { level -> viewModel.buyGym(level) },
                onSignSponsor = { sponsor -> viewModel.signSponsor(sponsor) },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.Rivalries -> {
            RivalriesScreen(
                career = currentCareer,
                onBack = { screen = Screen.Dashboard }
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
                    screen = Screen.Dashboard
                }
            )
        }
        screen is Screen.PressConference -> {
            val session = fightSession
            if (session == null) {
                screen = Screen.Dashboard
            } else {
                PressConferenceScreen(
                    opponentName = session.opponent.name,
                    currentHype = session.hype,
                    onChoice = { choice ->
                        viewModel.applyPress(choice)
                        screen = Screen.WeighIn
                    },
                    onSkip = { screen = Screen.WeighIn }
                )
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
                    screen = if (viewModel.pressConferenceAvailable()) {
                        Screen.PressConference
                    } else {
                        Screen.WeighIn
                    }
                },
                onBack = { screen = Screen.Dashboard }
            )
        }
        screen is Screen.WeighIn -> {
            val session = fightSession
            if (session == null) {
                screen = Screen.Dashboard
            } else {
                WeighInScreen(
                    career = currentCareer,
                    session = session,
                    difficulty = currentCareer.difficulty,
                    onChoice = { choice -> viewModel.applyWeighIn(choice) },
                    onContinue = { screen = Screen.Strategy },
                    onCancel = {
                        viewModel.cancelFight()
                        screen = Screen.Dashboard
                    }
                )
            }
        }
        screen is Screen.Strategy -> {
            val session = fightSession
            if (session == null) {
                screen = Screen.Dashboard
            } else {
                StrategyScreen(
                    career = currentCareer,
                    session = session,
                    onStrategy = { strategy ->
                        viewModel.playRound(strategy)
                        screen = Screen.LiveFight
                    },
                    onBack = { screen = Screen.Dashboard }
                )
            }
        }
        screen is Screen.LiveFight -> {
            val session = fightSession
            if (session == null) {
                screen = Screen.Dashboard
            } else {
                LiveFightScreen(
                    session = session,
                    playerName = currentCareer.fighter.name,
                    playerStyle = currentCareer.fighter.style,
                    onRoundFinished = {
                        if (session.outcome != null) {
                            viewModel.finishFight()
                            screen = Screen.FightResult
                        } else {
                            screen = Screen.Corner
                        }
                    }
                )
            }
        }
        screen is Screen.Corner -> {
            val session = fightSession
            if (session == null) {
                screen = Screen.Dashboard
            } else {
                CornerScreen(
                    session = session,
                    career = currentCareer,
                    onCorner = { choice ->
                        viewModel.applyCorner(choice)
                        screen = Screen.Strategy
                    }
                )
            }
        }
        screen is Screen.FightResult -> {
            val session = fightSession
            val outcome = session?.outcome
            if (session == null || outcome == null) {
                screen = Screen.Dashboard
            } else {
                FightResultScreen(
                    career = currentCareer,
                    outcome = outcome,
                    session = session,
                    onContinue = {
                        if (outcome.playerWon && !outcome.draw) {
                            screen = Screen.Interview
                        } else {
                            viewModel.clearFight()
                            screen = Screen.Dashboard
                        }
                    }
                )
            }
        }
        screen is Screen.Interview -> {
            val session = fightSession
            if (session == null) {
                screen = Screen.Dashboard
            } else {
                InterviewScreen(
                    career = currentCareer,
                    session = session,
                    callOutOptions = viewModel.availableOpponents().map { opponent ->
                        opponent to callOutBlockedReason(
                            currentCareer.rank, opponent.rank
                        )
                    },
                    onInterview = { choice ->
                        viewModel.applyInterview(choice)
                        viewModel.clearFight()
                        screen = Screen.Dashboard
                    },
                    onCallOut = { opponent ->
                        viewModel.applyInterview(InterviewChoice.CALL_OUT)
                        viewModel.callOut(opponent)
                        viewModel.clearFight()
                        screen = Screen.ArrangeFight
                    },
                    onSkip = {
                        viewModel.clearFight()
                        screen = Screen.Dashboard
                    }
                )
            }
        }
        else -> {
            DashboardScreen(
                career = currentCareer,
                onMenu = { destination ->
                    screen = when (destination) {
                        MenuDestination.PERSONAL_NEWS -> Screen.PersonalNews
                        MenuDestination.CAREER -> Screen.Career
                        MenuDestination.BOXING_NEWS -> Screen.BoxingNews
                        MenuDestination.RANKINGS -> Screen.Rankings
                        MenuDestination.ADVANCE_MONTH -> Screen.MonthSummary(viewModel.advanceMonth())
                        MenuDestination.ARRANGE_FIGHT -> Screen.ArrangeFight
                        MenuDestination.FINANCE -> Screen.Finance
                        MenuDestination.RIVALRIES -> Screen.Rivalries
                        MenuDestination.TRAINING_CAMP -> Screen.TrainingCamp
                        MenuDestination.SAVE_LOAD -> Screen.Saves
                        MenuDestination.COMPETITIONS -> Screen.Competitions
                        MenuDestination.DYNASTY -> Screen.Dynasty
                        MenuDestination.AMATEUR -> Screen.Amateur
                        MenuDestination.RING_WALK -> Screen.RingWalk
                        MenuDestination.STABLE -> Screen.Stable
                        MenuDestination.PROMOTER -> Screen.Promoter
                        else -> Screen.Placeholder(destination)
                    }
                },
                onNewCareer = {
                    viewModel.abandonCareer()
                    screen = Screen.Create
                }
            )
        }
    }
}
