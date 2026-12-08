package com.titlechase.boxinglegacy

import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.Stance
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.sim.NATIONS_TEAM_SIZE
import com.titlechase.boxinglegacy.sim.beltsNeededForUndisputed
import com.titlechase.boxinglegacy.sim.bestFromCountry
import com.titlechase.boxinglegacy.sim.boutWinProb
import com.titlechase.boxinglegacy.sim.initialBelts
import com.titlechase.boxinglegacy.sim.maxNationsTeamWins
import com.titlechase.boxinglegacy.sim.nationsTeamCanWin
import com.titlechase.boxinglegacy.sim.nationsTeammates
import com.titlechase.boxinglegacy.sim.simBout
import com.titlechase.boxinglegacy.sim.topFighters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * JVM unit tests for the pure competition sim (v2.2).
 *
 * Run in CI with: ./gradlew testDebugUnitTest
 *
 * BLOCKER, read first: app/build.gradle.kts declares NO test
 * dependency, so these tests cannot compile until one line is added
 * there (outside workstream E's file ownership — the coordinator
 * owns that file):
 *     testImplementation("junit:junit:4.13.2")
 * They were written by hand-reading the sim, not run anywhere:
 * there is no local Android compiler in this environment, so
 * nothing here is claimed to pass until CI runs it.
 */
class CompetitionSimTest {

    private fun fighter(
        name: String,
        rating: Int,
        countryCode: String = "USA",
        retired: Boolean = false,
        peakEnd: Int = 1970
    ) = RosterFighter(
        name = name,
        nickname = name,
        country = "United States",
        countryCode = countryCode,
        birthYear = 1935,
        style = Style.BOXER_PUNCHER,
        stance = Stance.ORTHODOX,
        peakStart = 1960,
        peakEnd = peakEnd,
        wins = 10,
        losses = 2,
        draws = 0,
        kos = 5,
        recordKnown = true,
        rating = rating,
        orgs = emptyList(),
        retired = retired,
        hallOfFame = false
    )

    // ---- boutWinProb / simBout ----

    @Test
    fun boutWinProb_equalRatings_isEven() {
        assertEquals(0.50, boutWinProb(70, 70), 0.0001)
    }

    @Test
    fun boutWinProb_betterFighter_isFavoured() {
        assertEquals(0.70, boutWinProb(80, 70), 0.0001)
        assertEquals(0.30, boutWinProb(60, 70), 0.0001)
    }

    @Test
    fun boutWinProb_isCappedAtTenAndNinetyPercent() {
        assertEquals(0.90, boutWinProb(100, 50), 0.0001)
        assertEquals(0.10, boutWinProb(50, 100), 0.0001)
    }

    @Test
    fun simBout_bigFavourite_winsMostly() {
        val random = Random(1234)
        var wins = 0
        repeat(1000) { if (simBout(random, 95, 50)) wins++ }
        assertTrue("expected a heavy favourite to win most bouts, won $wins/1000", wins > 800)
    }

    @Test
    fun simBout_evenFight_isNearEven() {
        val random = Random(99)
        var wins = 0
        repeat(1000) { if (simBout(random, 70, 70)) wins++ }
        assertTrue("expected near 500/1000, won $wins/1000", wins in 400..600)
    }

    // ---- initialBelts: retired fighters never hold a belt (v2.2) ----

    @Test
    fun initialBelts_excludesRetiredFighters() {
        val fighters = listOf(
            fighter("Retired Champ", 95, retired = true),
            fighter("Active One", 90),
            fighter("Active Two", 85),
            fighter("Active Three", 80),
            fighter("Active Four", 75)
        )
        val belts = initialBelts(fighters)
        assertEquals(4, belts.size)
        assertTrue(belts.none { it.holderName == "Retired Champ" })
        assertEquals("Active One", belts.first { it.org == BeltOrg.WBC }.holderName)
    }

    @Test
    fun initialBelts_allRetired_holdsNoBelts() {
        val fighters = listOf(
            fighter("Old One", 95, retired = true),
            fighter("Old Two", 90, retired = true)
        )
        assertTrue(initialBelts(fighters).isEmpty())
    }

