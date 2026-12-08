package com.titlechase.boxinglegacy

import com.titlechase.boxinglegacy.model.BIG_BUY_DEFS
import com.titlechase.boxinglegacy.model.bigBuyMonthlyIncome
import com.titlechase.boxinglegacy.model.bigBuyMonthlyUpkeep
import com.titlechase.boxinglegacy.model.bigBuySellValue
import com.titlechase.boxinglegacy.model.livingExpensesFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM unit tests for the Big Buys (item 55): the champion's shop —
 * mansions, machines and a jet that cost millions.
 *
 * Run in CI with: ./gradlew testDebugUnitTest
 *
 * BLOCKER, read first: app/build.gradle.kts declares NO test
 * dependency, so these tests cannot compile until one line is added
 * there (outside workstream F's file ownership — the coordinator
 * owns that file):
 *     testImplementation("junit:junit:4.13.2")
 * They were written by hand-reading the code, not run anywhere:
 * there is no local Android compiler in this environment, so
 * nothing here is claimed to pass until CI runs it.
 */
class BigBuysTest {

    // ---- upkeep / income sums: unknown ids count 0 ----

    @Test
    fun bigBuyMonthlyUpkeep_sumsOwnedSkipsUnknown() {
        val owned = listOf("thunderbolt", "championship-arena", "no-such-buy")
        // 500 + 2000, and the unknown id adds nothing.
        assertEquals(2500L, bigBuyMonthlyUpkeep(owned))
    }

    @Test
    fun bigBuyMonthlyIncome_sumsOwnedSkipsUnknown() {
        val owned = listOf("thunderbolt", "championship-arena", "no-such-buy")
        // Only the arena pays: $5,000 a month.
        assertEquals(5000L, bigBuyMonthlyIncome(owned))
    }

    @Test
    fun bigBuyMonthlyUpkeepAndIncome_emptyListIsZero() {
        assertEquals(0L, bigBuyMonthlyUpkeep(emptyList()))
        assertEquals(0L, bigBuyMonthlyIncome(emptyList()))
    }

    @Test
    fun bigBuyMonthlyUpkeep_allFiveOwned() {
        val owned = BIG_BUY_DEFS.map { it.id }
        // 500 + 1500 + 2000 + 4000 + 8000 = 16000.
        assertEquals(16000L, bigBuyMonthlyUpkeep(owned))
    }

    @Test
    fun bigBuyMonthlyIncome_onlyArenaPays() {
        val owned = BIG_BUY_DEFS.map { it.id }
        assertEquals(5000L, bigBuyMonthlyIncome(owned))
    }

    // ---- livingExpensesFor: gentle with fame, never punishing ----

    @Test
    fun livingExpensesFor_zeroFollowersIsBase() {
        assertEquals(200L, livingExpensesFor(0))
    }

    @Test
    fun livingExpensesFor_tenThousandFollowers() {
        // 200 + 10000/200 = 250.
        assertEquals(250L, livingExpensesFor(10_000))
    }

    @Test
    fun livingExpensesFor_capsAtOneThousand() {
        // 200 + 160000/200 = 1000 exactly, and more fame stays there.
        assertEquals(1000L, livingExpensesFor(160_000))
        assertEquals(1000L, livingExpensesFor(1_000_000))
    }

    @Test
    fun livingExpensesFor_neverBelowBaseOrAboveCap() {
        for (followers in listOf(0, 1, 100, 50_000, 159_999, 160_001, 500_000)) {
            val cost = livingExpensesFor(followers)
            assertTrue(cost >= 200L)
            assertTrue(cost <= 1000L)
        }
    }

    // ---- sell value is exactly half the cost ----

    @Test
    fun bigBuySellValue_isHalfCostForEveryDef() {
        for (def in BIG_BUY_DEFS) {
            assertEquals(def.cost / 2, bigBuySellValue(def))
        }
    }

    // ---- every def is a real big buy, never a punishing one ----

    @Test
    fun bigBuyDefs_fiveItemsAllCostMillionsRange() {
        assertEquals(5, BIG_BUY_DEFS.size)
        assertEquals(5, BIG_BUY_DEFS.map { it.id }.distinct().size)
        for (def in BIG_BUY_DEFS) {
            assertTrue(def.cost >= 250000L)
        }
    }

    @Test
    fun bigBuyDefs_upkeepIsLessThanOnePercentOfCost() {
        // Upkeep must never punish: under 1% of the price a month.
        for (def in BIG_BUY_DEFS) {
            assertTrue(def.monthlyUpkeep < def.cost / 100)
        }
    }

    @Test
    fun bigBuyDefs_everyBuyWinsFansAndLegacy() {
        for (def in BIG_BUY_DEFS) {
            assertTrue(def.followers > 0)
            assertTrue(def.legacy > 0)
        }
    }

    @Test
    fun bigBuyDefs_pricesInExpectedOrder() {
        // Cheapest first, jet last: the ladder a rich career climbs.
        val costs = BIG_BUY_DEFS.map { it.cost }
        assertEquals(costs.sorted(), costs)
        assertEquals(250000L, costs.first())
        assertEquals(5000000L, costs.last())
    }
}
