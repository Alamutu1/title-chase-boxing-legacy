package com.titlechase.boxinglegacy.sim

import com.titlechase.boxinglegacy.model.BeltHolder
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.MAJOR_BELTS
import com.titlechase.boxinglegacy.model.RosterFighter
import kotlin.random.Random

/**
 * Milestone 5: competition simulation. Tournament, cup and Nations Cup
 * bouts are settled by rating, not played round by round: the better
 * fighter usually wins, the underdog sometimes shocks the world.
 */

/** Win probability for the first-named fighter from two ratings. */
fun boutWinProb(firstRating: Int, secondRating: Int): Double =
    (0.50 + (firstRating - secondRating) * 0.02).coerceIn(0.10, 0.90)

/** Settles one bout by rating. True when the first-named fighter wins. */
fun simBout(random: Random, firstRating: Int, secondRating: Int): Boolean =
    random.nextDouble() < boutWinProb(firstRating, secondRating)

/**
 * The four major belts start with the four best fighters in the division,
 * like the original: the champions are there from day one. Retired
 * fighters never hold a belt: the retired filter that topFighters and
 * bestFromCountry already had was missing here, so a retired fighter
 * could start as champion.
 */
fun initialBelts(fighters: List<RosterFighter>): List<BeltHolder> {
    val sorted = fighters.filter { !it.retired }
        .sortedByDescending { it.rating }
    return MAJOR_BELTS.mapIndexedNotNull { index, org ->
        sorted.getOrNull(index)?.let { BeltHolder(org, it.name) }
    }
}

/** The best active fighters in the division, by rating. */
fun topFighters(fighters: List<RosterFighter>, count: Int, year: Int): List<RosterFighter> =
    fighters.filter { !it.retired && it.peakEnd >= year }
        .sortedByDescending { it.rating }
        .take(count)

/** The best fighters from one country, by rating. */
fun bestFromCountry(
    fighters: List<RosterFighter>,
    countryCode: String,
    count: Int,
    year: Int
): List<RosterFighter> =
    fighters.filter { !it.retired && it.peakEnd >= year && it.countryCode == countryCode }
        .sortedByDescending { it.rating }
        .take(count)

/**
 * Nations Cup team selection (v2.2 fix). A Nations Cup tie is three
 * bouts: the player's bout plus two countrymen's bouts, and the team
 * needs 2 wins out of 3 to go through. The player is NOT in the
 * roster, so his teammates must come from bestFromCountry.
 * A player with NO active countrymen could win at most 1 of 3 even
 * by winning his own bout, so the cup was unwinnable for his
 * country — yet the old call-up still went out whenever he was the
 * best-ranked fighter from that country, including when there was
 * nobody else at all. With one countryman the tie is still winnable
 * (both bouts must be won), so the guard is "at least one
 * countryman", not a full squad of two.
 *
 * These helpers are the fix at this layer: call [nationsTeamCanWin]
 * before any call-up goes out (see the patch spec for the
 * GameViewModel call-up site), and use [nationsTeammates] for the
 * team bouts. Nothing here changes bestFromCountry itself: it
 * correctly returns whatever countrymen exist, even if that is none.
 */
const val NATIONS_TEAM_SIZE = 3

/** The player's Nations Cup teammates, best-ranked first, at most two. */
fun nationsTeammates(
    fighters: List<RosterFighter>,
    countryCode: String,
    year: Int
): List<RosterFighter> =
    bestFromCountry(fighters, countryCode, NATIONS_TEAM_SIZE - 1, year)

/**
 * True only when the team can actually win a tie: at least one
 * teammate, so the team can reach the 2 wins it needs. Zero
 * teammates caps the team at 1 win out of 3 — unwinnable.
 */
fun nationsTeamCanWin(
    fighters: List<RosterFighter>,
    countryCode: String,
    year: Int
): Boolean = nationsTeammates(fighters, countryCode, year).isNotEmpty()

/** Most bouts the team can win: the player's bout plus one per teammate. */
fun maxNationsTeamWins(teammateCount: Int): Int =
    (1 + teammateCount).coerceIn(0, NATIONS_TEAM_SIZE)

/** Belt orgs the player still needs for the Undisputed crown. */
fun beltsNeededForUndisputed(held: List<BeltOrg>): List<BeltOrg> =
    MAJOR_BELTS.filter { it !in held }
