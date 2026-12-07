package com.titlechase.boxinglegacy.sim

import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.CommentaryLine
import com.titlechase.boxinglegacy.model.CompuboxStats
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.JUDGE_POOL
import com.titlechase.boxinglegacy.model.Judge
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

/** Robbery chance on Hard only, and only when the player clearly won. */
private const val HARD_ROBBERY_CHANCE = 0.08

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
        judges = judges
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

private val PLAYER_LAND_LINES = listOf(
    "You land a sharp jab",
    "You snap {opp}'s head back with a right hand",
    "You catch {opp} with a clean left hook",
    "You drive a combination into {opp}",
    "You find the range with a stiff jab",
    "You rip a hook to {opp}'s body",
    "You land a DEVASTATING lead left hook",
    "You smash a right cross through {opp}'s guard"
)

private val PLAYER_BIG_LINES = listOf(
    "You land a DEVASTATING lead left hook — and you can see the shock on {opp}'s face!",
    "{opp} IS WOBBLING with over two minutes left! — he felt that one!",
    "You land a CRUSHING right hand — {opp} is hurt BAD!",
    "A thunderous uppercut from you — {opp} is on unsteady legs!"
)

private val OPP_LAND_LINES = listOf(
    "{opp} lands a jab",
    "{opp} catches you with a right hand",
    "{opp} snaps your head back with a left hook",
    "{opp} drives a combination into you",
    "{opp} lands a body shot",
    "{opp} lands a devastating right hand — puts you on your heels!"
)

private val OPP_BIG_LINES = listOf(
    "{opp} lands a DEVASTATING right hand — you are rocked!",
    "You are HURT! {opp} smells blood and pours it on!",
    "{opp} detonates a huge uppercut — your legs wobble!"
)

private val MISS_LINES = listOf(
    "Smart defence from you — {opp}'s educated jab goes nowhere!",
    "{opp} swings and misses — you slip it cleanly!",
    "You make {opp} miss with the jab",
    "{opp} can't find you — you slide out of range"
)

private val PLAYER_MISS_LINES = listOf(
    "You swing and miss — {opp} is gone before it lands",
    "{opp} slips your jab",
    "Your hook whistles past {opp}'s chin"
)

