package com.titlechase.boxinglegacy.sim

import com.titlechase.boxinglegacy.data.buildRoster
import com.titlechase.boxinglegacy.data.generateProspect
import com.titlechase.boxinglegacy.model.BeltHolder
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.MAJOR_BELTS
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.WorldFightResult
import com.titlechase.boxinglegacy.model.WorldState
import kotlin.math.abs
import kotlin.random.Random

/** The world starts in January 1960, the first month of the game. */
private const val START_MONTH = 1
private const val START_YEAR = 1960

/** Only the newest news items are kept. */
private const val MAX_NEWS = 30

/** Only the newest world results are kept. */
private const val MAX_FIGHT_LOG = 200

/**
 * How many bouts the rest of the division fights each month: 24, a
 * few dozen at most. Cheap on purpose — one rating roll per bout, no
 * round-by-round work — so the world can run for decades of play.
 */
private const val BOUTS_PER_MONTH = 24

/** Chance a bout ends inside the distance. */
private const val KO_CHANCE = 0.35

/** AI pairings are rank-proximate: partners sit within this many
 * places of each other in the rankings, so contenders fight
 * contenders and prospects fight prospects. */
private const val PAIR_RANK_WINDOW = 30

/** Ratings never leave this range (the same clamp the old world used). */
private const val MIN_RATING = 50
private const val MAX_RATING = 99

/** Prospects debuting each January: at least this many, at most this
 * many to replace retirees, plus two extra if the active division
 * has thinned below 200 men. */
private const val DEBUTS_MIN = 3
private const val DEBUTS_MAX = 8
private const val DEBUTS_EXTRA_MAX = 10
private const val ACTIVE_FLOOR = 200

/** A win is an upset when the winner was rated this far below the
 * loser, or ranked this many places below him. */
private const val UPSET_RATING_GAP = 5
private const val UPSET_RANK_GAP = 10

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

private val UPSET_BODIES: List<(String, String, Int) -> String> = listOf(
    { winner, loser, round -> "Nobody gave $winner a chance, but he tore up the script against $loser and left the crowd roaring." },
    { winner, loser, round -> "The rankings said $loser wins this one. $winner had other ideas, and the division has a new name to watch." },
    { winner, loser, round -> "$winner came in as the underdog and walked out a winner — $loser never got his night going." },
    { winner, loser, round -> "A shock result: $winner beat $loser and turned the rankings upside down." }
)

private val TITLE_WIN_BODIES: List<(String, String, String, Int) -> String> = listOf(
    { winner, loser, org, _ -> "$winner is the new $org champion. He took the crown from $loser and the division has a new king." },
    { winner, loser, org, _ -> "The $org belt changes hands: $winner dethroned $loser in a fight the crowd will talk about for years." },
    { winner, loser, org, _ -> "$loser came in as the $org champion and left without the belt — $winner is the new champion." }
)

private val TITLE_DEFENCE_BODIES: List<(String, String, String, Int) -> String> = listOf(
    { winner, loser, org, _ -> "$winner keeps his $org crown, turning back a game challenge from $loser." },
    { winner, loser, org, _ -> "The $org champion stays the $org champion: $winner saw off $loser and the belt stays where it was." },
    { winner, loser, org, _ -> "$loser came to take the $org belt and left empty-handed — $winner defended his crown." }
)

/** One AI bout, settled and recorded. */
private data class BoutResult(
    val winner: String,
    val loser: String,
    val method: String,
    val round: Int,
    val isUpset: Boolean,
    /** The belt on the line, if either man held one. */
    val titleOrg: BeltOrg?,
    /** True when the loser held the belt and the winner took it. */
    val titleChangedHands: Boolean,
    val winnerRank: Int,
    val loserRank: Int
)

private data class JanuaryTurnover(
    val retired: List<String>,
    val debuts: List<String>
)