    @Test
    fun initialBelts_fewerActiveThanBelts_holdsFewerBelts() {
        val fighters = listOf(fighter("Only One", 90), fighter("Only Two", 85))
        assertEquals(2, initialBelts(fighters).size)
    }

    // ---- bestFromCountry ----

    @Test
    fun bestFromCountry_filtersRetiredPastPeakAndOtherCountries() {
        val fighters = listOf(
            fighter("Best USA", 90, "USA"),
            fighter("Second USA", 80, "USA"),
            fighter("Retired USA", 99, "USA", retired = true),
            fighter("Past Peak USA", 95, "USA", peakEnd = 1959),
            fighter("Best GBR", 92, "GBR")
        )
        val best = bestFromCountry(fighters, "USA", 2, 1960)
        assertEquals(listOf("Best USA", "Second USA"), best.map { it.name })
    }

    @Test
    fun bestFromCountry_noCountrymen_isEmpty() {
        val fighters = listOf(fighter("Only USA", 90, "USA"))
        assertTrue(bestFromCountry(fighters, "NGA", 2, 1960).isEmpty())
    }

    // ---- Nations Cup team (v2.2): two teammates or no call-up ----

    @Test
    fun nationsTeamCanWin_needsAtLeastOneTeammate() {
        val two = listOf(
            fighter("Mate One", 80, "USA"),
            fighter("Mate Two", 75, "USA"),
            fighter("Lone GBR", 85, "GBR")
        )
        assertTrue(nationsTeamCanWin(two, "USA", 1960))
        assertTrue(nationsTeamCanWin(two, "GBR", 1960))
        assertFalse(nationsTeamCanWin(two, "NGA", 1960))
    }

    @Test
    fun nationsTeamCanWin_noCountrymen_isUnwinnable() {
        // Zero teammates caps the team at 1 win out of 3: the player
        // alone, however well he fights, cannot reach the 2 the team
        // needs. This is the case the old call-up still offered.
        val none = listOf(fighter("Only USA", 90, "USA"))
        assertFalse(nationsTeamCanWin(none, "NGA", 1960))
        assertEquals(1, maxNationsTeamWins(0))
    }

    @Test
    fun nationsTeamCanWin_oneTeammate_isStillWinnable() {
        // One teammate: the team fights two bouts and must win both
        // to reach 2 of 3. Hard, but not impossible — so the call-up
        // may still go out.
        val one = listOf(fighter("Only Mate", 80, "USA"))
        assertTrue(nationsTeamCanWin(one, "USA", 1960))
        assertEquals(2, maxNationsTeamWins(1))
    }

    @Test
    fun nationsTeammates_returnsAtMostTwoBestFirst() {
        val fighters = listOf(
            fighter("Third", 70, "USA"),
            fighter("First", 88, "USA"),
            fighter("Second", 80, "USA")
        )
        assertEquals(
            listOf("First", "Second"),
            nationsTeammates(fighters, "USA", 1960).map { it.name }
        )
    }

    @Test
    fun maxNationsTeamWins_isPlayerPlusTeammates() {
        assertEquals(1, maxNationsTeamWins(0))
        assertEquals(2, maxNationsTeamWins(1))
        assertEquals(3, maxNationsTeamWins(2))
        assertEquals(NATIONS_TEAM_SIZE, maxNationsTeamWins(5))
    }

    // ---- topFighters / undisputed ----

    @Test
    fun topFighters_excludesRetired() {
        val fighters = listOf(
            fighter("Retired Star", 99, retired = true),
            fighter("Active Star", 90)
        )
        assertEquals(listOf("Active Star"), topFighters(fighters, 5, 1960).map { it.name })
    }

    @Test
    fun beltsNeededForUndisputed_listsOnlyMissingBelts() {
        assertEquals(
            listOf(BeltOrg.WBA, BeltOrg.IBF, BeltOrg.WBO),
            beltsNeededForUndisputed(listOf(BeltOrg.WBC))
        )
        assertTrue(beltsNeededForUndisputed(BeltOrg.entries.filter { it.major }).isEmpty())
    }
}
