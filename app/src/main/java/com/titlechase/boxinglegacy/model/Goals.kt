package com.titlechase.boxinglegacy.model

/**
 * Milestone 6 (v2): career goals.
 *
 * Goals are generated from the player's real career state by the pure
 * function [careerGoals] — an "avenge a loss" goal only appears after
 * a real loss, naming the real opponent, and a goal only completes
 * when the real state says so. Completing a goal is worth +10 legacy,
 * shown on the Goals screen.
 */

data class CareerGoal(
    val id: String,
    val title: String,
    val description: String,
    val isComplete: Boolean,
    val progressText: String,
    /** 0..1, for the progress bar. */
    val progress: Float
)

/**
 * Fighter of the Year, by the same rule the Awards screen uses: the
 * player takes it when his wins are at least the top fighter's wins
 * and his losses are no worse. Kept here so the goal and the award
 * can never disagree.
 */
fun isFighterOfYear(career: CareerState, world: WorldState): Boolean {
    val top = world.fighters.firstOrNull() ?: return false
    val player = career.fighter.record
    return player.wins > 0 &&
        player.wins >= top.wins &&
        player.losses <= top.losses
}

/**
 * The player's goals, from real state. Always shown: all four belts,
 * Fighter of the Year, earn $1M. Undefeated appears once the player
 * has 5 wins. Avenge-a-loss appears once per real loss not yet
 * avenged. Beat-a-rival-three-times appears once the player has
 * beaten his hottest rival at least once.
 */
fun careerGoals(career: CareerState, world: WorldState): List<CareerGoal> {
    val goals = mutableListOf<CareerGoal>()
    val record = career.fighter.record
    val history = career.fightHistory

    // Win all four major belts.
    val majorBelts = career.competitions.beltsHeld.count { it in MAJOR_BELTS }
    goals += CareerGoal(
        id = "all-four-belts",
        title = "Win all four belts",
        description = "Hold the WBC, WBA, IBF and WBO titles at once " +
            "and become undisputed.",
        isComplete = majorBelts >= 4,
        progressText = "$majorBelts/4 belts",
        progress = (majorBelts / 4f).coerceIn(0f, 1f)
    )

    // Retire undefeated: only on the radar once the wins stack up.
    if (record.wins >= 5) {
        goals += CareerGoal(
            id = "undefeated",
            title = "Retire undefeated",
            description = "Reach 10 wins without a single loss on " +
                "the record — then keep it that way.",
            isComplete = record.wins >= 10 && record.losses == 0,
            progressText = "${record.wins}-0",
            progress = (record.wins / 10f).coerceIn(0f, 1f)
        )
    }

    // Avenge every real loss, naming the real opponent.
    val lostTo = history.filter { it.result == "L" }
        .map { it.opponentName }.distinct()
    for (name in lostTo) {
        val lossIndex = history.indexOfFirst {
            it.opponentName == name && it.result == "L"
        }
        val avenged = history.withIndex().any { (index, fight) ->
            index > lossIndex &&
                fight.opponentName == name && fight.result == "W"
        }
        goals += CareerGoal(
            id = "avenge-" + name.replace(" ", "-"),
            title = "Avenge the loss to $name",
            description = "He beat you once. Beat him back and " +
                "settle it for good.",
            isComplete = avenged,
            progressText = if (avenged) "Avenged" else "Still to avenge",
            progress = if (avenged) 1f else 0f
        )
    }

    // Beat the hottest rival three times.
    val topRival = career.rivalries.maxByOrNull { it.badBlood }
    if (topRival != null) {
        val winsVsRival = history.count {
            it.opponentName == topRival.opponentName && it.result == "W"
        }
        if (winsVsRival >= 1) {
            goals += CareerGoal(
                id = "beat-rival-3x",
                title = "Beat ${topRival.opponentName} three times",
                description = "The grudge only ends when you have " +
                    "beaten him again and again.",
                isComplete = winsVsRival >= 3,
                progressText = "$winsVsRival/3",
                progress = (winsVsRival / 3f).coerceIn(0f, 1f)
            )
        }
    }

    // Fighter of the Year, by the Awards rule.
    val foty = isFighterOfYear(career, world)
    goals += CareerGoal(
        id = "fighter-of-year",
        title = "Win Fighter of the Year",
        description = "End a year with the best record in the " +
            "division and take the award.",
        isComplete = foty,
        progressText = "Rank #${career.rank}",
        progress = if (foty) {
            1f
        } else {
            ((500 - career.rank) / 499f).coerceIn(0f, 1f)
        }
    )

    // Earn $1M in a career, from net purses banked.
    goals += CareerGoal(
        id = "earn-1m",
        title = "Earn \$1M in a career",
        description = "Bank one million dollars in net purses " +
            "across your whole career.",
        isComplete = career.careerEarnings >= 1_000_000L,
        progressText = "\$${career.careerEarnings}/\$1M",
        progress = (career.careerEarnings / 1_000_000f)
            .coerceIn(0f, 1f)
    )

    return goals
}
