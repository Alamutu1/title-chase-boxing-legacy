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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.titlechase.boxinglegacy.state.GameViewModel
import com.titlechase.boxinglegacy.ui.BoxingNewsScreen
import com.titlechase.boxinglegacy.ui.CareerScreen
import com.titlechase.boxinglegacy.ui.CreationScreen
import com.titlechase.boxinglegacy.ui.DashboardScreen
import com.titlechase.boxinglegacy.ui.MenuDestination
import com.titlechase.boxinglegacy.ui.MonthSummaryScreen
import com.titlechase.boxinglegacy.ui.PersonalNewsScreen
import com.titlechase.boxinglegacy.ui.PlaceholderScreen
import com.titlechase.boxinglegacy.ui.RankingsScreen
import com.titlechase.boxinglegacy.ui.theme.TitleChaseTheme

/**
 * Milestone 1: boxer creation + dashboard. The game state lives in
 * GameViewModel; navigation is a small state machine. Menu destinations
 * whose screens arrive in later milestones open a placeholder.
 */
private sealed interface Screen {
    data object Create : Screen
    data object Dashboard : Screen
    data object Rankings : Screen
    data object Career : Screen
    data object PersonalNews : Screen
    data object BoxingNews : Screen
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
            MonthSummaryScreen(
                summary = (screen as Screen.MonthSummary).summary,
                onContinue = { screen = Screen.Dashboard }
            )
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
