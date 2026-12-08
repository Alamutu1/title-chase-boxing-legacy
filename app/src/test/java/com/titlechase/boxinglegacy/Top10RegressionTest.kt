package com.titlechase.boxinglegacy

import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.Stance
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.WeightDivision
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.sim.advanceWorld
import com.titlechase.boxinglegacy.sim.decideFight
import com.titlechase.boxinglegacy.sim.generateWorld
import com.titlechase.boxinglegacy.sim.rankAfterFight
import com.titlechase.boxinglegacy.sim.simulateRound
import com.titlechase.boxinglegacy.sim.startSession
import com.titlechase.boxinglegacy.sim.topFighters
import com.titlechase.boxinglegacy.state.NextActionType
import com.titlechase.boxinglegacy.state.computeNextAction
import com.titlechase.boxinglegacy.state.nextActionForCareer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * JVM unit tests for the top-10 crash hunt (owner item 53, v2.3):
 * "the game is crashing when I got to top 10." Worker H audited
 * the whole top-10 sequence by hand — win a fight, rank <= 10,
 * result screen, interview, dashboard, arrange a fight, a 12-round
 * fight, advance month, January rollover — across CareerScreen,
 * MonthSummaryScreen, DashboardScreen, InterviewScreens,
 * ScoutingScreen, Timeline, Posters, Goals, IntroScreen,
 * SettingsScreen, MainActivity routing, SaveManager, WorldSim's
 * monthly bouts, and GameViewModel's advanceMonth /
 * processCompetitions / processChallenges / acceptChallenge /
 * callOut paths, plus the fight engine underneath. NO crash was
 * found in pure code: every .first() / .last() / .random() /
 * list-index / !! / division in those paths is guarded (see the
 * worker report for the full list). These tests pin the pure
 * top-10 behaviour down so a future change cannot silently break
 * it, and narrow what a device run still has to check (Compose
 * rendering of the same screens, and the live 12-round fight).
 *
 * Run in CI with: ./gradlew testDebugUnitTest
 *
 * NOTE (corrected 8 Dec 2026): app/build.gradle.kts DOES declare
 * the test dependency (testImplementation("junit:junit:4.13.2"),
 * line 99) — the earlier BLOCKER note claiming otherwise was
 * stale. They were written by hand-reading the code, not run anywhere:
 * there is no local Android compiler in this environment, so
 * nothing here is claimed to pass until CI runs it.
 *
 * No test here duplicates FightSimV23Test (rematch cooldown,
 * stamina/round-plan behaviour) or LegacyAndPurseTest (legacy,
 * purses, the basic decideFight outcomes): the decideFight test
 * below is the 12-round card variant, and the rankAfterFight
 * tests are the top-10 boundaries.
 */
class Top10RegressionTest {

    private fun midAttributes() = Attributes(
        power = 65, killerInstinct = 65, speed = 65,
        accuracy = 65, counterpunching = 60, stamina = 70,
        defence = 65, chin = 65, durability = 65,
        recovery = 65, heart = 65, clinch = 60
    )

    private fun fighter() = Fighter(
        name = "Test Fighter",
        nickname = "Tester",
        country = "United States",
        countryCode = "USA",
        style = Style.BOXER_PUNCHER,
        stance = Stance.ORTHODOX,
        age = 25,
        division = WeightDivision.HEAVYWEIGHT,
        origin = Origin.GYM_RAT,
        traits = emptyList(),
        attributes = midAttributes(),
        record = Record(),
        heightCm = 190,
        weightLbs = 220,
        hometown = "Testville",
        talentLabel = "Test"
    )

    private fun opponent(rank: Int = 8) = Opponent(
        name = "Opp",
        nickname = "Opp",
        country = "United States",
        countryCode = "USA",
        age = 25,
        heightCm = 190,
        weightLbs = 220,
        style = Style.BOXER_PUNCHER,
        stance = Stance.ORTHODOX,
        wins = 10,
        losses = 2,
        draws = 0,
        kos = 5,
        rank = rank,
        rating = 70,
        attributes = midAttributes(),
        orgs = emptyList()
    )

