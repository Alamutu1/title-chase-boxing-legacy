package com.titlechase.boxinglegacy.sim

import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.CommentaryLine
import com.titlechase.boxinglegacy.model.CompuboxStats
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightAction
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.JUDGE_POOL
import com.titlechase.boxinglegacy.model.Judge
import com.titlechase.boxinglegacy.model.JudgeCard
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.RoundResult
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.Trait
import kotlin.math.roundToInt
import kotlin.random.Random

/** Exchanges per round. */
private const val EXCHANGES_PER_ROUND = 6

/** Knockdowns in one round that end the fight. */
private const val KNOCKDOWNS_FOR_TKO = 3

/** Robbery chance on any difficulty, and only in a genuinely close
 * fight (rounds within one of each other). It never steals a fight
 * the player clearly won — the old rule did the opposite, robbing
 * the player only when he had clearly won, on Hard. A robbery is
 * always labelled: the result screen, the press and the fans say
 * so, and the player gets a rematch path. */
private const val ROBBERY_CHANCE = 0.03

/** v2 knockdown tuning (headless mirror: tools/fight-sim.py). A fall
 * costs 8 health (was 12). See knockdownChance for the per-punch roll. */
private const val KNOCKDOWN_FALL_DAMAGE = 8
private const val KNOCKDOWN_RISE_DAMAGE = 5
private const val KNOCKDOWN_RISE_STAMINA_COST = 10
/** A cut opens on a big punch against a worn-down man; swelling on a
 * big punch against a hurt man. */
private const val CUT_CHANCE = 0.03
private const val CUT_HEALTH_GATE = 80
private const val SWELLING_CHANCE = 0.04
private const val SWELLING_HEALTH_GATE = 50
private const val SWELLING_HIT_PENALTY = 0.03
/** A clinch ties the men up in an exchange; the man with the higher
 * Clinch controls it (see the clinch block in simulateRound). */
private const val CLINCH_CHANCE = 0.12
private const val CLINCH_DAMAGE_MULT = 0.85
/** While cut, the victim takes +10% damage. */
private const val CUT_DAMAGE_MULT = 1.1
/** Doctor stoppage on a cut with low health; the opponent's corner has
 * no Elite cutman, so his 25% roll always applies. */
private const val DOCTOR_STOP_CHANCE = 0.25
private const val DOCTOR_STOP_HEALTH = 30
/** Corner stoppage when a man beats the count but is badly hurt. */
private const val CORNER_STOP_CHANCE = 0.35
private const val CORNER_STOP_HEALTH = 25
/** Referee stoppage: a big punch leaving a previously floored man at
 * 10 health or less — he cannot defend himself any more. */
private const val REF_STOP_HEALTH = 10
/** Corner shouts on a big punch against a hurt man; crowd roars on a
 * big punch or a knockdown. */
private const val CORNER_SHOUT_CHANCE = 0.25
private const val CROWD_ROAR_CHANCE = 0.30
private const val HURT_CORNER_HEALTH = 50

/**
 * v2 knockdown chance, per landed punch. A jab almost never drops a
 * man; a big uppercut from a puncher onto a hurt, weak chin does.
 * Clamped 0.002..0.20. Mirrored in tools/fight-sim.py.
 */
private fun knockdownChance(
    isBig: Boolean,
    punchMult: Double,
    attackerPower: Int,
    attackerKillerInstinct: Int,
    victimChin: Int,
    victimHealthAfterDamage: Int,
    victimTraitMult: Double
): Double {
    val base = if (isBig) 0.045 else 0.006
    val chance = base *
        (0.6 + attackerPower / 100.0) *
        (1.6 - victimChin / 100.0) *
        (1.0 + (100 - victimHealthAfterDamage.coerceAtLeast(0)) / 100.0) *
        punchMult *
        (1.0 + (attackerKillerInstinct - 50) * 0.004) *
        victimTraitMult
    return chance.coerceIn(0.002, 0.20)
}

/** How much each punch type threatens a knockdown. */
private fun punchMult(action: FightAction): Double = when (action) {
    FightAction.UPPERCUT -> 1.4
    FightAction.HOOK -> 1.2
    FightAction.COMBINATION -> 1.1
    FightAction.CROSS -> 1.0
    FightAction.COUNTER -> 1.0
    FightAction.JAB -> 0.6
    FightAction.BODY_SHOT -> 0.5
    else -> 1.0
}

/**
 * The player's own traits, straight off his trait list: a glass jaw
 * goes down half as easily again, an iron chin half as easily.
 */
private fun playerTraitMult(player: Fighter): Double = when {
    hasTrait(player, Trait.GLASS_JAW) -> 1.5
    hasTrait(player, Trait.IRON_CHIN) -> 0.5
    else -> 1.0
}

/**
 * Opponents carry no trait list in the model, so their chin reads
 * straight off the attribute: a chin of 88+ is an iron chin, 45 or
 * less is a glass jaw. That reproduces the headless mirror's
 * archetypes exactly (iron-chin opponents there sit at chin 90).
 */
private fun opponentTraitMult(victimChin: Int): Double = when {
    victimChin >= 88 -> 0.5
    victimChin <= 45 -> 1.5
    else -> 1.0
}

/**
 * Durability: a durable man absorbs punishment — damage he takes is
 * reduced by up to 25% (durability 99 -> x0.75, durability 50 -> x0.875,
 * durability 1 -> ~x1.0). Applied on top of the Chin factor, but the
 * two together never cut damage below half (the call sites clamp
 * chinFactor * durabilityFactor to 0.50..1.0), so a high-Chin,
 * high-Durability man is tough, never near-invincible.
 */
private fun durabilityFactor(durability: Int): Double =
    (1.0 - durability / 400.0).coerceIn(0.75, 1.0)

/**
 * Power: a puncher's shots hurt more. Power 50 is neutral (x1.0),
 * power 99 hits at x1.245, power 1 at x0.755 — clamped to 0.75..1.25,
 * so no one-shot kills and difficulty fairness is unchanged.
 */
private fun powerDamageFactor(power: Int): Double =
    (0.75 + power / 200.0).coerceIn(0.75, 1.25)

/**
 * Beat-the-count chance. Chin, heart and recovery help; the health
 * he has left helps; every extra knockdown in the round hurts by
 * 0.20. Clamped 0.10..0.95. Mirrored in tools/fight-sim.py.
 */
private fun beatCountChance(
    chin: Int,
    heart: Int,
    recovery: Int,
    health: Int,
    extraKdsThisRound: Int
): Double {
    val chance = 0.62 + (chin - 60) * 0.006 + (heart - 60) * 0.006 +
        (recovery - 60) * 0.003 + health.coerceAtLeast(0) * 0.003 -
        0.20 * extraKdsThisRound
    return chance.coerceIn(0.10, 0.95)
}

/** What the referee's count decided. */
private sealed interface CountOutcome {
    /** Beat the count, rising at [riseAt] (3..9). */
    data class Beat(val riseAt: Int) : CountOutcome

    /** Counted out at ten: knockout. */
    data object CountedOut : CountOutcome
}

/**
 * The referee's count, as its own lines in the same event stream as
 * the rest of the fight: "The referee counts... 1...", "2...", "3..."
 * — one line per number actually reached — then either "HE BEATS THE
 * COUNT AT {n}!" plus a wobbly line, or "HE'S NOT GETTING UP — 10!
 * KNOCKOUT!". A man at zero health after the fall cannot rise: the
 * count runs to ten. The count lines are big and colour-coded like
 * every big moment (gold when the opponent is down, red when the
 * player is down), so the 2D view, the big number and the log all
 * say the same thing at the same time.
 *
 * The count is not a static picture — the downed man's state is
 * VISIBLE and changes as it climbs, driven by his real Heart:
 * - Counts 1-3: he lies flat on the canvas, dazed.
 * - Counts 4-7: a high-Heart man (Heart 65+) is TRYING to get up —
 *   the log says so ("He's stirring at 4...", "He's up on one knee
 *   at 6...") and the 2D view shows him half-raised, pushing up on
 *   his hands. A badly hurt or low-Heart man barely moves: the log
 *   says "He's barely moving at 5..." and he stays flat.
 * - Counts 8-10: the moment of truth. He either RISES (wobbly, the
 *   referee checking him) or FAILS — a man who was trying sinks
 *   back down at 9 ("his legs won't hold him"), a man who never
 *   tried stays flat and still. Trying and failing look different
 *   from never trying, so the player can SEE which it is before the
 *   count ends. Trying depends on Heart, not on the outcome: a
 *   high-Heart man can fight to rise and still fail the count.
 */
