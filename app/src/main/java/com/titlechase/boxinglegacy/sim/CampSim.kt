package com.titlechase.boxinglegacy.sim

import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.CampFocus
import com.titlechase.boxinglegacy.model.CampIncident
import com.titlechase.boxinglegacy.model.CampLength
import com.titlechase.boxinglegacy.model.CampResult
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.Injury
import com.titlechase.boxinglegacy.model.InjuryType
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.Trainer
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Milestone 4: runs one training camp. Gains scale with camp length, the
 * trainer's specialty adds extra to its focus, the gym adds a little to
 * everything, and a matching sparring partner (same style as the next
 * opponent) sharpens accuracy and defence. Incidents are mostly good news;
 * injuries are rare, telegraphed by length, and never happen with a
 * Legendary trainer. No punishing randomness: the worst a camp does is
 * cost a month of recovery, never a career.
 */
/**
 * v2.3: the deterministic camp gains, before the random incident,
 * the drills and the trainer-bond bonus. Base focus deltas scaled
 * by camp length, the trainer's specialty bonus, the gym bonus, and
 * the sparring-mimic bonus (+1 Accuracy, +1 Defence when the
 * sparring partner fights like the next opponent). runCamp() uses
 * this too, so a projected-gains preview built on it can never
 * drift from what the camp actually gives.
 */
fun campBaseDeltas(
    focus: CampFocus,
    length: CampLength,
    sparringStyle: Style?,
    opponentStyle: Style?,
    trainer: Trainer?,
    gymLevel: GymLevel
): Map<AttributeKey, Int> {
    val deltas = mutableMapOf<AttributeKey, Int>()
    for ((key, base) in focus.deltas) {
        var gain = (base * length.gainMult).roundToInt()
        if (trainer != null && focus.specialty == trainer.specialty) {
            gain += if (gain > 0) trainer.tier.campBonus else 0
        }
        if (gain > 0) gain += gymLevel.campBonus
        deltas[key] = gain
    }
    // Sparring partner who mimics the next opponent sharpens the tools
    // that matter for this fight.
    if (sparringStyle != null && opponentStyle != null &&
        sparringStyle == opponentStyle
    ) {
        deltas[AttributeKey.ACCURACY] =
            (deltas[AttributeKey.ACCURACY] ?: 0) + 1
        deltas[AttributeKey.DEFENCE] =
            (deltas[AttributeKey.DEFENCE] ?: 0) + 1
    }
    return deltas
}

fun runCamp(
    focus: CampFocus,
    length: CampLength,
    sparringStyle: Style?,
    opponentStyle: Style?,
    trainer: Trainer?,
    gymLevel: GymLevel,
    doctorLevel: StaffLevel,
    difficulty: Difficulty,
    random: Random
): CampResult {
    val deltas = campBaseDeltas(
        focus, length, sparringStyle, opponentStyle, trainer, gymLevel
    ).toMutableMap()

    val diary = mutableListOf<String>()
    diary += "Week 1: ${focus.displayName} begins. The work is honest."
    if (length.weeks >= 6) {
        diary += "Week 3: the legs are heavy, but the timing is coming."
    }
    if (length.weeks >= 8) {
        diary += "Week 6: championship rounds in sparring. The corner likes it."
    }
    if (trainer != null) {
        diary += "${trainer.name} (${trainer.personality.displayName}): " +
            trainer.quote
    }
    diary += "Final week: sharp, fit, and ready for fight night."

    // Incidents: mostly good news. Injury chance scales with length and
    // difficulty, and a good doctor halves it. Legendary trainers: never.
    val injuryRisk = when (difficulty) {
        Difficulty.EASY -> length.injuryChance * 0.5
        Difficulty.NORMAL -> length.injuryChance
        Difficulty.HARD -> length.injuryChance * 1.5
    } * if (doctorLevel == StaffLevel.ELITE) 0.5 else 1.0
    val roll = random.nextDouble()
    var incident = CampIncident.NONE
    var injury: Injury? = null
    var followersDelta = 0
    if (trainer?.neverInjures != true && roll < injuryRisk) {
        incident = CampIncident.INJURY
        val type = InjuryType.entries.random(random)
        injury = Injury(type = type, monthsLeft = type.baseMonths)
        diary += "Bad luck in sparring: ${type.displayName.lowercase()}. " +
            "Recovery will take ${type.baseMonths} month(s)."
    } else if (roll < injuryRisk + 0.15) {
        incident = CampIncident.GREAT_SESSION
        val topKey = focus.deltas.maxByOrNull { it.value }?.key
        if (topKey != null) {
            deltas[topKey] = (deltas[topKey] ?: 0) + 2
        }
        diary += "A great sparring session — everything clicked today."
    } else if (roll < injuryRisk + 0.25) {
        incident = CampIncident.MEDIA_VISIT
        followersDelta = 30
        diary += "A reporter dropped by camp. The photos came out well."
    }

    return CampResult(
        focus = focus,
        length = length,
        deltas = deltas,
        conditionDelta = -length.fatigue,
        diary = diary,
        incident = incident,
        injury = injury,
        followersDelta = followersDelta
    )
}

/** Applies camp stat deltas to a fighter's attributes, clamped 1..99. */
fun Attributes.applyCamp(deltas: Map<AttributeKey, Int>): Attributes =
    plus(deltas)