    /** A rank-10 career: no belts, no fight booked, cash in hand. */
    private fun rank10Career() = newCareer(fighter(), Difficulty.NORMAL)
        .copy(rank = 10, cash = 100_000L)

    private fun bookedFight(month: Int = 6, year: Int = 1962) =
        ScheduledFight(
            opponentName = "Opp",
            opponentRecord = "10-2 (5 KOs)",
            opponentRank = 8,
            opponentStyle = Style.BOXER_PUNCHER,
            month = month,
            year = year,
            venue = "The Grand Arena, Las Vegas"
        )

    // ---- (1) the assistant at rank 10, no belts, no fight ----

    @Test
    fun nextAction_rank10NoBeltsNoFight_saysArrangeFight() {
        val action = nextActionForCareer(
            career = rank10Career(),
            dueFight = null,
            nextFight = null,
            pressConferenceAvailable = false
        )
        assertEquals(NextActionType.ARRANGE_FIGHT, action.action)
        // The top-10 branch names the rank and the title chase.
        assertTrue(action.instruction.contains("#10"))
        assertTrue(action.instruction.contains("top man"))
        assertNotNull(action.why)
        assertTrue(action.actionLabel.isNotBlank())
    }

    @Test
    fun computeNextAction_rank10NoBeltsNoFight_doesNotThrow() {
        val action = computeNextAction(
            currentMonth = 6,
            currentYear = 1962,
            dueFight = null,
            nextFight = null,
            campDoneThisMonth = false,
            pressConferenceAvailable = false,
            tournamentInvitePending = false,
            nationsCallUpPending = false,
            expiringChallenge = null,
            mandatoryChallenge = null,
            cash = 100_000L,
            monthlyBillsDue = 200L,
            injury = null,
            rank = 10,
            beltsHeld = emptyList()
        )
        assertEquals(NextActionType.ARRANGE_FIGHT, action.action)
    }

    @Test
    fun computeNextAction_rank10DueFight_isWeighIn() {
        val action = computeNextAction(
            currentMonth = 6,
            currentYear = 1962,
            dueFight = bookedFight(month = 6, year = 1962),
            nextFight = bookedFight(month = 6, year = 1962),
            campDoneThisMonth = false,
            pressConferenceAvailable = false,
            tournamentInvitePending = false,
            nationsCallUpPending = false,
            expiringChallenge = null,
            mandatoryChallenge = null,
            cash = 100_000L,
            monthlyBillsDue = 200L,
            injury = null,
            rank = 10,
            beltsHeld = emptyList()
        )
        assertEquals(NextActionType.WEIGH_IN, action.action)
    }

    @Test
    fun computeNextAction_rank10BookedFightCampDone_pressIsNext() {
        val action = computeNextAction(
            currentMonth = 5,
            currentYear = 1962,
            dueFight = null,
            nextFight = bookedFight(month = 6, year = 1962),
            campDoneThisMonth = true,
            pressConferenceAvailable = true,
            tournamentInvitePending = false,
            nationsCallUpPending = false,
            expiringChallenge = null,
            mandatoryChallenge = null,
            cash = 100_000L,
            monthlyBillsDue = 200L,
            injury = null,
            rank = 10,
            beltsHeld = emptyList()
        )
        assertEquals(NextActionType.PRESS_CONFERENCE, action.action)
    }

    // ---- (2) championship-roadmap inputs at rank 10 ----

    @Test
    fun vacantBeltPick_emptyPool_returnsNull() {
        // vacantBeltOpponent itself is private to the ViewModel, so
        // this pins its first step: topFighters on an empty pool
        // yields no candidate, and the picker's
        // ".firstOrNull() ?: return null" shape then returns null
        // instead of crashing. (The belt-helper cases themselves —
        // initialBelts, topFighters filtering, beltsNeeded — are
        // covered by CompetitionSimTest and are not repeated here.)
        assertNull(topFighters(emptyList(), 10, 1962).firstOrNull())
    }