private fun runRefereeCount(
    lines: MutableList<CommentaryLine>,
    time: String,
    victimIsPlayer: Boolean,
    victimAttrs: Attributes,
    healthAfterFall: Int,
    extraKdsThisRound: Int,
    random: Random
): CountOutcome {
    val beatChance = beatCountChance(
        victimAttrs.chin, victimAttrs.heart, victimAttrs.recovery,
        healthAfterFall, extraKdsThisRound
    )
    val goodForPlayer = !victimIsPlayer
    // A man with heart fights to get up where the eye can see it;
    // a man at zero health after the fall is out cold and cannot try.
    val trying = healthAfterFall > 0 && victimAttrs.heart >= 65
    fun countLine(n: Int) = CommentaryLine(
        time = time,
        text = if (n == 1) "The referee counts... 1..." else "$n...",
        goodForPlayer = goodForPlayer,
        big = true,
        action = FightAction.COUNT
    )
    fun tryingLine(text: String) = CommentaryLine(
        time = time,
        text = text,
        goodForPlayer = goodForPlayer,
        big = false,
        action = FightAction.RISING
    )
    val beats = healthAfterFall > 0 && random.nextDouble() < beatChance
    if (beats) {
        val riseAt = (10 - (beatChance * 6).roundToInt() +
            random.nextInt(-1, 2)).coerceIn(3, 9)
        for (n in 1..riseAt) {
            lines += countLine(n)
            if (trying && n == 4 && riseAt > 4) {
                lines += tryingLine("He's stirring at 4 — he's trying to rise!")
            }
            if (trying && n == 6 && riseAt > 6) {
                lines += tryingLine("He's up on one knee at 6 — the crowd is on its feet!")
            }
        }
        lines += CommentaryLine(
            time = time,
            text = "HE BEATS THE COUNT AT $riseAt!",
            goodForPlayer = goodForPlayer,
            big = true,
            action = FightAction.BEAT_COUNT
        )
        lines += CommentaryLine(
            time = time,
            text = if (victimIsPlayer) {
                "You are up, but your legs are gone — " +
                    "you are running on heart now."
            } else {
                "He is up, but his legs are gone — " +
                    "he is running on heart now."
            },
            goodForPlayer = goodForPlayer,
            big = false,
            action = FightAction.HURT
        )
        return CountOutcome.Beat(riseAt)
    }
    for (n in 1..10) {
        lines += countLine(n)
        if (trying && n == 4) {
            lines += tryingLine("He's stirring at 4 — he's trying to rise!")
        }
        if (!trying && n == 5) {
            lines += CommentaryLine(
                time = time,
                text = "He's barely moving at 5 — the referee is watching him closely...",
                goodForPlayer = goodForPlayer,
                big = false,
                action = FightAction.COUNT
            )
        }
        if (trying && n == 6) {
            lines += tryingLine("He's up on one knee at 6 — but his legs are shaking...")
        }
        if (trying && n == 9) {
            lines += CommentaryLine(
                time = time,
                text = "He's sinking back down at 9 — his legs won't hold him!",
                goodForPlayer = goodForPlayer,
                big = false,
                action = FightAction.COUNT
            )
        }
    }
    lines += CommentaryLine(
        time = time,
        text = "HE'S NOT GETTING UP — 10! KNOCKOUT!",
        goodForPlayer = goodForPlayer,
        big = true,
        action = FightAction.KNOCKOUT
    )
    return CountOutcome.CountedOut
}

fun startSession(
    player: Fighter,
    opponent: Opponent,
    totalRounds: Int,
    playerPurse: Long,
    oppPurse: Long,
    badBlood: Int,
    condition: Int,
    moraleBoost: Int = 0,
    judges: List<Judge> = emptyList()
): FightSession {
    val startStamina = (60 + condition * 0.4).roundToInt().coerceIn(60, 100)
    return FightSession(
        opponent = opponent,
        totalRounds = totalRounds,
        playerPurse = playerPurse,
        oppPurse = oppPurse,
        badBlood = badBlood,
        weighInChoice = null,
        playerAggression = 0,
        oppAggression = 0,
        currentRound = 0,
        playerHealth = 100,
        oppHealth = 100,
        playerStamina = startStamina,
        oppStamina = 100,
        currentRoundLines = emptyList(),
        currentStrategy = null,
        rallyBoost = 0,
        playerRoundsWon = 0,
        oppRoundsWon = 0,
        judgePlayer = listOf(0, 0, 0),
        judgeOpp = listOf(0, 0, 0),
        stats = CompuboxStats(),
        outcome = null,
        bestPunch = "",
        moraleBoost = moraleBoost,
        judges = judges,
        // v2: no cut, no swelling, no count yet, no hurt line shown.
        cut = false,
        oppCut = false,
        playerSwelling = false,
        oppSwelling = false,
        lastRiseAt = 0,
        countOut = false,
        playerCountOut = false,
        oppStopped = false,
        playerHurt50Shown = false,
        playerHurt30Shown = false,
        oppHurt50Shown = false,
        oppHurt30Shown = false
    )
}

private fun difficultyPlayerDamage(difficulty: Difficulty): Double = when (difficulty) {
    Difficulty.EASY -> 1.15
    Difficulty.NORMAL -> 1.0
    Difficulty.HARD -> 0.9
}

private fun difficultyOppDamage(difficulty: Difficulty): Double = when (difficulty) {
    Difficulty.EASY -> 0.85
    Difficulty.NORMAL -> 1.0
    Difficulty.HARD -> 1.1
}

private fun homeBias(difficulty: Difficulty): Double = when (difficulty) {
    Difficulty.EASY -> 0.7
    Difficulty.NORMAL -> 0.6
    Difficulty.HARD -> 0.5
}

private fun hasTrait(fighter: Fighter, trait: Trait): Boolean = fighter.traits.contains(trait)

/**
 * Style effects: what a style does in the ring, beyond its numbers.
 * Small and clear, per the design: sluggers hit harder and wilder,
 * out-boxers pick shots from range and are hard to hit, counter-punchers
 * punish mistakes, boxer-punchers are balanced with no bonus or penalty.
 */
private fun styleHitBonus(style: Style): Double = when (style) {
    Style.SLUGGER -> -0.02
    Style.OUT_BOXER -> 0.04
    Style.COUNTER_PUNCHER -> 0.0
    Style.BOXER_PUNCHER -> 0.0
}

private fun styleDamageMult(style: Style): Double = when (style) {
    Style.SLUGGER -> 1.15
    Style.OUT_BOXER -> 0.90
    Style.COUNTER_PUNCHER -> 1.0
    Style.BOXER_PUNCHER -> 1.0
}

/** How much harder a style is to hit: positive = harder to hit. */
private fun styleEvasion(style: Style): Double = when (style) {
    Style.OUT_BOXER -> 0.04
    Style.SLUGGER -> -0.03
    Style.COUNTER_PUNCHER -> 0.0
    Style.BOXER_PUNCHER -> 0.0
}

/** Extra counter chance when the other man misses. */
private fun styleCounterBonus(style: Style): Double = when (style) {
    Style.COUNTER_PUNCHER -> 0.08
    else -> 0.0
}

