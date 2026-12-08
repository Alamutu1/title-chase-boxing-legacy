package com.titlechase.boxinglegacy.model

/**
 * v2.3 data for the new pre-fight, roadmap and bracket screens.
 *
 * These are plain display values, computed in GameViewModel from the
 * career and the world — the screens only render them, so the same
 * numbers can be unit-tested without any UI. All wording is original
 * Title Chase copy: the trainer's read, in plain language.
 */

/** How dangerous the next opponent is, on the trainer's read. */
enum class MatchupDanger(val label: String) {
    LOW("You have the tools for this one"),
    EVEN("An even fight on paper"),
    HIGH("A dangerous night — respect him")
}

/**
 * The style matchup for one booked fight: what each man's style
 * means in the ring, the stat gaps that matter, and the verdict.
 */
data class StyleMatchup(
    val playerStyle: Style,
    val opponentStyle: Style,
    /** Plain-language lines, most important first. */
    val lines: List<String>,
    val verdict: String,
    val danger: MatchupDanger
)

/** One line of the fight preparation checklist. */
data class PrepChecklistItem(
    val label: String,
    /** True when this part of the preparation is done. */
    val ready: Boolean,
    /** What the player sees: why it is ready, or what to do. */
    val detail: String
)

/** One belt's row on the championship roadmap. */
data class RoadmapBeltRow(
    val org: BeltOrg,
    /** Null when nobody holds the belt (vacant). */
    val holderName: String?,
    val holderRank: Int?,
    /** Plain language: what it takes to win this belt. */
    val status: String
)

/** The championship roadmap: rank, next target, every belt. */
data class ChampionshipRoadmap(
    val rank: Int,
    val record: String,
    val beltsHeld: List<BeltOrg>,
    /** The man ranked directly above the player, or null at #1. */
    val nextTargetName: String?,
    val nextTargetRank: Int?,
    val nextTargetNote: String,
    val beltRows: List<RoadmapBeltRow>,
    /** e.g. "Undisputed: 2 of 4 belts". */
    val undisputedNote: String,
    /** Rank milestones that are open right now. */
    val rankNotes: List<String>
)

/** What a bracket round looks like to the player. */
enum class BracketRoundStatus {
    /** Won — the round is behind the player. */
    WON,
    /** Lost — the run ended here. */
    LOST,
    /** Booked — the bout is on the books, opponent known. */
    BOOKED,
    /** The next round to fight. */
    NEXT,
    /** Not reached yet — win the round before it to get here. */
    LOCKED
}

/** One round on the player's route to a final. */
data class BracketRound(
    /** e.g. "Quarter-final". */
    val label: String,
    /** e.g. "January". */
    val monthLabel: String,
    /** Known once the bout is booked or fought. */
    val opponentName: String?,
    val status: BracketRoundStatus,
    /** Plain language: what happened, or what it takes. */
    val detail: String
)

/** One competition's bracket: the player's route to its final. */
data class CompetitionBracket(
    /** e.g. "Knockout Cup 1962". */
    val title: String,
    val rounds: List<BracketRound>,
    /** e.g. "Winner takes $3,000". */
    val prizeNote: String
)
