package com.titlechase.boxinglegacy.model

/**
 * Milestone 4: media — impromptu interviews, press conferences, fan buzz.
 *
 * Impromptu interviews are short and unexpected: one screen, two or three
 * choices, small real consequences that are shown on the choice itself.
 * Press conferences run before big fights and move a hype meter that
 * grows the purse. Fan buzz scales sponsorship money and fight offers.
 */

/** Where the reporter caught the fighter. */
enum class InterviewMoment(val displayName: String) {
    AFTER_TRAINING("After training"),
    AT_WEIGH_IN("At the weigh-in"),
    IN_THE_STREET("In the street")
}

/** One impromptu answer: its text and its visible consequences. */
data class ImpromptuChoice(
    val text: String,
    /** Consequence shown on the button, e.g. "+40 fans". */
    val consequence: String,
    val followersDelta: Int,
    val bloodDelta: Int,
    /** True when this answer risks a sponsor deal (shown in the text). */
    val sponsorRisk: Boolean,
    val heatDelta: Int
)

/** One impromptu interview: a moment, a question, two or three choices. */
data class ImpromptuScenario(
    val moment: InterviewMoment,
    val question: String,
    val choices: List<ImpromptuChoice>
)

/** Six impromptu scenarios, picked at random between months. */
val IMPROMPTU_SCENARIOS: List<ImpromptuScenario> = listOf(
    ImpromptuScenario(
        InterviewMoment.AFTER_TRAINING,
        "\"You looked sharp in there today. Is the division ready for you?\"",
        listOf(
            ImpromptuChoice(
                "\"I am ready for anyone. Line them up.\"",
                "+50 fans", 50, 0, false, 5
            ),
            ImpromptuChoice(
                "\"One fight at a time. I respect every man I face.\"",
                "+25 fans", 25, -5, false, 0
            ),
            ImpromptuChoice(
                "\"The champion is ducking me. Everybody knows it.\"",
                "+80 fans, +15 Bad Blood, sponsor risk", 80, 15, true, 10
            )
        )
    ),
    ImpromptuScenario(
        InterviewMoment.AT_WEIGH_IN,
        "\"Your opponent says you have never faced anyone like him. Your answer?\"",
        listOf(
            ImpromptuChoice(
                "\"He will find out on fight night.\"",
                "+40 fans, +10 Bad Blood", 40, 10, false, 5
            ),
            ImpromptuChoice(
                "\"He is a great fighter. May the best man win.\"",
                "+20 fans", 20, -5, false, 0
            )
        )
    ),
    ImpromptuScenario(
        InterviewMoment.IN_THE_STREET,
        "\"A fan asks for a photo and shouts: are you the next champion?\"",
        listOf(
            ImpromptuChoice(
                "\"That is the plan. Watch this space.\"",
                "+45 fans", 45, 0, false, 5
            ),
            ImpromptuChoice(
                "\"I just want to put on a great fight for the fans.\"",
                "+30 fans", 30, 0, false, 0
            )
        )
    ),
    ImpromptuScenario(
        InterviewMoment.AFTER_TRAINING,
        "\"Some say you are all hype and no substance. What do you say?\"",
        listOf(
            ImpromptuChoice(
                "\"My fists will do the talking.\"",
                "+55 fans, +10 Bad Blood", 55, 10, false, 5
            ),
            ImpromptuChoice(
                "\"Let them talk. I train, I fight, I win.\"",
                "+25 fans", 25, 0, false, 0
            ),
            ImpromptuChoice(
                "\"Those critics could not last one round with me.\"",
                "+70 fans, sponsor risk", 70, 5, true, 5
            )
        )
    ),
    ImpromptuScenario(
        InterviewMoment.IN_THE_STREET,
        "\"A young kid asks you: what does it take to be a champion?\"",
        listOf(
            ImpromptuChoice(
                "\"Hard work every single day. No shortcuts.\"",
                "+60 fans", 60, 0, false, 0
            ),
            ImpromptuChoice(
                "\"Talent helps. Heart decides it.\"",
                "+35 fans", 35, 0, false, 0
            )
        )
    ),
    ImpromptuScenario(
        InterviewMoment.AT_WEIGH_IN,
        "\"The press wants a prediction. How does this fight end?\"",
        listOf(
            ImpromptuChoice(
                "\"Knockout. Early.\"",
                "+65 fans, +10 Bad Blood", 65, 10, false, 10
            ),
            ImpromptuChoice(
                "\"However it ends, it ends with my hand raised.\"",
                "+30 fans", 30, 0, false, 0
            ),
            ImpromptuChoice(
                "\"No comment.\"",
                "+5 fans", 5, 0, false, 0
            )
        )
    )
)

/** Press conference choices before a big fight. */
enum class PressChoice(
    val displayName: String,
    val description: String,
    val hypeDelta: Int,
    val bloodDelta: Int,
    val followersDelta: Int
) {
    TRASH_TALK(
        "Trash Talk",
        "Go at him. The crowd loves it, and so does he — angrily.",
        30, 15, 40
    ),
    SHOW_RESPECT(
        "Show Respect",
        "Praise him like a professional. Fans respect it too.",
        10, -5, 30
    ),
    SAY_NOTHING(
        "Say Nothing",
        "Let the silence do the talking.",
        5, 0, 5
    )
}

/** Fan buzz: followers and win streak decide how big a star the player is. */
enum class BuzzTier(
    val displayName: String,
    /** Multiplier on sponsor monthly pay. */
    val sponsorMult: Double
) {
    UNKNOWN("Unknown", 1.0),
    LOCAL_HERO("Local Hero", 1.25),
    RISING_STAR("Rising Star", 1.5),
    FAN_FAVOURITE("Fan Favourite", 2.0),
    SUPERSTAR("Superstar", 3.0)
}

/** Buzz from followers and win streak. Marquee fights open at Rising Star. */
fun buzzTierFor(followers: Int, winStreak: Int): BuzzTier = when {
    followers >= 10000 || (followers >= 5000 && winStreak >= 5) -> BuzzTier.SUPERSTAR
    followers >= 5000 || (followers >= 2000 && winStreak >= 4) -> BuzzTier.FAN_FAVOURITE
    followers >= 2000 || (followers >= 800 && winStreak >= 3) -> BuzzTier.RISING_STAR
    followers >= 300 -> BuzzTier.LOCAL_HERO
    else -> BuzzTier.UNKNOWN
}
