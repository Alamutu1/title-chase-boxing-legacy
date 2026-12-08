package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.BracketRoundStatus
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.ChampionshipRoadmap
import com.titlechase.boxinglegacy.model.CompetitionBracket
import com.titlechase.boxinglegacy.model.CupStage
import com.titlechase.boxinglegacy.model.EntranceMusic
import com.titlechase.boxinglegacy.model.EntranceStyle
import com.titlechase.boxinglegacy.model.HALL_OF_FAME_THRESHOLD
import com.titlechase.boxinglegacy.model.MAJOR_BELTS
import com.titlechase.boxinglegacy.model.NationsStage
import com.titlechase.boxinglegacy.model.PostCareerMode
import com.titlechase.boxinglegacy.model.Promoter
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.TournamentStage
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.legacyScore
import com.titlechase.boxinglegacy.sim.bestFromCountry
import com.titlechase.boxinglegacy.sim.nationsTeammates
import com.titlechase.boxinglegacy.state.SaveManager
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.MenuButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 5 screens: competitions, dynasty and legacy, saves, amateur
 * career, ring walk, stable and promoter.
 */

@Composable
private fun M5Column(
    section: SectionId,
    title: String,
    onBack: () -> Unit,
    hint: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    ScreenScaffold(section = section, onBack = onBack, hint = hint) {
        SectionHeader(section = section, title = title)
        Spacer(modifier = Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            content()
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

/** v2.3 road to the title: rank, record, belts, next target. */
@Composable
private fun RoadmapCard(roadmap: ChampionshipRoadmap) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "ROAD TO THE TITLE",
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rank #${roadmap.rank} · Record " +
                    "${roadmap.record} · Belts " +
                    "${roadmap.beltsHeld.size}/4",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (roadmap.nextTargetName != null &&
                roadmap.nextTargetRank != null
            ) {
                Text(
                    text = "Next target: #${roadmap.nextTargetRank} " +
                        roadmap.nextTargetName,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            if (roadmap.nextTargetNote.isNotBlank()) {
                Text(
                    text = roadmap.nextTargetNote,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            for (row in roadmap.beltRows) {
                Text(
                    text = "${row.org.displayName} — ${row.status}",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            if (roadmap.undisputedNote.isNotBlank()) {
                Text(
                    text = roadmap.undisputedNote,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            for (note in roadmap.rankNotes) {
                Text(
                    text = "• $note",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

/** v2.3 route to the final: one competition's bracket as a path. */
@Composable
private fun BracketCard(bracket: CompetitionBracket) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = bracket.title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (bracket.prizeNote.isNotBlank()) {
                Text(
                    text = bracket.prizeNote,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
            for (round in bracket.rounds) {
                val (icon, iconColor) = when (round.status) {
                    BracketRoundStatus.WON ->
                        "✓" to Color(0xFF2ECC71)
                    BracketRoundStatus.LOST ->
                        "✗" to Color(0xFFE74C3C)
                    BracketRoundStatus.BOOKED ->
                        "📅" to Gold
                    BracketRoundStatus.NEXT ->
                        "▶" to Gold
                    BracketRoundStatus.LOCKED ->
                        "🔒" to TextSecondary
                }
                // The opponent's name is shown when it is known and
                // the detail line does not already carry it.
                val detailLine =
                    if (round.opponentName != null &&
                        !round.detail.contains(round.opponentName)
                    ) {
                        "vs ${round.opponentName} — ${round.detail}"
                    } else {
                        round.detail
                    }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = icon,
                        color = iconColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Column {
                        Text(
                            text = "${round.label} — ${round.monthLabel}",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (detailLine.isNotBlank()) {
                            Text(
                                text = detailLine,
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Competitions: the belts, the tournament, the cup and the Nations Cup.
 *
 * v2 call-ups: nothing here is auto-played any more. Every card says,
 * in plain words, what is coming, when it runs, whether the player
 * is eligible, and what he needs to do — enter the cup, answer the
 * invite, answer the call-up. Tournament bouts are real fights: one
 * per month, booked like any other fight and fought on Fight Night.
 * A tournament bout whose month passes unfought is forfeited.
 *
 * v2.2 at a glance: the top card always answers the three questions
 * in one place — what competition the player is in, what the next
 * match is, and what to do next — so the screen never leaves him
 * guessing. Every finished competition also says when the next
 * edition runs, so there are no dead ends.
 *
 * Vacant belts: a belt left vacant (stripped champion, retired
 * champion) gets its own card with a real button per belt. The
 * button calls [onArrangeVacantBelt], which the app wires to
 * viewModel.arrangeVacantBeltFight (top 10 only, per that function);
 * until the app passes it, the button does nothing.
 */
@Composable
fun CompetitionsScreen(
    career: CareerState,
    world: WorldState,
    onBack: () -> Unit,
    onEnterCup: () -> Unit = {},
    onAcceptTournament: () -> Unit = {},
    onDeclineTournament: () -> Unit = {},
    onAcceptNations: () -> Unit = {},
    onDeclineNations: () -> Unit = {},
    onArrangeVacantBelt: (BeltOrg) -> Unit = {},
    roadmap: ChampionshipRoadmap? = null,
    brackets: List<CompetitionBracket> = emptyList()
) {
    val comp = career.competitions
    val month = career.month
    val year = career.year
    // The next tournament bout already on the books, if any.
    val nextTournamentBout = career.scheduledFights
        .filter { it.tournamentTag != null }
        .minByOrNull { it.monthKey() }
    // v2.2 at a glance: one next step, in priority order, so the
    // player never has to work out what to do next.
    val inTournament = comp.tournament.stage == TournamentStage.GROUP ||
        comp.tournament.stage == TournamentStage.SEMI ||
        comp.tournament.stage == TournamentStage.FINAL
    val inCup = comp.cup.stage == CupStage.ROUND_1 ||
        comp.cup.stage == CupStage.QUARTER ||
        comp.cup.stage == CupStage.SEMI ||
        comp.cup.stage == CupStage.FINAL
    val inNations = comp.nations.stage == NationsStage.GROUP ||
        comp.nations.stage == NationsStage.FINAL
    val nextOpening = when {
        month < 4 -> "Champions Tournament invites go out in April " +
            "to the top 8."
        year % 2 == 0 && month < 10 -> "Nations Cup call-ups go out " +
            "in October."
        year % 2 != 0 -> "Nations Cup call-ups go out in October " +
            "${year + 1} — it runs every 2 years."
        else -> "The Knockout Cup opens in January ${year + 1}."
    }
    val nextStep = when {
        comp.tournament.stage == TournamentStage.INVITED ->
            "Decide on the Champions Tournament invite below — " +
                "accept it or turn it down."
        comp.nations.stage == NationsStage.CALLED_UP ->
            "Answer the Nations Cup call-up below — your country " +
                "is waiting."
        month == 1 && comp.cup.stage == CupStage.NOT_ENTERED ->
            "Enter the Knockout Cup below — entries are open " +
                "this month only."
        nextTournamentBout != null ->
            "Fight your next tournament bout on Fight Night: vs " +
                "${nextTournamentBout.opponentName} — " +
                "${nextTournamentBout.dateLine()}."
        inTournament || inCup || inNations ->
            "You are mid-competition — your next bout is booked " +
                "when its month arrives. Check Fight Night."
        career.vacantBelts.isNotEmpty() && career.rank <= 10 ->
            "A belt is vacant — fight for it below."
        else -> "No competition running. Next up: $nextOpening"
    }
    M5Column(
        section = SectionId.COMPETITIONS,
        title = "Competitions",
        onBack = onBack,
        hint = "Enter one competition a month, and win your way " +
            "through it to lift the title."
    ) {
        Text(
            text = "The belts run all year. The Knockout Cup runs " +
                "January to March, the Champions Tournament May to July, " +
                "and the Nations Cup November to December every 2 years. " +
                "One competition a month, so you can plan your year — " +
                "and never two tournament fights in the same month.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        // v2.3 road to the title: rank, next target, every belt.
        if (roadmap != null) {
            RoadmapCard(roadmap)
        }
        // v2.3 route to the final: one card per live competition,
        // rounds as a vertical path from the first bout to the final.
        if (brackets.isEmpty()) {
            Text(
                text = "No competition running — enter the Knockout " +
                    "Cup in January, or wait for a Champions " +
                    "Tournament invite in April.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        } else {
            SectionTitle(text = "YOUR ROUTE TO THE FINAL")
            for (bracket in brackets) {
                BracketCard(bracket)
            }
        }
        // v2.2 at a glance: what you are in, your next match, and
        // what to do next — in one place, below the v2.3 sections.
        val glanceLines = mutableListOf<String>()
        val inNow = mutableListOf<String>()
        if (comp.tournament.stage != TournamentStage.NOT_ENTERED) {
            inNow += "Champions Tournament — " +
                comp.tournament.stage.displayName
        }
        if (comp.cup.stage != CupStage.NOT_ENTERED) {
            inNow += "Knockout Cup — ${comp.cup.stage.displayName}"
        }
        if (comp.nations.stage != NationsStage.NOT_ENTERED) {
            inNow += "Nations Cup — ${comp.nations.stage.displayName}"
        }
        glanceLines += if (inNow.isEmpty()) {
            "You are in no competition right now."
        } else {
            "You are in: " + inNow.joinToString(" · ")
        }
        glanceLines += if (nextTournamentBout != null) {
            "Next match: vs ${nextTournamentBout.opponentName} " +
                "(${nextTournamentBout.opponentRecord}) — " +
                nextTournamentBout.dateLine() + " · " +
                nextTournamentBout.countdown(month, year)
        } else {
            "Next match: no tournament bout booked."
        }
        if (career.vacantBelts.isNotEmpty()) {
            glanceLines += "A belt is vacant: " +
                career.vacantBelts.joinToString(", ") { it.displayName } +
                " — see below."
        }
        glanceLines += "Next step: $nextStep"
        InfoCard("AT A GLANCE", glanceLines)

        if (nextTournamentBout != null) {
            InfoCard(
                "YOUR NEXT TOURNAMENT BOUT",
                listOf(
                    "vs ${nextTournamentBout.opponentName} " +
                        "(${nextTournamentBout.opponentRecord})",
                    nextTournamentBout.dateLine() + " · " +
                        nextTournamentBout.countdown(month, year),
                    "Fight it on Fight Night, like any other bout. " +
                        "If the month passes without the fight, " +
                        "you forfeit that round."
                )
            )
        }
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

        // ---- Vacant belts (v2.2): a stripped or retired champion
        // leaves his belt vacant, and a top-10 fighter can fight
        // for it. One real button per vacant belt.
        if (career.vacantBelts.isEmpty()) {
            InfoCard(
                "VACANT BELTS",
                listOf(
                    "No belt is vacant right now. A belt becomes " +
                        "vacant when a champion is stripped for " +
                        "ducking a mandatory defence, or retires — " +
                        "check back here after that happens."
                )
            )
        } else {
            InfoCard(
                "VACANT BELTS",
                listOf(
                    "No champion: " +
                        career.vacantBelts.joinToString(", ") {
                            it.displayName
                        },
                    if (career.rank <= 10) {
                        "You are ranked #${career.rank} — top 10, " +
                            "so you can fight for one. The bout is " +
                            "booked a few weeks out, like any other fight."
                    } else {
                        "You are ranked #${career.rank} — climb " +
                            "into the top 10 to fight for a vacant belt."
                    }
                )
            )
            if (career.rank <= 10) {
                for (org in career.vacantBelts) {
                    GoldButton(
                        text = "Fight for the vacant " +
                            "${org.displayName} belt",
                        onClick = { onArrangeVacantBelt(org) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // ---- Champions Tournament: May-July, top 8, invited in April.
        val tournamentLines = mutableListOf<String>()
        tournamentLines += "Runs May to July. Two group bouts " +
            "(May, June), then the final in July. Win both group " +
            "bouts to reach the final. Winner takes \$5,000."
        when (comp.tournament.stage) {
            TournamentStage.INVITED -> {
                tournamentLines += "⭐ YOU ARE INVITED. The top 8 " +
                    "get the call in April, and you are ranked " +
                    "#${career.rank}. Accept to enter, or turn it " +
                    "down — turning it down costs nothing."
            }
            TournamentStage.GROUP -> {
                tournamentLines += "You are in. Group bouts fought: " +
                    "${comp.tournament.groupBouts} of 2. Group wins: " +
                    "${comp.tournament.groupWins}."
            }
            TournamentStage.SEMI -> {
                tournamentLines += "Through the group — semi-final next."
            }
            TournamentStage.FINAL -> {
                tournamentLines += "Into the July final. One more win " +
                    "and you are Champion of Champions."
            }
            TournamentStage.WON -> {
                tournamentLines += "🏆 Champion of Champions " +
                    "${comp.tournament.year}. " +
                    "Wins: ${comp.tournamentWins} tournament(s) won."
            }
            TournamentStage.OUT -> {
                tournamentLines += "Out of this year's tournament. " +
                    "Wins: ${comp.tournamentWins} tournament(s) won."
            }
            TournamentStage.NOT_ENTERED -> {
                tournamentLines += if (month < 4) {
                    if (career.rank <= 8) {
                        "Invites go out in April to the top 8. You " +
                            "are ranked #${career.rank} — expect the " +
                            "call when April comes."
                    } else {
                        "Invites go out in April to the top 8. You " +
                            "are ranked #${career.rank} — climb into " +
                            "the top 8 before April to get the call."
                    }
                } else if (comp.tournament.year == year) {
                    "Not in this year's tournament. " +
                        "Wins: ${comp.tournamentWins} tournament(s) won."
                } else {
                    "Invites go out in April to the top 8. " +
                        "Wins: ${comp.tournamentWins} tournament(s) won."
                }
            }
        }
        if (comp.tournament.note.isNotBlank()) {
            tournamentLines += comp.tournament.note
        }
        if (comp.tournament.stage == TournamentStage.WON ||
            comp.tournament.stage == TournamentStage.OUT
        ) {
            // No dead end: the next edition always has a date.
            tournamentLines += "Next tournament: invites go out " +
                "in April."
        }
        InfoCard("CHAMPIONS TOURNAMENT", tournamentLines)
        if (comp.tournament.stage == TournamentStage.INVITED) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldButton(
                    text = "Accept the invite",
                    onClick = onAcceptTournament,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onDeclineTournament,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Turn it down")
                }
            }
        }

        // ---- Knockout Cup: Jan-Mar, open to anyone, enter in January.
        val cupLines = mutableListOf<String>()
        cupLines += "Runs January to March. Quarter-final in " +
            "January, semi-final in February, final in March. " +
            "Open to everyone, any rank. One loss and you are out. " +
            "Winner takes \$3,000."
        when (comp.cup.stage) {
            CupStage.NOT_ENTERED -> {
                cupLines += if (month == 1) {
                    "Entries are open right now. Tap below to enter " +
                        "this year's cup — your quarter-final is " +
                        "booked for this month."
                } else {
                    "Entries open in January. Come back then to sign up."
                }
            }
            CupStage.ROUND_1 -> {
                cupLines += "You are in — opening round to fight."
            }
            CupStage.QUARTER -> {
                cupLines += "Quarter-final to fight. Win it and the " +
                    "semi-final is booked for February."
            }
            CupStage.SEMI -> {
                cupLines += "Semi-final to fight. Win it and the " +
                    "final is booked for March."
            }
            CupStage.FINAL -> {
                cupLines += "Into the March final. One more win and " +
                    "the cup is yours."
            }
            CupStage.WON -> {
                cupLines += "🏆 Cup winner ${comp.cup.year}. " +
                    "Wins: ${comp.cupWins} cup(s) won."
            }
            CupStage.OUT -> {
                cupLines += "Out of this year's cup. " +
                    "Wins: ${comp.cupWins} cup(s) won."
            }
        }
        if (comp.cup.note.isNotBlank()) {
            cupLines += comp.cup.note
        }
        if (comp.cup.stage == CupStage.WON ||
            comp.cup.stage == CupStage.OUT
        ) {
            cupLines += "Next cup: entries open again in January."
        }
        InfoCard("KNOCKOUT CUP", cupLines)
        if (month == 1 && comp.cup.stage == CupStage.NOT_ENTERED) {
            GoldButton(
                text = "Enter the Knockout Cup",
                onClick = onEnterCup,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ---- Nations Cup: Nov-Dec, even years, called up in October.
        val bestCountryman = bestFromCountry(
            world.fighters, career.fighter.countryCode, 1, year
        ).firstOrNull()
        val bestCountrymanRank = bestCountryman
            ?.let { world.rankOf(it.name) }
        val isBestFromCountry = bestCountrymanRank == null ||
            career.rank <= bestCountrymanRank
        // v2.2 Nations Cup fix: a team is the player plus his
        // countrymen, and it needs 2 wins out of 3. With NO active
        // countrymen the cup is unwinnable (at most 1 win), so the
        // screen must never promise a call-up that cannot come.
        // With one countryman the team is short-handed — both bouts
        // must be won — but the call-up can still go out.
        val nationsTeammatesCount = nationsTeammates(
            world.fighters, career.fighter.countryCode, year
        ).size
        val nationsLines = mutableListOf<String>()
        nationsLines += "Runs November to December, every 2 years. " +
            "You fight one bout a month and your two countrymen " +
            "fight theirs — the team needs 2 wins out of 3 to go " +
            "through. Winners take \$4,000."
        when (comp.nations.stage) {
            NationsStage.CALLED_UP -> {
                nationsLines += "⭐ YOUR COUNTRY HAS CALLED YOU UP. " +
                    "You are the best-ranked fighter from " +
                    "${career.fighter.country}, so the call-up is " +
                    "yours. Accept to play, or turn it down."
            }
            NationsStage.GROUP -> {
                nationsLines += "You are in the squad. Semi-final " +
                    "in November, final in December if the team " +
                    "goes through."
            }
            NationsStage.FINAL -> {
                nationsLines += "Into the December final. Win it " +
                    "with the team and the cup comes home."
            }
            NationsStage.WON -> {
                nationsLines += "🏆 World champions " +
                    "${comp.nations.year}. " +
                    "Wins: ${comp.nationsWins} Nations Cup(s) won."
            }
            NationsStage.OUT -> {
                nationsLines += "Out of this year's Nations Cup. " +
                    "Wins: ${comp.nationsWins} Nations Cup(s) won."
            }
            NationsStage.NOT_ENTERED -> {
                // v2.2: say plainly when the team cannot exist, or
                // is short-handed, before the usual call-up text.
                if (nationsTeammatesCount == 0) {
                    nationsLines += "No call-up for " +
                        "${career.fighter.country} — there is no " +
                        "other active fighter from your country in " +
                        "the division, and a Nations Cup team needs " +
                        "countrymen beside you. The cup would be " +
                        "unwinnable with you fighting alone."
                } else if (nationsTeammatesCount == 1) {
                    nationsLines += "Short-handed: only one other " +
                        "active fighter from " +
                        "${career.fighter.country} is in the " +
                        "division, so the team fights two bouts and " +
                        "must win both to go through."
                }
                nationsLines += if (year % 2 != 0) {
                    "No Nations Cup this year — it runs every 2 years, " +
                        "next in ${year + 1}."
                } else if (month < 10) {
                    if (isBestFromCountry) {
                        "Call-ups go out in October to the " +
                            "best-ranked fighter from each country. " +
                            "You are the best-ranked fighter from " +
                            "${career.fighter.country} — expect the " +
                            "call when October comes."
                    } else {
                        "Call-ups go out in October to the " +
                            "best-ranked fighter from each country. " +
                            "${bestCountryman?.name ?: "Another fighter"} " +
                            "is ranked ahead of you for " +
                            "${career.fighter.country} " +
                            "(#${bestCountrymanRank ?: "?"} vs your " +
                            "#${career.rank}) — outrank him before " +
                            "October to take the call-up."
                    }
                } else {
                    "Not in this year's Nations Cup. " +
                        "Wins: ${comp.nationsWins} Nations Cup(s) won."
                }
            }
        }
        if (comp.nations.note.isNotBlank()) {
            nationsLines += comp.nations.note
        }
        if (comp.nations.stage == NationsStage.WON ||
            comp.nations.stage == NationsStage.OUT
        ) {
            nationsLines += "Next Nations Cup: " +
                "November–December ${if (year % 2 == 0) year + 2 else year + 1}."
        }
        InfoCard("NATIONS CUP", nationsLines)
        if (comp.nations.stage == NationsStage.CALLED_UP) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldButton(
                    text = "Answer the call-up",
                    onClick = onAcceptNations,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onDeclineNations,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Turn it down")
                }
            }
        }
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
    M5Column(
        section = SectionId.DYNASTY,
        title = "Dynasty & Legacy",
        onBack = onBack,
        hint = "Check what your career adds up to so far, and choose " +
            "what happens when you hang up the gloves."
    ) {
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
                "Grudges closed in the ring: " +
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
    M5Column(
        section = SectionId.SAVES,
        title = "Save / Load",
        onBack = onBack,
        hint = "Save before a big fight, and load a save any time " +
            "you want to go back."
    ) {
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
    // v2.2 Olympics once-only: the button is gone once the Olympics
    // have been fought this year (the ViewModel refuses a retry too).
    val olympicsOpen = amateur.phaseActive && career.month == 8 &&
        career.year % 4 == 0 &&
        amateur.olympicsAttemptedYear != career.year
    M5Column(
        section = SectionId.AMATEUR,
        title = "Amateur Career",
        onBack = onBack,
        hint = "Pick a training focus for your next amateur bout, and " +
            "keep an eye out for the Olympics."
    ) {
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
            ) + if (amateur.olympicsAttemptedYear == career.year) {
                listOf(
                    "Olympics fought this year — next chance in " +
                        "${career.year + 4}."
                )
            } else {
                emptyList()
            }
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
    M5Column(
        section = SectionId.RING_WALK,
        title = "Ring Walk",
        onBack = onBack,
        hint = "Pick your entrance style and music, then save it " +
            "before your next big night."
    ) {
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
    M5Column(
        section = SectionId.STABLE,
        title = "My Stable",
        onBack = onBack,
        hint = "Sign young fighters to your stable, and take a cut " +
            "when they win."
    ) {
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
    M5Column(
        section = SectionId.PROMOTER,
        title = "Promoter",
        onBack = onBack,
        hint = "Compare the promoters on offer, and sign with the one " +
            "whose cut is worth the bigger purses."
    ) {
        Text(
            text = "A promoter gets you the big fights and boosts your " +
                "purse — and takes a cut of every purse. With a " +
                "promoter, your manager's cut drops from 15% to 5%. " +
                "Signing costs a one-off fee — check each promoter's " +
                "fee below before you sign. A big cut is only worth " +
                "it when the purses are big.",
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
                            "Purse boost +${promoter.purseBoostPct}% · " +
                            "Signing fee " +
                            if (promoter.signingFee == 0L) {
                                "none"
                            } else {
                                "\$${promoter.signingFee}"
                            },
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = promoter.description,
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    GoldButton(
                        text = if (promoter.signingFee == 0L) {
                            "Sign with ${promoter.name}"
                        } else {
                            "Sign with ${promoter.name} — " +
                                "\$${promoter.signingFee}"
                        },
                        onClick = { onSign(promoter) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
