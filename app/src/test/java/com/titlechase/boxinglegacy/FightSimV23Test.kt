package com.titlechase.boxinglegacy

import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightRecord
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.RoundPlan
import com.titlechase.boxinglegacy.model.Stance
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.WeightDivision
import com.titlechase.boxinglegacy.model.lastFoughtKey
import com.titlechase.boxinglegacy.model.onRematchCooldown
import com.titlechase.boxinglegacy.sim.simulateRound
import com.titlechase.boxinglegacy.sim.startSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * JVM unit tests for the v2.3 fight engine (item 52: stamina and
 * health change how a man fights; item 1: round-by-round plans;
 * item 2: live per-round statistics; item 51: rematch cooldown).
 *
 * Run in CI with: ./gradlew testDebugUnitTest
 *
 * BLOCKER, read first: app/build.gradle.kts declares NO test
 * dependency, so these tests cannot compile until one line is added
 * there (outside Worker A's file ownership — the coordinator owns
 * that file):
 *     testImplementation("junit:junit:4.13.2")
 * They were written by hand-reading the sim, not run anywhere:
 * there is no local Android compiler in this environment, so
 * nothing here is claimed to pass until CI runs it.
 *
 * Stability: the statistical tests are deterministic (fixed Random
 * seeds, paired seed sequences across arms) and their trial counts
 * were chosen from a distribution-faithful Python port of
 * simulateRound run before this file was written — 200,000 rounds
 * for the hurt-player test, 20,000 for the others. The hurt test
 * needs 50,000 rounds per arm: its true ratio is ~0.84 against a
 * 0.85 threshold, so only a large N keeps the assertion stable.
 * The other ratios sit far from their thresholds (gassed damage
 * ~0.16 vs 0.80, gassed-victim KDs ~1.6x, GO_FOR_KO damage ~1.9x,
 * PROTECT_LEAD damage taken ~0.43x), so a few hundred rounds each
 * is plenty there.
 */
class FightSimV23Test {

    /** Mid-level attributes, all 60s-70s, both men identical. */
    private fun midAttributes() = Attributes(
        power = 65, killerInstinct = 65, speed = 65,
        accuracy = 65, counterpunching = 60, stamina = 70,
        defence = 65, chin = 65, durability = 65,
        recovery = 65, heart = 65, clinch = 60
    )

    /**
     * The hurt-player matchup. A fixed -0.05 hurt hit penalty is
     * only measurable against a LOW base hit chance, so this
     * pairing pushes the base down every legal way: the player is
     * a Slugger (-0.02 to hit) with 60 accuracy/speed against an
     * Out-Boxer (+0.04 evasion) with 70 defence/speed, and the
     * opponent hits back hard (70 power/killer, 70 accuracy/speed
     * against 60 defence) so a hurt man also gets stopped early
     * more often. Every attribute is still 60s-70s, strategy is
     * still NATURAL — only the styles and the attribute split
     * differ from the symmetric matchup.
     */
    private fun hurtTestPlayerAttrs() = Attributes(
        power = 65, killerInstinct = 65, speed = 60,
        accuracy = 60, counterpunching = 60, stamina = 70,
        defence = 60, chin = 60, durability = 60,
        recovery = 60, heart = 60, clinch = 60
    )

    private fun hurtTestOppAttrs() = Attributes(
        power = 70, killerInstinct = 70, speed = 70,
        accuracy = 70, counterpunching = 60, stamina = 70,
        defence = 70, chin = 65, durability = 65,
        recovery = 65, heart = 65, clinch = 60
    )

    private fun fighter(style: Style, attributes: Attributes) = Fighter(
        name = "Test Fighter",
        nickname = "Tester",
        country = "United States",
        countryCode = "USA",
        style = style,
        stance = Stance.ORTHODOX,
        age = 25,
        division = WeightDivision.HEAVYWEIGHT,
        origin = Origin.GYM_RAT,
        traits = emptyList(),
        attributes = attributes,
        record = Record(),
        heightCm = 190,
        weightLbs = 220,
        hometown = "Testville",
        talentLabel = "Test"
    )

    private fun opponent(style: Style, attributes: Attributes) = Opponent(
        name = "Opp",
        nickname = "Opp",
        country = "United States",
        countryCode = "USA",
        age = 25,
        heightCm = 190,
        weightLbs = 220,
        style = style,
        stance = Stance.ORTHODOX,
        wins = 10,
        losses = 2,
        draws = 0,
        kos = 5,
        rank = 50,
        rating = 70,
        attributes = attributes,
        orgs = emptyList()
    )

