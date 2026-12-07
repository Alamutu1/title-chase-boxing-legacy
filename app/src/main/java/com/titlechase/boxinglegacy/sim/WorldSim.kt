package com.titlechase.boxinglegacy.sim

import com.titlechase.boxinglegacy.data.buildRoster
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.WorldState
import kotlin.random.Random

/** The world starts in January 1960, the first month of the game. */
private const val START_MONTH = 1
private const val START_YEAR = 1960

/** Only the newest news items are kept. */
private const val MAX_NEWS = 30

/** How many bouts the rest of the division fights each month. */
private const val BOUTS_PER_MONTH = 8

/** Chance a bout ends inside the distance. */
private const val KO_CHANCE = 0.35

/** The world starts in January 1960 with the full roster and three seeded news items. */
fun generateWorld(): WorldState {
    val fighters = buildRoster().sortedByDescending { it.rating }
    return WorldState(
        fighters = fighters,
        month = START_MONTH,
        year = START_YEAR,
        belts = initialBelts(fighters),
        news = listOf(
            NewsItem(
                month = START_MONTH,
                year = START_YEAR,
                headline = "A new decade dawns on the heavyweight division",
                body = "As 1960 opens, the heavyweight ranks are the deepest they have ever been, " +
                    "with champions of every era sharing one division and a new generation knocking on the door.",
                kind = NewsKind.GENERAL
            ),
            NewsItem(
                month = START_MONTH,
                year = START_YEAR,
                headline = "The belts are on the line from day one",
                body = "Four champions hold the four major belts as the year begins, and every contender " +
                    "in the division knows the road to the top runs straight through them.",
                kind = NewsKind.GENERAL
            ),
            NewsItem(
                month = START_MONTH,
                year = START_YEAR,
                headline = "Rivalries brewing on both sides of the Atlantic",
                body = "From New York to London, the talk is the same: who has the style to beat the " +
                    "champions, and who will be the first to try?",
                kind = NewsKind.GENERAL
            )
        )
    )
}

private val KO_BODIES: List<(String, String, Int) -> String> = listOf(
    { winner, loser, round -> "A huge right hand ended the night for $loser as $winner forced the stoppage in round $round." },
    { winner, loser, round -> "$winner walked $loser down and finished the job in round $round." },
    { winner, loser, round -> "The referee had seen enough in round $round as $winner poured it on $loser." },
    { winner, loser, round -> "$loser beat the count once but could not survive the round as $winner closed the show in round $round." }
)

private val TKO_BODIES: List<(String, String, Int) -> String> = listOf(
    { winner, loser, round -> "The corner threw in the towel in round $round as $winner overwhelmed $loser." },
    { winner, loser, round -> "$winner battered $loser until the referee stepped in during round $round." },
    { winner, loser, round -> "$loser was still on his feet in round $round, but he was taking too much punishment and the referee waved it off as $winner pressed on." }
)

private val DECISION_BODIES: List<(String, String, Int) -> String> = listOf(
    { winner, loser, _ -> "The judges all saw it the same way as $winner boxed his way to a clear points win over $loser." },
    { winner, loser, _ -> "$winner outworked $loser over the distance to take the decision." },
    { winner, loser, _ -> "A masterclass in movement saw $winner take every round that mattered against $loser." },
    { winner, loser, _ -> "$loser never stopped coming forward, but $winner had the sharper work all night and took the verdict." }
)

/**
 * Advances the world by one month: the rest of the division fights, records
 * and ratings move, and fresh results hit the news.
 *
 * Eight random adjacent-ranked pairs among active fighters (not retired, and
 * whose peak has not ended by the new year) fight. The higher-rated fighter
 * usually wins; the winner gains a win (and a KO about 35% of the time) and
 * +1 rating, the loser takes a loss and -1 rating, both clamped to 50..99.
 * Fighters are re-sorted by rating and only the newest 30 news items survive.
 */
fun advanceWorld(world: WorldState): WorldState {
    val newMonth = if (world.month == 12) 1 else world.month + 1
    val newYear = if (world.month == 12) world.year + 1 else world.year
    val random = Random(world.hashCode().toLong())

    val updated = world.fighters.associateBy { it.name }.toMutableMap()
    val active = world.fighters.filter { !it.retired && it.peakEnd >= newYear }

    // Eight random adjacent-ranked pairs (indices into the rating-sorted active list).
    val pairStarts = (0 until maxOf(0, active.size - 1)).shuffled(random).take(BOUTS_PER_MONTH)

    data class BoutResult(val winner: String, val loser: String, val method: String, val round: Int)

    val results = mutableListOf<BoutResult>()
    for (start in pairStarts) {
        val a = updated.getValue(active[start].name)
        val b = updated.getValue(active[start + 1].name)
        val diff = a.rating - b.rating
        val aWinProb = when {
            diff > 0 -> (0.60 + diff * 0.02).coerceAtMost(0.90)
            diff < 0 -> (0.40 + diff * 0.02).coerceAtLeast(0.10)
            else -> 0.50
        }
        val aWins = random.nextDouble() < aWinProb
        val winner = if (aWins) a else b
        val loser = if (aWins) b else a
        val isKo = random.nextDouble() < KO_CHANCE
        val method = if (isKo) {
            if (random.nextBoolean()) "KO" else "TKO"
        } else {
            "decision"
        }
        val round = if (isKo) random.nextInt(1, 13) else 12
        updated[winner.name] = winner.copy(
            wins = winner.wins + 1,
            kos = winner.kos + if (isKo) 1 else 0,
            rating = (winner.rating + 1).coerceIn(50, 99)
        )
        updated[loser.name] = loser.copy(
            losses = loser.losses + 1,
            rating = (loser.rating - 1).coerceIn(50, 99)
        )
        results += BoutResult(winner.name, loser.name, method, round)
    }

    // Two to four of the month's bouts make the news.
    val newsCount = if (results.isEmpty()) 0 else random.nextInt(2, 5).coerceAtMost(results.size)
    val newNews = results.shuffled(random).take(newsCount).map { result ->
        val (headline, body) = when (result.method) {
            "KO" -> "${result.winner} stops ${result.loser} in round ${result.round}" to
                KO_BODIES.random(random)(result.winner, result.loser, result.round)
            "TKO" -> "${result.winner} halts ${result.loser} in round ${result.round}" to
                TKO_BODIES.random(random)(result.winner, result.loser, result.round)
            else -> "${result.winner} outpoints ${result.loser}" to
                DECISION_BODIES.random(random)(result.winner, result.loser, result.round)
        }
        NewsItem(
            month = newMonth,
            year = newYear,
            headline = headline,
            body = body,
            kind = NewsKind.RESULT
        )
    }

    return WorldState(
        fighters = updated.values.sortedByDescending { it.rating },
        month = newMonth,
        year = newYear,
        news = (newNews + world.news).take(MAX_NEWS)
    )
}
