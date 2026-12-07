package com.titlechase.boxinglegacy.state

import androidx.lifecycle.ViewModel
import com.titlechase.boxinglegacy.model.BuzzTier
import com.titlechase.boxinglegacy.model.CampFocus
import com.titlechase.boxinglegacy.model.CampLength
import com.titlechase.boxinglegacy.model.CampResult
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CornerChoice
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.IMPROMPTU_SCENARIOS
import com.titlechase.boxinglegacy.model.ImpromptuChoice
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.MonthSummary
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.PressChoice
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.SPONSOR_POOL
import com.titlechase.boxinglegacy.model.Sponsor
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.TRAINER_POOL
import com.titlechase.boxinglegacy.model.Trainer
import com.titlechase.boxinglegacy.model.TrainerTier
import com.titlechase.boxinglegacy.model.WeighInChoice
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.buzzTierFor
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.model.toOpponent
import com.titlechase.boxinglegacy.sim.advanceWorld
import com.titlechase.boxinglegacy.sim.decideFight
import com.titlechase.boxinglegacy.sim.generateWorld
import com.titlechase.boxinglegacy.sim.rankAfterFight
import com.titlechase.boxinglegacy.sim.runCamp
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

    /**
     * Advances one month: living expenses, staff wages, sponsor pay, injury
     * recovery, ageing on the January rollover, and — sometimes — a reporter
     * catching the fighter for an impromptu interview. Money is the net of
     * every line, so the summary's moneyChange is exact.
     */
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

        // ---- Money: expenses, wages, sponsor pay ----
        var moneyChange = -200L
        val notes = mutableListOf<String>()
        val trainer = current.trainer
        if (trainer != null) moneyChange -= trainer.monthlyFee
        if (current.cutmanLevel != StaffLevel.NONE) {
            moneyChange -= current.cutmanLevel.monthlyFee
        }
        if (current.doctorLevel != StaffLevel.NONE) {
            moneyChange -= current.doctorLevel.monthlyFee
        }
        // Sponsors pay monthly, scaled by fan buzz.
        val buzz = buzzTierFor(current.followers, current.winStreak)
        var sponsorPay = 0L
        for (sponsor in current.sponsors) {
            sponsorPay += (sponsor.monthlyPay * buzz.sponsorMult).toLong()
        }
        moneyChange += sponsorPay
        if (sponsorPay > 0) {
            notes += "Sponsors paid $$sponsorPay this month (${buzz.displayName})."
        }
        val newCash = (current.cash + moneyChange).coerceAtLeast(0L)

        // ---- Injury: the doctor speeds recovery ----
        var injury = current.injury
        if (injury != null) {
            val recovery = when (current.doctorLevel) {
                StaffLevel.ELITE -> 2
                StaffLevel.PRO -> 1
                else -> 1
            }
            val left = injury.monthsLeft - recovery
            injury = if (left <= 0) {
                notes += "Your ${injury.type.displayName.lowercase()} has healed."
                null
            } else {
                notes += "Recovering: ${injury.type.displayName.lowercase()} " +
                    "($left month${if (left == 1) "" else "s"} left)."
                injury.copy(monthsLeft = left)
            }
        }

        // ---- Trainer: leaves if the player keeps losing or cannot pay ----
        var newTrainer = trainer
        if (trainer != null) {
            val broke = newCash < trainer.monthlyFee
            if (current.consecutiveLosses >= 3) {
                notes += "${trainer.name} has left: three straight losses " +
                    "were too much. You are without a trainer."
                newTrainer = null
            } else if (broke) {
                notes += "${trainer.name} has left: you could not pay his fee."
                newTrainer = null
            } else if (current.consecutiveLosses == 2) {
                notes += "${trainer.name} warns you: one more loss and " +
                    "he walks. He did not sign up for this."
            }
        }

        // ---- Ageing: on the January rollover ----
        val newAge = if (isJanuaryRollover) {
            current.fighter.age + 1
        } else {
            current.fighter.age
        }
        val agedFighter = applyAgeing(current.fighter, newAge)

        val updated = current.copy(
            fighter = agedFighter,
            month = newMonth,
            year = newYear,
            condition = newCondition,
            cash = newCash,
            netWorth = newCash,
            followers = current.followers + Random.nextInt(0, 4),
            injury = injury,
            trainer = newTrainer,
            trainerName = newTrainer?.name ?: "None",
            campDoneThisMonth = false
        )

        val newWorld = advanceWorld(_world.value)

        _career.value = updated
        _world.value = newWorld

        // ---- Impromptu interview: about a third of months ----
        val interview = if (random.nextDouble() < 0.35) {
            IMPROMPTU_SCENARIOS.random(random)
        } else {
            null
        }

        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = moneyChange,
            conditionChange = conditionChange,
            ageChanged = isJanuaryRollover,
            headlines = newWorld.news.take(3).map { it.headline },
            rankChange = 0,
            interview = interview,
            notes = notes
        )
    }

    /**
     * Ageing: fighters past 32 lose a little speed and stamina each year,
     * faster past 36. Easy ages slower, Hard ages faster.
     */
    private fun applyAgeing(fighter: Fighter, newAge: Int): Fighter {
        val career = _career.value ?: return fighter.copy(age = newAge)
        if (newAge <= 32) return fighter.copy(age = newAge)
        val decline = if (newAge >= 36) 2 else 1
        val mult = when (career.difficulty) {
            Difficulty.EASY -> 0.5
            Difficulty.NORMAL -> 1.0
            Difficulty.HARD -> 1.5
        }
        val loss = (decline * mult).toInt().coerceAtLeast(1)
        return fighter.copy(
            age = newAge,
            attributes = fighter.attributes.copy(
                speed = (fighter.attributes.speed - loss).coerceAtLeast(1),
                stamina = (fighter.attributes.stamina - loss).coerceAtLeast(1)
            )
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
            session, career.fighter, strategy, career.difficulty, random,
            cutmanLevel = career.cutmanLevel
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

    /**
     * Corner decisions between rounds. Work the Cut is stronger with a
     * better cutman: a Pro or Elite cutman can clear a cut entirely, and
     * the doctor's advice shows in the corner text (see CornerScreen).
     */
    fun applyCorner(choice: CornerChoice) {
        val session = _fightSession.value ?: return
        val career = _career.value ?: return
        _fightSession.value = when (choice) {
            CornerChoice.WORK_CUT -> {
                val cleared = session.cut &&
                    career.cutmanLevel != StaffLevel.NONE &&
                    career.cutmanLevel != StaffLevel.AMATEUR
                val heal = when (career.cutmanLevel) {
                    StaffLevel.ELITE -> 12
                    StaffLevel.PRO -> 10
                    else -> 8
                }
                session.copy(
                    playerHealth = (session.playerHealth + heal).coerceAtMost(100),
                    cut = if (cleared) false else session.cut
                )
            }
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
        val trainerCut = career.trainer
            ?.let { outcome.playerPurse * it.purseCutPct / 100L } ?: 0L
        val teamCut = outcome.playerPurse * 15L / 100L + trainerCut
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
            career.rivalries, opponent.name, settledBlood,
            fightsDelta = 1
        )
        val newWinStreak = if (outcome.playerWon) career.winStreak + 1 else 0
        val newLosses = if (outcome.playerWon || outcome.draw) {
            0
        } else {
            career.consecutiveLosses + 1
        }
        val updated = career.copy(
            fighter = career.fighter.copy(record = newRecord),
            cash = career.cash + purseNet,
            netWorth = career.netWorth + purseNet,
            followers = (career.followers + outcome.followersChange)
                .coerceAtLeast(0),
            rank = newRank,
            condition = (career.condition - 15).coerceAtLeast(30),
            rivalries = updatedRivalries,
            winStreak = newWinStreak,
            consecutiveLosses = newLosses,
            campDoneThisMonth = false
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

    // ---------- Milestone 4: camps, staff, money, media ----------

    /**
     * Runs one training camp. One camp per month; it costs money and
     * condition, and a sparring partner who mimics the next opponent
     * sharpens the tools for this fight.
     */
    fun runTrainingCamp(
        focus: CampFocus,
        length: CampLength,
        sparringStyle: Style?
    ): CampResult? {
        val career = _career.value ?: return null
        if (career.campDoneThisMonth) return null
        if (career.cash < length.cost) return null
        val opponentStyle = _fightSession.value?.opponent?.style
        val result = runCamp(
            focus = focus,
            length = length,
            sparringStyle = sparringStyle,
            opponentStyle = opponentStyle,
            trainer = career.trainer,
            gymLevel = career.gymLevel,
            doctorLevel = career.doctorLevel,
            difficulty = career.difficulty,
            random = random
        )
        val newAttributes = career.fighter.attributes.plus(result.deltas)
        _career.value = career.copy(
            fighter = career.fighter.copy(attributes = newAttributes),
            cash = career.cash - length.cost,
            netWorth = career.netWorth - length.cost,
            condition = (career.condition + result.conditionDelta)
                .coerceIn(0, 100),
            followers = (career.followers + result.followersDelta)
                .coerceAtLeast(0),
            injury = result.injury ?: career.injury,
            campDoneThisMonth = true
        )
        return result
    }

    /** Trainers the player can hire right now (not the current one). */
    fun hireableTrainers(): List<Trainer> {
        val career = _career.value ?: return emptyList()
        return TRAINER_POOL.filter { it.name != career.trainer?.name }
    }

    /** Hires a trainer. Legendary trainers only talk to top-100 fighters. */
    fun hireTrainer(trainer: Trainer): Boolean {
        val career = _career.value ?: return false
        if (trainer.tier == TrainerTier.LEGENDARY &&
            career.rank > 100
        ) {
            return false
        }
        if (career.cash < trainer.monthlyFee) return false
        _career.value = career.copy(
            trainer = trainer,
            trainerName = trainer.name
        )
        return true
    }

    /** Fires the current trainer. */
    fun fireTrainer() {
        val career = _career.value ?: return
        _career.value = career.copy(trainer = null, trainerName = "None")
    }

    /** Hires a cutman at a level. The fee is charged monthly. */
    fun hireCutman(level: StaffLevel) {
        val career = _career.value ?: return
        _career.value = career.copy(cutmanLevel = level)
    }

    /** Hires a doctor at a level. The fee is charged monthly. */
    fun hireDoctor(level: StaffLevel) {
        val career = _career.value ?: return
        _career.value = career.copy(doctorLevel = level)
    }

    /** Buys a gym level. One-time cost, better training gains forever. */
    fun buyGym(level: GymLevel): Boolean {
        val career = _career.value ?: return false
        if (career.cash < level.cost) return false
        if (level.ordinal <= career.gymLevel.ordinal) return false
        _career.value = career.copy(
            gymLevel = level,
            cash = career.cash - level.cost,
            netWorth = career.netWorth - level.cost
        )
        return true
    }

    /**
     * Applies an impromptu interview answer: fans, Bad Blood, heat, and
     * sponsor risk. A brash answer can cost a sponsor deal — the choice
     * says so before the player picks it.
     */
    fun applyImpromptu(choice: ImpromptuChoice, opponentName: String?) {
        val career = _career.value ?: return
        var rivalries = career.rivalries
        if (choice.bloodDelta != 0 && opponentName != null) {
            rivalries = updateRivalry(
                rivalries,
                opponentName,
                (badBloodWith(opponentName) + choice.bloodDelta)
                    .coerceIn(0, 100)
            )
        }
        var sponsors = career.sponsors
        if (choice.sponsorRisk && sponsors.isNotEmpty() &&
            random.nextDouble() < 0.5
        ) {
            sponsors = sponsors.dropLast(1)
        }
        _career.value = career.copy(
            followers = (career.followers + choice.followersDelta)
                .coerceAtLeast(0),
            rivalries = rivalries,
            sponsors = sponsors
        )
    }

    /**
     * Applies a press-conference choice before a big fight. Hype grows the
     * purse: every 10 hype adds 5% to the player's purse.
     */
    fun applyPress(choice: PressChoice) {
        val session = _fightSession.value ?: return
        val career = _career.value ?: return
        val newHype = (session.hype + choice.hypeDelta).coerceIn(0, 100)
        val purseMult = 1.0 + newHype / 10.0 * 0.05
        val newPurse = (session.playerPurse * purseMult).toLong()
        _fightSession.value = session.copy(
            hype = newHype,
            pressDone = true,
            playerPurse = newPurse,
            badBlood = (session.badBlood + choice.bloodDelta).coerceIn(0, 100)
        )
        _career.value = career.copy(
            followers = (career.followers + choice.followersDelta)
                .coerceAtLeast(0)
        )
    }

    /** Whether the current fight is big enough for a press conference. */
    fun pressConferenceAvailable(): Boolean {
        val session = _fightSession.value ?: return false
        if (session.pressDone) return false
        val career = _career.value ?: return false
        val opponent = session.opponent
        return opponent.rank <= 10 || session.badBlood >= 30 ||
            career.rank <= 10
    }

    /** Fan buzz from followers and win streak. */
    fun buzzTier(): BuzzTier {
        val career = _career.value ?: return BuzzTier.UNKNOWN
        return buzzTierFor(career.followers, career.winStreak)
    }

    /** Sponsors the player can sign right now (followers-gated). */
    fun availableSponsors(): List<Sponsor> {
        val career = _career.value ?: return emptyList()
        return SPONSOR_POOL.filter {
            it.minFollowers <= career.followers &&
                career.sponsors.none { s -> s.name == it.name }
        }
    }

    /** Signs a sponsor deal. */
    fun signSponsor(sponsor: Sponsor) {
        val career = _career.value ?: return
        if (career.sponsors.any { it.name == sponsor.name }) return
        _career.value = career.copy(sponsors = career.sponsors + sponsor)
    }

    /** Retires the fighter. The career stays visible on the dashboard. */
    fun retire() {
        val career = _career.value ?: return
        _career.value = career.copy(retired = true)
    }

    /** Rivalries never expire: entries stay forever, heat only moves. */
    private fun updateRivalry(
        rivalries: List<Rivalry>,
        name: String,
        badBlood: Int,
        fightsDelta: Int = 0
    ): List<Rivalry> {
        val existing = rivalries.firstOrNull { it.opponentName == name }
        return if (existing == null) {
            rivalries + Rivalry(
                opponentName = name,
                badBlood = badBlood,
                fights = fightsDelta
            )
        } else {
            rivalries.map {
                if (it.opponentName == name) {
                    it.copy(
                        badBlood = badBlood,
                        fights = it.fights + fightsDelta
                    )
                } else {
                    it
                }
            }
        }
    }
}