    /** A fresh round-1 session, with the named state overridden. */
    private fun baseSession(
        player: Fighter,
        opp: Opponent,
        playerHealth: Int = 100,
        oppHealth: Int = 100,
        playerStamina: Int = 100,
        oppStamina: Int = 100,
        roundPlan: RoundPlan? = null
    ) = startSession(
        player = player,
        opponent = opp,
        totalRounds = 10,
        playerPurse = 1000L,
        oppPurse = 1000L,
        badBlood = 0,
        condition = 100
    ).copy(
        playerHealth = playerHealth,
        oppHealth = oppHealth,
        playerStamina = playerStamina,
        oppStamina = oppStamina,
        roundPlan = roundPlan
    )

    private fun oneRound(
        session: FightSession,
        player: Fighter,
        seed: Int
    ) = simulateRound(
        session, player, FightStrategy.NATURAL, Difficulty.NORMAL,
        Random(seed)
    )

    // ---- item 52: stamina changes how a man fights ----

    @Test
    fun gassedPlayer_dealsLessDamageThanFreshPlayer() {
        val player = fighter(Style.BOXER_PUNCHER, midAttributes())
        val opp = opponent(Style.BOXER_PUNCHER, midAttributes())
        val trials = 300
        var freshLoss = 0.0
        var gassedLoss = 0.0
        repeat(trials) { i ->
            val fresh = oneRound(baseSession(player, opp), player, 5000 + i)
            freshLoss += 100 - fresh.second.oppHealth
            val gassed = oneRound(
                baseSession(player, opp, playerStamina = 15), player, 5000 + i
            )
            gassedLoss += 100 - gassed.second.oppHealth
        }
        val freshMean = freshLoss / trials
        val gassedMean = gassedLoss / trials
        assertTrue(
            "gassed mean opp-health loss $gassedMean should be < 0.8 * " +
                "fresh mean $freshMean",
            gassedMean < 0.8 * freshMean
        )
    }

    @Test
    fun hurtPlayer_landsFewerPunchesThanHealthyPlayer() {
        val player = fighter(Style.SLUGGER, hurtTestPlayerAttrs())
        val opp = opponent(Style.OUT_BOXER, hurtTestOppAttrs())
        // 50,000 rounds per arm: the true ratio is ~0.84 against
        // the 0.85 threshold, so only a large N keeps this stable
        // (see the class header). Paired seeds across the arms.
        val trials = 50_000
        var healthyLanded = 0L
        var hurtLanded = 0L
        repeat(trials) { i ->
            val before = baseSession(player, opp)
            val healthy = oneRound(before, player, 9000 + i)
            healthyLanded +=
                healthy.first.stats.playerLanded - before.stats.playerLanded
            val hurtBefore = baseSession(player, opp, playerHealth = 25)
            val hurt = oneRound(hurtBefore, player, 9000 + i)
            hurtLanded +=
                hurt.first.stats.playerLanded - hurtBefore.stats.playerLanded
        }
        val healthyMean = healthyLanded.toDouble() / trials
        val hurtMean = hurtLanded.toDouble() / trials
        assertTrue(
            "hurt mean landed $hurtMean should be < 0.85 * healthy " +
                "mean $healthyMean",
            hurtMean < 0.85 * healthyMean
        )
    }

    @Test
    fun gassedVictim_isKnockedDownMoreOften() {
        val player = fighter(Style.BOXER_PUNCHER, midAttributes())
        val opp = opponent(Style.BOXER_PUNCHER, midAttributes())
        val trials = 2000
        var freshVictimKds = 0
        var gassedVictimKds = 0
        repeat(trials) { i ->
            freshVictimKds +=
                oneRound(baseSession(player, opp), player, 13000 + i)
                    .second.oppKnockdowns
            gassedVictimKds +=
                oneRound(
                    baseSession(player, opp, oppStamina = 10),
                    player, 13000 + i
                ).second.oppKnockdowns
        }
        assertTrue(
            "gassed-victim knockdowns $gassedVictimKds should exceed " +
                "fresh-victim knockdowns $freshVictimKds",
            gassedVictimKds > freshVictimKds
        )
    }

    // ---- item 1: round-by-round plans ----

