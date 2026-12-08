package com.titlechase.boxinglegacy

import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.CompetitionState
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.JUDGE_POOL
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.PROMOTER_POOL
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.Stance
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.WeightDivision
import com.titlechase.boxinglegacy.model.legacyScore
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.sim.decideFight
import com.titlechase.boxinglegacy.sim.rankAfterFight
import com.titlechase.boxinglegacy.sim.staminaLabel
import com.titlechase.boxinglegacy.sim.startSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * JVM unit tests for legacy scoring, purses, fight decisions and the
 * promoter/judge pools (v2.2).
 *
 * Run in CI with: ./gradlew testDebugUnitTest
 *
 * BLOCKER, read first: app/build.gradle.kts declares NO test
 * dependency, so these tests cannot compile until one line is added
 * there (outside workstream E's file ownership — the coordinator
 * owns that file):
 *     testImplementation("junit:junit:4.13.2")
 * They were written by hand-reading the code, not run anywhere:
 * there is no local Android compiler in this environment, so
 * nothing here is claimed to pass until CI runs it.
 */
class LegacyAndPurseTest {

    // Net worth adds legacy points too, so the helper zeroes it:
    // every expectation below is then exact, not off by the $4,000
    // starting net worth (4 points) newCareer ships with.
    private fun baseCareer() = newCareer(
        Fighter(
            name = "Test Fighter",
            nickname = "Tester",
            country = "United States",
            countryCode = "USA",
            style = Style.BOXER_PUNCHER,
            stance = Stance.ORTHODOX,
            age = 22,
            division = WeightDivision.HEAVYWEIGHT,
            origin = Origin.GYM_RAT,
            traits = emptyList(),
            attributes = Attributes(
                power = 50, killerInstinct = 50, speed = 50,
                accuracy = 50, counterpunching = 50, stamina = 50,
                defence = 50, chin = 50, durability = 50,
                recovery = 50, heart = 50, clinch = 50
            ),
            record = Record(),
            heightCm = 190,
            weightLbs = 220,
            hometown = "Testville",
            talentLabel = "Test"
        ),
        Difficulty.NORMAL
    ).copy(netWorth = 0L)

    /** Net purse kept per $1 of pre-boost purse: trainer 5%, manager 5%. */
    private fun netPerDollar(cutPct: Int, boostPct: Int): Double =
        (1.0 + boostPct / 100.0) * (1.0 - 0.05 - 0.05 - cutPct / 100.0)

    // ---- legacyScore: achievements only, no farming (v2.2) ----

    @Test
    fun legacyScore_freshCareer_isZero() {
        assertEquals(0, legacyScore(baseCareer()))
    }

    @Test
    fun legacyScore_rivalryFights_addNothing() {
        // The old score added 10 per rivalry fight: fighting the
        // same rival again and again farmed legacy. Now it adds 0.
        val noRivalries = baseCareer()
        val farmed = baseCareer().copy(
            rivalries = listOf(Rivalry("Old Enemy", badBlood = 90, fights = 50))
        )
        assertEquals(legacyScore(noRivalries), legacyScore(farmed))
    }

    @Test
    fun legacyScore_winsAreCapped() {
        // The first 20 wins are the whole win contribution: a
        // 100-win grind scores no more on wins than a 20-win career.
        val twenty = baseCareer().copy(
            fighter = baseCareer().fighter.copy(record = Record(wins = 20))
        )
        val hundred = baseCareer().copy(
            fighter = baseCareer().fighter.copy(record = Record(wins = 100))
        )
        assertEquals(legacyScore(twenty), legacyScore(hundred))
        assertEquals(200, legacyScore(twenty))
    }

    @Test
    fun legacyScore_kosAreCapped() {
        val twenty = baseCareer().copy(
            fighter = baseCareer().fighter.copy(
                record = Record(wins = 20, kos = 20)
            )
        )
        val fifty = baseCareer().copy(
            fighter = baseCareer().fighter.copy(
                record = Record(wins = 20, kos = 50)
            )
        )
        assertEquals(legacyScore(twenty), legacyScore(fifty))
        assertEquals(300, legacyScore(twenty))
    }

    @Test
    fun legacyScore_titlesAndTrophiesCount() {
        val titled = baseCareer().copy(
            competitions = CompetitionState(
                beltsHeld = listOf(BeltOrg.WBC, BeltOrg.WBA),
                titleDefences = 4,
                undisputed = false,
                cupWins = 1,
                tournamentWins = 1,
                nationsWins = 1
            )
        )
        // 2 belts x100 + 4 defences x25 + cup 75 + tournament 100
        // + nations 100 = 575.
        assertEquals(575, legacyScore(titled))
        val undisputed = titled.copy(
            competitions = titled.competitions.copy(undisputed = true)
        )
        assertEquals(1075, legacyScore(undisputed))
    }

    @Test
    fun legacyScore_olympicGoldCounts() {
        val gold = baseCareer().copy(
            amateur = baseCareer().amateur.copy(olympicGold = true)
        )
        assertEquals(150, legacyScore(gold))
    }

    // ---- promoter pool: real trade-offs, fictional names (v2.2) ----

    @Test
    fun promoterPool_hasNoRealPromoters() {
        val names = PROMOTER_POOL.map { it.name }
        assertFalse(names.contains("Don King"))
        assertFalse(names.contains("Bob Arum"))
        assertFalse(names.contains("Frank Warren"))
        assertEquals(3, names.distinct().size)
    }

