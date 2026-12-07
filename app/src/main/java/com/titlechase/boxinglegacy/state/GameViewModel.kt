package com.titlechase.boxinglegacy.state

import android.content.Context
import androidx.lifecycle.ViewModel
import com.titlechase.boxinglegacy.model.AmateurState
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.BeltHolder
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.BuzzTier
import com.titlechase.boxinglegacy.model.CampFocus
import com.titlechase.boxinglegacy.model.CampLength
import com.titlechase.boxinglegacy.model.CampResult
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CompetitionState
import com.titlechase.boxinglegacy.model.CornerChoice
import com.titlechase.boxinglegacy.model.CupStage
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.DynastyState
import com.titlechase.boxinglegacy.model.EntranceMusic
import com.titlechase.boxinglegacy.model.EntranceStyle
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.HALL_OF_FAME_THRESHOLD
import com.titlechase.boxinglegacy.model.IMPROMPTU_SCENARIOS
import com.titlechase.boxinglegacy.model.ImpromptuChoice
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.JUDGE_POOL
import com.titlechase.boxinglegacy.model.MAJOR_BELTS
import com.titlechase.boxinglegacy.model.MonthSummary
import com.titlechase.boxinglegacy.model.NationsStage
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.PostCareerMode
import com.titlechase.boxinglegacy.model.PressChoice
import com.titlechase.boxinglegacy.model.Promoter
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.SPONSOR_POOL
import com.titlechase.boxinglegacy.model.Sponsor
import com.titlechase.boxinglegacy.model.StableFighter
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.TRAINER_POOL
import com.titlechase.boxinglegacy.model.TournamentStage
import com.titlechase.boxinglegacy.model.Trainer
import com.titlechase.boxinglegacy.model.TrainerPersonality
import com.titlechase.boxinglegacy.model.TrainerSpecialty
import com.titlechase.boxinglegacy.model.TrainerTier
import com.titlechase.boxinglegacy.model.WeighInChoice
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.buzzTierFor
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.model.legacyScore
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.model.toOpponent
import com.titlechase.boxinglegacy.sim.advanceWorld
import com.titlechase.boxinglegacy.sim.bestFromCountry
import com.titlechase.boxinglegacy.sim.decideFight
import com.titlechase.boxinglegacy.sim.generateWorld
import com.titlechase.boxinglegacy.sim.rankAfterFight
import com.titlechase.boxinglegacy.sim.runCamp
import com.titlechase.boxinglegacy.sim.simBout
import com.titlechase.boxinglegacy.sim.simulateRound
import com.titlechase.boxinglegacy.sim.startSession
import com.titlechase.boxinglegacy.sim.stoppageOutcome
import com.titlechase.boxinglegacy.sim.topFighters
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

        // Milestone 5: retired trainer/promoter mode — the stable is the
        // game now. The world moves on and the stable fights each month.
        if (current.retired &&
            (current.postCareer == PostCareerMode.TRAINER ||
                current.postCareer == PostCareerMode.PROMOTER)
        ) {
            return advanceManagerMonth(current)
        }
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

        // ---- Milestone 5: competitions and the stable ----
        val compResult = processCompetitions(current, newMonth, newYear)
        notes += compResult.notes
        val finalCash = (newCash + compResult.cashDelta).coerceAtLeast(0L)

        val updated = current.copy(
            fighter = agedFighter,
            month = newMonth,
            year = newYear,
            condition = newCondition,
            cash = finalCash,
            netWorth = finalCash,
            followers = (current.followers + Random.nextInt(0, 4) +
                compResult.followersDelta).coerceAtLeast(0),
            injury = injury,
            trainer = newTrainer,
            trainerName = newTrainer?.name ?: "None",
            campDoneThisMonth = false,
            competitions = compResult.competitions,
            stable = compResult.stable
        )

        val newWorld = advanceWorld(_world.value)

        _career.value = updated
        _world.value = newWorld.copy(news = compResult.news + newWorld.news)

        // ---- Impromptu interview: about a third of months ----
        val interview = if (random.nextDouble() < 0.35) {
            IMPROMPTU_SCENARIOS.random(random)
        } else {
            null
        }

        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = moneyChange + compResult.cashDelta,
            conditionChange = conditionChange,
            ageChanged = isJanuaryRollover,
            headlines = (compResult.news + newWorld.news).take(3)
                .map { it.headline },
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

    // ---------- Milestone 5: competitions ----------

    /** Result of one month's competition and stable activity. */
    private data class CompResult(
        val competitions: CompetitionState,
        val stable: List<StableFighter>,
        val cashDelta: Long,
        val followersDelta: Int,
        val news: List<NewsItem>,
        val notes: List<String>
    )

    /**
     * Runs the month's competitions on the staggered calendar. At most one
     * competition runs in any month: Cup Jan-Mar, Tournament May-Jul,
     * Nations Cup Nov-Dec every 2 years. The belts run all year through
     * normal fights (see finishFight).
     */
    private fun processCompetitions(
        career: CareerState,
        newMonth: Int,
        newYear: Int
    ): CompResult {
        val world = _world.value
        var comp = career.competitions
        var cashDelta = 0L
        var followersDelta = 0
        val news = mutableListOf<NewsItem>()
        val notes = mutableListOf<String>()
        val playerRating = playerRating()
        val top8 = topFighters(world.fighters, 8, newYear)

        fun compNews(headline: String, body: String) {
            news += NewsItem(newMonth, newYear, headline, body, NewsKind.TITLE)
        }

        when (newMonth) {
            1 -> {
                // Knockout Cup opens: anyone can enter, seeded draw.
                if (comp.cup.year != newYear) {
                    val oppRating = 55 + random.nextInt(0, 16)
                    if (simBout(random, playerRating, oppRating)) {
                        comp = comp.copy(
                            cup = comp.cup.copy(
                                year = newYear,
                                stage = CupStage.QUARTER,
                                note = "Won the cup opener."
                            )
                        )
                        notes += "Knockout Cup: won the opening round."
                    } else {
                        comp = comp.copy(
                            cup = comp.cup.copy(
                                year = newYear,
                                stage = CupStage.OUT,
                                note = "Out in round 1."
                            )
                        )
                        notes += "Knockout Cup: knocked out in round 1."
                    }
                }
            }
            2 -> {
                if (comp.cup.stage == CupStage.QUARTER) {
                    val qfWon = simBout(random, playerRating, 65 + random.nextInt(0, 16))
                    val sfWon = qfWon &&
                        simBout(random, playerRating, 70 + random.nextInt(0, 16))
                    comp = if (sfWon) {
                        comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.FINAL,
                                note = "Into the March final."
                            )
                        )
                    } else {
                        comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.OUT,
                                note = "Out before the final."
                            )
                        )
                    }
                    notes += if (sfWon) {
                        "Knockout Cup: through to the final!"
                    } else {
                        "Knockout Cup: knocked out."
                    }
                }
            }
            3 -> {
                if (comp.cup.stage == CupStage.FINAL) {
                    if (simBout(random, playerRating, 75 + random.nextInt(0, 16))) {
                        comp = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.WON,
                                note = "Cup winner $newYear."
                            ),
                            cupWins = comp.cupWins + 1
                        )
                        cashDelta += 3000L
                        followersDelta += 400
                        compNews(
                            "${career.fighter.name} wins the Knockout Cup!",
                            "A cup run for the ages ends with the trophy " +
                                "lifted in March."
                        )
                        notes += "Knockout Cup: WINNER! +\$3,000."
                    } else {
                        comp = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.OUT,
                                note = "Lost the final."
                            )
                        )
                        notes += "Knockout Cup: lost the final."
                    }
                }
            }
            5 -> {
                // Champions Tournament: the top 8 are invited.
                if (career.rank <= 8) {
                    var wins = 0
                    repeat(3) {
                        val opp = top8.randomOrNull(random)
                        if (opp != null && simBout(random, playerRating, opp.rating)) {
                            wins++
                        }
                    }
                    comp = if (wins >= 2) {
                        comp.copy(
                            tournament = comp.tournament.copy(
                                year = newYear,
                                stage = TournamentStage.SEMI,
                                groupWins = wins,
                                note = "Group stage: $wins wins."
                            )
                        )
                    } else {
                        comp.copy(
                            tournament = comp.tournament.copy(
                                year = newYear,
                                stage = TournamentStage.OUT,
                                groupWins = wins,
                                note = "Out in the group stage."
                            )
                        )
                    }
                    notes += if (wins >= 2) {
                        "Champions Tournament: through the group ($wins wins)!"
                    } else {
                        "Champions Tournament: out in the group."
                    }
                } else {
                    comp = comp.copy(
                        tournament = comp.tournament.copy(
                            year = newYear,
                            stage = TournamentStage.NOT_ENTERED,
                            note = "Top 8 only — rank #${career.rank}."
                        )
                    )
                }
            }
            6 -> {
                if (comp.tournament.stage == TournamentStage.SEMI) {
                    val opp = top8.randomOrNull(random)
                    val won = opp != null &&
                        simBout(random, playerRating, opp.rating)
                    comp = if (won) {
                        comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.FINAL,
                                note = "Into the July final."
                            )
                        )
                    } else {
                        comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.OUT,
                                note = "Lost the semi-final."
                            )
                        )
                    }
                    notes += if (won) {
                        "Champions Tournament: into the final!"
                    } else {
                        "Champions Tournament: lost the semi-final."
                    }
                }
            }
            7 -> {
                if (comp.tournament.stage == TournamentStage.FINAL) {
                    val opp = top8.firstOrNull()
                    val won = opp != null &&
                        simBout(random, playerRating, opp.rating)
                    if (won) {
                        comp = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.WON,
                                note = "Champion of Champions $newYear."
                            ),
                            tournamentWins = comp.tournamentWins + 1
                        )
                        cashDelta += 5000L
                        followersDelta += 1000
                        compNews(
                            "${career.fighter.name} is Champion of Champions!",
                            "The Champions Tournament ends with the biggest " +
                                "win of the summer."
                        )
                        notes += "Champions Tournament: WINNER! +\$5,000."
                    } else {
                        comp = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.OUT,
                                note = "Lost the final."
                            )
                        )
                        notes += "Champions Tournament: lost the final."
                    }
                }
            }
            11 -> {
                // Nations Cup: November-December, every 2 years.
                if (newYear % 2 == 0 && comp.nations.year != newYear) {
                    val teammates = bestFromCountry(
                        world.fighters, career.fighter.countryCode, 2, newYear
                    )
                    var wins = 0
                    if (simBout(random, playerRating, 60 + random.nextInt(0, 26))) {
                        wins++
                    }
                    for (mate in teammates) {
                        if (simBout(random, mate.rating, 60 + random.nextInt(0, 26))) {
                            wins++
                        }
                    }
                    val totalBouts = 1 + teammates.size
                    comp = if (wins * 2 > totalBouts) {
                        comp.copy(
                            nations = comp.nations.copy(
                                year = newYear,
                                stage = NationsStage.FINAL,
                                note = "Into the December final."
                            )
                        )
                    } else {
                        comp.copy(
                            nations = comp.nations.copy(
                                year = newYear,
                                stage = NationsStage.OUT,
                                note = "Out in the group stage."
                            )
                        )
                    }
                    notes += if (comp.nations.stage == NationsStage.FINAL) {
                        "Nations Cup: ${career.fighter.country} into the final!"
                    } else {
                        "Nations Cup: ${career.fighter.country} out in the group."
                    }
                }
            }
            12 -> {
                if (newYear % 2 == 0 && comp.nations.stage == NationsStage.FINAL) {
                    val teammates = bestFromCountry(
                        world.fighters, career.fighter.countryCode, 2, newYear
                    )
                    var wins = 0
                    if (simBout(random, playerRating, 70 + random.nextInt(0, 21))) {
                        wins++
                    }
                    for (mate in teammates) {
                        if (simBout(random, mate.rating, 70 + random.nextInt(0, 21))) {
                            wins++
                        }
                    }
                    val totalBouts = 1 + teammates.size
                    if (wins * 2 > totalBouts) {
                        comp = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.WON,
                                note = "World champions $newYear."
                            ),
                            nationsWins = comp.nationsWins + 1
                        )
                        cashDelta += 4000L
                        followersDelta += 800
                        compNews(
                            "${career.fighter.country} wins the Nations Cup!",
                            "${career.fighter.name} leads his country to " +
                                "the World Cup of boxing."
                        )
                        notes += "Nations Cup: WINNERS! +\$4,000."
                    } else {
                        comp = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.OUT,
                                note = "Lost the final."
                            )
                        )
                        notes += "Nations Cup: lost the final."
                    }
                }
            }
        }

        // Undisputed: all four major belts at once.
        if (!comp.undisputed &&
            MAJOR_BELTS.all { it in comp.beltsHeld }
        ) {
            comp = comp.copy(undisputed = true)
            cashDelta += 10000L
            followersDelta += 2000
            compNews(
                "${career.fighter.name} is the UNDISPUTED CHAMPION!",
                "All four major belts belong to one man. The crown " +
                    "is his, and history will remember it."
            )
            notes += "UNDISPUTED CHAMPION! +\$10,000."
        }

        // The stable fights once a month; the player takes a cut.
        var stable = career.stable
        val stableNotes = mutableListOf<String>()
        if (stable.isNotEmpty()) {
            stable = stable.map { member ->
                val won = simBout(random, member.rating, 50 + random.nextInt(0, 31))
                if (won) {
                    val cut = member.monthlyPurse / 10L
                    cashDelta += cut
                    stableNotes += "${member.name} won — your cut: \$$cut."
                    member.copy(wins = member.wins + 1)
                } else {
                    stableNotes += "${member.name} lost his monthly bout."
                    member.copy(losses = member.losses + 1)
                }
            }
        }

        return CompResult(
            competitions = comp,
            stable = stable,
            cashDelta = cashDelta,
            followersDelta = followersDelta,
            news = news,
            notes = notes + stableNotes
        )
    }

    /**
     * One month as a retired trainer or promoter: the world moves on, the
     * stable fights, and the player earns his cut. No ageing or injuries
     * for a man who has hung up his gloves.
     */
    private fun advanceManagerMonth(current: CareerState): MonthSummary {
        val isJanuaryRollover = current.month == 12
        val newMonth = if (isJanuaryRollover) 1 else current.month + 1
        val newYear = if (isJanuaryRollover) current.year + 1 else current.year
        val notes = mutableListOf<String>()
        var cashDelta = -200L
        val newWorld = advanceWorld(_world.value)
        var stable = current.stable
        if (stable.isNotEmpty()) {
            stable = stable.map { member ->
                val won = simBout(random, member.rating, 50 + random.nextInt(0, 31))
                if (won) {
                    val cut = member.monthlyPurse / 10L
                    cashDelta += cut
                    notes += "${member.name} won — your cut: \$$cut."
                    member.copy(wins = member.wins + 1)
                } else {
                    notes += "${member.name} lost his monthly bout."
                    member.copy(losses = member.losses + 1)
                }
            }
        }
        val newCash = (current.cash + cashDelta).coerceAtLeast(0L)
        _career.value = current.copy(
            month = newMonth,
            year = newYear,
            cash = newCash,
            netWorth = newCash,
            stable = stable
        )
        _world.value = newWorld
        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = cashDelta,
            conditionChange = 0,
            ageChanged = isJanuaryRollover,
            headlines = newWorld.news.take(3).map { it.headline },
            rankChange = 0,
            notes = notes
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
        // Milestone 5: a promoter boosts the purse but takes a cut later.
        val basePurse = purseFor(career.rank, career.followers)
        val boostedPurse = basePurse *
            (100L + (career.promoter?.purseBoostPct ?: 0)) / 100L
        val session = startSession(
            player = career.fighter,
            opponent = opponent,
            totalRounds = totalRounds,
            playerPurse = boostedPurse,
            oppPurse = purseFor(opponent.rank, opponent.wins * 10),
            badBlood = badBloodWith(opponent.name),
            condition = career.condition,
            moraleBoost = entranceMorale(career, opponent.rank),
            judges = JUDGE_POOL.shuffled(random).take(3)
        )
        _fightSession.value = session
        _preselectedOpponent.value = null
        fightApplied = false
        // The first pro fight ends the amateur phase.
        if (career.amateur.phaseActive) {
            _career.value = career.copy(
                amateur = career.amateur.copy(phaseActive = false)
            )
        }
    }

    /**
     * Milestone 5: the ring walk lifts round 1. A showman with a big crowd
     * behind him hits harder in the opener; a big fight means a big crowd.
     */
    private fun entranceMorale(career: CareerState, opponentRank: Int): Int {
        val base = when (career.entranceStyle) {
            EntranceStyle.SHOWMAN -> when {
                career.followers >= 1000 -> 3
                career.followers >= 200 -> 2
                else -> 1
            }
            EntranceStyle.DANCER -> 1
            EntranceStyle.STONE_COLD -> 1
            EntranceStyle.QUIET_FOCUS -> 0
        }
        val crowd = if (opponentRank <= 10) 1 else 0
        return (base + crowd).coerceAtMost(4)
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
        // Milestone 5: a promoter takes his cut, but he also replaced the
        // manager's 15% with 5% — the promoter runs the business now.
        val managerCutPct = if (career.promoter != null) 5L else 15L
        val promoterCut = career.promoter
            ?.let { outcome.playerPurse * it.cutPct / 100L } ?: 0L
        val teamCut = outcome.playerPurse * managerCutPct / 100L +
            trainerCut + promoterCut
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
        // Milestone 5: belts change hands. Beating a champion takes his
        // belts; defending them against a top-10 challenger counts as a
        // defence; losing to a top-5 challenger as champion costs one.
        var newBeltsHeld = career.competitions.beltsHeld.toMutableList()
        var newTitleDefences = career.competitions.titleDefences
        var worldBelts = world.belts.toMutableList()
        val beltNews = mutableListOf<NewsItem>()
        val heldByOpponent = world.belts.filter {
            it.holderName == opponent.name
        }
        if (outcome.playerWon && heldByOpponent.isNotEmpty()) {
            for (belt in heldByOpponent) {
                worldBelts.remove(belt)
                if (belt.org !in newBeltsHeld) newBeltsHeld += belt.org
                beltNews += NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = "${career.fighter.name} wins the " +
                        "${belt.org.displayName} title!",
                    body = "${opponent.name} hands over the " +
                        "${belt.org.displayName} belt after the defeat.",
                    kind = NewsKind.TITLE
                )
            }
        }
        if (outcome.playerWon && newBeltsHeld.isNotEmpty() &&
            opponent.rank <= 10
        ) {
            newTitleDefences += 1
        }
        if (!outcome.playerWon && !outcome.draw &&
            newBeltsHeld.isNotEmpty() && opponent.rank <= 5
        ) {
            val lostOrg = newBeltsHeld.first()
            newBeltsHeld.remove(lostOrg)
            worldBelts += BeltHolder(lostOrg, opponent.name)
            beltNews += NewsItem(
                month = world.month,
                year = world.year,
                headline = "${career.fighter.name} loses the " +
                    "${lostOrg.displayName} title!",
                body = "${opponent.name} takes the ${lostOrg.displayName} " +
                    "belt from the champion.",
                kind = NewsKind.TITLE
            )
        }
        if (newBeltsHeld != career.competitions.beltsHeld ||
            newTitleDefences != career.competitions.titleDefences
        ) {
            _career.value = updated.copy(
                competitions = career.competitions.copy(
                    beltsHeld = newBeltsHeld,
                    titleDefences = newTitleDefences
                )
            )
        }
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
            belts = worldBelts,
            news = beltNews + listOf(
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
        // Milestone 5: retired legends of the dynasty can train the son.
        return (TRAINER_POOL + career.dynastyTrainers)
            .filter { it.name != career.trainer?.name }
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

    // ---------- Milestone 5: promoters, stable, amateur, dynasty, saves ----------

    /** Signs a promoter: bigger purses, a cut of every purse, no manager cut. */
    fun signPromoter(promoter: Promoter) {
        val career = _career.value ?: return
        _career.value = career.copy(promoter = promoter)
    }

    /** Leaves the current promoter. The manager's 15% cut comes back. */
    fun leavePromoter() {
        val career = _career.value ?: return
        _career.value = career.copy(promoter = null)
    }

    /** Promoters the player can sign right now. */
    fun availablePromoters(): List<Promoter> {
        val career = _career.value ?: return emptyList()
        return com.titlechase.boxinglegacy.model.PROMOTER_POOL.filter {
            it.name != career.promoter?.name
        }
    }

    /** Sets the ring-walk entrance music and style. */
    fun setEntrance(music: EntranceMusic, style: EntranceStyle) {
        val career = _career.value ?: return
        _career.value = career.copy(
            entranceMusic = music,
            entranceStyle = style
        )
    }

    /** Active, in-their-prime fighters the player can sign to his stable. */
    fun stableCandidates(): List<RosterFighter> {
        val world = _world.value
        return world.fighters
            .filter { !it.retired && it.peakEnd >= world.year && it.rating in 55..70 }
            .shuffled(random)
            .take(5)
    }

    /** Signs a fighter to the stable. Costs a $500 signing fee. */
    fun signStableFighter(fighter: RosterFighter): Boolean {
        val career = _career.value ?: return false
        if (career.stable.size >= 3) return false
        if (career.cash < 500L) return false
        if (career.stable.any { it.name == fighter.name }) return false
        _career.value = career.copy(
            stable = career.stable + StableFighter(
                name = fighter.name,
                rating = fighter.rating,
                wins = fighter.wins,
                losses = fighter.losses,
                monthlyPurse = (fighter.rating * 10).toLong()
            ),
            cash = career.cash - 500L,
            netWorth = career.netWorth - 500L
        )
        return true
    }

    /** Releases a fighter from the stable. */
    fun releaseStableFighter(name: String) {
        val career = _career.value ?: return
        _career.value = career.copy(
            stable = career.stable.filter { it.name != name }
        )
    }

    /** Demands a rematch: heat rises and the opponent is pre-selected. */
    fun demandRematch(opponentName: String) {
        val career = _career.value ?: return
        _career.value = career.copy(
            rivalries = updateRivalry(
                career.rivalries,
                opponentName,
                (badBloodWith(opponentName) + 15).coerceAtMost(100)
            )
        )
        _preselectedOpponent.value = opponentName
        val world = _world.value
        _world.value = world.copy(
            news = listOf(
                NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = "${career.fighter.name} demands a " +
                        "rematch with $opponentName",
                    body = "The bad blood is not settled. " +
                        "${career.fighter.name} wants him again.",
                    kind = NewsKind.GENERAL
                )
            ) + world.news
        )
    }

    /**
     * Fights one amateur bout with a chosen training focus. Up to 5 bouts,
     * then the amateur phase ends. Returns null when the phase is over.
     */
    fun fightAmateurBout(focus: AttributeKey): com.titlechase.boxinglegacy.model.AmateurBoutResult? {
        val career = _career.value ?: return null
        val amateur = career.amateur
        if (!amateur.phaseActive || amateur.boutsFought >= 5) return null
        val oppRating = 55 + amateur.boutsFought * 3 + random.nextInt(0, 11)
        val won = simBout(random, playerRating(), oppRating)
        val newFighter = career.fighter.copy(
            attributes = career.fighter.attributes.plus(mapOf(focus to 1)),
            record = career.fighter.record.copy(
                wins = career.fighter.record.wins + if (won) 1 else 0,
                losses = career.fighter.record.losses + if (won) 0 else 1
            )
        )
        val boutsFought = amateur.boutsFought + 1
        val phaseOver = boutsFought >= 5
        _career.value = career.copy(
            fighter = newFighter,
            followers = career.followers + if (won) 5 else 0,
            amateur = amateur.copy(
                boutsFought = boutsFought,
                phaseActive = !phaseOver
            )
        )
        return com.titlechase.boxinglegacy.model.AmateurBoutResult(
            won = won,
            text = if (won) {
                "Won the amateur bout — $focus up by 1." +
                    if (phaseOver) " Amateur phase complete." else ""
            } else {
                "Lost the amateur bout — $focus up by 1 anyway." +
                    if (phaseOver) " Amateur phase complete." else ""
            }
        )
    }

    /**
     * Fights the Olympics: three bouts in August of an Olympic year.
     * Gold ends the amateur phase. Returns null when it is not an
     * Olympic August or the phase is over.
     */
    fun fightOlympics(): List<String>? {
        val career = _career.value ?: return null
        val amateur = career.amateur
        if (!amateur.phaseActive || career.month != 8 ||
            career.year % 4 != 0
        ) {
            return null
        }
        val lines = mutableListOf<String>()
        var wins = 0
        val ratings = listOf(60, 65, 70)
        for ((index, oppRating) in ratings.withIndex()) {
            val won = simBout(
                random, playerRating(), oppRating + random.nextInt(0, 6)
            )
            if (won) {
                wins++
                lines += "Olympic bout ${index + 1}: won."
            } else {
                lines += "Olympic bout ${index + 1}: lost."
                break
            }
        }
        val gold = wins == 3
        val newFighter = career.fighter.copy(
            record = career.fighter.record.copy(
                wins = career.fighter.record.wins + wins,
                losses = career.fighter.record.losses + if (gold) 0 else 1
            )
        )
        _career.value = career.copy(
            fighter = newFighter,
            followers = career.followers + if (gold) 1000 else wins * 20,
            amateur = amateur.copy(
                olympicGold = amateur.olympicGold || gold,
                phaseActive = !gold
            )
        )
        if (gold) {
            lines += "GOLD! ${career.fighter.name} is an Olympic champion!"
        }
        return lines
    }

    /** Retires into dynasty mode: son, trainer, promoter, or just the end. */
    fun retireToDynasty(mode: PostCareerMode) {
        val career = _career.value ?: return
        val legacy = legacyScore(career)
        val hof = legacy >= HALL_OF_FAME_THRESHOLD
        // The belts are vacated to the top active fighter in the world.
        if (career.competitions.beltsHeld.isNotEmpty()) {
            val top = _world.value.fighters.firstOrNull { !it.retired }
            if (top != null) {
                val vacated = career.competitions.beltsHeld.map { org ->
                    BeltHolder(org, top.name)
                }
                _world.value = _world.value.copy(
                    belts = _world.value.belts + vacated
                )
            }
        }
        when (mode) {
            PostCareerMode.SON -> {
                val fatherName = career.fighter.name
                val fatherFirst = fatherName.split(" ").firstOrNull()
                    ?: "Champ"
                val sonRandom = java.util.Random(
                    fatherName.hashCode().toLong()
                )
                val sonFighter = Fighter(
                    name = "$fatherName Jr.",
                    nickname = "Little $fatherFirst",
                    country = career.fighter.country,
                    countryCode = career.fighter.countryCode,
                    style = career.fighter.style,
                    stance = career.fighter.stance,
                    age = 18,
                    division = career.fighter.division,
                    origin = career.fighter.origin,
                    traits = career.fighter.traits,
                    attributes = Attributes(
                        power = 45 + sonRandom.nextInt(13),
                        speed = 45 + sonRandom.nextInt(13),
                        chin = 45 + sonRandom.nextInt(13),
                        defence = 45 + sonRandom.nextInt(13),
                        stamina = 45 + sonRandom.nextInt(13),
                        accuracy = 45 + sonRandom.nextInt(13),
                        heart = 45 + sonRandom.nextInt(13),
                        counterpunching = 45 + sonRandom.nextInt(13),
                        clinch = 45 + sonRandom.nextInt(13),
                        killerInstinct = 45 + sonRandom.nextInt(13),
                        recovery = 45 + sonRandom.nextInt(13),
                        durability = 45 + sonRandom.nextInt(13)
                    ),
                    record = Record(),
                    heightCm = career.fighter.heightCm,
                    weightLbs = career.fighter.weightLbs,
                    hometown = career.fighter.hometown,
                    talentLabel = if (hof) "Generational Talent" else "Gifted"
                )
                val bestKey = career.fighter.attributes.highestKey()
                val fatherSpecialty = when (bestKey) {
                    AttributeKey.POWER, AttributeKey.KILLER_INSTINCT ->
                        TrainerSpecialty.POWER
                    AttributeKey.SPEED, AttributeKey.ACCURACY,
                    AttributeKey.COUNTERPUNCHING ->
                        TrainerSpecialty.SPEED
                    AttributeKey.DEFENCE, AttributeKey.CHIN,
                    AttributeKey.DURABILITY, AttributeKey.RECOVERY ->
                        TrainerSpecialty.DEFENCE
                    else -> TrainerSpecialty.CONDITIONING
                }
                val fatherTrainer = Trainer(
                    name = fatherName,
                    tier = when {
                        legacy >= 1500 -> TrainerTier.LEGENDARY
                        legacy >= 1000 -> TrainerTier.EPIC
                        legacy >= 500 -> TrainerTier.ELITE
                        else -> TrainerTier.PRO
                    },
                    specialty = fatherSpecialty,
                    personality = TrainerPersonality.MOTIVATOR,
                    age = career.fighter.age,
                    quote = "I did it the hard way. Now I will show you how."
                )
                val sonCareer = newCareer(sonFighter, career.difficulty)
                    .copy(
                        rivalries = career.rivalries,
                        dynasty = DynastyState(
                            fatherName = fatherName,
                            fatherLegacy = legacy
                        ),
                        dynastyTrainers = career.dynastyTrainers +
                            fatherTrainer
                    )
                _career.value = sonCareer
            }
            PostCareerMode.TRAINER, PostCareerMode.PROMOTER -> {
                _career.value = career.copy(
                    retired = true,
                    hallOfFame = hof,
                    postCareer = mode
                )
            }
            PostCareerMode.NONE -> {
                _career.value = career.copy(
                    retired = true,
                    hallOfFame = hof
                )
            }
        }
    }

    // ---------- Milestone 5: file-based saves ----------

    /** Saves the current career and world into a slot (1-3). */
    fun saveGame(context: Context, slot: Int) {
        val career = _career.value ?: return
        SaveManager.save(context, slot, career, _world.value)
    }

    /** Loads a slot into the live game. Returns false when empty. */
    fun loadGame(context: Context, slot: Int): Boolean {
        val loaded = SaveManager.load(context, slot) ?: return false
        _career.value = loaded.first
        _world.value = loaded.second
        _fightSession.value = null
        _preselectedOpponent.value = null
        fightApplied = false
        return true
    }

    /** One-line summaries of the filled save slots (empty slots omitted). */
    fun listSaves(context: Context): List<SaveManager.SaveInfo> {
        return SaveManager.listSaves(context)
    }

    /** Deletes a save slot. */
    fun deleteSave(context: Context, slot: Int) {
        SaveManager.delete(context, slot)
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