    @Test
    fun roundPlan_goForKoDealsMoreDamageThanNatural() {
        val player = fighter(Style.BOXER_PUNCHER, midAttributes())
        val opp = opponent(Style.BOXER_PUNCHER, midAttributes())
        val trials = 300
        var naturalLoss = 0.0
        var koLoss = 0.0
        var koSession: FightSession? = null
        repeat(trials) { i ->
            val natural = oneRound(baseSession(player, opp), player, 17000 + i)
            naturalLoss += 100 - natural.second.oppHealth
            val ko = oneRound(
                baseSession(player, opp, roundPlan = RoundPlan.GO_FOR_KO),
                player, 17000 + i
            )
            koLoss += 100 - ko.second.oppHealth
            koSession = ko.first
        }
        val naturalMean = naturalLoss / trials
        val koMean = koLoss / trials
        assertTrue(
            "GO_FOR_KO mean opp-health loss $koMean should exceed " +
                "NATURAL mean $naturalMean",
            koMean > naturalMean
        )
        // The plan is consumed: one round only.
        assertNull(koSession?.roundPlan)
    }

    @Test
    fun roundPlan_protectLeadTakesLessDamageThanNatural() {
        val player = fighter(Style.BOXER_PUNCHER, midAttributes())
        val opp = opponent(Style.BOXER_PUNCHER, midAttributes())
        val trials = 300
        var naturalLoss = 0.0
        var protectLoss = 0.0
        var protectSession: FightSession? = null
        repeat(trials) { i ->
            val natural = oneRound(baseSession(player, opp), player, 17000 + i)
            naturalLoss += 100 - natural.second.playerHealth
            val protect = oneRound(
                baseSession(player, opp, roundPlan = RoundPlan.PROTECT_LEAD),
                player, 17000 + i
            )
            protectLoss += 100 - protect.second.playerHealth
            protectSession = protect.first
        }
        val naturalMean = naturalLoss / trials
        val protectMean = protectLoss / trials
        assertTrue(
            "PROTECT_LEAD mean player-health loss $protectMean should " +
                "be below NATURAL mean $naturalMean",
            protectMean < naturalMean
        )
        // The plan is consumed: one round only.
        assertNull(protectSession?.roundPlan)
    }

    // ---- item 2: live per-round statistics ----

    @Test
    fun roundResult_carriesPerRoundStatsAndWinner() {
        val player = fighter(Style.BOXER_PUNCHER, midAttributes())
        val opp = opponent(Style.BOXER_PUNCHER, midAttributes())
        var sawDecidedRound = false
        repeat(100) { i ->
            val before = baseSession(player, opp)
            val (after, result) = oneRound(before, player, 21000 + i)
            assertEquals(
                after.stats.playerLanded - before.stats.playerLanded,
                result.playerLandedThisRound
            )
            assertEquals(
                after.stats.oppLanded - before.stats.oppLanded,
                result.oppLandedThisRound
            )
            assertEquals(
                after.stats.playerThrown - before.stats.playerThrown,
                result.playerThrownThisRound
            )
            assertEquals(
                after.stats.oppThrown - before.stats.oppThrown,
                result.oppThrownThisRound
            )
            if (result.playerScore != result.oppScore) {
                sawDecidedRound = true
                val expectedWinner =
                    if (result.playerScore > result.oppScore) 1 else -1
                assertEquals(expectedWinner, result.roundWinner)
            } else {
                assertEquals(0, result.roundWinner)
            }
            // The between-rounds UI reads the last round off the session.
            assertNotNull(after.lastRoundResult)
            assertEquals(result.round, after.lastRoundResult?.round)
        }
        assertTrue(
            "expected at least one decided round in 100 seeds",
            sawDecidedRound
        )
    }

    // ---- item 51: rematch cooldown ----

    @Test
    fun onRematchCooldown_blocksRecentRematchesOnly() {
        val history = listOf(
            FightRecord("Old Rival", "W", "UD", 10, month = 3, year = 1962),
            FightRecord("Ancient Foe", "L", "KO", 5, month = 8, year = 1961)
        )
        val may1962 = 1962 * 12 + 5
        assertEquals(1962 * 12 + 3, lastFoughtKey(history, "Old Rival"))
        assertEquals(1961 * 12 + 8, lastFoughtKey(history, "Ancient Foe"))
        assertNull(lastFoughtKey(history, "Never Met"))
        // Fought 2 months ago: inside the 6-month cooldown.
        assertTrue(onRematchCooldown(history, "Old Rival", may1962))
        // Fought 9 months ago: outside it.
        assertFalse(onRematchCooldown(history, "Ancient Foe", may1962))
        // Never fought: nothing to cool down from.
        assertFalse(onRematchCooldown(history, "Never Met", may1962))
        // Fought this month: inside it (gap 0 counts).
        assertTrue(onRematchCooldown(history, "Old Rival", 1962 * 12 + 3))
        // Exactly 6 months ago: still inside it.
        assertTrue(onRematchCooldown(history, "Old Rival", 1962 * 12 + 9))
        // 7 months ago: outside it.
        assertFalse(onRematchCooldown(history, "Old Rival", 1962 * 12 + 10))
    }
}