private val FLAVOUR_LINES = listOf(
    "The crowd is going ABSOLUTELY WILD!",
    "{opp}'s trainer is going BALLISTIC in the corner!",
    "The referee is watching this VERY closely!",
    "The crowd roars with every exchange!",
    "Your corner is screaming for the jab!"
)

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
    lines += CommentaryLine(
        time = "3:00",
        text = "Round $round — the bell rings!",
        goodForPlayer = null,
        big = false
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
            big = false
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
        val playerHitChance = (
            0.45 +
                (playerAttrs.accuracy + playerAttrs.speed -
                    oppAttrs.defence - oppAttrs.speed) * 0.004 +
                styleHitBonus(playerStyle) - styleEvasion(oppStyle) +
                strategy.accuracyMod * 0.01 -
                if (slowStart) 0.05 else 0.0
            ).coerceIn(0.15, 0.85)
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
                difficultyPlayerDamage(difficulty)).roundToInt()
                .coerceAtLeast(1)
            val chinFactor = (1.0 - oppAttrs.chin / 220.0).coerceIn(0.55, 1.0)
            val dealt = (damage * chinFactor).roundToInt().coerceAtLeast(1)
            oppHealth -= dealt
            playerDamage += dealt
            stats = stats.copy(
                playerLanded = stats.playerLanded + 1,
                playerPower = stats.playerPower + if (isBig) 1 else 0,
                playerJabs = stats.playerJabs + if (!isBig) 1 else 0
            )
            val template = if (isBig) {
                PLAYER_BIG_LINES.random(random)
            } else {
                PLAYER_LAND_LINES.random(random)
            }
            lines += CommentaryLine(
                time = time,
                text = template.replace("{opp}", session.opponent.name),
                goodForPlayer = true,
                big = isBig
            )
            if (isBig && dealt >= 12 && bestPunch.isBlank()) {
                bestPunch = "Round $round: a crushing right hand that had " +
                    "${session.opponent.name} wobbling."
            }
            if (isBig && oppHealth <= 35 && oppHealth > 0) {
                oppHealth -= 12
                oppKnockdowns += 1
                stats = stats.copy(oppKnockdowns = stats.oppKnockdowns + 1)
                lines += CommentaryLine(
                    time = time,
                    text = "${session.opponent.name} IS DOWN! The referee starts the count!",
                    goodForPlayer = true,
                    big = true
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
                    big = true
                )
            } else if (oppKnockdowns >= KNOCKDOWNS_FOR_TKO) {
                ended = true
                endReason = "tko"
                lines += CommentaryLine(
                    time = time,
                    text = "Three knockdowns in the round — the referee waves it off!",
                    goodForPlayer = true,
                    big = true
                )
            }
        } else {
            lines += CommentaryLine(
                time = time,
                text = PLAYER_MISS_LINES.random(random)
                    .replace("{opp}", session.opponent.name),
                goodForPlayer = null,
                big = false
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
                    big = false
                )
            }
        }

        if (ended) break

        // ---- Opponent attacks ----
        val oppHitChance = (
            0.45 +
                (oppAttrs.accuracy + oppAttrs.speed -
                    playerAttrs.defence - playerAttrs.speed) * 0.004 +
                styleHitBonus(oppStyle) - styleEvasion(playerStyle) -
                strategy.defenceMod * 0.01
            ).coerceIn(0.15, 0.85)
        val oppLands = random.nextDouble() < oppHitChance
        stats = stats.copy(oppThrown = stats.oppThrown + 1)
        if (oppLands) {
            val isBig = random.nextDouble() < 0.14
            val base = if (isBig) random.nextInt(9, 16) else random.nextInt(3, 9)
            val aggression = if (round == 1) session.oppAggression else 0
            var damage = ((base + aggression) * styleDamageMult(oppStyle) *
                difficultyOppDamage(difficulty))
                .roundToInt().coerceAtLeast(1)
            val chinFactor = (1.0 - playerAttrs.chin / 220.0).coerceIn(0.55, 1.0)
            damage = (damage * chinFactor).roundToInt().coerceAtLeast(1)
            if (ironChin) damage = (damage * 0.7).roundToInt().coerceAtLeast(1)
            if (glassJaw) damage = (damage * 1.4).roundToInt()
            if (bigHeart && playerHealth < 30) {
                damage = (damage * 0.8).roundToInt().coerceAtLeast(1)
            }
            // A cut eye bleeds: every clean shot hurts more while it is open.
            if (cut) damage = (damage * 1.1).roundToInt().coerceAtLeast(1)
            playerHealth -= damage
            oppDamage += damage
            stats = stats.copy(
                oppLanded = stats.oppLanded + 1,
                oppPower = stats.oppPower + if (isBig) 1 else 0,
                oppJabs = stats.oppJabs + if (!isBig) 1 else 0
            )
            val template = if (isBig) {
                OPP_BIG_LINES.random(random)
            } else {
                OPP_LAND_LINES.random(random)
            }
            lines += CommentaryLine(
                time = time,
                text = template.replace("{opp}", session.opponent.name),
                goodForPlayer = false,
                big = isBig
            )
            // A big punch can open a cut over the eye.
            if (isBig && !cut && random.nextDouble() < 0.15) {
                cut = true
                lines += CommentaryLine(
                    time = time,
                    text = "A cut has opened over your eye! The corner " +
                        "will need to work on that between rounds.",
                    goodForPlayer = false,
                    big = true
                )
            }
            if (isBig && playerHealth <= 35 && playerHealth > 0) {
                playerHealth -= 12
                playerKnockdowns += 1
                stats = stats.copy(playerKnockdowns = stats.playerKnockdowns + 1)
                lines += CommentaryLine(
                    time = time,
                    text = "You are DOWN! The referee starts the count — " +
                        "you beat it, but you are hurt!",
                    goodForPlayer = false,
                    big = true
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
                    big = true
                )
            } else if (playerKnockdowns >= KNOCKDOWNS_FOR_TKO) {
                ended = true
                endReason = "tko"
                lines += CommentaryLine(
                    time = time,
                    text = "Three knockdowns in the round — the referee waves it off!",
                    goodForPlayer = false,
                    big = true
                )
            } else if (cut && playerHealth < 30 && playerHealth > 0 &&
                cutmanLevel != StaffLevel.ELITE && random.nextDouble() < 0.25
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
                    big = true
                )
            }
        } else {
            lines += CommentaryLine(
                time = time,
                text = MISS_LINES.random(random)
                    .replace("{opp}", session.opponent.name),
                goodForPlayer = true,
                big = false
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
                    big = false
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
                big = false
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

    // ---- Round scoring (three judges) ----
    val roundWinner: Int = when {
        playerDamage > oppDamage + 2 -> 1
        oppDamage > playerDamage + 2 -> -1
        else -> 0
    }
    val knockdownEdge = oppKnockdowns - playerKnockdowns
    val newJudgePlayer = session.judgePlayer.toMutableList()
    val newJudgeOpp = session.judgeOpp.toMutableList()
    var playerRoundsWon = session.playerRoundsWon
    var oppRoundsWon = session.oppRoundsWon
    for (judge in 0..2) {
        // Milestone 5: each judge leans by their own bias, blended with
        // the difficulty's home bias. A strict judge scores close rounds
        // the other way.
        val judgeLean = session.judges.getOrNull(judge)?.lean ?: 0.5
        val leanProb = ((judgeLean + homeBias(difficulty)) / 2.0)
            .coerceIn(0.1, 0.9)
        val lean = if (roundWinner == 0) {
            if (random.nextDouble() < leanProb) 1 else -1
        } else {
            roundWinner
        }
        val (pScore, oScore) = when {
            lean > 0 && knockdownEdge > 0 -> 10 to 8
            lean > 0 -> 10 to 9
            lean < 0 && knockdownEdge < 0 -> 8 to 10
            lean < 0 -> 9 to 10
            else -> 10 to 10
        }
        newJudgePlayer[judge] = newJudgePlayer[judge] + pScore
        newJudgeOpp[judge] = newJudgeOpp[judge] + oScore
    }
    if (roundWinner > 0) playerRoundsWon += 1
    if (roundWinner < 0) oppRoundsWon += 1

    // ---- Recovery between rounds ----
    val staminaRegen = 8 + playerAttrs.recovery / 6
    val healthRegen = playerAttrs.recovery / 8
    playerStamina = (playerStamina + staminaRegen).coerceAtMost(100)
    oppStamina = (oppStamina + 8 + oppAttrs.recovery / 6).coerceAtMost(100)
    playerHealth = (playerHealth + healthRegen).coerceAtMost(100)
    oppHealth = (oppHealth + oppAttrs.recovery / 8).coerceAtMost(100)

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
        stats = stats,
        bestPunch = bestPunch,
        cut = cut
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
    if (difficulty == Difficulty.HARD && playerWon &&
        session.playerRoundsWon - session.oppRoundsWon >= 2 &&
        random.nextDouble() < HARD_ROBBERY_CHANCE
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
            "Round 1: a sharp jab that set the tone for the night."
        },
        playerPurse = session.playerPurse,
        oppPurse = session.oppPurse,
        oldRank = 0,
        newRank = 0,
        followersChange = followersChange,
        judgeNames = judgeNames,
        judgeScores = judgeScores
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