/** Land lines carry their physical action, so the 2D view can draw it. */
private val PLAYER_LAND_LINES = listOf(
    "Your jab pops out and catches {opp} flush." to FightAction.JAB,
    "You step in with the right hand and it thuds home." to FightAction.CROSS,
    "Your left hook curls around {opp}'s guard and lands." to FightAction.HOOK,
    "You put the punches together — jab, cross, and {opp} is backing up." to FightAction.COMBINATION,
    "Your jab keeps {opp} at the end of it, scoring steady points." to FightAction.JAB,
    "You dig the hook into {opp}'s ribs and he feels it." to FightAction.BODY_SHOT,
    "Your lead hook crashes in — {opp} felt every bit of that one." to FightAction.HOOK,
    "Your cross splits {opp}'s guard and rocks him back." to FightAction.CROSS
)

private val PLAYER_BIG_LINES = listOf(
    "Your lead hook crashes in and {opp} staggers — the crowd gasps!" to FightAction.HOOK,
    "{opp} is reeling — that shot shook him to his boots!" to FightAction.HURT,
    "Your right hand lands heavy — {opp} takes it badly!" to FightAction.CROSS,
    "Your uppercut lifts {opp} off his feet for a second — he is wobbling!" to FightAction.UPPERCUT
)

private val OPP_LAND_LINES = listOf(
    "{opp} pops the jab out and it lands on you." to FightAction.JAB,
    "{opp} steps in with the right hand and it thuds into you." to FightAction.CROSS,
    "{opp}'s left hook curls around your guard and lands." to FightAction.HOOK,
    "{opp} puts the punches together and you are backing up." to FightAction.COMBINATION,
    "{opp} digs a shot into your ribs." to FightAction.BODY_SHOT,
    "{opp}'s right hand lands heavy — you are on your heels!" to FightAction.CROSS
)

private val OPP_BIG_LINES = listOf(
    "{opp}'s right hand lands heavy — you are rocked!" to FightAction.CROSS,
    "You are wobbling! {opp} sees it and comes after you!" to FightAction.HURT,
    "{opp}'s uppercut lifts you — your knees dip under it!" to FightAction.UPPERCUT
)

private val MISS_LINES = listOf(
    "Your gloves are up and {opp}'s jab bounces off them." to FightAction.BLOCK,
    "{opp} throws big and hits nothing but air — you are gone." to FightAction.DODGE,
    "You make {opp} miss with the jab" to FightAction.DODGE,
    "{opp} can't find you — you slide out of range" to FightAction.DODGE
)

private val PLAYER_MISS_LINES = listOf(
    "You swing and miss — {opp} is gone before it lands" to FightAction.DODGE,
    "{opp} dips under your jab — it finds nothing but air." to FightAction.DODGE,
    "Your hook whistles past {opp}'s chin" to FightAction.DODGE
)

/** v2: crowd roars for a big punch or a knockdown — every seat in
 * the house is empty, the place is shaking. */
private val CROWD_LINES = listOf(
    "The crowd is up on its feet, roaring for more!",
    "The arena is shaking — the crowd can smell a finish coming!",
    "The whole place is roaring now!",
    "Listen to this crowd — they have never heard a noise like it!"
)

private val FLAVOUR_LINES = listOf(
    "The arena is on its feet — listen to that noise!",
    "{opp}'s trainer is going BALLISTIC in the corner!",
    "The referee is watching this VERY closely!",
    "The crowd roars with every exchange!",
    "Your corner is screaming for the jab!",
    "His corner is begging him to stay away and survive!",
    "Your corner is yelling at you to keep your hands up!"
) + CROWD_LINES

private val COUNTER_LINES = listOf(
    "You make him pay — a counter right hand lands clean!",
    "{opp} walks onto a counter from you!"
)

private val OPP_COUNTER_LINES = listOf(
    "{opp} makes you pay — a counter right hand catches you!",
    "You walk onto a counter from {opp}!"
)

/** Style shows in the commentary: how each style fights, in words. */
private val PLAYER_STYLE_LINES = mapOf(
    Style.SLUGGER to listOf(
        "You walk {opp} down, cutting off the ring!",
        "You stalk {opp} — the slugger wants the big shot!"
    ),
    Style.OUT_BOXER to listOf(
        "You stay long behind the jab, keeping {opp} at range.",
        "You glide around {opp}, scoring from distance."
    ),
    Style.COUNTER_PUNCHER to listOf(
        "You wait, patient, letting {opp} lead — and you will make him pay.",
        "You stand off, reading {opp}, waiting for the mistake."
    ),
    Style.BOXER_PUNCHER to listOf(
        "You mix it up beautifully — boxer and puncher in one.",
        "You switch gears with ease, boxing then brawling."
    )
)

private val OPP_STYLE_LINES = mapOf(
    Style.SLUGGER to listOf(
        "{opp} comes forward like a freight train!",
        "{opp} is walking you down, hunting the big shot!"
    ),
    Style.OUT_BOXER to listOf(
        "{opp} is boxing beautifully from distance, staying out of range.",
        "{opp} keeps it long behind the jab — hard to reach."
    ),
    Style.COUNTER_PUNCHER to listOf(
        "{opp} is waiting for your mistake, patient as a cat.",
        "{opp} sits back and reads you — do not get careless."
    ),
    Style.BOXER_PUNCHER to listOf(
        "{opp} can do it all — box, brawl, and everything between.",
        "{opp} switches it up, keeping you guessing."
    )
)

/**
 * Simulates one round. Returns the updated session and the round result.
 * The session is unchanged when the fight already has an outcome.
 *
 * Corner team (Milestone 4): a cut can open when the opponent lands a big
 * punch. While cut, the player takes more damage, and a bad cut with low
 * health can see the ringside doctor stop the fight — unless an Elite
 * cutman has the bleeding under control.
 */
