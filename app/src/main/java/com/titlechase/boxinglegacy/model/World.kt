package com.titlechase.boxinglegacy.model

/**
 * One historical heavyweight in the living division.
 *
 * Records marked [recordKnown] are real career records. Records with
 * [recordKnown] = false are generated deterministically by [com.titlechase.boxinglegacy.data.buildRoster]
 * as simulation data, not historical fact.
 *
 * Fighters are always sorted by [rating] descending; a fighter's ranking is
 * its index + 1 in that order.
 */
data class RosterFighter(
    val name: String,
    val nickname: String,
    val country: String,
    val countryCode: String,
    val birthYear: Int,
    val style: Style,
    val stance: Stance,
    val peakStart: Int,
    val peakEnd: Int,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val kos: Int,
    val recordKnown: Boolean,
    val rating: Int,
    val orgs: List<String>,
    val retired: Boolean,
    val hallOfFame: Boolean
)

enum class NewsKind {
    RESULT,
    TITLE,
    GENERAL,
    MONEY
}

data class NewsItem(
    val month: Int,
    val year: Int,
    val headline: String,
    val body: String,
    val kind: NewsKind
)

data class WorldState(
    val fighters: List<RosterFighter>,
    val month: Int,
    val year: Int,
    val news: List<NewsItem>,
    /** Milestone 5: who holds each belt in the world (not the player). */
    val belts: List<BeltHolder> = emptyList()
) {
    /** Ranking is the fighter's index + 1 in the rating-sorted list, or null if absent. */
    fun rankOf(name: String): Int? =
        fighters.indexOfFirst { it.name == name }.takeIf { it >= 0 }?.plus(1)
}

data class MonthSummary(
    val month: Int,
    val year: Int,
    val moneyChange: Long,
    val conditionChange: Int,
    val ageChanged: Boolean,
    val headlines: List<String>,
    val rankChange: Int,
    /** Milestone 4: an impromptu interview caught the fighter this month. */
    val interview: ImpromptuScenario? = null,
    /** Monthly finance and staff notes, e.g. trainer left, sponsor paid. */
    val notes: List<String> = emptyList()
)