/**
 * The January turnover: ageing, retirements and debuts, once a year.
 *
 * Ageing (age = new year minus birth year; fighters not yet 18 are
 * skipped — the all-time roster includes men born after 1960, and
 * they do not age before they are born):
 * - 18-24: still improving, +1 rating a year.
 * - 33-35: past his best, -1 rating a year.
 * - 36 and over: fading fast, -2 rating a year.
 * Ratings stay clamped 50..99. A roster fighter carries no
 * per-attribute fields — his Speed, Stamina, Recovery and Chin are
 * derived from his rating on fight night (see RosterFighter
 * .toOpponent in Fight.kt, base = rating, floored at 30), so a
 * rating drop IS those attributes dropping.
 *
 * Retirements (a modest yearly rate, never a purge):
 * - 42 or older: hangs them up, no roll.
 * - 38 or older: 25% each January.
 * - 35 or older on a losing run (3 straight losses): 50%.
 * - 30 or older whose peak has ended (peakEnd before the new year):
 *   his time at the top is over.
 * Retired fighters are only marked retired — they stay in the list
 * and in the records, so history is never deleted.
 *
 * Debuts: a handful of new prospects (18-21, 0-0) replace the men
 * who left — as many as retired, at least 3 and at most 8 a year,
 * plus 2 extra if the active division has thinned below 200 — so
 * the division never runs out of fighters.
 */
private fun januaryTurnover(
    fighters: MutableMap<String, RosterFighter>,
    newYear: Int,
    random: Random
): JanuaryTurnover {
    val retired = mutableListOf<String>()
    for ((name, fighter) in fighters.toList()) {
        if (fighter.retired) continue
        val age = newYear - fighter.birthYear
        if (age < 18) continue
        var updated = when {
            age in 18..24 -> fighter.copy(
                rating = (fighter.rating + 1).coerceIn(MIN_RATING, MAX_RATING)
            )
            age in 33..35 -> fighter.copy(
                rating = (fighter.rating - 1).coerceIn(MIN_RATING, MAX_RATING)
            )
            age >= 36 -> fighter.copy(
                rating = (fighter.rating - 2).coerceIn(MIN_RATING, MAX_RATING)
            )
            else -> fighter
        }
        val retires = when {
            age >= 42 -> true
            age >= 38 && random.nextDouble() < 0.25 -> true
            age >= 35 && updated.consecutiveLosses >= 3 &&
                random.nextDouble() < 0.50 -> true
            age >= 30 && updated.peakEnd < newYear -> true
            else -> false
        }
        if (retires) {
            updated = updated.copy(retired = true)
            retired += name
        }
        fighters[name] = updated
    }
    val activeCount = fighters.values.count { !it.retired && it.peakEnd >= newYear }
    var debutCount = retired.size.coerceIn(DEBUTS_MIN, DEBUTS_MAX)
    if (activeCount < ACTIVE_FLOOR) {
        debutCount = (debutCount + 2).coerceAtMost(DEBUTS_EXTRA_MAX)
    }
    val usedNames = fighters.keys.toMutableSet()
    val debuts = mutableListOf<String>()
    repeat(debutCount) {
        val prospect = generateProspect(random, newYear, usedNames)
        usedNames += prospect.name
        fighters[prospect.name] = prospect
        debuts += prospect.name
    }
    return JanuaryTurnover(retired = retired, debuts = debuts)
}

/**
 * Belts held by men who have retired (or vanished) pass to the best
 * active fighter not already holding a major belt; a missing belt is
 * filled the same way. A champion who merely loses keeps his belt
 * unless he loses it in the ring (see advanceWorld) — this only
 * repairs vacancies, it never strips a live champion.
 *
 * v2.3 item 54: two changes. (a) A holder who is not a roster
 * fighter is the PLAYER — his belt is his; the world never
 * reassigns it. Before this, winning a belt never wrote the player
 * into the world list, so the next month's repair crowned a roster
 * fighter as holder of the player's belt. (b) When a holder retires
 * or fades, the belt now goes VACANT instead of passing instantly
 * to the best active fighter — that instant refill was why a vacant
 * belt almost never existed for the player to fight for. A vacancy
 * is filled only when fillVacancies is true (January: the new year
 * crowns new champions); in other months it stays vacant, and the
 * player can fight for it as a top-10 contender.
 */