fun simulateRound(
    session: FightSession,
    player: Fighter,
    strategy: FightStrategy,
    difficulty: Difficulty,
    random: Random,
    cutmanLevel: StaffLevel = StaffLevel.NONE
): Pair<FightSession, RoundResult> {
    val round = session.currentRound + 1
    val lines = mutableListOf<CommentaryLine>()
    // v2: the bell is a sound effect AND a line in the event stream.
    // Round 1 opens with the opening bell; later rounds ring in.
    // LiveFightScreen plays the bell sound whenever a BELL line is
    // revealed, music on or off.
    lines += CommentaryLine(
        time = "3:00",
        text = if (round == 1) {
            "DING! The opening bell rings — the fight is on!"
        } else {
            "Round $round — the bell rings!"
        },
        goodForPlayer = null,
        big = false,
        action = FightAction.BELL
    )

    val playerStyle = player.style
    val oppStyle = session.opponent.style

    // Style shows in the commentary: once a round, one style line.
    if (random.nextDouble() < 0.35) {
        val text = if (random.nextBoolean()) {
            PLAYER_STYLE_LINES.getValue(playerStyle).random(random)
                .replace("{opp}", session.opponent.name)
        } else {
            OPP_STYLE_LINES.getValue(oppStyle).random(random)
                .replace("{opp}", session.opponent.name)
        }
        lines += CommentaryLine(
            time = "2:59",
            text = text,
            goodForPlayer = null,
            big = false
        )
    }

    // Milestone 5: the ring walk lifts round 1 when the crowd is behind you.
    if (round == 1 && session.moraleBoost > 0) {
        lines += CommentaryLine(
            time = "2:59",
            text = "The crowd roars as you make your ring walk!",
            goodForPlayer = true,
            big = false,
            action = FightAction.FLAVOUR
        )
    }

    var playerHealth = session.playerHealth
    var oppHealth = session.oppHealth
    var playerStamina = session.playerStamina
    var oppStamina = session.oppStamina
    var playerDamage = 0
    var oppDamage = 0
    var playerKnockdowns = 0
    var oppKnockdowns = 0
    // Milestone 4: a cut opened earlier in the fight stays open.
    var cut = session.cut
    // v2: the opponent's cut and swelling on either side stay open too.
    var oppCut = session.oppCut
    var playerSwelling = session.playerSwelling
    var oppSwelling = session.oppSwelling
    // v2: the referee's count, and hurt escalation (once per fight).
    var lastRiseAt = session.lastRiseAt
    var countOut = session.countOut
    var playerCountOut = session.playerCountOut
    var oppStopped = session.oppStopped
    var playerHurt50Shown = session.playerHurt50Shown
    var playerHurt30Shown = session.playerHurt30Shown
    var oppHurt50Shown = session.oppHurt50Shown
    var oppHurt30Shown = session.oppHurt30Shown
    var stats = session.stats
    var bestPunch = session.bestPunch

    val playerAttrs = player.attributes
    val oppAttrs = session.opponent.attributes
    val slowStart = hasTrait(player, Trait.SLOW_STARTER) && round == 1
    val ironChin = hasTrait(player, Trait.IRON_CHIN)
    val glassJaw = hasTrait(player, Trait.GLASS_JAW)
    val fastHands = hasTrait(player, Trait.FAST_HANDS)
    val bigHeart = hasTrait(player, Trait.BIG_HEART)

    val exchanges = EXCHANGES_PER_ROUND + if (fastHands) 1 else 0
    var ended: Boolean = false
    var endReason: String? = null

    val times = listOf("2:54", "2:38", "2:12", "1:47", "1:18", "0:52", "0:21")

    for (exchange in 0 until exchanges) {
        if (ended) break
        val time = times.getOrElse(exchange) { "0:30" }

        // ---- Player attacks ----
        // Slow Starter (-0.05, round 1 only) and a swollen eye (-0.03)
        // are INDEPENDENT penalties on the attacker's own hit chance.
        // They used to be chained as `- if (...) ... else ... - if (...)`,
        // where Kotlin reads the second penalty into the first if's
        // else branch: with Slow Starter the swelling was ignored,
        // without it the swelling ADDED hit chance. Separate vals
        // keep both applying, each to the right man.
        val playerSlowStartPenalty = if (slowStart) 0.05 else 0.0
        val playerSwellingPenalty =
            if (playerSwelling) SWELLING_HIT_PENALTY else 0.0
        val playerHitChance = (
            0.45 +
                (playerAttrs.accuracy + playerAttrs.speed -
                    oppAttrs.defence - oppAttrs.speed) * 0.004 +
                styleHitBonus(playerStyle) - styleEvasion(oppStyle) +
                strategy.accuracyMod * 0.01 -
                playerSlowStartPenalty - playerSwellingPenalty
            ).coerceIn(0.15, 0.85)

        // ---- Clinch ----
        // Clinch: the man with the higher Clinch controls the tie-up.
        // He takes 15% less damage from the other man's punches this
        // exchange (applied at the damage sites below) and wears the
        // other man down a little (stamina). A tied Clinch is a
        // neutral tie-up: no controller, no effect, no line.
        var clinchController = 0 // 1 = player controls, -1 = opponent controls
        if (random.nextDouble() < CLINCH_CHANCE) {
            val clinchDiff = playerAttrs.clinch - oppAttrs.clinch
            if (clinchDiff > 0) {
                clinchController = 1
                oppStamina =
                    (oppStamina - (2 + clinchDiff / 25)).coerceAtLeast(5)
                lines += CommentaryLine(
                    time = time,
                    text = "You tie ${session.opponent.name} up in a " +
                        "clinch — he cannot get his punches off!",
                    goodForPlayer = true,
                    big = false,
                    action = FightAction.CLINCH
                )
            } else if (clinchDiff < 0) {
                clinchController = -1
                playerStamina =
                    (playerStamina - (2 + (-clinchDiff) / 25)).coerceAtLeast(5)
                lines += CommentaryLine(
                    time = time,
                    text = "${session.opponent.name} ties you up in a " +
                        "clinch — you cannot get your punches off!",
                    goodForPlayer = false,
                    big = false,
                    action = FightAction.CLINCH
                )
            }
        }
        val playerLands = random.nextDouble() < playerHitChance
        stats = stats.copy(playerThrown = stats.playerThrown + 1)
        if (playerLands) {
            val isBig = random.nextDouble() < 0.16
            val base = if (isBig) random.nextInt(10, 17) else random.nextInt(3, 9)
            val aggression = if (round == 1) session.playerAggression else 0
            val morale = if (round == 1) session.moraleBoost else 0
            val raw = base + strategy.powerMod / 2 + session.rallyBoost +
                aggression + morale
            val damage = (raw * styleDamageMult(playerStyle) *
                difficultyPlayerDamage(difficulty) *
                powerDamageFactor(playerAttrs.power)).roundToInt()
                .coerceAtLeast(1)
            val chinFactor = (1.0 - oppAttrs.chin / 220.0).coerceIn(0.55, 1.0)
            // Durability absorbs punishment: Chin and Durability
            // together never cut damage below half (see durabilityFactor).
            val defenceFactor = (chinFactor *
                durabilityFactor(oppAttrs.durability)).coerceIn(0.50, 1.0)
            var dealt = (damage * defenceFactor).roundToInt().coerceAtLeast(1)
            // The man controlling the clinch takes less damage.
            if (clinchController < 0) {
                dealt = (dealt * CLINCH_DAMAGE_MULT).roundToInt().coerceAtLeast(1)
            }
            // A cut eye bleeds: every clean shot hurts more while it is open.
            if (oppCut) {
                dealt = (dealt * CUT_DAMAGE_MULT).roundToInt().coerceAtLeast(1)
            }
            val oppHealthBefore = oppHealth
            oppHealth -= dealt
            playerDamage += dealt
            stats = stats.copy(
                playerLanded = stats.playerLanded + 1,
                playerPower = stats.playerPower + if (isBig) 1 else 0,
                playerJabs = stats.playerJabs + if (!isBig) 1 else 0
            )
            val (template, action) = if (isBig) {
                PLAYER_BIG_LINES.random(random)
            } else {
                PLAYER_LAND_LINES.random(random)
            }
            lines += CommentaryLine(
                time = time,
                text = template.replace("{opp}", session.opponent.name),
                goodForPlayer = true,
                big = isBig,
                action = action
            )
            if (isBig && dealt >= 12 && bestPunch.isBlank()) {
                bestPunch = "Round $round: a crushing right hand that had " +
                    "${session.opponent.name} wobbling."
            }
            // v2 hurt escalation: crossing 50, then 30, once per fight.
            if (!oppHurt50Shown && oppHealthBefore >= 50 && oppHealth < 50) {
                oppHurt50Shown = true
                lines += CommentaryLine(
                    time = time,
                    text = "${session.opponent.name} is wobbling — " +
                        "that shot took something out of him!",
                    goodForPlayer = true,
                    big = false,
                    action = FightAction.HURT
                )
            }
            if (!oppHurt30Shown && oppHealthBefore >= 30 && oppHealth < 30) {
                oppHurt30Shown = true
                lines += CommentaryLine(
                    time = time,
                    text = "${session.opponent.name} is in real trouble now — " +
                        "he is barely staying up!",
                    goodForPlayer = true,
                    big = true,
                    action = FightAction.HURT
                )
            }
            // v2 corner shout: a big punch on a hurt man brings his
            // corner to its feet.
            if (isBig && oppHealth < HURT_CORNER_HEALTH &&
                random.nextDouble() < CORNER_SHOUT_CHANCE
            ) {
                lines += CommentaryLine(
                    time = time,
                    text = "His corner is yelling at him to tie you up " +
                        "and survive!",
                    goodForPlayer = true,
                    big = false,
                    action = FightAction.FLAVOUR
                )
            }
            // v2 crowd roar on a big punch.
            if (isBig && random.nextDouble() < CROWD_ROAR_CHANCE) {
                lines += CommentaryLine(
                    time = time,
                    text = CROWD_LINES.random(random)
                        .replace("{opp}", session.opponent.name),
                    goodForPlayer = null,
                    big = false,
                    action = FightAction.FLAVOUR
                )
            }
            // v2 knockdown: a per-punch roll, not a health gate. Counters
            // do not roll (the headless mirror rolls only on exchanges).
            val kdChance = knockdownChance(
                isBig, punchMult(action), playerAttrs.power,
                playerAttrs.killerInstinct, oppAttrs.chin, oppHealth,
                opponentTraitMult(oppAttrs.chin)
            )
            if (random.nextDouble() < kdChance) {
                oppHealth -= KNOCKDOWN_FALL_DAMAGE
                // v2 scoring fix: the fall is damage the player dealt
                // — it counts in the round's damage tally, so a round
                // with a knockdown can never be scored the other way
                // on "punch damage" alone.
                playerDamage += KNOCKDOWN_FALL_DAMAGE
                oppKnockdowns += 1
                stats = stats.copy(oppKnockdowns = stats.oppKnockdowns + 1)
                lines += CommentaryLine(
                    time = time,
                    text = "Down he goes! ${session.opponent.name} " +
                        "hits the canvas!",
                    goodForPlayer = true,
                    big = true,
                    action = FightAction.KNOCKDOWN
                )
                when (val count = runRefereeCount(
                    lines, time, victimIsPlayer = false,
                    victimAttrs = oppAttrs, healthAfterFall = oppHealth,
                    extraKdsThisRound = oppKnockdowns - 1, random = random
                )) {
                    is CountOutcome.Beat -> {
                        lastRiseAt = count.riseAt
                        val oppHealthBeforeRise = oppHealth
                        oppHealth = (oppHealth - KNOCKDOWN_RISE_DAMAGE)
                            .coerceAtLeast(1)
                        playerDamage += oppHealthBeforeRise - oppHealth
                        oppStamina = (oppStamina - KNOCKDOWN_RISE_STAMINA_COST)
                            .coerceAtLeast(5)
                        if (oppKnockdowns >= KNOCKDOWNS_FOR_TKO) {
                            ended = true
                            endReason = "tko"
                            lines += CommentaryLine(
                                time = time,
                                text = "Three knockdowns in the round — " +
                                    "the referee waves it off!",
                                goodForPlayer = true,
                                big = true,
                                action = FightAction.TKO
                            )
                        } else if (oppHealth < CORNER_STOP_HEALTH) {
                            // He beat the count but he is badly hurt:
                            // the corner decides, never silently.
                            if (random.nextDouble() < CORNER_STOP_CHANCE) {
                                oppStopped = true
                                ended = true
                                endReason = "tko"
                                lines += CommentaryLine(
                                    time = time,
                                    text = "His corner throws in the towel!",
                                    goodForPlayer = true,
                                    big = true,
                                    action = FightAction.TKO
                                )
                            } else {
                                lines += CommentaryLine(
                                    time = time,
                                    text = "His corner lets him go on — " +
                                        "but the doctor is watching closely.",
                                    goodForPlayer = false,
                                    big = false,
                                    action = FightAction.FLAVOUR
                                )
                            }
                        }
                        if (!ended &&
                            random.nextDouble() < CROWD_ROAR_CHANCE
                        ) {
                            lines += CommentaryLine(
                                time = time,
                                text = CROWD_LINES.random(random)
                                    .replace("{opp}", session.opponent.name),
                                goodForPlayer = null,
                                big = false,
                                action = FightAction.FLAVOUR
                            )
                        }
                    }
                    CountOutcome.CountedOut -> {
                        countOut = true
                        ended = true
                        endReason = "knockout"
                    }
                }
            }
            if (!ended) {
                // v2: a big punch on a worn-down man can open a cut.
                if (isBig && !oppCut && oppHealth < CUT_HEALTH_GATE &&
                    random.nextDouble() < CUT_CHANCE
                ) {
                    oppCut = true
                    lines += CommentaryLine(
                        time = time,
                        text = "A cut has opened over " +
                            "${session.opponent.name}'s eye — he is bleeding!",
                        goodForPlayer = true,
                        big = true,
                        action = FightAction.CUT
                    )
                }
                // v2: a big punch on a hurt man can swell the eye shut.
                if (isBig && !oppSwelling &&
                    oppHealth < SWELLING_HEALTH_GATE &&
                    random.nextDouble() < SWELLING_CHANCE
                ) {
                    oppSwelling = true
                    lines += CommentaryLine(
                        time = time,
                        text = "The swelling around " +
                            "${session.opponent.name}'s eye is closing it fast!",
                        goodForPlayer = true,
                        big = false,
                        action = FightAction.HURT
                    )
                }
                if (oppHealth <= 0) {
                    ended = true
                    endReason = "knockout"
                    lines += CommentaryLine(
                        time = time,
                        text = "${session.opponent.name} IS OUT ON HIS FEET! " +
                            "The referee could stop this at any moment!",
                        goodForPlayer = true,
                        big = true,
                        action = FightAction.KNOCKOUT
                    )
                } else if (isBig && oppHealth <= REF_STOP_HEALTH &&
                    stats.oppKnockdowns > 0
                ) {
                    // v2 referee stoppage: floored already this fight
                    // and now he cannot defend himself any more.
                    oppStopped = true
                    ended = true
                    endReason = "tko"
                    lines += CommentaryLine(
                        time = time,
                        text = "The referee jumps between you — he has seen " +
                            "enough, and this one is over!",
                        goodForPlayer = true,
                        big = true,
                        action = FightAction.TKO
                    )
                } else if (oppCut && oppHealth < DOCTOR_STOP_HEALTH &&
                    random.nextDouble() < DOCTOR_STOP_CHANCE
                ) {
                    // The ringside doctor stops it on the cut. His corner
                    // has no Elite cutman, so the roll always applies.
                    oppStopped = true
                    ended = true
                    endReason = "tko"
                    lines += CommentaryLine(
                        time = time,
                        text = "The ringside doctor takes a long look at " +
                            "${session.opponent.name}'s cut — and waves the " +
                            "fight off!",
                        goodForPlayer = true,
                        big = true,
                        action = FightAction.TKO
                    )
                }
            }
        } else {
            val (missText, missAction) = PLAYER_MISS_LINES.random(random)
            lines += CommentaryLine(
                time = time,
                text = missText.replace("{opp}", session.opponent.name),
                goodForPlayer = null,
                big = false,
                action = missAction
            )
            // Counter-punching: a missed punch can be punished.
            // A counter-puncher's bonus applies on top of the attribute.
            if (random.nextDouble() < playerAttrs.counterpunching / 400.0 +
                styleCounterBonus(playerStyle)
            ) {
                val dealt = random.nextInt(2, 6)
                oppHealth -= dealt
                playerDamage += dealt
                stats = stats.copy(
                    playerLanded = stats.playerLanded + 1,
                    playerCounters = stats.playerCounters + 1
                )
                lines += CommentaryLine(
                    time = time,
                    text = COUNTER_LINES.random(random)
                        .replace("{opp}", session.opponent.name),
                    goodForPlayer = true,
                    big = false,
                    action = FightAction.COUNTER
                )
            }
        }

        if (ended) break

        // ---- Opponent attacks ----
        // Opponents carry no trait list, so there is no Slow Starter
        // on this side; only the opponent's own swollen eye penalises
        // his own hit chance (-0.03). Kept as a separate val, like the
        // player's, so the two penalties can never collapse into one
        // if-expression again.
        val oppSwellingPenalty =
            if (oppSwelling) SWELLING_HIT_PENALTY else 0.0
        val oppHitChance = (
            0.45 +
                (oppAttrs.accuracy + oppAttrs.speed -
                    playerAttrs.defence - playerAttrs.speed) * 0.004 +
                styleHitBonus(oppStyle) - styleEvasion(playerStyle) -
                strategy.defenceMod * 0.01 - oppSwellingPenalty
            ).coerceIn(0.15, 0.85)
        val oppLands = random.nextDouble() < oppHitChance
        stats = stats.copy(oppThrown = stats.oppThrown + 1)
        if (oppLands) {
            val isBig = random.nextDouble() < 0.14
            val base = if (isBig) random.nextInt(9, 16) else random.nextInt(3, 9)
            val aggression = if (round == 1) session.oppAggression else 0
            var damage = ((base + aggression) * styleDamageMult(oppStyle) *
                difficultyOppDamage(difficulty) *
                powerDamageFactor(oppAttrs.power))
                .roundToInt().coerceAtLeast(1)
            val chinFactor = (1.0 - playerAttrs.chin / 220.0).coerceIn(0.55, 1.0)
            // Durability absorbs punishment: Chin and Durability
            // together never cut damage below half (see durabilityFactor).
            val defenceFactor = (chinFactor *
                durabilityFactor(playerAttrs.durability)).coerceIn(0.50, 1.0)
            damage = (damage * defenceFactor).roundToInt().coerceAtLeast(1)
            // The man controlling the clinch takes less damage.
            if (clinchController > 0) {
                damage = (damage * CLINCH_DAMAGE_MULT).roundToInt().coerceAtLeast(1)
            }
            if (ironChin) damage = (damage * 0.7).roundToInt().coerceAtLeast(1)
            if (glassJaw) damage = (damage * 1.4).roundToInt()
            if (bigHeart && playerHealth < 30) {
                damage = (damage * 0.8).roundToInt().coerceAtLeast(1)
            }
            // A cut eye bleeds: every clean shot hurts more while it is open.
            if (cut) {
                damage = (damage * CUT_DAMAGE_MULT).roundToInt().coerceAtLeast(1)
            }
            val playerHealthBefore = playerHealth
            playerHealth -= damage
            oppDamage += damage
            stats = stats.copy(
                oppLanded = stats.oppLanded + 1,
                oppPower = stats.oppPower + if (isBig) 1 else 0,
                oppJabs = stats.oppJabs + if (!isBig) 1 else 0
            )
            val (oppTemplate, oppAction) = if (isBig) {
                OPP_BIG_LINES.random(random)
            } else {
                OPP_LAND_LINES.random(random)
            }
            lines += CommentaryLine(
                time = time,
                text = oppTemplate.replace("{opp}", session.opponent.name),
                goodForPlayer = false,
                big = isBig,
                action = oppAction
            )
            // v2 hurt escalation: crossing 50, then 30, once per fight.
            if (!playerHurt50Shown &&
                playerHealthBefore >= 50 && playerHealth < 50
            ) {
                playerHurt50Shown = true
                lines += CommentaryLine(
                    time = time,
                    text = "You are hurt — your legs feel heavy under you!",
                    goodForPlayer = false,
                    big = false,
                    action = FightAction.HURT
                )
            }
            if (!playerHurt30Shown &&
                playerHealthBefore >= 30 && playerHealth < 30
            ) {
                playerHurt30Shown = true
                lines += CommentaryLine(
                    time = time,
                    text = "You are in deep trouble — you have to " +
                        "survive this round!",
                    goodForPlayer = false,
                    big = true,
                    action = FightAction.HURT
                )
            }
            // v2 corner shout: a big punch on a hurt man brings his
            // corner to its feet.
            if (isBig && playerHealth < HURT_CORNER_HEALTH &&
                random.nextDouble() < CORNER_SHOUT_CHANCE
            ) {
                lines += CommentaryLine(
                    time = time,
                    text = "Your corner is shouting for you to hold on " +
                        "and clinch!",
                    goodForPlayer = false,
                    big = false,
                    action = FightAction.FLAVOUR
                )
            }
            // v2 crowd roar on a big punch.
            if (isBig && random.nextDouble() < CROWD_ROAR_CHANCE) {
                lines += CommentaryLine(
                    time = time,
                    text = CROWD_LINES.random(random)
                        .replace("{opp}", session.opponent.name),
                    goodForPlayer = null,
                    big = false,
                    action = FightAction.FLAVOUR
                )
            }
            // v2 knockdown: a per-punch roll, not a health gate. Counters
            // do not roll (the headless mirror rolls only on exchanges).
            val kdChance = knockdownChance(
                isBig, punchMult(oppAction), oppAttrs.power,
                oppAttrs.killerInstinct, playerAttrs.chin, playerHealth,
                playerTraitMult(player)
            )
            if (random.nextDouble() < kdChance) {
                playerHealth -= KNOCKDOWN_FALL_DAMAGE
                // v2 scoring fix: the fall is damage the opponent dealt.
                oppDamage += KNOCKDOWN_FALL_DAMAGE
                playerKnockdowns += 1
                stats = stats.copy(playerKnockdowns = stats.playerKnockdowns + 1)
                lines += CommentaryLine(
                    time = time,
                    text = "Down you go! You hit the canvas hard!",
                    goodForPlayer = false,
                    big = true,
                    action = FightAction.KNOCKDOWN
                )
                when (val count = runRefereeCount(
                    lines, time, victimIsPlayer = true,
                    victimAttrs = playerAttrs, healthAfterFall = playerHealth,
                    extraKdsThisRound = playerKnockdowns - 1, random = random
                )) {
                    is CountOutcome.Beat -> {
                        lastRiseAt = count.riseAt
                        val playerHealthBeforeRise = playerHealth
                        playerHealth = (playerHealth - KNOCKDOWN_RISE_DAMAGE)
                            .coerceAtLeast(1)
                        oppDamage += playerHealthBeforeRise - playerHealth
                        playerStamina =
                            (playerStamina - KNOCKDOWN_RISE_STAMINA_COST)
                                .coerceAtLeast(5)
                        if (playerKnockdowns >= KNOCKDOWNS_FOR_TKO) {
                            ended = true
                            endReason = "tko"
                            lines += CommentaryLine(
                                time = time,
                                text = "Three knockdowns in the round — " +
                                    "the referee waves it off!",
                                goodForPlayer = false,
                                big = true,
                                action = FightAction.TKO
                            )
                        } else if (playerHealth < CORNER_STOP_HEALTH) {
                            // You beat the count but you are badly hurt:
                            // the corner decides, never silently.
                            if (cutmanLevel == StaffLevel.ELITE) {
                                lines += CommentaryLine(
                                    time = time,
                                    text = "Your corner works fast — the " +
                                        "cutman steadies you and the doctor " +
                                        "waves you on.",
                                    goodForPlayer = true,
                                    big = false,
                                    action = FightAction.FLAVOUR
                                )
                            } else if (random.nextDouble() < CORNER_STOP_CHANCE) {
                                ended = true
                                endReason = "tko"
                                lines += CommentaryLine(
                                    time = time,
                                    text = "Your corner has seen enough — " +
                                        "the towel comes in!",
                                    goodForPlayer = false,
                                    big = true,
                                    action = FightAction.TKO
                                )
                            } else {
                                lines += CommentaryLine(
                                    time = time,
                                    text = "Your corner patches you up and " +
                                        "sends you back out — but the doctor " +
                                        "is watching closely.",
                                    goodForPlayer = true,
                                    big = false,
                                    action = FightAction.FLAVOUR
                                )
                            }
                        }
                        if (!ended &&
                            random.nextDouble() < CROWD_ROAR_CHANCE
                        ) {
                            lines += CommentaryLine(
                                time = time,
                                text = CROWD_LINES.random(random)
                                    .replace("{opp}", session.opponent.name),
                                goodForPlayer = null,
                                big = false,
                                action = FightAction.FLAVOUR
                            )
                        }
                    }
                    CountOutcome.CountedOut -> {
                        playerCountOut = true
                        ended = true
                        endReason = "knockout"
                    }
                }
            }
            if (!ended) {
                // v2: a big punch can open a cut over the eye — 3% now
                // (was 15%), and only on a worn-down man.
                if (isBig && !cut && playerHealth < CUT_HEALTH_GATE &&
                    random.nextDouble() < CUT_CHANCE
                ) {
                    cut = true
                    lines += CommentaryLine(
                        time = time,
                        text = "A cut has opened over your eye! The corner " +
                            "will need to work on that between rounds.",
                        goodForPlayer = false,
                        big = true,
                        action = FightAction.CUT
                    )
                }
                // v2: a big punch on a hurt man can swell the eye shut.
                if (isBig && !playerSwelling &&
                    playerHealth < SWELLING_HEALTH_GATE &&
                    random.nextDouble() < SWELLING_CHANCE
                ) {
                    playerSwelling = true
                    lines += CommentaryLine(
                        time = time,
                        text = "Your eye is swelling shut — " +
                            "the vision is going in it!",
                        goodForPlayer = false,
                        big = false,
                        action = FightAction.HURT
                    )
                }
                if (playerHealth <= 0) {
                    ended = true
                    endReason = "knockout"
                    lines += CommentaryLine(
                        time = time,
                        text = "You are OUT ON YOUR FEET! The referee steps in — " +
                            "it is all over!",
                        goodForPlayer = false,
                        big = true,
                        action = FightAction.KNOCKOUT
                    )
                } else if (cut && playerHealth < DOCTOR_STOP_HEALTH &&
                    cutmanLevel != StaffLevel.ELITE &&
                    random.nextDouble() < DOCTOR_STOP_CHANCE
                ) {
                    // The ringside doctor stops it on the cut. An Elite cutman
                    // keeps the bleeding under control, so this never happens.
                    ended = true
                    endReason = "tko"
                    lines += CommentaryLine(
                        time = time,
                        text = "The ringside doctor has seen enough of that cut — " +
                            "the fight is stopped!",
                        goodForPlayer = false,
                        big = true,
                        action = FightAction.TKO
                    )
                }
            }
        } else {
            val (oppMissText, oppMissAction) = MISS_LINES.random(random)
            lines += CommentaryLine(
                time = time,
                text = oppMissText.replace("{opp}", session.opponent.name),
                goodForPlayer = true,
                big = false,
                action = oppMissAction
            )
            // Counter-punching works both ways: a missed punch can be
            // punished by the opponent too, and a counter-puncher's
            // bonus applies on top of the attribute.
            if (random.nextDouble() < oppAttrs.counterpunching / 400.0 +
                styleCounterBonus(oppStyle)
            ) {
                val dealt = random.nextInt(2, 6)
                playerHealth -= dealt
                oppDamage += dealt
                stats = stats.copy(
                    oppLanded = stats.oppLanded + 1,
                    oppCounters = stats.oppCounters + 1
                )
                lines += CommentaryLine(
                    time = time,
                    text = OPP_COUNTER_LINES.random(random)
                        .replace("{opp}", session.opponent.name),
                    goodForPlayer = false,
                    big = false,
                    action = FightAction.COUNTER
                )
            }
        }

        // Flavour between the blows.
        if (!ended && random.nextDouble() < 0.18) {
            lines += CommentaryLine(
                time = time,
                text = FLAVOUR_LINES.random(random)
                    .replace("{opp}", session.opponent.name),
                goodForPlayer = null,
                big = false,
                action = FightAction.FLAVOUR
            )
        }

        // Stamina drains every exchange; aggressive strategies cost more.
        playerStamina = (playerStamina - strategy.staminaCost / EXCHANGES_PER_ROUND)
            .coerceAtLeast(5)
        oppStamina = (oppStamina - 1).coerceAtLeast(5)
        if (strategy == FightStrategy.BODY_ATTACK) {
            oppStamina = (oppStamina - 1).coerceAtLeast(5)
        }
    }

    // ---- Round scoring (three judges) — v2 scoring fix ----
    // The decision must follow the fight that actually happened.
    // A knockdown ALWAYS costs the round: the man who scored more
    // knockdowns wins it, 10-8 for one, 10-7 for two or more — even
    // if he was behind on punch damage before the fall. Fall and
    // rise damage already count in the round's damage tally (added
    // at the knockdown sites above), so the canvas is in the
    // numbers. A hurt or gassed man cannot win an otherwise even
    // round. Only a genuinely even round — no knockdown, damage
    // within 2, neither man hurt or gassed — goes to the judges'
    // lean, one judge at a time. A decided round is scored the
    // same by every judge; judges only ever split on even rounds.
    val knockdownEdge = oppKnockdowns - playerKnockdowns
    val playerHurt = playerHealth < 30
    val oppHurt = oppHealth < 30
    val playerGassed = playerStamina <= 20
    val oppGassed = oppStamina <= 20
    // The round's true winner: 1 = player, -1 = opponent, 0 = even.
    // A knockdown decides it first; then a clear damage edge; then
    // hurt or gassed (a hurt man cannot win a close round); then ANY
    // damage edge at all — the man who landed more wins the round,
    // even by a point. Only an exactly tied round, with neither man
    // hurt or gassed, goes to the judges' lean.
    val roundWinner: Int = when {
        knockdownEdge > 0 -> 1
        knockdownEdge < 0 -> -1
        playerDamage > oppDamage + 2 -> 1
        oppDamage > playerDamage + 2 -> -1
        oppHurt && !playerHurt -> 1
        playerHurt && !oppHurt -> -1
        oppGassed && !playerGassed -> 1
        playerGassed && !oppGassed -> -1
        playerDamage > oppDamage -> 1
        oppDamage > playerDamage -> -1
        else -> 0
    }
    val newJudgePlayer = session.judgePlayer.toMutableList()
    val newJudgeOpp = session.judgeOpp.toMutableList()
    val newJudgePlayerRounds =
        session.judgePlayerRounds.map { it.toMutableList() }.toMutableList()
    val newJudgeOppRounds =
        session.judgeOppRounds.map { it.toMutableList() }.toMutableList()
    while (newJudgePlayerRounds.size < 3) newJudgePlayerRounds.add(mutableListOf())
    while (newJudgeOppRounds.size < 3) newJudgeOppRounds.add(mutableListOf())
    var playerRoundsWon = session.playerRoundsWon
    var oppRoundsWon = session.oppRoundsWon
    var playerRoundCards = 0
    var oppRoundCards = 0
    for (judge in 0..2) {
        val (pScore, oScore) = if (roundWinner != 0) {
            val kd = kotlin.math.abs(knockdownEdge)
            when {
                roundWinner > 0 && kd == 1 -> 10 to 8
                roundWinner > 0 && kd >= 2 -> 10 to 7
                roundWinner > 0 -> 10 to 9
                roundWinner < 0 && kd == 1 -> 8 to 10
                roundWinner < 0 && kd >= 2 -> 7 to 10
                else -> 9 to 10
            }
        } else {
            // Genuinely even: each judge leans by their own bias,
            // blended with the difficulty's home bias.
            val judgeLean = session.judges.getOrNull(judge)?.lean ?: 0.5
            val leanProb = ((judgeLean + homeBias(difficulty)) / 2.0)
                .coerceIn(0.1, 0.9)
            if (random.nextDouble() < leanProb) 10 to 9 else 9 to 10
        }
        newJudgePlayer[judge] = newJudgePlayer[judge] + pScore
        newJudgeOpp[judge] = newJudgeOpp[judge] + oScore
        newJudgePlayerRounds[judge].add(pScore)
        newJudgeOppRounds[judge].add(oScore)
        if (pScore > oScore) playerRoundCards += 1 else oppRoundCards += 1
    }
    // Rounds won follow the cards: whoever took 2 of the 3 judges'
    // cards took the round. A 10-10 round never happens here (even
    // rounds are always split 10-9), so every round has a winner.
    if (playerRoundCards >= 2) playerRoundsWon += 1
    if (oppRoundCards >= 2) oppRoundsWon += 1

    // ---- Recovery between rounds ----
    // v2: no recovery when the fight is over. A stopped man does not
    // heal between rounds — and playRound decides the winner from the
    // round result's health, so a health KO must still read <= 0
    // here (before this guard, +recovery could lift a KO'd man above
    // 0 and the stoppage would be mis-decided as a loss).
    if (!ended) {
        val staminaRegen = 8 + playerAttrs.recovery / 6
        val healthRegen = playerAttrs.recovery / 8
        playerStamina = (playerStamina + staminaRegen).coerceAtMost(100)
        oppStamina = (oppStamina + 8 + oppAttrs.recovery / 6).coerceAtMost(100)
        playerHealth = (playerHealth + healthRegen).coerceAtMost(100)
        oppHealth = (oppHealth + oppAttrs.recovery / 8).coerceAtMost(100)
    }

    // v2: the bell ends the round. It is the last line, and it rings
    // (sound + text) when revealed, like the opening bell.
    if (!ended) {
        lines += CommentaryLine(
            time = "0:00",
            text = if (round < session.totalRounds) {
                "The bell ends round $round — back to the corners!"
            } else {
                "The final bell! The fight goes to the judges!"
            },
            goodForPlayer = null,
            big = false,
            action = FightAction.BELL
        )
    }

    val updated = session.copy(
        currentRound = round,
        playerHealth = playerHealth.coerceIn(0, 100),
        oppHealth = oppHealth.coerceIn(0, 100),
        playerStamina = playerStamina.coerceIn(0, 100),
        oppStamina = oppStamina.coerceIn(0, 100),
        currentRoundLines = lines,
        currentStrategy = strategy,
        rallyBoost = 0,
        playerRoundsWon = playerRoundsWon,
        oppRoundsWon = oppRoundsWon,
        judgePlayer = newJudgePlayer,
        judgeOpp = newJudgeOpp,
        judgePlayerRounds = newJudgePlayerRounds.map { it.toList() },
        judgeOppRounds = newJudgeOppRounds.map { it.toList() },
        stats = stats,
        bestPunch = bestPunch,
        cut = cut,
        oppCut = oppCut,
        playerSwelling = playerSwelling,
        oppSwelling = oppSwelling,
        lastRiseAt = lastRiseAt,
        countOut = countOut,
        playerCountOut = playerCountOut,
        oppStopped = oppStopped,
        playerHurt50Shown = playerHurt50Shown,
        playerHurt30Shown = playerHurt30Shown,
        oppHurt50Shown = oppHurt50Shown,
        oppHurt30Shown = oppHurt30Shown
    )

    val result = RoundResult(
        round = round,
        lines = lines,
        playerHealth = updated.playerHealth,
        oppHealth = updated.oppHealth,
        playerStamina = updated.playerStamina,
        oppStamina = updated.oppStamina,
        playerScore = if (roundWinner > 0) 10 else if (roundWinner < 0) 9 else 10,
        oppScore = if (roundWinner < 0) 10 else if (roundWinner > 0) 9 else 10,
        playerKnockdowns = playerKnockdowns,
        oppKnockdowns = oppKnockdowns,
        ended = ended,
        endReason = endReason
    )
    return updated to result
}

