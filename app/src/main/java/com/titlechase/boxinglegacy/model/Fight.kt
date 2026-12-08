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
        "Tie him up close and stay safe.",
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

enum class RoundPlan(
    val displayName: String,
    val description: String,
    val damageDealtMult: Double,
    val damageTakenMult: Double,
    val staminaCostMult: Double,
    val hitChanceMod: Double
) {
    PUSH_HARDER("Push harder", "Press the action and throw more. You hit harder but you tire fast and leave openings.", 1.25, 1.15, 1.5, 0.03),
    PROTECT_LEAD("Protect the lead", "Box safe, stay out of trouble and save your legs. Less damage both ways.", 0.75, 0.70, 0.6, -0.02),
    GO_FOR_KO("Go for the knockout", "Hunt the finish every second. Huge power, huge stamina cost, and you leave yourself open.", 1.5, 1.3, 2.0, -0.02)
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
        "Calm, cool, all business. Both men walk in ready.",
        0, 0, 0
    ),
    STARE_DOWN(
        "Intense Stare-Down",
        "Lock eyes and let the room feel it. Both men walk in fired up.",
        10, 3, 3
    ),
    TRASH_TALK(
        "Trash Talk",
        "Get under his skin while you keep yours. He walks in rattled. " +
            "Careful: a big-hearted man feeds off this and walks in " +
            "fired up instead.",
        15, 2, -3
    ),
    SHOVE(
        "Shove Him",
        "Make it a scene. Tempers flare and both men walk in wild.",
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

/**
 * v2 scheduling: a fight arranged for a FUTURE date, never today.
 * The fight happens when its month arrives (through Advance Month);
 * until then the player prepares — camps, sparring, press. The
 * month is the game's unit, so the countdown is in weeks: one month
 * out reads "Fight in 4 weeks", two months out "Fight in 8 weeks",
 * and the fight's own month reads "Fight week!". No weekday is
 * shown: the game tracks months, not days, so no day is invented.
 */
data class ScheduledFight(
    val opponentName: String,
    val opponentRecord: String,
    val opponentRank: Int,
    val opponentStyle: Style,
    val month: Int,
    val year: Int,
    val venue: String,
    val beltsAtStake: List<String> = emptyList(),
    /** Press-conference hype built during the gap (0-100). */
    val hype: Int = 0,
    val pressDone: Boolean = false,
    /**
     * v2 competitions: which tournament bout this is, or null for a
     * plain arranged fight. CUP_QF/SF/FINAL, CHAMP_GROUP_1/2,
     * CHAMP_FINAL, NATIONS_SEMI/FINAL. finishFight reads the tag off
     * the fought bout to advance the tournament — a plain fight has
     * no tag and advances nothing.
     */
    val tournamentTag: String? = null,
    /** v2.1: the vacant belt org (display name) this bout is fought
     * for, or null for an ordinary bout. finishFight awards it to
     * the winner. */
    val vacantBeltOrg: String? = null
) {
    fun monthKey(): Int = year * 12 + month
    fun weeksAway(currentMonth: Int, currentYear: Int): Int =
        ((monthKey() - (currentYear * 12 + currentMonth)) * 4)
            .coerceAtLeast(0)

    fun countdown(currentMonth: Int, currentYear: Int): String {
        val weeks = weeksAway(currentMonth, currentYear)
        return if (weeks == 0) "Fight week!" else "Fight in $weeks weeks"
    }

    fun dateLine(): String =
        "${monthName(month)} $year, $venue"
}

fun monthName(month: Int): String = when (month) {
    1 -> "January"
    2 -> "February"
    3 -> "March"
    4 -> "April"
    5 -> "May"
    6 -> "June"
    7 -> "July"
    8 -> "August"
    9 -> "September"
    10 -> "October"
    11 -> "November"
    else -> "December"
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

/** One judge's card, round by round: the 10-point scores for each
 * completed round, so the result screen can show exactly how every
 * round was scored instead of only the totals. */
data class JudgeCard(
    val judgeName: String,
    val playerScores: List<Int>,
    val oppScores: List<Int>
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
    val judgeScores: List<String> = emptyList(),
    /** v2 scoring fix: every judge's card round by round. Empty for
     * stoppages before any round was scored (never in practice —
     * a stoppage still leaves the completed rounds' cards). */
    val scorecards: List<JudgeCard> = emptyList(),
    /** v2: how the fight was really won and lost — knockdowns per side,
     * cuts and swelling, and the referee's count. Copied from the
     * session (via CompuboxStats) in buildOutcome; the result screen
     * and Boxing News tell the fight's story from these, never invented. */
    val playerKnockdowns: Int = 0,
    val oppKnockdowns: Int = 0,
    val playerCut: Boolean = false,
    val oppCut: Boolean = false,
    val playerSwelling: Boolean = false,
    val oppSwelling: Boolean = false,
    /** A lingering cut-eye injury from this fight, set by finishFight. */
    val lingeringInjury: String? = null,
    /** True when the opponent was counted out at ten. */
    val countOut: Boolean = false,
    /** True when the player was counted out at ten. */
    val playerCountOut: Boolean = false,
    /** True when the opponent was stopped by the referee, the doctor,
     * or his own corner. */
    val oppStopped: Boolean = false,
    /** The count the last beaten count was risen at (3..9), 0 if none. */
    val lastRiseAt: Int = 0,
    /** v2 accurate money: the purse split, as it was actually paid.
     * purseGross is the purse before cuts; purseNet is what the
     * fighter kept. The result screen shows this breakdown — never a
     * flat percentage guessed at display time. */
    val purseGross: Long = 0,
    val trainerCut: Long = 0,
    val trainerCutPct: Int = 0,
    val managerCut: Long = 0,
    val managerCutPct: Int = 0,
    val promoterCut: Long = 0,
    val promoterName: String? = null,
    val purseNet: Long = 0
)

/**
 * What physically happens in one commentary moment. The fight sim tags
 * every line with its action, and the 2D view draws exactly that action —
 * one event stream drives both the text and the picture, so they can
 * never disagree.
 */
enum class FightAction {
    NONE, BELL, JAB, CROSS, HOOK, UPPERCUT, BODY_SHOT, COMBINATION,
    BLOCK, DODGE, CLINCH, COUNTER, KNOCKDOWN, KNOCKOUT, TKO, CUT, HURT,
    /** v2.3 (item 52): a fighter's stamina has dropped below 40 — he
     * is fighting on fumes, and his punches have nothing on them. */
    GASSED,
    FLAVOUR, COUNT,
    /** The downed man is visibly fighting to rise (stirring, one knee). */
    RISING,
    /** He beat the count and is back up, wobbly, referee checking him. */
    BEAT_COUNT
}

data class CommentaryLine(
    val time: String,
    val text: String,
    /** True = good for the player, false = bad, null = neutral flavour. */
    val goodForPlayer: Boolean?,
    val big: Boolean,
    /** The physical action this line describes; drives the 2D view. */
    val action: FightAction = FightAction.NONE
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
    val endReason: String?,
    /** v2.3 (item 2): live fight statistics for this round only —
     * punches landed and thrown per side, and who won the round on
     * the cards (1 = player, -1 = opponent, 0 = even). All defaulted
     * so older construction still compiles. */
    val playerLandedThisRound: Int = 0,
    val oppLandedThisRound: Int = 0,
    val playerThrownThisRound: Int = 0,
    val oppThrownThisRound: Int = 0,
    /** 1 = player won the round, -1 = opponent, 0 = even on the cards. */
    val roundWinner: Int = 0
)

/**
 * One line in the player's record book (Career > BOXREC): who he
 * fought, the result, how it ended, and when. Recorded after every
 * professional fight and kept in the save.
 */
data class FightRecord(
    val opponentName: String,
    /** "W", "L" or "D". */
    val result: String,
    /** FightMethod name: KO, TKO, UD, SD, MD or DRAW. */
    val method: String,
    val round: Int,
    val month: Int,
    val year: Int,
    /** Scheduled rounds, for "TKO R2/10". 0 when unknown (old saves). */
    val rounds: Int = 0,
    /** The player's net purse for this fight. 0 when unknown. */
    val purse: Long = 0L
)

/** Month key of the last fight against this opponent, or null if never fought. */
fun lastFoughtKey(fightHistory: List<FightRecord>, opponentName: String): Int? =
    fightHistory.filter { it.opponentName == opponentName }
        .maxOfOrNull { it.year * 12 + it.month }

/** True when the player fought this man within the last [cooldownMonths] months: the game must not auto-generate a new challenge from him or pick him for a tournament bout. Explicit player choices (call-out, arrange, rematch button, accepting an already-pending challenge) are NOT blocked by this. */
fun onRematchCooldown(fightHistory: List<FightRecord>, opponentName: String, currentKey: Int, cooldownMonths: Int = 6): Boolean {
    val last = lastFoughtKey(fightHistory, opponentName) ?: return false
    val gap = currentKey - last
    return gap in 0..cooldownMonths
}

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
    /** v2 scoring fix: each judge's per-round scores, in order, so
     * the result screen can show the cards round by round. One entry
     * per completed round, appended in the round-scoring block. */
    val judgePlayerRounds: List<List<Int>> = emptyList(),
    val judgeOppRounds: List<List<Int>> = emptyList(),
    val stats: CompuboxStats,
    val outcome: FightOutcome?,
    val bestPunch: String,
    /** Milestone 4: cut over the eye (corner team matters). */
    val cut: Boolean = false,
    /** v2: the opponent's cut, and swelling on either side. A cut man
     * takes +10% damage; a swollen eye costs -0.03 hit chance. */
    val oppCut: Boolean = false,
    val playerSwelling: Boolean = false,
    val oppSwelling: Boolean = false,
    /** v2: the referee's count. lastRiseAt is the count the last
     * beaten count was risen at (3..9); countOut means the opponent
     * was counted out at ten, playerCountOut means the player was. */
    val lastRiseAt: Int = 0,
    val countOut: Boolean = false,
    val playerCountOut: Boolean = false,
    /** v2: the opponent was stopped by the referee, the doctor, or
     * his own corner (a TKO win with his health still above 0, which
     * playRound's health/KD checks alone would mis-decide as a loss). */
    val oppStopped: Boolean = false,
    /** v2: hurt escalation — each threshold fires once per fight. */
    val playerHurt50Shown: Boolean = false,
    val playerHurt30Shown: Boolean = false,
    val oppHurt50Shown: Boolean = false,
    val oppHurt30Shown: Boolean = false,
    /** Milestone 4: press-conference hype (0-100) and whether it ran. */
    val hype: Int = 0,
    val pressDone: Boolean = false,
    /** Milestone 5: ring-walk morale lifts round 1. */
    val moraleBoost: Int = 0,
    /** Milestone 5: the three judges for this fight. */
    val judges: List<Judge> = emptyList(),
    /** v2.1: the last strategy picked, for the "repeat last" button
     * on the strategy screen. */
    val lastStrategy: FightStrategy? = null,
    /** v2.1: the one-tap instinct prompt ("He's hurt — go all
     * out?"). [instinctPrompt] is showing now; [instinctPromptShown]
     * marks the current hurt episode as already prompted, so it
     * never spams. It resets if he recovers past 50 health. */
    val instinctPrompt: Boolean = false,
    val instinctPromptShown: Boolean = false,
    /** v2.1: set by answering the instinct prompt with GO ALL OUT —
     * the next round is fought All Out KO, then this clears. */
    val instinctAllOut: Boolean = false,
    /** v2.1: the weigh-in result line (trash-talk backfire and the
     * like), shown on the strategy screen. Null when nothing to say. */
    val weighInNote: String? = null,
    /** v2.3 (item 1): the round-by-round plan picked for the NEXT
     * round only. Null when no plan is set; simulateRound consumes
     * it (applies it to the player for one round, then clears it). */
    val roundPlan: RoundPlan? = null,
    /** v2.3 (item 2): the last round's result, so the between-rounds
     * UI can show its per-round stats (landed/thrown/winner) without
     * re-deriving them. Null before any round has been fought. */
    val lastRoundResult: RoundResult? = null
)
