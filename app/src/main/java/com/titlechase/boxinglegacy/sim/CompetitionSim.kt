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
 * like the original: the champions are there from day one.
 */
fun initialBelts(fighters: List<RosterFighter>): List<BeltHolder> {
    val sorted = fighters.sortedByDescending { it.rating }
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

/** Belt orgs the player still needs for the Undisputed crown. */
fun beltsNeededForUndisputed(held: List<BeltOrg>): List<BeltOrg> =
    MAJOR_BELTS.filter { it !in held }
