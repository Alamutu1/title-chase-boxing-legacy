package com.titlechase.boxinglegacy.model

import kotlin.random.Random

/**
 * Milestone 3: fights. Strategies, weigh-in choices, corner decisions,
 * post-fight interviews, and the data that carries a fight from the
 * arrange screen to the result screen.
 */

enum class FightStrategy(
    val displayName: String,
    val description: String,
    val powerMod: Int,
    val accuracyMod: Int,
    val defenceMod: Int,
    val staminaCost: Int
) {
    NATURAL(
        "Natural",
        "Fight your own fight. No bonuses, no risks.",
        0, 0, 0, 6
    ),
    ALL_OUT_KO(
        "All Out KO",
        "Throw everything at him. Huge power, but you tire fast and leave openings.",
        8, -2, -6, 14
    ),
    JAB_AND_MOVE(
        "Jab & Move",
        "Stay long, score with the jab, stay out of trouble.",
        -4, 6, 4, 5
    ),
    GO_FOR_KO(
        "Go for KO",
        "Hunt the finish every second. Massive power, massive stamina cost.",
        12, -3, -4, 18
    ),
    INSIDE_DEF(
        "Inside Def",
        "Smother his work up close and stay safe.",
        -2, 0, 6, 6
    ),
    INSIDE_OFF(
        "Inside Off",
        "Work the body and head up close.",
        5, 2, -2, 9
    ),
    OUTSIDE_DEF(
        "Outside Def",
        "Keep range, stay safe, pick your moments.",
        -3, 2, 6, 5
    ),
    OUTSIDE_OFF(
        "Outside Off",
        "Score from range with straight shots.",
        3, 4, 0, 7
    ),
    COVER_UP(
        "Cover Up",
        "Shell up and ride out the storm. Rest your legs.",
        -6, -4, 10, 2
    ),
    BODY_ATTACK(
        "Body Attack",
        "Invest in the body. Pays off late in the fight.",
        2, 0, 0, 8
    )
}

enum class WeighInChoice(
    val displayName: String,
    val description: String,
    val badBloodDelta: Int,
    val playerAggression: Int,
    val oppAggression: Int
) {
    STAY_COMPOSED(
        "Stay Composed",
        "Cool and professional. Both men come in sharp.",
        0, 0, 0
    ),
    STARE_DOWN(
        "Intense Stare-Down",
        "Ramp the tension. Both men come in more aggressive.",
        10, 3, 3
    ),
    TRASH_TALK(
        "Trash Talk",
        "He comes in rattled, you stay cool.",
        15, 2, -3
    ),
    SHOVE(
        "Shove Him",
        "Big heat. Both men fired up and reckless.",
        25, 5, 5
    )
}

enum class CornerChoice(val displayName: String, val description: String) {
    WORK_CUT(
        "Work the cut",
        "Your cutman cleans you up. +8 health."
    ),
    ICE_SWELLING(
        "Ice the swelling",
        "Cold on the eyes, fresh legs. +12 stamina."
    ),
    RALLY_TALK(
        "Rally talk",
        "Your trainer fires you up. +damage next round."
    )
}

enum class InterviewChoice(val displayName: String, val description: String) {
    HUMBLE(
        "Humble & Gracious",
        "Respect your opponent, win over fans."
    ),
    BRASH(
        "Brash & Confident",
        "Swagger. Followers love it."
    ),
    MILK_KO(
        "Milk the Knockout",
        "Play the highlight to the crowd."
    ),
    TRASH_RIVAL(
        "Trash the Beaten Rival",
        "Twist the knife. Heat up the rivalry."
    ),
    CALL_OUT(
        "Call Out Who's Next",
        "Line up your next fight."
    )
}

