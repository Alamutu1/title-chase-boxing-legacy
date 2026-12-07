package com.titlechase.boxinglegacy.state

import androidx.lifecycle.ViewModel
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CornerChoice
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.MonthSummary
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.WeighInChoice
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.model.toOpponent
import com.titlechase.boxinglegacy.sim.advanceWorld
import com.titlechase.boxinglegacy.sim.decideFight
import com.titlechase.boxinglegacy.sim.generateWorld
import com.titlechase.boxinglegacy.sim.rankAfterFight
import com.titlechase.boxinglegacy.sim.simulateRound
import com.titlechase.boxinglegacy.sim.startSession
import com.titlechase.boxinglegacy.sim.stoppageOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class GameViewModel : ViewModel() {

    private val _career = MutableStateFlow<CareerState?>(null)
    val career: StateFlow<CareerState?> = _career.asStateFlow()

    private val _world = MutableStateFlow(generateWorld())
    val world: StateFlow<WorldState> = _world.asStateFlow()

    private val _fightSession = MutableStateFlow<FightSession?>(null)
    val fightSession: StateFlow<FightSession?> = _fightSession.asStateFlow()

    private val _preselectedOpponent = MutableStateFlow<String?>(null)
    val preselectedOpponent: StateFlow<String?> = _preselectedOpponent.asStateFlow()

    private val random = Random.Default

    /** Guards finishFight against double application (double purse/rank). */
    private var fightApplied = false

    fun createCareer(fighter: Fighter, difficulty: Difficulty) {
        _career.value = newCareer(fighter, difficulty)
    }

    fun abandonCareer() {
        _career.value = null
        _fightSession.value = null
        _preselectedOpponent.value = null
    }

    fun advanceMonth(): MonthSummary {
        val current = _career.value
            ?: return MonthSummary(
                month = 1,
                year = 1960,
                moneyChange = 0L,
                conditionChange = 0,
                ageChanged = false,
                headlines = emptyList(),
                rankChange = 0
            )

        val isJanuaryRollover = current.month == 12
        val newMonth = if (isJanuaryRollover) 1 else current.month + 1
        val newYear = if (isJanuaryRollover) current.year + 1 else current.year
        val newCondition = (current.condition + 10).coerceAtMost(100)
        val conditionChange = newCondition - current.condition
        val newCash = (current.cash - 200L).coerceAtLeast(0L)

        val updated = current.copy(
            fighter = if (isJanuaryRollover) {
                current.fighter.copy(age = current.fighter.age + 1)
            } else {
                current.fighter
            },
            month = newMonth,
            year = newYear,
            condition = newCondition,
            cash = newCash,
            netWorth = newCash,
            followers = current.followers + Random.nextInt(0, 4)
        )

        val newWorld = advanceWorld(_world.value)

        _career.value = updated
        _world.value = newWorld

        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = -200L,
            conditionChange = conditionChange,
            ageChanged = isJanuaryRollover,
            headlines = newWorld.news.take(3).map { it.headline },
            rankChange = 0
        )
    }

    // ---------- Fights (Milestone 3) ----------

    /** The player's estimated rating: the mean of the 12 attributes. */
    fun playerRating(): Int {
        val career = _career.value ?: return 50
        val values = career.fighter.attributes.toList().map { it.second }
        return values.sum() / values.size
    }

    fun badBloodWith(name: String): Int =
        _career.value?.rivalries?.firstOrNull { it.opponentName == name }
            ?.badBlood ?: 0

    /** Opponents near the player's rank: the eight closest, active fighters. */
    fun availableOpponents(): List<Opponent> {
        val career = _career.value ?: return emptyList()
        val world = _world.value
        return world.fighters
            .mapIndexedNotNull { index, rosterFighter ->
                if (rosterFighter.retired || rosterFighter.peakEnd < world.year) {
                    null
                } else {
                    rosterFighter.toOpponent(index + 1, world.year)
                }
            }
            .sortedBy { kotlin.math.abs(it.rank - career.rank) }
            .take(8)
            .sortedBy { it.rank }
    }

    /** Opponents the player may call out: rank-gated and logical. */
    fun callableOpponents(): List<Opponent> {
        val career = _career.value ?: return emptyList()
        return availableOpponents().filter { opponent ->
            callOutBlockedReason(career.rank, opponent.rank) == null
        }
    }

    fun scheduleFight(opponent: Opponent) {
        val career = _career.value ?: return
        val totalRounds = roundsForRank(career.rank)
        val session = startSession(
            player = career.fighter,
            opponent = opponent,
            totalRounds = totalRounds,
            playerPurse = purseFor(career.rank, career.followers),
            oppPurse = purseFor(opponent.rank, opponent.wins * 10),
            badBlood = badBloodWith(opponent.name),
            condition = career.condition
        )
        _fightSession.value = session
        _preselectedOpponent.value = null
        fightApplied = false
    }

    fun cancelFight() {
        _fightSession.value = null
    }

    fun applyWeighIn(choice: WeighInChoice) {
        val session = _fightSession.value ?: return
        _fightSession.value = session.copy(
            weighInChoice = choice,
            badBlood = (session.badBlood + choice.badBloodDelta).coerceIn(0, 100),
            playerAggression = choice.playerAggression,
            oppAggression = choice.oppAggression
        )
    }

    /**
     * Plays the next round with the chosen strategy. When the round ends the
     * fight, or the distance is reached, the outcome is attached to the
     * session.
     */
    fun playRound(strategy: FightStrategy) {
        val session = _fightSession.value ?: return
        val career = _career.value ?: return
        if (session.outcome != null) return
        val (updated, result) = simulateRound(
            session, career.fighter, strategy, career.difficulty, random
        )
        var final = updated
        if (result.ended) {
            val playerWon = result.oppHealth <= 0 ||
                result.oppKnockdowns >= 3
            val outcome = stoppageOutcome(updated, playerWon, result.endReason)
            final = updated.copy(outcome = outcome)
        } else if (updated.currentRound >= updated.totalRounds) {
            val outcome = decideFight(updated, career.difficulty, random)
            final = updated.copy(outcome = outcome)
        }
        _fightSession.value = final
    }

    fun applyCorner(choice: CornerChoice) {
        val session = _fightSession.value ?: return
        _fightSession.value = when (choice) {
            CornerChoice.WORK_CUT -> session.copy(
                playerHealth = (session.playerHealth + 8).coerceAtMost(100)
            )
            CornerChoice.ICE_SWELLING -> session.copy(
                playerStamina = (session.playerStamina + 12).coerceAtMost(100)
            )
            CornerChoice.RALLY_TALK -> session.copy(rallyBoost = 3)
        }
    }

    /**
     * Applies the finished fight to the career and the world: record, money,
     * rank, followers, condition, the opponent's record, rivalries, and news.
     */
    fun finishFight(): FightOutcome? {
        val session = _fightSession.value ?: return null
        val outcome = session.outcome ?: return null
        if (fightApplied) return session.outcome
        fightApplied = true
        val career = _career.value ?: return null
        val opponent = session.opponent

        val newRank = rankAfterFight(
            career.rank, opponent.rank, outcome.playerWon, outcome.draw
        )
        val teamCut = outcome.playerPurse * 15L / 100L
        val purseNet = outcome.playerPurse - teamCut
        val oldRecord = career.fighter.record
        val newRecord = when {
            outcome.draw -> oldRecord.copy(draws = oldRecord.draws + 1)
            outcome.playerWon -> oldRecord.copy(
                wins = oldRecord.wins + 1,
                kos = oldRecord.kos +
                    if (outcome.method == FightMethod.KO ||
                        outcome.method == FightMethod.TKO
                    ) {
                        1
                    } else {
                        0
                    }
            )
            else -> oldRecord.copy(losses = oldRecord.losses + 1)
        }
        val settledBlood = (session.badBlood - 20).coerceAtLeast(0)
        val updatedRivalries = updateRivalry(
            career.rivalries, opponent.name, settledBlood
        )
        val updated = career.copy(
            fighter = career.fighter.copy(record = newRecord),
            cash = career.cash + purseNet,
            netWorth = career.netWorth + purseNet,
            followers = (career.followers + outcome.followersChange)
                .coerceAtLeast(0),
            rank = newRank,
            condition = (career.condition - 15).coerceAtLeast(30),
            rivalries = updatedRivalries
        )
        _career.value = updated

        val world = _world.value
        val updatedFighters = world.fighters.map { rosterFighter ->
            if (rosterFighter.name != opponent.name) {
                rosterFighter
            } else if (outcome.playerWon || outcome.draw) {
                rosterFighter.copy(
                    losses = rosterFighter.losses + if (outcome.draw) 0 else 1,
                    draws = rosterFighter.draws + if (outcome.draw) 1 else 0,
                    rating = (rosterFighter.rating - 1).coerceIn(50, 99)
                )
            } else {
                rosterFighter.copy(
                    wins = rosterFighter.wins + 1,
                    kos = rosterFighter.kos +
                        if (outcome.method == FightMethod.KO ||
                            outcome.method == FightMethod.TKO
                        ) {
                            1
                        } else {
                            0
                        },
                    rating = (rosterFighter.rating + 1).coerceIn(50, 99)
                )
            }
        }.sortedByDescending { it.rating }
        val resultHeadline = when {
            outcome.draw -> "${career.fighter.name} draws with ${opponent.name}"
            outcome.playerWon -> when (outcome.method) {
                FightMethod.KO,
                FightMethod.TKO ->
                    "${career.fighter.name} stops ${opponent.name} in round ${outcome.endRound}"
                else -> "${career.fighter.name} outpoints ${opponent.name}"
            }
            else -> "${opponent.name} beats ${career.fighter.name}"
        }
        val resultBody = if (outcome.controversial) {
            "A controversial decision — the crowd booed the verdict as " +
                "${career.fighter.name} was judged to have lost a fight most " +
                "ringside observers scored the other way."
        } else if (outcome.draw) {
            "Neither man could be separated after ${outcome.totalRounds} " +
                "rounds, and the judges called it a draw."
        } else if (outcome.playerWon) {
            "${career.fighter.name} moves to ${newRecord.wins}-" +
                "${newRecord.losses} and climbs to #${newRank} in the world."
        } else {
            "${career.fighter.name} falls to ${newRecord.wins}-" +
                "${newRecord.losses} and slips to #${newRank} in the world."
        }
        _world.value = world.copy(
            fighters = updatedFighters,
            news = listOf(
                NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = resultHeadline,
                    body = resultBody,
                    kind = NewsKind.RESULT
                )
            ) + world.news
        )

        val rankedOutcome = outcome.copy(oldRank = career.rank, newRank = newRank)
        _fightSession.value = session.copy(outcome = rankedOutcome)
        return rankedOutcome
    }

    /**
     * Applies a post-fight interview choice. The quote goes into Boxing News
     * the same month. Returns nothing; the UI navigates afterwards.
     */
    fun applyInterview(choice: InterviewChoice) {
        val session = _fightSession.value ?: return
        val career = _career.value ?: return
        val opponent = session.opponent
        val playerName = career.fighter.name
        val (followersDelta, bloodDelta, quote) = when (choice) {
            InterviewChoice.HUMBLE -> Triple(
                40, 0,
                "\"${opponent.name} is a warrior. I respect him, and I " +
                    "respect this sport.\" — $playerName"
            )
            InterviewChoice.BRASH -> Triple(
                120, 0,
                "\"Nobody in this division can touch me. I said it before " +
                    "the fight and I proved it tonight.\" — $playerName"
            )
            InterviewChoice.MILK_KO -> Triple(
                80, 0,
                "\"Did you SEE that finish? They will be playing that " +
                    "knockout for weeks!\" — $playerName"
            )
            InterviewChoice.TRASH_RIVAL -> Triple(
                30, 15,
                "\"${opponent.name} talked all week and got exactly what " +
                    "he deserved. If he wants it again, he knows where " +
                    "to find me.\" — $playerName"
            )
            InterviewChoice.CALL_OUT -> Triple(
                20, 0,
                "\"I am not done. I want the next man up — whoever thinks " +
                    "he can do better than ${opponent.name} just did.\" — $playerName"
            )
        }
        val updatedRivalries = if (bloodDelta > 0) {
            updateRivalry(
                career.rivalries,
                opponent.name,
                (badBloodWith(opponent.name) + bloodDelta).coerceAtMost(100)
            )
        } else {
            career.rivalries
        }
        _career.value = career.copy(
            followers = (career.followers + followersDelta).coerceAtLeast(0),
            rivalries = updatedRivalries
        )
        val world = _world.value
        _world.value = world.copy(
            news = listOf(
                NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = "$playerName speaks after beating ${opponent.name}",
                    body = quote,
                    kind = NewsKind.GENERAL
                )
            ) + world.news
        )
    }

    /** A call-out heats the rivalry and pre-selects the target in Arrange Fight. */
    fun callOut(opponent: Opponent) {
        val career = _career.value ?: return
        _career.value = career.copy(
            rivalries = updateRivalry(
                career.rivalries,
                opponent.name,
                (badBloodWith(opponent.name) + 10).coerceAtMost(100)
            )
        )
        _preselectedOpponent.value = opponent.name
    }

    fun clearFight() {
        _fightSession.value = null
        fightApplied = false
    }

    /** Rivalries never expire: entries stay forever, heat only moves. */
    private fun updateRivalry(
        rivalries: List<Rivalry>,
        name: String,
        badBlood: Int
    ): List<Rivalry> {
        val existing = rivalries.firstOrNull { it.opponentName == name }
        return if (existing == null) {
            rivalries + Rivalry(opponentName = name, badBlood = badBlood)
        } else {
            rivalries.map {
                if (it.opponentName == name) it.copy(badBlood = badBlood) else it
            }
        }
    }
}
