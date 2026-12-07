package com.titlechase.boxinglegacy.model

enum class AttributeKey(val displayName: String) {
    POWER("Power"),
    KILLER_INSTINCT("Killer Instinct"),
    SPEED("Speed"),
    ACCURACY("Accuracy"),
    COUNTERPUNCHING("Counterpunching"),
    STAMINA("Stamina"),
    DEFENCE("Defence"),
    CHIN("Chin"),
    DURABILITY("Durability"),
    RECOVERY("Recovery"),
    HEART("Heart"),
    CLINCH("Clinch")
}

data class Attributes(
    val power: Int,
    val killerInstinct: Int,
    val speed: Int,
    val accuracy: Int,
    val counterpunching: Int,
    val stamina: Int,
    val defence: Int,
    val chin: Int,
    val durability: Int,
    val recovery: Int,
    val heart: Int,
    val clinch: Int
) {
    fun value(key: AttributeKey): Int = when (key) {
        AttributeKey.POWER -> power
        AttributeKey.KILLER_INSTINCT -> killerInstinct
        AttributeKey.SPEED -> speed
        AttributeKey.ACCURACY -> accuracy
        AttributeKey.COUNTERPUNCHING -> counterpunching
        AttributeKey.STAMINA -> stamina
        AttributeKey.DEFENCE -> defence
        AttributeKey.CHIN -> chin
        AttributeKey.DURABILITY -> durability
        AttributeKey.RECOVERY -> recovery
        AttributeKey.HEART -> heart
        AttributeKey.CLINCH -> clinch
    }

    fun plus(bonuses: Map<AttributeKey, Int>): Attributes {
        fun adjusted(key: AttributeKey): Int =
            (value(key) + (bonuses[key] ?: 0)).coerceIn(1, 99)
        return Attributes(
            power = adjusted(AttributeKey.POWER),
            killerInstinct = adjusted(AttributeKey.KILLER_INSTINCT),
            speed = adjusted(AttributeKey.SPEED),
            accuracy = adjusted(AttributeKey.ACCURACY),
            counterpunching = adjusted(AttributeKey.COUNTERPUNCHING),
            stamina = adjusted(AttributeKey.STAMINA),
            defence = adjusted(AttributeKey.DEFENCE),
            chin = adjusted(AttributeKey.CHIN),
            durability = adjusted(AttributeKey.DURABILITY),
            recovery = adjusted(AttributeKey.RECOVERY),
            heart = adjusted(AttributeKey.HEART),
            clinch = adjusted(AttributeKey.CLINCH)
        )
    }

    fun toList(): List<Pair<AttributeKey, Int>> = listOf(
        AttributeKey.POWER to power,
        AttributeKey.KILLER_INSTINCT to killerInstinct,
        AttributeKey.SPEED to speed,
        AttributeKey.ACCURACY to accuracy,
        AttributeKey.COUNTERPUNCHING to counterpunching,
        AttributeKey.STAMINA to stamina,
        AttributeKey.DEFENCE to defence,
        AttributeKey.CHIN to chin,
        AttributeKey.DURABILITY to durability,
        AttributeKey.RECOVERY to recovery,
        AttributeKey.HEART to heart,
        AttributeKey.CLINCH to clinch
    )

    /** The fighter's single best attribute key. */
    fun highestKey(): AttributeKey =
        toList().maxByOrNull { it.second }?.first ?: AttributeKey.POWER
}

enum class Ability(
    val displayName: String,
    val description: String,
    val baseMin: Int,
    val baseMax: Int
) {
    RAW_BEGINNER(
        "Raw Beginner",
        "Just laced up. Low base stats, huge room to grow.",
        32, 45
    ),
    PROMISING(
        "Promising",
        "Shows real flashes. Solid base across the board.",
        42, 55
    ),
    GIFTED(
        "Gifted",
        "A natural. High base stats from day one.",
        52, 65
    ),
    GENERATIONAL(
        "Generational Talent",
        "Once in a generation. Elite base stats.",
        60, 72
    )
}

enum class Origin(
    val displayName: String,
    val description: String,
    val bonuses: Map<AttributeKey, Int>
) {
    STREET_KID(
        "Street Kid",
        "Learned to fight on the streets. Tough as nails.",
        mapOf(
            AttributeKey.HEART to +4,
            AttributeKey.DURABILITY to +3,
            AttributeKey.CHIN to +2,
            AttributeKey.ACCURACY to -2
        )
    ),
    OLYMPIC_HOPEFUL(
        "Olympic Hopeful",
        "Schooled in the amateurs. Fast hands, sharp eyes.",
        mapOf(
            AttributeKey.SPEED to +4,
            AttributeKey.ACCURACY to +3,
            AttributeKey.STAMINA to +2,
            AttributeKey.POWER to -2
        )
    ),
    EX_SOLDIER(
        "Ex-Soldier",
        "Discipline forged in service. Unbreakable will.",
        mapOf(
            AttributeKey.CHIN to +4,
            AttributeKey.HEART to +3,
            AttributeKey.DURABILITY to +2,
            AttributeKey.SPEED to -2
        )
    ),
    GYM_RAT(
        "Gym Rat",
        "Lives in the gym. Technique over everything.",
        mapOf(
            AttributeKey.COUNTERPUNCHING to +3,
            AttributeKey.DEFENCE to +3,
            AttributeKey.ACCURACY to +2,
            AttributeKey.KILLER_INSTINCT to -2
        )
    )
}