/** A roster fighter dressed for a fight: full attributes, size, purses. */
data class Opponent(
    val name: String,
    val nickname: String,
    val country: String,
    val countryCode: String,
    val age: Int,
    val heightCm: Int,
    val weightLbs: Int,
    val style: Style,
    val stance: Stance,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val kos: Int,
    val rank: Int,
    val rating: Int,
    val attributes: Attributes,
    val orgs: List<String>
) {
    fun recordText(): String = "$wins-$losses-$draws ($kos KOs)"
}

/** Derive fight-night attributes from a roster rating, deterministically. */
fun RosterFighter.toOpponent(rank: Int, year: Int): Opponent {
    val random = Random(name.hashCode().toLong())
    fun attr(base: Int, spread: Int): Int =
        (base + random.nextInt(-spread, spread + 1)).coerceIn(30, 99)
    val base = rating
    // Wide spread (9, not 6) so fighters with the same rating still have
    // clearly different profiles, and style shapes the profile further.
    val attrs = Attributes(
        power = attr(base, 9) + stylePower(style),
        killerInstinct = attr(base, 9) + styleKillerInstinct(style),
        speed = attr(base, 9) + styleSpeed(style),
        accuracy = attr(base, 9) + styleAccuracy(style),
        counterpunching = attr(base, 9) + styleCounter(style),
        stamina = attr(base, 9),
        defence = attr(base, 9) + styleDefence(style),
        chin = attr(base, 9),
        durability = attr(base, 9),
        recovery = attr(base, 9),
        heart = attr(base, 9),
        clinch = attr(base, 9)
    )
    return Opponent(
        name = name,
        nickname = nickname,
        country = country,
        countryCode = countryCode,
        age = (year - birthYear).coerceIn(18, 55),
        heightCm = 178 + random.nextInt(0, 23),
        weightLbs = 205 + random.nextInt(0, 46),
        style = style,
        stance = stance,
        wins = wins,
        losses = losses,
        draws = draws,
        kos = kos,
        rank = rank,
        rating = rating,
        attributes = attrs,
        orgs = orgs
    )
}

private fun stylePower(style: Style): Int = when (style) {
    Style.SLUGGER -> 8
    Style.OUT_BOXER -> -6
    else -> 0
}

private fun styleKillerInstinct(style: Style): Int = when (style) {
    Style.SLUGGER -> 6
    else -> 0
}

private fun styleSpeed(style: Style): Int = when (style) {
    Style.OUT_BOXER -> 6
    Style.SLUGGER -> -5
    else -> 0
}

private fun styleAccuracy(style: Style): Int = when (style) {
    Style.OUT_BOXER -> 5
    Style.SLUGGER -> -3
    else -> 0
}

private fun styleCounter(style: Style): Int = when (style) {
    Style.COUNTER_PUNCHER -> 8
    else -> 0
}

private fun styleDefence(style: Style): Int = when (style) {
    Style.COUNTER_PUNCHER -> 5
    Style.SLUGGER -> -4
    else -> 0
}

fun experienceLabel(wins: Int, losses: Int): String {
    val total = wins + losses
    return when {
        total < 3 -> "Raw Beginner"
        wins < 8 -> "Learning His Trade"
        wins < 20 -> "Proven Prospect"
        wins < 40 -> "Seasoned Contender"
        else -> "Veteran Campaigner"
    }
}

/** Manager's verdict on the matchup, shown as a badge on the fight card. */
fun managerBadge(playerRating: Int, opponentRating: Int, badBlood: Int): String? =
    when {
        badBlood >= 30 -> "BAD BLOOD"
        opponentRating <= playerRating - 15 -> "WALKOVER"
        opponentRating >= playerRating + 10 -> "DANGEROUS"
        else -> null
    }

/** Purses scale with rank and fame, in 1960s dollars like the original. */
fun purseFor(rank: Int, followers: Int): Long =
    (100L + (500 - rank).toLong() * 2L + (followers / 10).toLong()).coerceAtLeast(50L)

/**
 * Rank-gated call-outs (owner rule): you can only call out a fighter near
 * your rank, about 50 places above, one tier up. The champion only answers
 * a top-10 contender. Returns null when the call-out is allowed, otherwise
 * the reason it is blocked.
 */