private fun refreshBelts(
    fighters: Map<String, RosterFighter>,
    belts: MutableMap<BeltOrg, String>,
    year: Int,
    fillVacancies: Boolean = true
) {
    val active = fighters.values
        .filter { !it.retired && it.peakEnd >= year }
        .sortedByDescending { it.rating }
    for (org in MAJOR_BELTS) {
        val holderName = belts[org]
        val holder = holderName?.let { fighters[it] }
        // The player is not a roster fighter: a holder the roster
        // does not know is the player, and his belt is never
        // reassigned by the world.
        if (holderName != null && holder == null) continue
        val holderEligible = holder != null && !holder.retired && holder.peakEnd >= year
        if (holderEligible) continue
        if (!fillVacancies) {
            belts.remove(org)
            continue
        }
        val taken = belts.values.toSet()
        val next = active.firstOrNull { it.name !in taken }
        if (next != null) belts[org] = next.name else belts.remove(org)
    }
}

/**
 * Advances the world by one month: the rest of the division fights,
 * records and ratings move, and fresh results hit the news.
 *
 * Up to 24 bouts a month between active fighters (not retired, peak
 * not ended), paired rank-proximately — partners within 30 places of
 * each other — and never the same pairing as last month. Bouts are
 * settled by the existing rating resolver from CompetitionSim
 * ([simBout]: the better-rated man usually wins, the underdog
 * sometimes shocks the world) — there is no second fight engine.
 * FightSim is player-only (round-by-round, needs a Fighter and an
 * Opponent with full attributes) and cannot settle AI against AI.
 * The winner gains a win (and a KO about 35% of the time) and +1
 * rating, the loser takes a loss and -1 rating, both clamped to
 * 50..99; a win resets the winner's losing run, a loss extends the
 * loser's. Every result lands in the world fight log (newest first,
 * capped at 200). A champion who loses with his belt on the line
 * loses the belt to the winner. Fighters are re-sorted by rating —
 * the same basis the game already ranks on, so rankings move every
 * month even when the player never fights. Belts are preserved (the
 * old code dropped them every month) and vacancies are repaired.
 * In January, ageing, retirements and debuts run first (see
 * [januaryTurnover]). Two to four of the month's bouts make the
 * news, title changes and upsets first; January retirements and
 * debuts get their own items. Only the newest 30 news items survive.
 */