enum class Trait(val displayName: String, val description: String) {
    IRON_CHIN("Iron Chin", "Almost impossible to hurt."),
    GLASS_JAW("Glass Jaw", "Hurt badly when caught clean."),
    SLOW_STARTER("Slow Starter", "Needs a round to warm up."),
    BIG_HEART("Big Heart", "Never quits, digs deep when hurt."),
    FAST_HANDS("Fast Hands", "Blinding hand speed.")
}

enum class Difficulty(val displayName: String, val startingCash: Long) {
    EASY("Easy", 5000L),
    NORMAL("Normal", 2000L),
    HARD("Hard", 1000L)
}

enum class WeightDivision(val displayName: String, val limitLbs: Int) {
    HEAVYWEIGHT("Heavyweight", 999),
    CRUISERWEIGHT("Cruiserweight", 200),
    LIGHT_HEAVYWEIGHT("Light Heavyweight", 175),
    MIDDLEWEIGHT("Middleweight", 160),
    WELTERWEIGHT("Welterweight", 147),
    LIGHTWEIGHT("Lightweight", 135),
    FEATHERWEIGHT("Featherweight", 126),
    BANTAMWEIGHT("Bantamweight", 118)
}

enum class Style(val displayName: String, val description: String) {
    BOXER_PUNCHER("Boxer-Puncher", "Balanced. Boxes smart, punches hard."),
    SLUGGER("Slugger", "Walks forward and throws bombs."),
    COUNTER_PUNCHER("Counter-Puncher", "Waits, reads, punishes mistakes."),
    OUT_BOXER("Out-Boxer", "Stays long, jabs and moves.")
}

enum class Stance(val displayName: String) {
    ORTHODOX("Orthodox"),
    SOUTHPAW("Southpaw")
}

data class Record(
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val kos: Int = 0
) {
    fun display(): String = "$wins-$losses ($kos)"
}

data class Fighter(
    val name: String,
    val nickname: String,
    val country: String,
    val countryCode: String,
    val style: Style,
    val stance: Stance,
    val age: Int,
    val division: WeightDivision,
    val origin: Origin,
    val traits: List<Trait>,
    val attributes: Attributes,
    val record: Record = Record(),
    val heightCm: Int,
    val weightLbs: Int,
    val hometown: String,
    val talentLabel: String
)

data class Rivalry(
    val opponentName: String,
    val badBlood: Int,
    /** Fights fought against this rival: rematch and trilogy tracking. */
    val fights: Int = 0
)

data class CareerState(
    val fighter: Fighter,
    val difficulty: Difficulty,
    val cash: Long,
    val netWorth: Long,
    val followers: Int,
    val rank: Int,
    val condition: Int,
    val month: Int,
    val year: Int,
    val trainerName: String,
    val managerName: String,
    val rivalries: List<Rivalry> = emptyList(),
    /** Milestone 4: staff, money and health. */
    val trainer: Trainer? = null,
    val cutmanLevel: StaffLevel = StaffLevel.NONE,
    val doctorLevel: StaffLevel = StaffLevel.NONE,
    val sponsors: List<Sponsor> = emptyList(),
    val gymLevel: GymLevel = GymLevel.NONE,
    val injury: Injury? = null,
    val winStreak: Int = 0,
    val consecutiveLosses: Int = 0,
    val campDoneThisMonth: Boolean = false,
    val retired: Boolean = false,
    /** Milestone 5: competitions, promoter, stable, ring walk, legacy. */
    val competitions: CompetitionState = CompetitionState(),
    val promoter: Promoter? = null,
    val stable: List<StableFighter> = emptyList(),
    val entranceStyle: EntranceStyle = EntranceStyle.QUIET_FOCUS,
    val entranceMusic: EntranceMusic = EntranceMusic.HYPE_ANTHEM,
    val amateur: AmateurState = AmateurState(),
    val postCareer: PostCareerMode = PostCareerMode.NONE,
    val dynasty: DynastyState? = null,
    val hallOfFame: Boolean = false,
    val dynastyTrainers: List<Trainer> = emptyList()
)

fun newCareer(fighter: Fighter, difficulty: Difficulty): CareerState {
    // Every career starts in the amateur phase: the Olympic hopeful starts
    // 12-1, everyone else 0-0. The phase ends at the first pro fight.
    val amateur = if (fighter.origin == Origin.OLYMPIC_HOPEFUL) {
        AmateurState(record = Record(wins = 12, losses = 1), phaseActive = true)
    } else {
        AmateurState(record = Record(), phaseActive = true)
    }
    return CareerState(
        fighter = fighter,
        difficulty = difficulty,
        cash = difficulty.startingCash,
        netWorth = difficulty.startingCash,
        followers = 0,
        rank = 500,
        condition = 100,
        month = 1,
        year = 1960,
        trainerName = "Angelo Dundee",
        managerName = "Chris Dundee",
        trainer = TRAINER_POOL.firstOrNull { it.name == "Angelo Dundee" },
        amateur = amateur
    )
}