    @Test
    fun advanceWorld_retiredChampionBeltGoesVacantThenRefillsInJanuary() {
        // v2.3 item 54: a retired champion's belt goes VACANT, not
        // straight to the next man — it is only refilled in January.
        // (An earlier draft of this test asserted the old instant-
        // repair behaviour; that contradicts the item-54 design and
        // fails against refreshBelts as it now stands.)
        val world = generateWorld()
        val wbcHolder = world.belts
            .first { it.org == BeltOrg.WBC }.holderName
        val retired = world.copy(
            fighters = world.fighters.map {
                if (it.name == wbcHolder) it.copy(retired = true) else it
            }
        )
        // February (month 1 -> 2): the belt is vacant, not repaired.
        val advanced = advanceWorld(retired)
        assertNull(
            advanced.belts.firstOrNull { it.org == BeltOrg.WBC }
        )
        assertTrue(
            advanced.belts.none { it.holderName == wbcHolder }
        )
        // January refills it with an active fighter: advance from a
        // December world so the next month is January.
        val january = advanceWorld(advanced.copy(month = 12))
        val newHolder = january.belts
            .firstOrNull { it.org == BeltOrg.WBC }?.holderName
        assertNotNull(newHolder)
        assertTrue(newHolder != wbcHolder)
        val holder = january.fighters.first { it.name == newHolder }
        assertFalse(holder.retired)
    }

    // ---- (3) rankAfterFight boundaries ----

    @Test
    fun rankAfterFight_rank11BeatsRank8() {
        // NOTE (Worker H, 8 Dec 2026): the brief for this test said
        // "rank 11 beating rank 8 reaches 10", but the formula gives
        // 3: jump = (11 - 8) / 5 + 8 = 8, so 11 - 8 = 3. The other
        // two boundaries in the brief match the code exactly (10
        // beats 1 -> 1, lose at 10 -> 18), so this one reads as a
        // wrong expectation in the brief, not a code bug — but the
        // coordinator should confirm whether the formula or the
        // expectation is the intended one. A jump of 8 for beating a
        // man 3 places above you leapfrogs ranks 4-9 without
        // fighting them.
        assertEquals(3, rankAfterFight(11, 8, won = true, draw = false))
    }

    @Test
    fun rankAfterFight_rank10BeatsRank1_reaches1() {
        assertEquals(1, rankAfterFight(10, 1, won = true, draw = false))
    }

    @Test
    fun rankAfterFight_losingAtRank10_dropsTo18() {
        assertEquals(18, rankAfterFight(10, 8, won = false, draw = false))
    }

    @Test
    fun rankAfterFight_drawAtRank10_stays() {
        assertEquals(10, rankAfterFight(10, 8, won = true, draw = true))
    }

    @Test
    fun rankAfterFight_clampsAtBothEnds() {
        assertEquals(1, rankAfterFight(1, 1, won = true, draw = false))
        assertEquals(500, rankAfterFight(500, 1, won = false, draw = false))
    }

    // ---- (4) decideFight over a full 12-round session ----