fun callOutBlockedReason(playerRank: Int, targetRank: Int): String? =
    when {
        targetRank == 1 && playerRank > 10 ->
            "The champion only answers a top-10 contender."
        targetRank < playerRank - 50 ->
            "Too far above you. Climb the rankings first."
        else -> null
    }

/** How many rounds a fight runs: short early, full distance at the top. */
fun roundsForRank(playerRank: Int): Int = when {
    playerRank <= 10 -> 12
    playerRank <= 50 -> 10
    playerRank <= 200 -> 8
    playerRank <= 400 -> 6
    else -> 4
}

enum class FightMethod(val displayName: String) {
    KO("KNOCKOUT"),
    TKO("TKO"),
    UD("Unanimous Decision"),
    SD("Split Decision"),
    MD("Majority Decision"),
    DRAW("Draw")
}

data class CompuboxStats(
    val playerLanded: Int = 0,
    val playerThrown: Int = 0,
    val oppLanded: Int = 0,
    val oppThrown: Int = 0,
    val playerJabs: Int = 0,
    val oppJabs: Int = 0,
    val playerPower: Int = 0,
    val oppPower: Int = 0,
    val playerCounters: Int = 0,
    val oppCounters: Int = 0,
    val playerKnockdowns: Int = 0,
    val oppKnockdowns: Int = 0
)

data class FightOutcome(
    val playerWon: Boolean,
    val draw: Boolean,
    val method: FightMethod,
    val endRound: Int,
    val totalRounds: Int,
    val scorecardTexts: List<String>,
    val controversial: Boolean,
    val stats: CompuboxStats,
    val bestPunch: String,
    val playerPurse: Long,
    val oppPurse: Long,
    val oldRank: Int,
    val newRank: Int,
    val followersChange: Int,
    /** Milestone 5: the three judges' names and their scorecards. */
    val judgeNames: List<String> = emptyList(),
    val judgeScores: List<String> = emptyList()
)

data class CommentaryLine(
    val time: String,
    val text: String,
    /** True = good for the player, false = bad, null = neutral flavour. */
    val goodForPlayer: Boolean?,
    val big: Boolean
)

data class RoundResult(
    val round: Int,
    val lines: List<CommentaryLine>,
    val playerHealth: Int,
    val oppHealth: Int,
    val playerStamina: Int,
    val oppStamina: Int,
    val playerScore: Int,
    val oppScore: Int,
    val playerKnockdowns: Int,
    val oppKnockdowns: Int,
    val ended: Boolean,
    val endReason: String?
)

/** Everything the UI needs to run one fight, round by round. */
data class FightSession(
    val opponent: Opponent,
    val totalRounds: Int,
    val playerPurse: Long,
    val oppPurse: Long,
    val badBlood: Int,
    val weighInChoice: WeighInChoice?,
    val playerAggression: Int,
    val oppAggression: Int,
    val currentRound: Int,
    val playerHealth: Int,
    val oppHealth: Int,
    val playerStamina: Int,
    val oppStamina: Int,
    val currentRoundLines: List<CommentaryLine>,
    val currentStrategy: FightStrategy?,
    val rallyBoost: Int,
    val playerRoundsWon: Int,
    val oppRoundsWon: Int,
    val judgePlayer: List<Int>,
    val judgeOpp: List<Int>,
    val stats: CompuboxStats,
    val outcome: FightOutcome?,
    val bestPunch: String,
    /** Milestone 4: cut over the eye (corner team matters). */
    val cut: Boolean = false,
    /** Milestone 4: press-conference hype (0-100) and whether it ran. */
    val hype: Int = 0,
    val pressDone: Boolean = false,
    /** Milestone 5: ring-walk morale lifts round 1. */
    val moraleBoost: Int = 0,
    /** Milestone 5: the three judges for this fight. */
    val judges: List<Judge> = emptyList()
)