fun advanceWorld(world: WorldState): WorldState {
    val newMonth = if (world.month == 12) 1 else world.month + 1
    val newYear = if (world.month == 12) world.year + 1 else world.year
    // The seed carries the month, so the same division state in two
    // different months never deals the same cards twice.
    val random = Random(world.hashCode().toLong() * 31L + newYear * 12L + newMonth)

    val updated = world.fighters.associateBy { it.name }.toMutableMap()
    val januaryNews = mutableListOf<NewsItem>()

    if (newMonth == 1) {
        val turnover = januaryTurnover(updated, newYear, random)
        if (turnover.retired.isNotEmpty()) {
            val top = turnover.retired
                .mapNotNull { updated[it] }
                .maxByOrNull { it.rating }
            val headline = if (turnover.retired.size == 1) {
                "${turnover.retired.first()} hangs up his gloves"
            } else {
                "${top?.name ?: turnover.retired.first()} leads " +
                    "${turnover.retired.size} fighters into retirement"
            }
            val body = if (turnover.retired.size == 1) {
                "After a long run in the division, ${turnover.retired.first()} " +
                    "has called time on his career. The rankings move on without him."
            } else {
                "The new year brings a changing of the guard: " +
                    "${turnover.retired.size} fighters have retired, headed by " +
                    "${top?.name ?: turnover.retired.first()}. Their records stay " +
                    "in the books, and the division makes room for new blood."
            }
            januaryNews += NewsItem(
                month = newMonth, year = newYear,
                headline = headline, body = body, kind = NewsKind.GENERAL
            )
        }
        if (turnover.debuts.isNotEmpty()) {
            januaryNews += NewsItem(
                month = newMonth,
                year = newYear,
                headline = if (turnover.debuts.size == 1) {
                    "A new face joins the heavyweight ranks: ${turnover.debuts.first()}"
                } else {
                    "${turnover.debuts.size} new prospects enter the rankings"
                },
                body = if (turnover.debuts.size == 1) {
                    val debutAge = newYear -
                        (updated[turnover.debuts.first()]?.birthYear ?: newYear)
                    "${turnover.debuts.first()}, aged $debutAge, " +
                        "turns professional at 0-0 and starts at the bottom of the rankings."
                } else {
                    "Fresh blood for the division: ${turnover.debuts.take(3).joinToString(", ")}" +
                        " lead ${turnover.debuts.size} debutants into the rankings, all starting at 0-0."
                },
                kind = NewsKind.GENERAL
            )
        }
    }

    // Belts live in a mutable map so a title can change hands mid-month.
    val sortedBefore = updated.values.sortedByDescending { it.rating }
    val belts = (world.belts.ifEmpty { initialBelts(sortedBefore) })
        .associate { it.org to it.holderName }.toMutableMap()
    refreshBelts(updated, belts, newYear, fillVacancies = newMonth == 1)
    val active = updated.values
        .filter { !it.retired && it.peakEnd >= newYear }
        .sortedByDescending { it.rating }
    val rankOf = active.mapIndexed { index, fighter -> fighter.name to index + 1 }.toMap()

    // The exact pairings from last month, so no two men meet twice running.
    val prevMonth = if (newMonth == 1) 12 else newMonth - 1
    val prevYear = if (newMonth == 1) newYear - 1 else newYear
    val lastMonthPairs = world.fightLog
        .filter { it.month == prevMonth && it.year == prevYear }
        .map { setOf(it.fighterName, it.opponentName) }.toSet()

    // Greedy rank-proximate pairing: walk the division in shuffled
    // order, each man taking a random unused partner within 30 ranks.
    // A man with no partner inside the window sits this month out.
    val pairs = mutableListOf<Pair<RosterFighter, RosterFighter>>()
    val used = mutableSetOf<String>()
    for (fighter in active.shuffled(random)) {
        if (pairs.size >= BOUTS_PER_MONTH) break
        if (fighter.name in used) continue
        val rank = rankOf.getValue(fighter.name)
        val candidates = active.filter { other ->
            other.name != fighter.name && other.name !in used &&
                abs(rankOf.getValue(other.name) - rank) in 1..PAIR_RANK_WINDOW &&
                setOf(fighter.name, other.name) !in lastMonthPairs
        }
        val partner = candidates.randomOrNull(random) ?: continue
        pairs += fighter to partner
        used += fighter.name
        used += partner.name
    }

    val results = mutableListOf<BoutResult>()
    for ((a, b) in pairs) {
        val first = updated.getValue(a.name)
        val second = updated.getValue(b.name)
        val firstRank = rankOf.getValue(first.name)
        val secondRank = rankOf.getValue(second.name)
        val firstWins = simBout(random, first.rating, second.rating)
        val winner = if (firstWins) first else second
        val loser = if (firstWins) second else first
        val winnerRank = if (firstWins) firstRank else secondRank
        val loserRank = if (firstWins) secondRank else firstRank
        val isUpset = winner.rating + UPSET_RATING_GAP <= loser.rating ||
            winnerRank - loserRank >= UPSET_RANK_GAP
        val loserBelt = belts.entries.firstOrNull { it.value == loser.name }?.key
        val winnerBelt = belts.entries.firstOrNull { it.value == winner.name }?.key
        val titleOrg = loserBelt ?: winnerBelt
        val titleChangedHands = loserBelt != null
        if (loserBelt != null) belts[loserBelt] = winner.name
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
            rating = (winner.rating + 1).coerceIn(MIN_RATING, MAX_RATING),
            consecutiveLosses = 0
        )
        updated[loser.name] = loser.copy(
            losses = loser.losses + 1,
            rating = (loser.rating - 1).coerceIn(MIN_RATING, MAX_RATING),
            consecutiveLosses = loser.consecutiveLosses + 1
        )
        results += BoutResult(
            winner = winner.name,
            loser = loser.name,
            method = method,
            round = round,
            isUpset = isUpset,
            titleOrg = titleOrg,
            titleChangedHands = titleChangedHands,
            winnerRank = winnerRank,
            loserRank = loserRank
        )
    }
    refreshBelts(updated, belts, newYear, fillVacancies = false)

    val fightLog = (results.map { result ->
        WorldFightResult(
            fighterName = result.winner,
            opponentName = result.loser,
            result = "win",
            method = result.method,
            month = newMonth,
            year = newYear,
            round = result.round,
            isUpset = result.isUpset,
            isTitleFight = result.titleOrg != null,
            winnerRank = result.winnerRank,
            loserRank = result.loserRank
        )
    } + world.fightLog).take(MAX_FIGHT_LOG)

    // Two to four of the month's bouts make the news — title changes
    // and upsets first, then stoppages, then decisions.
    val newsCount = if (results.isEmpty()) 0 else random.nextInt(2, 5).coerceAtMost(results.size)
    val rankedResults = results.shuffled(random).sortedWith(
        compareByDescending<BoutResult> { it.titleChangedHands }
            .thenByDescending { it.titleOrg != null }
            .thenByDescending { it.isUpset }
            .thenByDescending { it.method != "decision" }
    )
    val boutNews = rankedResults.take(newsCount).map { result ->
        val (headline, body) = when {
            result.titleChangedHands && result.titleOrg != null -> {
                val org = result.titleOrg.displayName
                "${result.winner} takes the $org crown from ${result.loser}" to
                    TITLE_WIN_BODIES.random(random)(
                        result.winner, result.loser, org, result.round
                    )
            }
            result.titleOrg != null -> {
                val org = result.titleOrg.displayName
                "${result.winner} keeps the $org crown against ${result.loser}" to
                    TITLE_DEFENCE_BODIES.random(random)(
                        result.winner, result.loser, org, result.round
                    )
            }
            result.isUpset && result.method == "KO" ->
                "${result.winner} shocks ${result.loser} in round ${result.round}" to
                    UPSET_BODIES.random(random)(result.winner, result.loser, result.round)
            result.isUpset ->
                "${result.winner} stuns ${result.loser}" to
                    UPSET_BODIES.random(random)(result.winner, result.loser, result.round)
            result.method == "KO" -> "${result.winner} stops ${result.loser} in round ${result.round}" to
                KO_BODIES.random(random)(result.winner, result.loser, result.round)
            result.method == "TKO" -> "${result.winner} halts ${result.loser} in round ${result.round}" to
                TKO_BODIES.random(random)(result.winner, result.loser, result.round)
            else -> "${result.winner} outpoints ${result.loser}" to
                DECISION_BODIES.random(random)(result.winner, result.loser, result.round)
        }
        NewsItem(
            month = newMonth,
            year = newYear,
            headline = headline,
            body = body,
            kind = if (result.titleOrg != null) NewsKind.TITLE else NewsKind.RESULT
        )
    }

    val beltList = MAJOR_BELTS.mapNotNull { org ->
        belts[org]?.let { BeltHolder(org, it) }
    }
    return WorldState(
        fighters = updated.values.sortedByDescending { it.rating },
        month = newMonth,
        year = newYear,
        news = (januaryNews + boutNews + world.news).take(MAX_NEWS),
        belts = beltList,
        fightLog = fightLog
    )
}
