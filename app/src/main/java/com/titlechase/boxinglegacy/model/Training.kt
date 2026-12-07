package com.titlechase.boxinglegacy.model

/**
 * Milestone 4: training camps, trainers, corner team, injuries.
 *
 * Camp focuses use the exact trade-offs from the design doc. Camp length
 * scales the gains but adds fatigue and injury risk. A trainer's specialty
 * adds extra to one camp type; a Legendary trainer's camps never injure.
 */

/** The six camp focuses, with their stat trade-offs from the design doc. */
enum class CampFocus(
    val displayName: String,
    val description: String,
    val deltas: Map<AttributeKey, Int>,
    /** Which trainer specialty boosts this focus. */
    val specialty: TrainerSpecialty
) {
    POWER(
        "Power Camp",
        "Heavy bag work, strength training.",
        mapOf(
            AttributeKey.POWER to 4,
            AttributeKey.KILLER_INSTINCT to 2,
            AttributeKey.DURABILITY to 1,
            AttributeKey.SPEED to -3,
            AttributeKey.STAMINA to -2
        ),
        TrainerSpecialty.POWER
    ),
    SPEED(
        "Speed Camp",
        "Pad work, footwork drills.",
        mapOf(
            AttributeKey.SPEED to 4,
            AttributeKey.ACCURACY to 3,
            AttributeKey.COUNTERPUNCHING to 1,
            AttributeKey.POWER to -2,
            AttributeKey.CHIN to -1
        ),
        TrainerSpecialty.SPEED
    ),
    DEFENCE(
        "Defence Camp",
        "Sparring focus, head movement.",
        mapOf(
            AttributeKey.DEFENCE to 4,
            AttributeKey.COUNTERPUNCHING to 3,
            AttributeKey.RECOVERY to 2,
            AttributeKey.KILLER_INSTINCT to -2,
            AttributeKey.POWER to -1
        ),
        TrainerSpecialty.DEFENCE
    ),
    CARDIO(
        "Cardio Camp",
        "Running, endurance sparring.",
        mapOf(
            AttributeKey.STAMINA to 5,
            AttributeKey.HEART to 3,
            AttributeKey.RECOVERY to 2,
            AttributeKey.POWER to -2,
            AttributeKey.SPEED to -1
        ),
        TrainerSpecialty.CONDITIONING
    ),
    TECHNICAL(
        "Technical Camp",
        "Film study, combo drilling.",
        mapOf(
            AttributeKey.ACCURACY to 3,
            AttributeKey.COUNTERPUNCHING to 3,
            AttributeKey.DEFENCE to 2,
            AttributeKey.CHIN to -2,
            AttributeKey.HEART to -1
        ),
        TrainerSpecialty.DEFENCE
    ),
    BRAWLER(
        "Brawler Camp",
        "Aggressive sparring, body work.",
        mapOf(
            AttributeKey.KILLER_INSTINCT to 3,
            AttributeKey.CHIN to 2,
            AttributeKey.HEART to 2,
            AttributeKey.DURABILITY to 2,
            AttributeKey.DEFENCE to -3,
            AttributeKey.SPEED to -2
        ),
        TrainerSpecialty.POWER
    )
}

/** Camp length: longer camps mean bigger gains, more fatigue, more risk. */
enum class CampLength(
    val displayName: String,
    val weeks: Int,
    val gainMult: Double,
    val fatigue: Int,
    val injuryChance: Double,
    val cost: Long
) {
    FOUR_WEEKS("4 weeks", 4, 1.0, 5, 0.02, 300L),
    SIX_WEEKS("6 weeks", 6, 1.5, 10, 0.05, 500L),
    EIGHT_WEEKS("8 weeks", 8, 2.0, 15, 0.10, 700L)
}

enum class CampIncident(val displayName: String) {
    NONE("Steady camp"),
    GREAT_SESSION("Great sparring session"),
    MEDIA_VISIT("Media visit"),
    INJURY("Sparring injury")
}

/** What a camp produced: stat changes, condition, diary and any incident. */
data class CampResult(
    val focus: CampFocus,
    val length: CampLength,
    val deltas: Map<AttributeKey, Int>,
    val conditionDelta: Int,
    val diary: List<String>,
    val incident: CampIncident,
    val injury: Injury?,
    val followersDelta: Int
)