    @Test
    fun decideFight_twelveRounds_threeJudgesTwelveRoundsEach() {
        // A fought 12-rounder: every judge's card has 12 rounds,
        // and each judge's round scores add up to his totals.
        // Judge 0: 10x11 + 8 = 118 vs 9x10 + 10x2 = 110.
        // Judge 1: 10x9 + 9x3 = 117 vs 9x9 + 10x3 = 111.
        // Judge 2: 10x11 + 9 = 119 vs 9x11 + 10 = 109.
        val playerRounds = listOf(
            List(11) { 10 } + 8,
            List(9) { 10 } + List(3) { 9 },
            List(11) { 10 } + 9
        )
        val oppRounds = listOf(
            List(10) { 9 } + List(2) { 10 },
            List(9) { 9 } + List(3) { 10 },
            List(11) { 9 } + 10
        )
        val session = startSession(
            player = fighter(),
            opponent = opponent(rank = 8),
            totalRounds = 12,
            playerPurse = 1000L,
            oppPurse = 1000L,
            badBlood = 0,
            condition = 100
        ).copy(
            judgePlayer = listOf(118, 117, 119),
            judgeOpp = listOf(110, 111, 109),
            judgePlayerRounds = playerRounds,
            judgeOppRounds = oppRounds,
            playerRoundsWon = 10,
            oppRoundsWon = 2
        )
        val outcome = decideFight(session, Difficulty.NORMAL, Random(0))
        assertTrue(outcome.playerWon)
        assertFalse(outcome.draw)
        assertEquals(
            listOf("118-110", "117-111", "119-109"),
            outcome.scorecardTexts
        )
        assertEquals(3, outcome.scorecards.size)
        for (i in 0..2) {
            val card = outcome.scorecards[i]
            assertEquals(12, card.playerScores.size)
            assertEquals(12, card.oppScores.size)
            assertEquals(
                session.judgePlayer[i],
                card.playerScores.sum()
            )
            assertEquals(
                session.judgeOpp[i],
                card.oppScores.sum()
            )
        }
        assertEquals(12, outcome.totalRounds)
    }

    @Test
    fun simulateRound_twelveRounds_judgeListsStayInStep() {
        // Play a full 12-round session round by round: every round
        // appends exactly one score per judge, so the per-round
        // cards never drift out of step with the totals — the
        // shape the result screen reads.
        var session = startSession(
            player = fighter(),
            opponent = opponent(rank = 8),
            totalRounds = 12,
            playerPurse = 1000L,
            oppPurse = 1000L,
            badBlood = 0,
            condition = 100
        )
        repeat(12) { round ->
            val (next, _) = simulateRound(
                session, fighter(), FightStrategy.NATURAL,
                Difficulty.NORMAL, Random(5000 + round)
            )
            session = next
            assertEquals(3, session.judgePlayer.size)
            assertEquals(3, session.judgeOpp.size)
            assertEquals(3, session.judgePlayerRounds.size)
            assertEquals(3, session.judgeOppRounds.size)
            for (judge in 0..2) {
                assertEquals(
                    session.currentRound,
                    session.judgePlayerRounds[judge].size
                )
                assertEquals(
                    session.currentRound,
                    session.judgeOppRounds[judge].size
                )
            }
        }
        assertEquals(12, session.currentRound)
        // A full-distance session decides cleanly.
        val outcome = decideFight(session, Difficulty.NORMAL, Random(0))
        assertNotNull(outcome)
        assertEquals(3, outcome.scorecards.size)
    }

    // ---- roundsForRank and call-outs at the top-10 line ----

    @Test
    fun roundsForRank_top10IsTwelveRounds() {
        assertEquals(12, roundsForRank(1))
        assertEquals(12, roundsForRank(10))
        assertEquals(10, roundsForRank(11))
        assertEquals(10, roundsForRank(50))
        assertEquals(8, roundsForRank(51))
        assertEquals(8, roundsForRank(200))
        assertEquals(6, roundsForRank(201))
        assertEquals(6, roundsForRank(400))
        assertEquals(4, roundsForRank(401))
        assertEquals(4, roundsForRank(500))
    }

    @Test
    fun callOutBlockedReason_top10MayCallChampion() {
        assertNull(callOutBlockedReason(10, 1))
        assertNotNull(callOutBlockedReason(11, 1))
        assertNull(callOutBlockedReason(10, 60))
        assertNotNull(callOutBlockedReason(100, 40))
        assertNull(callOutBlockedReason(100, 50))
    }
}