    @Test
    fun promoterPool_cutsBoostsAndFeesAllDiffer() {
        assertEquals(3, PROMOTER_POOL.map { it.cutPct }.distinct().size)
        assertEquals(3, PROMOTER_POOL.map { it.purseBoostPct }.distinct().size)
        assertEquals(3, PROMOTER_POOL.map { it.signingFee }.distinct().size)
        assertTrue(PROMOTER_POOL.any { it.signingFee > 0L })
        assertTrue(PROMOTER_POOL.any { it.signingFee == 0L })
    }

    @Test
    fun promoterPool_biggestCutEarnsMostButCostsMostUpFront() {
        // Net per $1 of pre-boost purse (trainer 5%, manager 5%):
        // Kane 0.96, Whitfield 0.90, Grant ~0.86, no promoter 0.80.
        // The big cut is only worth it when the purse is big enough
        // to pay back the $2,000 signing fee.
        val byCut = PROMOTER_POOL.sortedByDescending { it.cutPct }
        val nets = byCut.map { netPerDollar(it.cutPct, it.purseBoostPct) }
        assertTrue(nets[0] > nets[1])
        assertTrue(nets[1] > nets[2])
        assertTrue(nets[2] > 0.80)
        assertEquals(2000L, byCut[0].signingFee)
        assertEquals(0L, byCut[2].signingFee)
    }

    @Test
    fun judgePool_hasNoRealJudges() {
        val names = JUDGE_POOL.map { it.name }
        assertFalse(names.contains("Harold Lederman"))
        assertFalse(names.contains("Duane Ford"))
        assertFalse(names.contains("Dave Moretti"))
        assertFalse(names.contains("Jerry Roth"))
        assertFalse(names.contains("Eugene Grant"))
        assertEquals(5, names.distinct().size)
        assertTrue(JUDGE_POOL.all { it.lean in 0.0..1.0 })
    }

    // ---- purseFor ----

    @Test
    fun purseFor_topRankBeatsLowRank() {
        assertTrue(purseFor(1, 0) > purseFor(500, 0))
    }

    @Test
    fun purseFor_followersRaiseThePurse() {
        assertTrue(purseFor(100, 10_000) > purseFor(100, 0))
    }

    @Test
    fun purseFor_neverBelowFifty() {
        assertTrue(purseFor(500, 0) >= 50L)
        assertEquals(50L, purseFor(10_000, 0))
    }

    // ---- rankAfterFight / staminaLabel ----

    @Test
    fun rankAfterFight_winClimbsLossDropsDrawStays() {
        assertTrue(rankAfterFight(100, 50, won = true, draw = false) < 100)
        assertEquals(108, rankAfterFight(100, 50, won = false, draw = false))
        assertEquals(100, rankAfterFight(100, 50, won = true, draw = true))
        assertEquals(1, rankAfterFight(1, 1, won = true, draw = false))
    }

    @Test
    fun staminaLabel_matchesThresholds() {
        assertEquals("FRESH", staminaLabel(100))
        assertEquals("STEADY", staminaLabel(70))
        assertEquals("TIRED", staminaLabel(50))
        assertEquals("GASSED", staminaLabel(25))
        assertEquals("RUNNING ON EMPTY", staminaLabel(5))
    }

    // ---- decideFight: the decision follows the scorecards ----

    private fun sessionWithCards(
        playerCards: List<Int>,
        oppCards: List<Int>,
        playerRounds: Int,
        oppRounds: Int
    ) = startSession(
        player = baseCareer().fighter,
        opponent = com.titlechase.boxinglegacy.model.Opponent(
            name = "Opp", nickname = "Opp", country = "United States",
            countryCode = "USA", age = 25, heightCm = 190,
            weightLbs = 220, style = Style.BOXER_PUNCHER,
            stance = Stance.ORTHODOX, wins = 10, losses = 2,
            draws = 0, kos = 5, rank = 50, rating = 70,
            attributes = baseCareer().fighter.attributes,
            orgs = emptyList()
        ),
        totalRounds = 12,
        playerPurse = 1000L,
        oppPurse = 1000L,
        badBlood = 0,
        condition = 100
    ).copy(
        judgePlayer = playerCards,
        judgeOpp = oppCards,
        playerRoundsWon = playerRounds,
        oppRoundsWon = oppRounds
    )

    @Test
    fun decideFight_dominantWin_isNotStolen() {
        // 10 rounds to 2, every judge 118-110: not a close fight,
        // so the robbery rule cannot fire. The win must stand.
        val outcome = decideFight(
            sessionWithCards(
                listOf(118, 118, 118), listOf(110, 110, 110),
                playerRounds = 10, oppRounds = 2
            ),
            Difficulty.NORMAL, Random(0)
        )
        assertTrue(outcome.playerWon)
        assertFalse(outcome.draw)
        assertFalse(outcome.controversial)
    }

    @Test
    fun decideFight_evenCards_isADraw() {
        val outcome = decideFight(
            sessionWithCards(
                listOf(114, 114, 114), listOf(114, 114, 114),
                playerRounds = 6, oppRounds = 6
            ),
            Difficulty.NORMAL, Random(0)
        )
        assertTrue(outcome.draw)
        assertFalse(outcome.playerWon)
    }

    @Test
    fun decideFight_clearLoss_staysALoss() {
        val outcome = decideFight(
            sessionWithCards(
                listOf(110, 111, 110), listOf(118, 117, 118),
                playerRounds = 2, oppRounds = 10
            ),
            Difficulty.NORMAL, Random(0)
        )
        assertFalse(outcome.playerWon)
        assertFalse(outcome.draw)
    }
}