/**
 * Decides a fight that went the distance. Returns the outcome; on Hard a
 * clear player win can rarely be robbed (telegraphed on the weigh-in screen).
 *
 * Milestone 5: three named judges score the fight, each with their own
 * lean. A judge who leans the home fighter scores close rounds your way;
 * a strict judge does not.
 */
fun decideFight(
    session: FightSession,
    difficulty: Difficulty,
    random: Random
): FightOutcome {
    val judgeWins = session.judgePlayer.indices.map { i ->
        when {
            session.judgePlayer[i] > session.judgeOpp[i] -> 1
            session.judgePlayer[i] < session.judgeOpp[i] -> -1
            else -> 0
        }
    }
    val playerJudges = judgeWins.count { it > 0 }
    val oppJudges = judgeWins.count { it < 0 }
    val scorecardTexts = session.judgePlayer.indices.map { i ->
        "${session.judgePlayer[i]}-${session.judgeOpp[i]}"
    }
    var playerWon = playerJudges > oppJudges
    var method = when {
        playerJudges == 3 || oppJudges == 3 -> FightMethod.UD
        playerJudges == 2 && oppJudges == 1 ||
            oppJudges == 2 && playerJudges == 1 -> FightMethod.SD
        playerJudges > oppJudges || oppJudges > playerJudges -> FightMethod.MD
        else -> FightMethod.DRAW
    }
    var draw = method == FightMethod.DRAW
    var controversial = false
    // v2 scoring fix: a robbery is rare (3%), on any difficulty, and
    // ONLY in a genuinely close fight — rounds within one of each
    // other. A fighter who was nearly destroyed cannot win on
    // points, and a clear win is never stolen. When one happens the
    // game says so everywhere (result screen, press, fans) and the
    // player gets a rematch path.
    val roundsClose = kotlin.math.abs(
        session.playerRoundsWon - session.oppRoundsWon
    ) <= 1
    if (playerWon && !draw && roundsClose &&
        random.nextDouble() < ROBBERY_CHANCE
    ) {
        playerWon = false
        method = FightMethod.SD
        controversial = true
    }
    if (draw) playerWon = false
    // The three judges for this fight were picked at the weigh-in.
    val judges = session.judges.ifEmpty { JUDGE_POOL.take(3) }
    return buildOutcome(
        session, playerWon, draw, method, scorecardTexts, controversial,
        judgeNames = judges.map { it.name },
        judgeScores = scorecardTexts
    )
}