/** Trainer rarity tiers. Higher tiers cost more and give bigger bonuses. */
enum class TrainerTier(
    val displayName: String,
    val monthlyFee: Long,
    val purseCutPct: Int,
    /** Extra points on the trainer's specialty camp focus. */
    val campBonus: Int
) {
    ROOKIE("Rookie", 150L, 3, 1),
    PRO("Pro", 300L, 5, 2),
    ELITE("Elite", 700L, 8, 3),
    EPIC("Epic", 1500L, 10, 4),
    LEGENDARY("Legendary", 4000L, 12, 5)
}

enum class TrainerSpecialty(val displayName: String) {
    POWER("Power"),
    DEFENCE("Defence"),
    CONDITIONING("Conditioning"),
    SPEED("Speed")
}

enum class TrainerPersonality(val displayName: String) {
    MOTIVATOR("Motivator"),
    TECHNICIAN("Technician"),
    TASKMASTER("Taskmaster"),
    CALM("Calm")
}

/** A hireable trainer. Names are real historical trainers. */
data class Trainer(
    val name: String,
    val tier: TrainerTier,
    val specialty: TrainerSpecialty,
    val personality: TrainerPersonality,
    val age: Int,
    val quote: String
) {
    val monthlyFee: Long get() = tier.monthlyFee
    val purseCutPct: Int get() = tier.purseCutPct
    /** Legendary trainers give camps a special effect: no injuries. */
    val neverInjures: Boolean get() = tier == TrainerTier.LEGENDARY
}

/** Trainers the player can hire. Legendary trainers are rare: only two exist. */
val TRAINER_POOL: List<Trainer> = listOf(
    Trainer(
        "Angelo Dundee", TrainerTier.PRO, TrainerSpecialty.CONDITIONING,
        TrainerPersonality.MOTIVATOR, 39,
        "A good start to our partnership. I like what I'm seeing — " +
            "we're going to do big things together."
    ),
    Trainer(
        "Eddie Futch", TrainerTier.ELITE, TrainerSpecialty.DEFENCE,
        TrainerPersonality.TECHNICIAN, 49,
        "Watch his feet, not his hands. The feet tell you everything."
    ),
    Trainer(
        "Emanuel Steward", TrainerTier.ELITE, TrainerSpecialty.POWER,
        TrainerPersonality.MOTIVATOR, 26,
        "You hit like a heavyweight should. Now let's make it hurt twice."
    ),
    Trainer(
        "Cus D'Amato", TrainerTier.EPIC, TrainerSpecialty.SPEED,
        TrainerPersonality.TASKMASTER, 52,
        "Fear is like fire. You control it, or it controls you."
    ),
    Trainer(
        "Freddie Roach", TrainerTier.EPIC, TrainerSpecialty.CONDITIONING,
        TrainerPersonality.TECHNICIAN, 20,
        "Conditioning wins fights in the championship rounds. Trust me."
    ),
    Trainer(
        "Ray Arcel", TrainerTier.LEGENDARY, TrainerSpecialty.DEFENCE,
        TrainerPersonality.CALM, 61,
        "Boxing is a science, son. Patience beats power every time."
    ),
    Trainer(
        "Jack Blackburn", TrainerTier.LEGENDARY, TrainerSpecialty.POWER,
        TrainerPersonality.TASKMASTER, 77,
        "I trained champions before you were born. Listen and learn."
    ),
    Trainer(
        "Whitey Bimstein", TrainerTier.PRO, TrainerSpecialty.SPEED,
        TrainerPersonality.CALM, 55,
        "Slow down. Speed comes from being relaxed, not from rushing."
    ),
    Trainer(
        "Charley Goldman", TrainerTier.ROOKIE, TrainerSpecialty.POWER,
        TrainerPersonality.MOTIVATOR, 48,
        "You have the raw stuff, kid. We build from here."
    )
)

/** Corner-team staff levels. A good cutman stops cuts ending fights. */
enum class StaffLevel(
    val displayName: String,
    val monthlyFee: Long
) {
    NONE("Not hired", 0L),
    AMATEUR("Amateur", 100L),
    PRO("Pro", 250L),
    ELITE("Elite", 600L)
}

enum class InjuryType(val displayName: String, val baseMonths: Int) {
    CUT_EYE("Cut eye", 1),
    BROKEN_HAND("Broken hand", 3),
    CONCUSSION("Concussion", 2),
    SPRAINED_WRIST("Sprained wrist", 1)
}

/** An active injury with months of recovery left. */
data class Injury(
    val type: InjuryType,
    val monthsLeft: Int
) {
    val displayName: String get() = type.displayName
}
