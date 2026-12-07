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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.EntranceMusic
import com.titlechase.boxinglegacy.model.EntranceStyle
import com.titlechase.boxinglegacy.model.HALL_OF_FAME_THRESHOLD
import com.titlechase.boxinglegacy.model.MAJOR_BELTS
import com.titlechase.boxinglegacy.model.PostCareerMode
import com.titlechase.boxinglegacy.model.Promoter
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.legacyScore
import com.titlechase.boxinglegacy.state.SaveManager
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.MenuButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 5 screens: competitions, dynasty and legacy, saves, amateur
 * career, ring walk, stable and promoter.
 */

@Composable
private fun M5Column(onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        content()
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }
}

@Composable
private fun InfoCard(title: String, lines: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            for (line in lines) {
                Text(text = line, color = TextPrimary, fontSize = 14.sp)
            }
        }
    }
}

/** Competitions: the belts, the tournament, the cup and the Nations Cup. */
@Composable
fun CompetitionsScreen(
    career: CareerState,
    onBack: () -> Unit
) {
    val comp = career.competitions
    M5Column(onBack = onBack) {
        Text(
            text = "Competitions",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "The belts run all year. The Knockout Cup runs " +
                "January to March, the Champions Tournament May to July, " +
                "and the Nations Cup November to December every 2 years. " +
                "One competition a month, so you can plan your year.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        val beltLines = mutableListOf<String>()
        if (comp.undisputed) {
            beltLines += "UNDISPUTED CHAMPION — all four major belts!"
        }
        if (comp.beltsHeld.isEmpty()) {
            beltLines += "No belts yet. Beat a champion to take his belt."
        } else {
            beltLines += "Belts held: " +
                comp.beltsHeld.joinToString(", ") { it.displayName }
            beltLines += "Title defences: ${comp.titleDefences}"
        }
        beltLines += "Still to win: " +
            MAJOR_BELTS.filter { it !in comp.beltsHeld }
                .joinToString(", ") { it.displayName }
                .ifBlank { "none — you hold them all" }
        InfoCard("THE BELTS", beltLines)
        InfoCard(
            "CHAMPIONS TOURNAMENT",
            listOf(
                "Status: ${comp.tournament.stage.displayName}",
                "Wins: ${comp.tournamentWins} tournament(s) won",
                "Group wins this year: ${comp.tournament.groupWins}",
                comp.tournament.note
            ).filter { it.isNotBlank() }
        )
        InfoCard(
            "KNOCKOUT CUP",
            listOf(
                "Status: ${comp.cup.stage.displayName}",
                "Wins: ${comp.cupWins} cup(s) won",
                comp.cup.note
            ).filter { it.isNotBlank() }
        )
        InfoCard(
            "NATIONS CUP",
            listOf(
                "Status: ${comp.nations.stage.displayName}",
                "Wins: ${comp.nationsWins} Nations Cup(s) won",
                comp.nations.note
            ).filter { it.isNotBlank() }
        )
    }
}

/** Dynasty and legacy: the score, the Hall of Fame, and what comes next. */
@Composable
fun DynastyScreen(
    career: CareerState,
    onRetireToDynasty: (PostCareerMode) -> Unit,
    onBack: () -> Unit
) {
    val score = legacyScore(career)
    val hof = score >= HALL_OF_FAME_THRESHOLD
    M5Column(onBack = onBack) {
        Text(
            text = "Dynasty & Legacy",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        InfoCard(
            "LEGACY SCORE",
            listOf(
                "Your legacy: $score",
                "Hall of Fame needs: $HALL_OF_FAME_THRESHOLD",
                if (hof) {
                    "You are a Hall of Famer. The sport will remember you."
                } else {
                    "Win titles, defend them, and the score climbs."
                },
                "Record: ${career.fighter.record.wins}-" +
                    "${career.fighter.record.losses}-" +
                    "${career.fighter.record.draws}",
                "Belts held: ${career.competitions.beltsHeld.size}, " +
                    "defences: ${career.competitions.titleDefences}",
                "Rivalries settled in the ring: " +
                    "${career.rivalries.sumOf { it.fights }} fights"
            )
        )
        if (career.dynasty != null) {
            InfoCard(
                "DYNASTY",
                listOf(
                    "Son of ${career.dynasty.fatherName}",
                    "Father's legacy: ${career.dynasty.fatherLegacy}",
                    "The old rivals are yours now. Settle their grudges."
                )
            )
        }
        if (!career.retired) {
            Text(
                text = "When you hang up the gloves, what happens next?",
                color = TextSecondary,
                fontSize = 14.sp
            )
            GoldButton(
                text = "Retire — my son takes over",
                onClick = { onRetireToDynasty(PostCareerMode.SON) },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Your son starts at 18 with your rivals, your " +
                    "grudges, and you in his corner as trainer.",
                color = TextSecondary,
                fontSize = 13.sp
            )
            MenuButton(
                label = "Retire — become a trainer",
                onClick = { onRetireToDynasty(PostCareerMode.TRAINER) }
            )
            MenuButton(
                label = "Retire — become a promoter",
                onClick = { onRetireToDynasty(PostCareerMode.PROMOTER) }
            )
            MenuButton(
                label = "Retire — walk away",
                onClick = { onRetireToDynasty(PostCareerMode.NONE) }
            )
        } else {
            Text(
                text = "You are retired. Your legacy is " +
                    if (hof) "in the Hall of Fame." else "written in the record books.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

/** File-based saves: three slots, no confusing copy-paste. */
@Composable
fun SavesScreen(
    saves: List<SaveManager.SaveInfo>,
    onSave: (Int) -> Unit,
    onLoad: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onBack: () -> Unit
) {
    M5Column(onBack = onBack) {
        Text(
            text = "Save / Load",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Three save slots on the phone. Save before a big " +
                "fight, load it back if the night goes wrong.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        for (slot in 1..SaveManager.SLOT_COUNT) {
            val info = saves.firstOrNull { it.slot == slot }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Slot $slot",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (info == null) {
                        Text(
                            text = "Empty",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = "${info.fighterName} — Rank " +
                                "#${info.rank}, ${monthName(info.month)} " +
                                "${info.year}",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldButton(
                            text = "Save",
                            onClick = { onSave(slot) },
                            modifier = Modifier.weight(1f)
                        )
                        if (info != null) {
                            MenuButton(
                                label = "Load",
                                onClick = { onLoad(slot) },
                                modifier = Modifier.weight(1f)
                            )
                            MenuButton(
                                label = "Delete",
                                onClick = { onDelete(slot) },
                                modifier = Modifier.weight(1f)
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

/** Amateur career: bouts with a training focus, and the Olympics. */
@Composable
fun AmateurScreen(
    career: CareerState,
    onBout: (AttributeKey) -> String?,
    onOlympics: () -> List<String>?,
    onBack: () -> Unit
) {
    var focus by remember { mutableStateOf(AttributeKey.POWER) }
    var lastResult by remember { mutableStateOf<String?>(null) }
    var olympicLines by remember { mutableStateOf<List<String>?>(null) }
    val amateur = career.amateur
    val olympicsOpen = amateur.phaseActive && career.month == 8 &&
        career.year % 4 == 0
    M5Column(onBack = onBack) {
        Text(
            text = "Amateur Career",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Every career starts as an amateur. Fight up to 5 " +
                "bouts before turning pro — each bout trains one skill. " +
                "The first pro fight ends the amateur phase. In August " +
                "of an Olympic year, fight for gold.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        InfoCard(
            "AMATEUR RECORD",
            listOf(
                "Bouts fought: ${amateur.boutsFought} / 5",
                "Olympic gold: ${if (amateur.olympicGold) "YES" else "No"}",
                "Phase: ${if (amateur.phaseActive) "active" else "over — you turned pro"}"
            )
        )
        if (amateur.phaseActive) {
            SectionTitle(text = "Training focus for the next bout")
            for (key in AttributeKey.entries) {
                MenuButton(
                    label = if (key == focus) {
                        "✓ ${key.displayName}"
                    } else {
                        key.displayName
                    },
                    onClick = { focus = key }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            GoldButton(
                text = "Fight amateur bout",
                onClick = {
                    lastResult = onBout(focus)
                    olympicLines = null
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (olympicsOpen) {
                Spacer(modifier = Modifier.height(8.dp))
                GoldButton(
                    text = "Fight the Olympics",
                    onClick = {
                        olympicLines = onOlympics()
                        lastResult = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (lastResult != null) {
                Text(
                    text = lastResult!!,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (olympicLines != null) {
                for (line in olympicLines!!) {
                    Text(
                        text = line,
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/** Ring walk: entrance music and style. The crowd lifts round 1. */
@Composable
fun RingWalkScreen(
    career: CareerState,
    onSetEntrance: (EntranceMusic, EntranceStyle) -> Unit,
    onBack: () -> Unit
) {
    var music by remember { mutableStateOf(career.entranceMusic) }
    var style by remember { mutableStateOf(career.entranceStyle) }
    M5Column(onBack = onBack) {
        Text(
            text = "Ring Walk",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "How you walk to the ring matters. A showman with a " +
                "big crowd behind him hits harder in round 1 — and a " +
                "big fight means a big crowd.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        SectionTitle(text = "Entrance style")
        for (option in EntranceStyle.entries) {
            MenuButton(
                label = if (option == style) {
                    "✓ ${option.displayName} — ${option.description}"
                } else {
                    "${option.displayName} — ${option.description}"
                },
                onClick = { style = option }
            )
        }
        SectionTitle(text = "Entrance music")
        for (option in EntranceMusic.entries) {
            MenuButton(
                label = if (option == music) {
                    "✓ ${option.displayName}"
                } else {
                    option.displayName
                },
                onClick = { music = option }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        GoldButton(
            text = "Save ring walk",
            onClick = { onSetEntrance(music, style) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** The stable: young fighters you manage. They fight monthly; you take a cut. */
@Composable
fun StableScreen(
    career: CareerState,
    candidates: List<RosterFighter>,
    onSign: (RosterFighter) -> Boolean,
    onRelease: (String) -> Unit,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf<String?>(null) }
    M5Column(onBack = onBack) {
        Text(
            text = "My Stable",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Sign up to 3 young fighters. They fight once a " +
                "month and you take a cut of their purse when they win. " +
                "Signing costs \$500.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        if (career.stable.isEmpty()) {
            Text(
                text = "Your stable is empty.",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }
        for (member in career.stable) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = member.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rating ${member.rating} · " +
                            "${member.wins} wins, ${member.losses} losses · " +
                            "purse \$${member.monthlyPurse}",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    MenuButton(
                        label = "Release",
                        onClick = { onRelease(member.name) }
                    )
                }
            }
        }
        SectionTitle(text = "Fighters to sign")
        for (candidate in candidates) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = candidate.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rating ${candidate.rating} · " +
                            "${candidate.wins} wins, ${candidate.losses} losses",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    GoldButton(
                        text = "Sign — \$500",
                        onClick = {
                            message = if (onSign(candidate)) {
                                "Signed ${candidate.name}."
                            } else {
                                "Could not sign — stable full or not " +
                                    "enough cash."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        if (message != null) {
            Text(
                text = message!!,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Promoter: big fights, bigger purses, for a cut of it. */
@Composable
fun PromoterScreen(
    career: CareerState,
    promoters: List<Promoter>,
    onSign: (Promoter) -> Unit,
    onLeave: () -> Unit,
    onBack: () -> Unit
) {
    M5Column(onBack = onBack) {
        Text(
            text = "Promoter",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "A promoter gets you the big fights and boosts your " +
                "purse — and takes a cut of every purse. With a " +
                "promoter, your manager's cut drops from 15% to 5%.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        if (career.promoter != null) {
            InfoCard(
                "CURRENT PROMOTER",
                listOf(
                    career.promoter.name,
                    "Cut: ${career.promoter.cutPct}% · " +
                        "Purse boost: +${career.promoter.purseBoostPct}%",
                    career.promoter.description
                )
            )
            MenuButton(
                label = "Leave promoter",
                onClick = onLeave
            )
        } else {
            Text(
                text = "You have no promoter. You keep the full purse " +
                    "after the manager's 15%.",
                color = TextPrimary,
                fontSize = 14.sp
            )
        }
        SectionTitle(text = "Promoters")
        for (promoter in promoters) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavySurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = promoter.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Cut ${promoter.cutPct}% · " +
                            "Purse boost +${promoter.purseBoostPct}%",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = promoter.description,
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    GoldButton(
                        text = "Sign with ${promoter.name}",
                        onClick = { onSign(promoter) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