/** Builds the outcome for a stoppage inside the distance. */
fun stoppageOutcome(
    session: FightSession,
    playerWon: Boolean,
    endReason: String?
): FightOutcome {
    val method = if (endReason == "tko") FightMethod.TKO else FightMethod.KO
    return buildOutcome(
        session, playerWon, false, method,
        session.judgePlayer.indices.map { i ->
            "${session.judgePlayer[i]}-${session.judgeOpp[i]}"
        },
        false
    )
}

private fun buildOutcome(
    session: FightSession,
    playerWon: Boolean,
    draw: Boolean,
    method: FightMethod,
    scorecardTexts: List<String>,
    controversial: Boolean,
    judgeNames: List<String> = emptyList(),
    judgeScores: List<String> = emptyList()
): FightOutcome {
    val koBonus = if (method == FightMethod.KO || method == FightMethod.TKO) 60 else 0
    val followersChange = when {
        draw -> 10
        // Robbed: the fans are furious at the judges, not at him —
        // they rally behind him instead of walking away.
        controversial && !playerWon -> 40
        playerWon -> 80 + session.stats.oppKnockdowns * 40 + koBonus
        else -> -30
    }
    return FightOutcome(
        playerWon = playerWon,
        draw = draw,
        method = method,
        endRound = session.currentRound,
        totalRounds = session.totalRounds,
        scorecardTexts = scorecardTexts,
        controversial = controversial,
        stats = session.stats,
        bestPunch = session.bestPunch.ifBlank {
            "Round 1: a stiff jab that set the tone for the night."
        },
        playerPurse = session.playerPurse,
        oppPurse = session.oppPurse,
        oldRank = 0,
        newRank = 0,
        followersChange = followersChange,
        judgeNames = judgeNames,
        judgeScores = judgeScores,
        // v2 scoring fix: every judge's card round by round.
        scorecards = session.judgePlayerRounds.indices.map { i ->
            JudgeCard(
                judgeName = session.judges.getOrNull(i)?.name
                    ?: judgeNames.getOrNull(i)
                    ?: "Judge ${i + 1}",
                playerScores = session.judgePlayerRounds.getOrNull(i)
                    ?: emptyList(),
                oppScores = session.judgeOppRounds.getOrNull(i)
                    ?: emptyList()
            )
        },
        // v2: the fight's real story, for the result screen and news.
        playerKnockdowns = session.stats.playerKnockdowns,
        oppKnockdowns = session.stats.oppKnockdowns,
        playerCut = session.cut,
        oppCut = session.oppCut,
        playerSwelling = session.playerSwelling,
        oppSwelling = session.oppSwelling,
        countOut = session.countOut,
        playerCountOut = session.playerCountOut,
        oppStopped = session.oppStopped,
        lastRiseAt = session.lastRiseAt
    )
}

/** Rank movement after a fight: beating better fighters climbs faster. */
fun rankAfterFight(oldRank: Int, oppRank: Int, won: Boolean, draw: Boolean): Int {
    if (draw) return oldRank
    return if (won) {
        val jump = if (oppRank < oldRank) (oldRank - oppRank) / 5 + 8 else 5
        (oldRank - jump).coerceAtLeast(1)
    } else {
        (oldRank + 8).coerceAtMost(500)
    }
}

fun staminaLabel(stamina: Int): String = when {
    stamina >= 85 -> "FRESH"
    stamina >= 65 -> "STEADY"
    stamina >= 40 -> "TIRED"
    stamina >= 20 -> "GASSED"
    else -> "RUNNING ON EMPTY"
}
