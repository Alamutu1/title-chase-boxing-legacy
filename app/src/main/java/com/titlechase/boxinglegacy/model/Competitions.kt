package com.titlechase.boxinglegacy.model

/**
 * Milestone 5: competitions, promoter, ring walk, legacy, stable, dynasty,
 * amateur career.
 *
 * Competitions run on a staggered calendar so they never clash:
 * Knockout Cup Jan-Mar, Champions Tournament May-Jul, Nations Cup Nov-Dec
 * every 2 years. The belts run all year round.
 */

/** Sanctioning bodies. The four majors are the league titles. */
enum class BeltOrg(val displayName: String, val major: Boolean) {
    WBC("WBC", true),
    WBA("WBA", true),
    IBF("IBF", true),
    WBO("WBO", true),
    NABF("NABF", false),
    EUROPEAN("European", false),
    COMMONWEALTH("Commonwealth", false),
    BRITISH("British", false),
    ABU("ABU", false),
    OPBF("OPBF", false),
    PABA("PABA", false)
}

val MAJOR_BELTS: List<BeltOrg> =
    listOf(BeltOrg.WBC, BeltOrg.WBA, BeltOrg.IBF, BeltOrg.WBO)

/** Who holds a belt in the world (not the player). */
data class BeltHolder(val org: BeltOrg, val holderName: String)

enum class TournamentStage(val displayName: String) {
    NOT_ENTERED("Not entered"),
    /** v2 call-up: invited in April (top 8). Answer on the
     * Competitions screen — accept to enter, decline costs nothing. */
    INVITED("Invited"),
    GROUP("Group stage"),
    SEMI("Semi-final"),
    FINAL("Final"),
    WON("Champion of Champions"),
    OUT("Knocked out")
}

data class TournamentState(
    val year: Int = 0,
    val stage: TournamentStage = TournamentStage.NOT_ENTERED,
    val groupWins: Int = 0,
    /** v2: group bouts fought this year (2: May and June). Win both
     * to reach the July final. */
    val groupBouts: Int = 0,
    val note: String = ""
)

enum class CupStage(val displayName: String) {
    NOT_ENTERED("Not entered"),
    ROUND_1("Round 1"),
    QUARTER("Quarter-final"),
    SEMI("Semi-final"),
    FINAL("Final"),
    WON("Cup winner"),
    OUT("Knocked out")
}

data class CupState(
    val year: Int = 0,
    val stage: CupStage = CupStage.NOT_ENTERED,
    /** v2: the player entered this year's cup himself, from the
     * Competitions screen in January. Open to anyone, any rank. */
    val entered: Boolean = false,
    val note: String = ""
)

enum class NationsStage(val displayName: String) {
    NOT_ENTERED("Not entered"),
    /** v2 call-up: called up in October as the best-ranked fighter
     * from his country. Answer on the Competitions screen. */
    CALLED_UP("Called up"),
    GROUP("Group stage"),
    FINAL("Final"),
    WON("World champions"),
    OUT("Knocked out")
}

data class NationsState(
    val year: Int = 0,
    val stage: NationsStage = NationsStage.NOT_ENTERED,
    val note: String = ""
)

/** Everything the player has won or is chasing, across all competitions. */
data class CompetitionState(
    val beltsHeld: List<BeltOrg> = emptyList(),
    val titleDefences: Int = 0,
    val undisputed: Boolean = false,
    val tournament: TournamentState = TournamentState(),
    val cup: CupState = CupState(),
    val nations: NationsState = NationsState(),
    val cupWins: Int = 0,
    val tournamentWins: Int = 0,
    val nationsWins: Int = 0
)

/** A promoter: big fights and a bigger purse, for a cut of it. */
data class Promoter(
    val name: String,
    val cutPct: Int,
    val purseBoostPct: Int,
    val description: String
)

/** Real historical promoters. */
val PROMOTER_POOL: List<Promoter> = listOf(
    Promoter(
        "Don King", 25, 40,
        "The biggest fights in boxing. Huge purses, huge cut."
    ),
    Promoter(
        "Bob Arum", 20, 30,
        "Top Rank. Big stages, steady big money."
    ),
    Promoter(
        "Frank Warren", 15, 20,
        "A fair deal: real fights, a smaller cut."
    )
)

/** Ring walk: entrance style and music. The crowd size and noise lift round 1. */
enum class EntranceStyle(val displayName: String, val description: String) {
    QUIET_FOCUS(
        "Quiet Focus",
        "Head down, straight to the ring. No show, all business."
    ),
    SHOWMAN(
        "Showman",
        "Play to the crowd, soak up the noise. The fans love it."
    ),
    DANCER(
        "Dancer",
        "Float to the ring, loose and smiling. Loosens the shoulders."
    ),
    STONE_COLD(
        "Stone Cold",
        "No expression, no wave. The crowd goes quiet watching you."
    )
}

enum class EntranceMusic(val displayName: String) {
    HYPE_ANTHEM("Hype Anthem"),
    GOSPEL("Gospel Choir"),
    DRUMLINE("Drumline"),
    SILENCE("Silence")
}

/** A ringside judge: name and how often they lean the home fighter. */
data class Judge(val name: String, val lean: Double)

/** Real historical judges. */
val JUDGE_POOL: List<Judge> = listOf(
    Judge("Harold Lederman", 0.50),
    Judge("Duane Ford", 0.62),
    Judge("Dave Moretti", 0.55),
    Judge("Jerry Roth", 0.45),
    Judge("Eugene Grant", 0.58)
)

/** One number that sums the whole career: titles, wins, money, fans. */
fun legacyScore(career: CareerState): Int {
    val record = career.fighter.record
    var score = record.wins * 10 + record.kos * 5
    score += career.competitions.beltsHeld.size * 100
    score += career.competitions.titleDefences * 25
    score += career.competitions.cupWins * 75
    score += career.competitions.tournamentWins * 100
    score += career.competitions.nationsWins * 100
    if (career.competitions.undisputed) score += 500
    if (career.amateur.olympicGold) score += 150
    score += career.rivalries.sumOf { it.fights } * 10
    score += (career.followers / 100).coerceAtMost(300)
    score += (career.netWorth / 1000L).toInt().coerceAtMost(200)
    return score
}

/** Legacy needed for the Hall of Fame. */
const val HALL_OF_FAME_THRESHOLD = 1000

/** A young fighter in the player's stable. */
data class StableFighter(
    val name: String,
    val rating: Int,
    val wins: Int,
    val losses: Int,
    val monthlyPurse: Long
)

/** What the player does after retiring. */
enum class PostCareerMode(val displayName: String) {
    NONE("Retired"),
    SON("Your son"),
    TRAINER("Trainer"),
    PROMOTER("Promoter")
}

/** Dynasty: the son inherits the father's rivals and grudges. */
data class DynastyState(
    val fatherName: String,
    val fatherLegacy: Int
)

/** Amateur career: record, whether the phase is still open, Olympic gold. */
data class AmateurState(
    val record: Record = Record(),
    val phaseActive: Boolean = false,
    val olympicGold: Boolean = false,
    val boutsFought: Int = 0
)

/** Result of one amateur bout: won or lost, and what the game should say. */
data class AmateurBoutResult(val won: Boolean, val text: String)
