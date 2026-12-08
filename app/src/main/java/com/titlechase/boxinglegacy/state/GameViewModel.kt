package com.titlechase.boxinglegacy.state

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import com.titlechase.boxinglegacy.model.AmateurState
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.BracketRound
import com.titlechase.boxinglegacy.model.BracketRoundStatus
import com.titlechase.boxinglegacy.model.BeltHolder
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.ChampionshipRoadmap
import com.titlechase.boxinglegacy.model.CompetitionBracket
import com.titlechase.boxinglegacy.model.BusinessDef
import com.titlechase.boxinglegacy.model.BUSINESS_DEFS
import com.titlechase.boxinglegacy.model.BIG_BUY_DEFS
import com.titlechase.boxinglegacy.model.bigBuyMonthlyIncome
import com.titlechase.boxinglegacy.model.bigBuyMonthlyUpkeep
import com.titlechase.boxinglegacy.model.bigBuySellValue
import com.titlechase.boxinglegacy.model.livingExpensesFor
import com.titlechase.boxinglegacy.model.BuzzTier
import com.titlechase.boxinglegacy.model.CampFocus
import com.titlechase.boxinglegacy.model.CampLength
import com.titlechase.boxinglegacy.model.CampResult
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CompetitionState
import com.titlechase.boxinglegacy.model.CornerChoice
import com.titlechase.boxinglegacy.model.Challenge
import com.titlechase.boxinglegacy.model.ChallengeKind
import com.titlechase.boxinglegacy.model.CupStage
import com.titlechase.boxinglegacy.model.CupState
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.DynastyState
import com.titlechase.boxinglegacy.model.EntranceMusic
import com.titlechase.boxinglegacy.model.EntranceStyle
import com.titlechase.boxinglegacy.model.FightMethod
import com.titlechase.boxinglegacy.model.FightOutcome
import com.titlechase.boxinglegacy.model.FeedReply
import com.titlechase.boxinglegacy.model.FightPoster
import com.titlechase.boxinglegacy.model.FightRecord
import com.titlechase.boxinglegacy.model.FightSession
import com.titlechase.boxinglegacy.model.FightStrategy
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.FriendState
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.HALL_OF_FAME_THRESHOLD
import com.titlechase.boxinglegacy.model.IMPROMPTU_SCENARIOS
import com.titlechase.boxinglegacy.model.ImpromptuChoice
import com.titlechase.boxinglegacy.model.Injury
import com.titlechase.boxinglegacy.model.InjuryType
import com.titlechase.boxinglegacy.model.InterviewChoice
import com.titlechase.boxinglegacy.model.JUDGE_POOL
import com.titlechase.boxinglegacy.model.MatchupDanger
import com.titlechase.boxinglegacy.model.MAJOR_BELTS
import com.titlechase.boxinglegacy.model.LUXURY_DEFS
import com.titlechase.boxinglegacy.model.MARKET_ASSETS
import com.titlechase.boxinglegacy.model.MoneyEntry
import com.titlechase.boxinglegacy.model.MoneyLine
import com.titlechase.boxinglegacy.model.MonthSummary
import com.titlechase.boxinglegacy.model.NationsStage
import com.titlechase.boxinglegacy.model.NationsState
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.Opponent
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.OwnedBusiness
import com.titlechase.boxinglegacy.model.PostCareerMode
import com.titlechase.boxinglegacy.model.PrepChecklistItem
import com.titlechase.boxinglegacy.model.PressChoice
import com.titlechase.boxinglegacy.model.PROPERTY_DEFS
import com.titlechase.boxinglegacy.model.Promoter
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.RoadmapBeltRow
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.RoundPlan
import com.titlechase.boxinglegacy.model.SPONSOR_POOL
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.Sponsor
import com.titlechase.boxinglegacy.model.StableFighter
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.StyleMatchup
import com.titlechase.boxinglegacy.model.TRAINER_POOL
import com.titlechase.boxinglegacy.model.TournamentStage
import com.titlechase.boxinglegacy.model.TournamentState
import com.titlechase.boxinglegacy.model.Trainer
import com.titlechase.boxinglegacy.model.TrainerPersonality
import com.titlechase.boxinglegacy.model.TrainerSpecialty
import com.titlechase.boxinglegacy.model.TrainerTier
import com.titlechase.boxinglegacy.model.WeighInChoice
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.buzzTierFor
import com.titlechase.boxinglegacy.model.businessIncome
import com.titlechase.boxinglegacy.model.businessSellValue
import com.titlechase.boxinglegacy.model.businessUpgradeCost
import com.titlechase.boxinglegacy.model.callOutBlockedReason
import com.titlechase.boxinglegacy.model.legacyScore
import com.titlechase.boxinglegacy.model.luxurySellValue
import com.titlechase.boxinglegacy.model.marketPrice
import com.titlechase.boxinglegacy.model.maxLoan
import com.titlechase.boxinglegacy.model.monthName
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.model.onRematchCooldown
import com.titlechase.boxinglegacy.model.propertySellValue
import com.titlechase.boxinglegacy.model.purseFor
import com.titlechase.boxinglegacy.model.roundsForRank
import com.titlechase.boxinglegacy.model.sponsorMonthlyPay
import com.titlechase.boxinglegacy.model.toOpponent
import com.titlechase.boxinglegacy.model.careerGoals
import com.titlechase.boxinglegacy.model.isFighterOfYear
import com.titlechase.boxinglegacy.model.posterVenue
import com.titlechase.boxinglegacy.model.socialFeedPosts
import com.titlechase.boxinglegacy.sim.advanceWorld
import com.titlechase.boxinglegacy.sim.bestFromCountry
import com.titlechase.boxinglegacy.sim.campBaseDeltas
import com.titlechase.boxinglegacy.sim.decideFight
import com.titlechase.boxinglegacy.sim.generateWorld
import com.titlechase.boxinglegacy.sim.nationsTeamCanWin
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
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Fresh manager names offered when the old manager has moved on.
 * Hiring one is free — a new manager starts earning from the next
 * purse. Written for this game; none of these names are taken from
 * the game this one is modelled on.
 */
val FRESH_MANAGER_NAMES: List<String> = listOf(
    "Tommy Rourke",
    "Sal Vega",
    "Eddie Marsh",
    "Lou Crane",
    "Frank Doyle"
)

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
     * v2 accurate money: posts one exact money move to the ledger
     * (newest last, capped at 60) and returns the new ledger plus
     * the cash after the move. A zero move posts nothing — no
     * dollar ever appears or disappears without a ledger line.
     */
    private fun postMoney(
        ledger: List<MoneyEntry>,
        month: Int,
        year: Int,
        cash: Long,
        label: String,
        amount: Long
    ): Pair<List<MoneyEntry>, Long> {
        if (amount == 0L) return ledger to cash
        val newCash = cash + amount
        val updated = ledger + MoneyEntry(
            month = month,
            year = year,
            label = label,
            amount = amount,
            balanceAfter = newCash
        )
        val capped = if (updated.size > 60) updated.takeLast(60) else updated
        return capped to newCash
    }

    /**
     * v2.1 injury consistency: pushes every booked fight that falls
     * inside the recovery window to the first month after recovery
     * completes, keeping opponent, venue, purse inputs and belts.
     * [currentKey] is year*12+month now; recovery completes at
     * currentKey + monthsLeft (one advance per month left). No two
     * fights land in the same month: a clash bumps the later one a
     * month further. Appends one note per moved fight.
     */
    private fun postponeInjuredFights(
        fights: List<ScheduledFight>,
        injury: Injury?,
        currentKey: Int,
        notes: MutableList<String>
    ): List<ScheduledFight> {
        if (injury == null) return fights
        val earliestKey = currentKey + injury.monthsLeft
        val sorted = fights.sortedBy { it.monthKey() }
        val usedKeys = mutableSetOf<Int>()
        return sorted.map { fight ->
            var key = fight.monthKey()
            if (key < earliestKey) {
                key = earliestKey
                while (key in usedKeys) key += 1
                val month = (key - 1) % 12 + 1
                val year = (key - 1) / 12
                notes += "vs ${fight.opponentName} moved to " +
                    "${monthName(month)} $year while your " +
                    "${injury.type.displayName.lowercase()} heals."
                fight.copy(month = month, year = year)
            } else {
                fight
            }.also { usedKeys += it.monthKey() }
        }.sortedBy { it.monthKey() }
    }

    /**
     * v2.1 records: the record-book labels the player has just
     * reached #1 in, against the live roster's current #1 in each
     * category. Only labels not already in [CareerState.newRecords]
     * are returned, so a standing #1 is celebrated once.
     */
    private fun detectNewRecords(career: CareerState): List<String> {
        val record = career.fighter.record
        val roster = _world.value.fighters
        val found = mutableListOf<String>()
        fun check(label: String, playerValue: Double, topValue: Double) {
            if (playerValue > 0 && playerValue >= topValue &&
                label !in career.newRecords
            ) {
                found += label
            }
        }
        check(
            "Most career wins",
            record.wins.toDouble(),
            (roster.maxOfOrNull { it.wins } ?: 0).toDouble()
        )
        check(
            "Most career knockouts",
            record.kos.toDouble(),
            (roster.maxOfOrNull { it.kos } ?: 0).toDouble()
        )
        if (record.wins >= 10) {
            val bestPct = roster.filter { it.wins >= 10 }
                .maxOfOrNull { it.kos.toDouble() / it.wins } ?: 0.0
            check(
                "Highest KO percentage",
                record.kos.toDouble() / record.wins,
                bestPct
            )
        }
        check(
            "Most career fights",
            (record.wins + record.losses + record.draws).toDouble(),
            (roster.maxOfOrNull {
                it.wins + it.losses + it.draws
            } ?: 0).toDouble()
        )
        val total = record.wins + record.losses + record.draws
        if (total >= 15) {
            val bestPct = roster.filter {
                it.wins + it.losses + it.draws >= 15
            }.maxOfOrNull {
                it.wins.toDouble() / (it.wins + it.losses + it.draws)
            } ?: 0.0
            check(
                "Best win percentage",
                record.wins.toDouble() / total,
                bestPct
            )
        }
        return found
    }

    /**
     * v2.1 awards: the year's award the player won, by the same
     * rules the Awards screen computes live — Fighter of the Year
     * first (see Goals.kt), then Young Fighter, then KO of the
     * Year. Null when the player won none of the three.
     */
    private fun awardWonThisYear(career: CareerState, year: Int): String? {
        val world = _world.value
        if (isFighterOfYear(career, world)) {
            return "Fighter of the Year ($year)"
        }
        val player = career.fighter
        if (player.age <= 25 && player.record.wins >= 5) {
            val youngestRoster = world.fighters
                .filter { year - it.birthYear <= 25 && it.wins >= 5 }
                .minOfOrNull { year - it.birthYear }
            if (youngestRoster == null || player.age < youngestRoster) {
                return "Young Fighter ($year)"
            }
        }
        if (player.record.wins >= 10) {
            val playerPct = player.record.kos.toDouble() / player.record.wins
            val bestPct = world.fighters.filter { it.wins >= 10 }
                .maxOfOrNull { it.kos.toDouble() / it.wins } ?: -1.0
            if (playerPct >= bestPct) {
                return "KO of the Year ($year)"
            }
        }
        return null
    }

    /** v2.1: clears the new-records celebration list. */
    fun clearNewRecords() {
        val career = _career.value ?: return
        _career.value = career.copy(newRecords = emptyList())
    }

    /** v2.1: dismisses the latest-award banner. */
    fun dismissAwardBanner() {
        val career = _career.value ?: return
        _career.value = career.copy(latestAward = null)
    }

    /** v2.1 instinct moment: GO ALL OUT — the next round is fought
     * All Out KO. The prompt itself is dismissed. */
    fun instinctGoAllOut() {
        val session = _fightSession.value ?: return
        _fightSession.value = session.copy(
            instinctPrompt = false,
            instinctAllOut = true
        )
    }

    /** v2.1 instinct moment: stay patient — dismisses the prompt. */
    fun dismissInstinctPrompt() {
        val session = _fightSession.value ?: return
        _fightSession.value = session.copy(instinctPrompt = false)
    }

    /**
     * v2.1 vacant belt: the highest-ranked available contender for
     * a vacant belt — top 10 in the world, not already booked, not
     * the player. Null when nobody qualifies.
     */
    private fun vacantBeltOpponent(): Opponent? {
        val career = _career.value ?: return null
        val booked = career.scheduledFights.map { it.opponentName }.toSet()
        val world = _world.value
        val contender = world.fighters
            .withIndex()
            .filter { (index, fighter) ->
                index + 1 <= 10 && fighter.name !in booked && !fighter.retired
            }
            .maxByOrNull { (_, fighter) -> fighter.rating }
            ?: return null
        val (index, roster) = contender
        return roster.toOpponent(index + 1, career.year)
    }

    /**
     * v2.1 vacant belt: books a fight for a vacant belt against the
     * highest-ranked available contender. Only when the player is
     * ranked top 10 and the belt is actually vacant. Returns false
     * when there is no vacant belt, the player is not top 10, or no
     * contender is available.
     */
    fun arrangeVacantBeltFight(org: BeltOrg): Boolean {
        val career = _career.value ?: return false
        if (org !in career.vacantBelts) return false
        if (career.rank > 10) return false
        val opponent = vacantBeltOpponent() ?: return false
        val currentKey = career.year * 12 + career.month
        val lastBookedKey = career.scheduledFights
            .maxOfOrNull { it.monthKey() } ?: currentKey
        var fightKey = maxOf(currentKey + 2, lastBookedKey + 1)
        // v2.1 injury: never book inside the recovery window.
        val injury = career.injury
        if (injury != null) {
            fightKey = maxOf(fightKey, currentKey + injury.monthsLeft)
        }
        val fightMonth = (fightKey - 1) % 12 + 1
        val fightYear = (fightKey - 1) / 12
        val venue = posterVenue(opponent.name)
        val scheduled = ScheduledFight(
            opponentName = opponent.name,
            opponentRecord = opponent.recordText(),
            opponentRank = opponent.rank,
            opponentStyle = opponent.style,
            month = fightMonth,
            year = fightYear,
            venue = venue,
            beltsAtStake = listOf(org.displayName),
            vacantBeltOrg = org.displayName
        )
        _career.value = career.copy(
            scheduledFights = (career.scheduledFights + scheduled)
                .sortedBy { it.monthKey() }
        )
        showNotice(
            "Vacant ${org.displayName} belt on the line: vs " +
                "${opponent.name} — ${scheduled.dateLine()}"
        )
        autosave()
        return true
    }

    /** v2.1 crowd: starts the crowd bed at fight start / big moments. */
    private fun crowdStart() {
        val context = appContext ?: return
        try {
            SoundEffects.playCrowd(context)
        } catch (_: Exception) {
        }
    }

    /** v2.1 crowd: stops the crowd bed at fight end. */
    private fun crowdStop() {
        try {
            SoundEffects.stopCrowd()
        } catch (_: Exception) {
        }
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
            val summary = advanceManagerMonth(current)
            autosave()
            return summary
        }
        val newCondition = (current.condition + 10).coerceAtMost(100)

        // ---- Milestone 5: competitions and the stable ----
        val compResult = processCompetitions(current, newMonth, newYear)

        // ---- Finance: sponsors age, businesses pay, home upkeep,
        // savings and loans earn interest, markets move ----
        val finance = financeMonth(current, newMonth, newYear)

        // ---- Money, in order: income first, then costs. Every
        // dollar moves through the ledger, and every step lands on
        // the month summary's money lines, so the player can see
        // exactly where the money went. A bill the cash cannot
        // cover is never paid by going negative: it is recorded
        // unpaid, and the person owed it hears about it.
        val notes = mutableListOf<String>()
        notes += compResult.notes
        notes += finance.notes

        // ---- v2 challenges: new challenges arrive, old ones age,
        // mandatories warn and strip. Runs on the competitions
        // result, so a strip sees the month's belts.
        val challengeResult = processChallenges(
            current, compResult.competitions, newMonth, newYear
        )
        notes += challengeResult.notes
        val moneyLines = mutableListOf<MoneyLine>()
        val moneyNews = mutableListOf<NewsItem>()
        var ledger = current.moneyLedger
        var cash = current.cash

        fun record(label: String, amount: Long) {
            val posted = postMoney(ledger, newMonth, newYear, cash, label, amount)
            ledger = posted.first
            cash = posted.second
            if (amount != 0L) moneyLines += MoneyLine(label, amount)
        }

        // (a) Income already in the month: sponsors, prizes, business
        // pay, and any gift from a friend.
        // Sponsors pay monthly, scaled by fan buzz and by loyalty:
        // every month a sponsor stays, they pay 5% more (capped +50%).
        val buzz = buzzTierFor(current.followers, current.winStreak)
        var sponsorPay = 0L
        for (sponsor in current.sponsors) {
            val pay = sponsorMonthlyPay(
                sponsor,
                current.sponsorMonths[sponsor.name] ?: 0,
                buzz
            )
            if (pay > 0) {
                record("Sponsor — ${sponsor.name}", pay)
                sponsorPay += pay
            }
        }
        if (sponsorPay > 0) {
            notes += "Sponsors paid $$sponsorPay this month (${buzz.displayName})."
        }
        for (line in compResult.moneyLines) record(line.label, line.amount)
        for (line in finance.incomeLines) record(line.label, line.amount)

        // (b) Living expenses: they grow with fame — $200 at the
        // start, up to $1,000 for a famous champion (v2.3 item 55).
        // Or whatever cash is left when the month has been hard.
        val livingDue = livingExpensesFor(current.followers)
        val livingPaid = minOf(cash, livingDue)
        record("Living expenses", -livingPaid)
        if (livingPaid < livingDue) {
            notes += "Living costs ran short this month — you paid " +
                "$$livingPaid of the $$livingDue and went without the rest."
        }

        // (c) Gym fee for the month.
        val gymFee = current.gymLevel.monthlyFee
        if (gymFee > 0L) {
            if (cash >= gymFee) {
                record("Gym — ${current.gymLevel.displayName}", -gymFee)
            } else {
                notes += "The gym fee ($$gymFee) went unpaid this month — " +
                    "the bill is still waiting."
            }
        }

        // Home upkeep, from the finance step: a cost, paid after the
        // living costs and the gym.
        for (line in finance.costLines) {
            if (cash >= -line.amount) {
                record(line.label, line.amount)
            } else {
                notes += "${line.label} went unpaid this month — " +
                    "there was not enough cash to cover it."
            }
        }

        // (d) Retainers: trainer, cutman, doctor. One unpaid month
        // warns; the second month they leave — except the trainer,
        // who waits a third month when the bond is 50 or better.
        // Losses never cost him his place: unpaid wages are the
        // only thing that can end the partnership.
        var trainer = current.trainer
        var trainerBond = current.trainerBond
        var trainerBondCutUsed = current.trainerBondCutUsed
        var trainerUnpaid = current.trainerUnpaidMonths
        if (trainer != null) {
            val fee = trainer.monthlyFee
            if (cash >= fee) {
                record("Trainer — ${trainer.name}", -fee)
                trainerUnpaid = 0
            } else {
                trainerUnpaid = current.trainerUnpaidMonths + 1
                notes += "You couldn't pay your trainer ${trainer.name} " +
                    "this month — $$fee still owed."
                moneyNews += NewsItem(
                    month = newMonth,
                    year = newYear,
                    headline = "${trainer.name} went unpaid this month",
                    body = "The trainer's $$fee monthly fee could not " +
                        "be covered. Pay up soon, or he will have to " +
                        "move on.",
                    kind = NewsKind.MONEY
                )
                val limit = if (current.trainerBond >= 50) 3 else 2
                if (trainerUnpaid >= limit) {
                    val name = trainer.name
                    notes += "$name has left the team — $trainerUnpaid " +
                        "months without pay. The bond only ever grew; " +
                        "the wages are what ended it."
                    moneyNews += NewsItem(
                        month = newMonth,
                        year = newYear,
                        headline = "$name has left the team",
                        body = "$name waited $trainerUnpaid months " +
                            "without pay and has moved on. A cheaper " +
                            "trainer can be hired on the Finance " +
                            "Trainer tab.",
                        kind = NewsKind.MONEY
                    )
                    trainer = null
                    trainerBond = 0
                    trainerBondCutUsed = false
                    trainerUnpaid = 0
                }
            }
        }
        var cutmanLevel = current.cutmanLevel
        var cutmanUnpaid = current.cutmanUnpaidMonths
        if (cutmanLevel != StaffLevel.NONE) {
            val fee = cutmanLevel.monthlyFee
            if (cash >= fee) {
                record("Cutman (${cutmanLevel.displayName})", -fee)
                cutmanUnpaid = 0
            } else {
                cutmanUnpaid = current.cutmanUnpaidMonths + 1
                notes += "You couldn't pay your cutman this month — " +
                    "$$fee still owed."
                if (cutmanUnpaid >= 2) {
                    notes += "Your cutman has left — two months " +
                        "without pay. Hire a cheaper one on the " +
                        "Finance Trainer tab."
                    cutmanLevel = StaffLevel.NONE
                    cutmanUnpaid = 0
                }
            }
        }
        var doctorLevel = current.doctorLevel
        var doctorUnpaid = current.doctorUnpaidMonths
        if (doctorLevel != StaffLevel.NONE) {
            val fee = doctorLevel.monthlyFee
            if (cash >= fee) {
                record("Doctor (${doctorLevel.displayName})", -fee)
                doctorUnpaid = 0
            } else {
                doctorUnpaid = current.doctorUnpaidMonths + 1
                notes += "You couldn't pay your doctor this month — " +
                    "$$fee still owed."
                if (doctorUnpaid >= 2) {
                    notes += "Your doctor has left — two months " +
                        "without pay. Hire a cheaper one on the " +
                        "Finance Trainer tab."
                    doctorLevel = StaffLevel.NONE
                    doctorUnpaid = 0
                }
            }
        }

        // The manager: three months with no purse and he moves on —
        // a manager who earns nothing finds another fighter.
        var managerName = current.managerName
        var monthsWithoutPurse = current.monthsWithoutPurse + 1
        if (managerName != "None" && monthsWithoutPurse >= 3) {
            notes += "$managerName has moved on — three months with " +
                "no purse to earn from. A new manager can be hired " +
                "free on the Finance Sponsors tab."
            moneyNews += NewsItem(
                month = newMonth,
                year = newYear,
                headline = "$managerName has moved on",
                body = "Three months with no purse, so the manager " +
                    "has found another fighter. A new one can be " +
                    "hired free on the Finance Sponsors tab.",
                kind = NewsKind.MONEY
            )
            managerName = "None"
            monthsWithoutPurse = 0
        }

        // ---- Injury: the doctor speeds recovery ----
        var injury = current.injury
        if (injury != null) {
            val recovery = when (doctorLevel) {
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

        // ---- Ageing: on the January rollover ----
        val newAge = if (isJanuaryRollover) {
            current.fighter.age + 1
        } else {
            current.fighter.age
        }
        val agedFighter = applyAgeing(current.fighter, newAge)

        // v2.1: a fight booked inside the recovery window moves to
        // the first month after recovery completes.
        var scheduledFights = compResult.scheduledFights
        if (injury != null) {
            scheduledFights = postponeInjuredFights(
                scheduledFights, injury, newYear * 12 + newMonth, notes
            )
        }

        // v2.1: on the January rollover, the year just ended can win
        // the player an annual award, by the Awards screen's rules.
        val awardWon = if (isJanuaryRollover) {
            awardWonThisYear(current, current.year)
        } else {
            null
        }
        // v2.1: a new #1 in the record book is celebrated once.
        val newRecordLabels = detectNewRecords(current)

        val finalCash = cash
        val finalCondition = (newCondition + finance.recoveryBonus)
            .coerceAtMost(100)

        val updated = current.copy(
            fighter = agedFighter,
            month = newMonth,
            year = newYear,
            condition = finalCondition,
            cash = finalCash,
            netWorth = (finalCash + finance.savings - finance.loan)
                .coerceAtLeast(0L),
            followers = (current.followers + Random.nextInt(0, 4) +
                compResult.followersDelta + finance.followersDelta +
                challengeResult.followersDelta)
                .coerceAtLeast(0),
            injury = injury,
            trainer = trainer,
            trainerName = trainer?.name ?: "None",
            trainerBond = trainerBond,
            trainerBondCutUsed = trainerBondCutUsed,
            trainerUnpaidMonths = trainerUnpaid,
            cutmanLevel = cutmanLevel,
            cutmanUnpaidMonths = cutmanUnpaid,
            doctorLevel = doctorLevel,
            doctorUnpaidMonths = doctorUnpaid,
            managerName = managerName,
            monthsWithoutPurse = monthsWithoutPurse,
            moneyLedger = ledger,
            campDoneThisMonth = false,
            lastCampSparringStyle = null,
            competitions = challengeResult.competitions,
            stable = compResult.stable,
            scheduledFights = scheduledFights,
            vacantBelts = challengeResult.vacantBelts,
            latestAward = awardWon ?: current.latestAward,
            newRecords = current.newRecords + newRecordLabels,
            sponsorMonths = finance.sponsorMonths,
            marketHoldings = finance.marketHoldings,
            marketReturns = finance.marketReturns,
            marketInvested = finance.marketInvested,
            savings = finance.savings,
            loan = finance.loan,
            morale = finance.morale,
            friends = finance.friends,
            familyMonthKey = finance.familyMonthKey,
            familySent = finance.familySent,
            // v2 challenges: the pending list, the grudges they
            // heated, and the goodwill they cost or earned.
            challenges = challengeResult.challenges,
            rivalries = challengeResult.rivalries,
            socialGoodwill = (current.socialGoodwill +
                challengeResult.goodwillDelta).coerceIn(-100, 100)
        )

        // v2.3 item 54: the old world's belts, captured before the
        // world turns, so the vacancy sync below can tell a newly
        // vacant belt from one that was already vacant.
        val oldBelts = _world.value.belts
        val newWorld = advanceWorld(_world.value)

        // v2.2 overdue fights — the advance-month guard. A booked
        // fight left unfought past its month is forfeited HERE, when
        // the month turns: the booking leaves the list, the loss
        // goes on the record, and the player is told plainly in the
        // month summary, the news and a notice. The month still
        // turns, but no stale booking ever survives it, so the same
        // man can never be fought twice for a fresh purse.
        // Tournament bouts were already forfeited inside
        // processCompetitions; only ordinary bookings reach here.
        // A live fight-week session for a forfeited bout is cleared
        // too, so a fight already lost on paper cannot then be
        // fought for a second result.
        val overdueOrdinary = updated.scheduledFights.filter {
            it.tournamentTag == null &&
                it.monthKey() < newYear * 12 + newMonth
        }
        val forfeitResult = forfeitBookings(
            updated, overdueOrdinary, newMonth, newYear
        )
        val settled = forfeitResult.career
        notes += forfeitResult.notes
        if (_fightSession.value != null &&
            forfeitResult.forfeited.any {
                it.opponentName == _fightSession.value?.opponent?.name
            }
        ) {
            clearFight()
        }

        // v2 scheduling: a booked fight whose month has arrived is
        // fight week — the month summary says so, and the dashboard
        // banner offers the weigh-in.
        val dueFight = settled.scheduledFights
            .filter { it.monthKey() == newYear * 12 + newMonth }
            .minByOrNull { it.monthKey() }
        if (dueFight != null) {
            notes += "🥊 FIGHT WEEK — vs ${dueFight.opponentName} at " +
                "${dueFight.venue}. Time to weigh in!"
        }

        // v2.3 item 54: belts the world left vacant. A major belt
        // with no holder in the new world is vacant — the player can
        // fight for it as a top-10 contender. Sync the player's
        // vacant list both ways: add newly vacant majors (with news
        // only the first month), drop ones that now have a holder.
        val heldByPlayer = settled.competitions.beltsHeld.toSet()
        val bookedVacantOrgs = settled.scheduledFights
            .mapNotNull { it.vacantBeltOrg }
            .mapNotNull { name ->
                BeltOrg.values().firstOrNull { it.displayName == name }
            }.toSet()
        var syncedVacant = settled.vacantBelts.toMutableList()
        val vacancyNews = mutableListOf<NewsItem>()
        for (org in MAJOR_BELTS) {
            val hasHolder = newWorld.belts.any { it.org == org }
            val hadHolder = oldBelts.any { it.org == org }
            if (!hasHolder && org !in heldByPlayer &&
                org !in syncedVacant
            ) {
                syncedVacant += org
                if (hadHolder) {
                    val oldHolder = oldBelts.firstOrNull {
                        it.org == org
                    }?.holderName ?: "The champion"
                    vacancyNews += NewsItem(
                        month = newMonth,
                        year = newYear,
                        headline = "The ${org.displayName} belt is vacant",
                        body = "$oldHolder is gone and no new champion " +
                            "was crowned — a top-10 fighter can fight " +
                            "for the vacant ${org.displayName} belt.",
                        kind = NewsKind.TITLE
                    )
                    notes += "The ${org.displayName} belt is vacant — " +
                        "a top-10 fighter can fight for it."
                }
            } else if (hasHolder && org in syncedVacant &&
                org !in bookedVacantOrgs
            ) {
                syncedVacant -= org
            }
        }
        // A belt with a vacant-belt fight already booked keeps its
        // vacancy even if January crowned a holder for it — the
        // booked fight's claim wins.
        val newWorldBelts = newWorld.belts.filter { belt ->
            belt.org !in bookedVacantOrgs ||
                belt.holderName == settled.fighter.name
        }

        _career.value = settled.copy(vacantBelts = syncedVacant)
        _world.value = newWorld.copy(
            belts = newWorldBelts,
            news = challengeResult.news + compResult.news +
                finance.news + moneyNews + forfeitResult.news +
                vacancyNews + newWorld.news
        )

        // ---- Impromptu interview: about a third of months ----
        val interview = if (random.nextDouble() < 0.35) {
            IMPROMPTU_SCENARIOS.random(random)
        } else {
            null
        }

        // The month is done and the career is saved: the player never
        // loses progress because they forgot to save manually.
        autosave()
        // Milestone 6 (v2): a new month can complete a goal.
        checkGoals()
        // v2.1: an annual award, or a new #1 in the record book, is
        // celebrated through the notice queue, in order.
        if (awardWon != null) {
            showNotice("🏆 You won $awardWon!")
        }
        if (newRecordLabels.isNotEmpty()) {
            showNotice(
                "🏆 NEW RECORD! ${newRecordLabels.joinToString(", ")} — " +
                    "you are #1."
            )
        }
        // v2.2: a forfeited fight is told plainly, after the
        // autosave, so the autosave note does not overwrite it.
        if (forfeitResult.notice != null) {
            showNotice(forfeitResult.notice!!)
        }
        // v2 challenges: a new challenge, a mandatory warning, or a
        // stripped belt is the month's biggest news. It goes out
        // after the autosave and the goal notices, so it is the note
        // the player actually sees on the dashboard.
        if (challengeResult.notice != null) {
            showNotice(challengeResult.notice!!)
        }
        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = moneyLines.sumOf { it.amount },
            conditionChange = finalCondition - current.condition,
            ageChanged = isJanuaryRollover,
            headlines = (compResult.news + finance.news + newWorld.news)
                .take(3).map { it.headline },
            rankChange = 0,
            interview = interview,
            notes = notes,
            moneyLines = moneyLines
        )
    }

    /**
     * Monthly finance processing: sponsors age one month (loyalty
     * builds), goodwill trickles into followers, businesses pay,
     * the home takes upkeep and gives recovery, savings earn 1%
     * interest, loans charge 2%, every market moves and the biggest
     * mover makes money news, morale drifts back toward 70, and a
     * close friend may slip the player a small gift.
     */
    private data class FinanceOutcome(
        val cashDelta: Long,
        val followersDelta: Int,
        val recoveryBonus: Int,
        val notes: List<String>,
        val news: List<NewsItem>,
        val sponsorMonths: Map<String, Int>,
        val marketHoldings: Map<String, Int>,
        val marketReturns: Map<String, Double>,
        val marketInvested: Long,
        val savings: Long,
        val loan: Long,
        val morale: Int,
        val friends: List<FriendState>,
        val familyMonthKey: Int,
        val familySent: Long,
        /** v2 accurate money: this month's money in and out, split
         * so advanceMonth can pay income before costs. The two
         * lists always add up to cashDelta. */
        val incomeLines: List<MoneyLine> = emptyList(),
        val costLines: List<MoneyLine> = emptyList()
    )

    private fun financeMonth(
        current: CareerState,
        newMonth: Int,
        newYear: Int
    ): FinanceOutcome {
        val notes = mutableListOf<String>()
        var cashDelta = 0L
        var followersDelta = 0

        // Sponsors: age one month; goodwill wins or costs fans.
        val sponsorMonths = current.sponsorMonths.toMutableMap()
        var goodwillTotal = 0
        for (sponsor in current.sponsors) {
            sponsorMonths[sponsor.name] =
                (sponsorMonths[sponsor.name] ?: 0) + 1
            goodwillTotal += sponsor.goodwill
        }
        if (goodwillTotal != 0) {
            followersDelta += goodwillTotal
            if (goodwillTotal < 0) {
                notes += "A controversial sponsor cost you " +
                    "${-goodwillTotal} fans this month."
            }
        }

        // Businesses pay their monthly income.
        var businessIncomeTotal = 0L
        for (owned in current.businesses) {
            val def = BUSINESS_DEFS.find { it.id == owned.id }
                ?: continue
            businessIncomeTotal += businessIncome(def, owned.level)
        }
        val incomeLines = mutableListOf<MoneyLine>()
        val costLines = mutableListOf<MoneyLine>()
        if (businessIncomeTotal > 0) {
            cashDelta += businessIncomeTotal
            incomeLines += MoneyLine("Business income", businessIncomeTotal)
            notes += "Your businesses paid $$businessIncomeTotal."
        }

        // Home: upkeep out, recovery in.
        var recoveryBonus = 0
        val home = current.homeId?.let { id ->
            PROPERTY_DEFS.find { it.id == id }
        }
        if (home != null) {
            cashDelta -= home.upkeep
            costLines += MoneyLine("Home upkeep (${home.name})", -home.upkeep)
            recoveryBonus = home.recoveryBonus
            if (home.upkeep > 0) {
                notes += "Home upkeep: -$${home.upkeep} (${home.name})."
            }
        }

        // v2.3 item 55: big buys — monthly upkeep out, arena income
        // in. Upkeep rides the cost lines, so it is paid with the
        // same can't-pay → note pattern as home upkeep.
        val bigBuyUpkeep = bigBuyMonthlyUpkeep(current.bigBuysOwned)
        if (bigBuyUpkeep > 0) {
            cashDelta -= bigBuyUpkeep
            costLines += MoneyLine("Big buys upkeep", -bigBuyUpkeep)
            notes += "Big buys upkeep: -$$bigBuyUpkeep."
        }
        val bigBuyIncome = bigBuyMonthlyIncome(current.bigBuysOwned)
        if (bigBuyIncome > 0) {
            cashDelta += bigBuyIncome
            incomeLines += MoneyLine("Arena income", bigBuyIncome)
            notes += "Your arena paid $$bigBuyIncome."
        }

        // Savings earn 1% a month; loans charge 2%.
        var savings = current.savings
        if (savings > 0) {
            val interest = savings / 100
            if (interest > 0) savings += interest
        }
        var loan = current.loan
        if (loan > 0) {
            val interest = (loan * 2) / 100
            loan += interest
            notes += "Loan interest: $$interest added to what you owe."
        }

        // Markets move. The biggest mover makes money news, so the
        // News tab and the Markets tab are connected.
        val marketReturns = current.marketReturns.toMutableMap()
        var biggest: Pair<String, Double>? = null
        for (asset in MARKET_ASSETS) {
            val move = (random.nextDouble() * 2 - 1) * asset.volatility
            val updated = (marketReturns[asset.id] ?: 0.0) + move
            marketReturns[asset.id] = updated
            if (biggest == null || kotlin.math.abs(move) >
                kotlin.math.abs(biggest.second)
            ) {
                biggest = asset.id to move
            }
        }
        val moneyNews = mutableListOf<NewsItem>()
        val (assetId, move) = biggest ?: ("" to 0.0)
        val asset = MARKET_ASSETS.find { it.id == assetId }
        if (asset != null && kotlin.math.abs(move) > 0.03) {
            val direction = if (move > 0) "surges" else "slides"
            val pct = (kotlin.math.abs(move) * 100).toInt()
            moneyNews += NewsItem(
                headline = "${asset.name} $direction $pct% " +
                    "on the markets",
                body = if (move > 0) {
                    "Investors piled into ${asset.name} this month. " +
                        "Holders are smiling."
                } else {
                    "${asset.name} lost ground this month. " +
                        "Holders are feeling it."
                },
                kind = NewsKind.MONEY,
                month = newMonth,
                year = newYear
            )
        }

        // Morale drifts back toward 70; a rough month drags it down.
        var morale = current.morale
        morale = when {
            morale < 70 -> (morale + 1).coerceAtMost(70)
            morale > 70 -> (morale - 1).coerceAtLeast(70)
            else -> morale
        }
        if (current.condition < 40) morale = (morale - 1).coerceAtLeast(0)

        // A close friend may slip the player a small gift.
        val friends = current.friends.toMutableList()
        val closeFriend = friends.filter { it.closeness >= 60 }
            .randomOrNull(random)
        if (closeFriend != null && random.nextDouble() < 0.25) {
            cashDelta += 50
            incomeLines += MoneyLine("Gift from ${closeFriend.name}", 50L)
            notes += "${closeFriend.name} slipped you \$50 " +
                "for the gym fund."
        }

        return FinanceOutcome(
            cashDelta = cashDelta,
            followersDelta = followersDelta,
            recoveryBonus = recoveryBonus,
            notes = notes,
            news = moneyNews,
            sponsorMonths = sponsorMonths,
            marketHoldings = current.marketHoldings,
            marketReturns = marketReturns,
            marketInvested = current.marketInvested,
            savings = savings,
            loan = loan,
            morale = morale,
            friends = friends,
            familyMonthKey = current.familyMonthKey,
            familySent = current.familySent,
            incomeLines = incomeLines,
            costLines = costLines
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
        val notes: List<String>,
        /** v2 accurate money: this month's prize and stable-cut
         * income, so advanceMonth can ledger it in order. The
         * lines always add up to cashDelta. */
        val moneyLines: List<MoneyLine> = emptyList(),
        /** v2 competitions: forfeited tournament bouts leave the
         * booked list here, so advanceMonth can carry it. */
        val scheduledFights: List<ScheduledFight> = emptyList()
    )

    /**
     * Runs the month's competitions on the staggered calendar. At most one
     * competition runs in any month: Cup Jan-Mar, Tournament May-Jul,
     * Nations Cup Nov-Dec every 2 years. The belts run all year through
     * normal fights (see finishFight).
     */
    // ---------- v2 competitions: real bouts, explicit call-ups ----------

    /** The roster fighter as a fight-night opponent. */
    private fun opponentFor(roster: RosterFighter, year: Int): Opponent {
        val rank = _world.value.rankOf(roster.name)
            ?: (_world.value.fighters.indexOf(roster) + 1)
        return roster.toOpponent(rank, year)
    }

    /** A seeded tournament opponent in a rating band — never already
     * booked, never already fought this year. Falls back to any
     * available fighter when the band is empty. */
    private fun seededOpponent(
        career: CareerState,
        year: Int,
        minRating: Int,
        maxRating: Int
    ): RosterFighter? {
        val world = _world.value
        val booked = career.scheduledFights.map { it.opponentName }.toSet()
        val foughtThisYear = career.fightHistory
            .filter { it.year == year }
            .map { it.opponentName }.toSet()
        val pool = world.fighters.filter { fighter ->
            !fighter.retired && fighter.peakEnd >= year &&
                fighter.rating in minRating..maxRating &&
                fighter.name !in booked &&
                fighter.name !in foughtThisYear
        }
        return pool.randomOrNull(random)
            ?: world.fighters.filter { fighter ->
                !fighter.retired && fighter.peakEnd >= year &&
                    fighter.name !in booked &&
                    fighter.name !in foughtThisYear
            }.randomOrNull(random)
    }

    /** A group opponent from the top 8, not already fought or booked. */
    private fun top8Bout(
        base: CareerState,
        month: Int,
        nextTag: String
    ): CareerState? {
        val world = _world.value
        val booked = base.scheduledFights.map { it.opponentName }.toSet()
        val fought = base.fightHistory.filter { it.year == base.year }
            .map { it.opponentName }.toSet()
        val pick = topFighters(world.fighters, 8, base.year)
            .firstOrNull { it.name !in booked && it.name !in fought }
            ?: return null
        return scheduleTournamentBout(
            base, opponentFor(pick, base.year), month, base.year, nextTag
        )
    }

    /**
     * Books a tournament bout for a fixed month. A plain fight
     * already booked for that month moves one month later (and so
     * on down the line) — never two fights in the same month, and
     * the tournament bout always keeps its month.
     */
    private fun scheduleTournamentBout(
        career: CareerState,
        opponent: Opponent,
        month: Int,
        year: Int,
        tag: String
    ): CareerState {
        val targetKey = year * 12 + month
        var fights = career.scheduledFights
        var bumpKey = targetKey
        while (fights.any {
            it.monthKey() == bumpKey && it.tournamentTag == null
        }) {
            fights = fights.map {
                if (it.monthKey() == bumpKey && it.tournamentTag == null) {
                    val movedKey = it.monthKey() + 1
                    it.copy(
                        month = (movedKey - 1) % 12 + 1,
                        year = (movedKey - 1) / 12
                    )
                } else {
                    it
                }
            }
            bumpKey += 1
        }
        val bout = ScheduledFight(
            opponentName = opponent.name,
            opponentRecord = opponent.recordText(),
            opponentRank = opponent.rank,
            opponentStyle = opponent.style,
            month = month,
            year = year,
            venue = posterVenue(opponent.name),
            tournamentTag = tag
        )
        var result = career.copy(
            scheduledFights = (fights + bout).sortedBy { it.monthKey() }
        )
        // v2.1: a tournament final gets a FINAL poster — the biggest
        // night of the run, newest first, capped at 30.
        if (tag.endsWith("_FINAL")) {
            val poster = FightPoster(
                opponentName = opponent.name,
                opponentRecord = opponent.recordText(),
                playerName = career.fighter.name,
                playerRecord = career.fighter.record.display(),
                month = month,
                year = year,
                venue = posterVenue(opponent.name),
                belts = emptyList(),
                result = null,
                kind = "FINAL"
            )
            result = result.copy(
                posters = (listOf(poster) + career.posters).take(30)
            )
        }
        return result
    }

    /** Enter the Knockout Cup (January, any rank). The quarter-final
     * is booked for this month — fight week now. */
    fun enterCup() {
        val career = _career.value ?: return
        if (career.month != 1) return
        if (career.competitions.cup.stage != CupStage.NOT_ENTERED) return
        val opponent = seededOpponent(career, career.year, 55, 70)
            ?: return
        var updated = career.copy(
            competitions = career.competitions.copy(
                cup = career.competitions.cup.copy(
                    year = career.year,
                    stage = CupStage.QUARTER,
                    entered = true,
                    note = "Entered the cup — quarter-final to fight."
                )
            )
        )
        updated = scheduleTournamentBout(
            updated, opponentFor(opponent, career.year),
            career.month, career.year, "CUP_QF"
        )
        _career.value = updated
        showNotice(
            "You are in the Knockout Cup! Quarter-final vs " +
                "${opponent.name} — fight week!"
        )
        autosave()
    }

    /** Answer the Champions Tournament invite (top 8, April). */
    fun acceptTournamentInvite() {
        val career = _career.value ?: return
        if (career.competitions.tournament.stage !=
            TournamentStage.INVITED
        ) return
        _career.value = career.copy(
            competitions = career.competitions.copy(
                tournament = career.competitions.tournament.copy(
                    stage = TournamentStage.GROUP,
                    groupWins = 0,
                    groupBouts = 0,
                    note = "In the tournament — group bouts in May " +
                        "and June."
                )
            )
        )
        showNotice(
            "You accepted the Champions Tournament invite — " +
                "group bouts in May and June."
        )
        autosave()
    }

    fun declineTournamentInvite() {
        val career = _career.value ?: return
        if (career.competitions.tournament.stage !=
            TournamentStage.INVITED
        ) return
        _career.value = career.copy(
            competitions = career.competitions.copy(
                tournament = career.competitions.tournament.copy(
                    stage = TournamentStage.NOT_ENTERED,
                    note = "Turned the invite down — no cost, no " +
                        "hard feelings."
                )
            )
        )
        showNotice(
            "You turned down the tournament invite. " +
                "It costs nothing."
        )
        autosave()
    }

    /** Answer the Nations Cup call-up (October, even years). */
    fun acceptNationsCallUp() {
        val career = _career.value ?: return
        if (career.competitions.nations.stage != NationsStage.CALLED_UP) {
            return
        }
        // v2.2: a save from before the call-up guard can still hold
        // a CALLED_UP stage with no team behind it. Refuse it
        // cleanly instead of answering the player into an unwinnable cup.
        if (!nationsTeamCanWin(
                _world.value.fighters, career.fighter.countryCode, career.year
            )
        ) {
            _career.value = career.copy(
                competitions = career.competitions.copy(
                    nations = career.competitions.nations.copy(
                        stage = NationsStage.NOT_ENTERED,
                        note = "Call-up withdrawn — no countrymen " +
                            "in the division."
                    )
                )
            )
            showNotice(
                "The call-up was withdrawn — your country has no team."
            )
            autosave()
            return
        }
        var updated = career.copy(
            competitions = career.competitions.copy(
                nations = career.competitions.nations.copy(
                    stage = NationsStage.GROUP,
                    note = "In the squad — semi-final in November."
                )
            )
        )
        // Called up late, already in November: book the semi now.
        if (career.month == 11) {
            val opponent = seededOpponent(career, career.year, 60, 85)
            if (opponent != null) {
                updated = scheduleTournamentBout(
                    updated, opponentFor(opponent, career.year),
                    11, career.year, "NATIONS_SEMI"
                )
            }
        }
        _career.value = updated
        showNotice(
            "You answered the call-up — " +
                "${career.fighter.country} counts on you in November."
        )
        autosave()
    }

    fun declineNationsCallUp() {
        val career = _career.value ?: return
        if (career.competitions.nations.stage != NationsStage.CALLED_UP) {
            return
        }
        _career.value = career.copy(
            competitions = career.competitions.copy(
                nations = career.competitions.nations.copy(
                    stage = NationsStage.NOT_ENTERED,
                    note = "Turned the call-up down."
                )
            )
        )
        showNotice("You turned down the Nations Cup call-up.")
        autosave()
    }

    /** Result of one fought tournament bout. */
    private data class TournamentBoutResult(
        val career: CareerState,
        val news: List<NewsItem>,
        val followersDelta: Int,
        /** v2.1 ledger: a final's prize, posted by finishFight
         * through postMoney — never added to cash here, so the
         * ledger and the cash can never disagree. */
        val moneyLines: List<MoneyLine> = emptyList()
    )

    /**
     * Advances the tournament after the player fights a tagged bout:
     * books the next bout, pays the prize, or knocks the player out.
     * Cup: win each bout or out (a draw is out — sudden death).
     * Champions: win BOTH group bouts to reach the July final.
     * Nations: the player's bout plus his two countrymen's (simmed);
     * the team needs 2 wins out of 3 to go through.
     */
    private fun advanceTournamentAfterBout(
        career: CareerState,
        tag: String,
        outcome: FightOutcome,
        opponent: Opponent
    ): TournamentBoutResult {
        val comp = career.competitions
        val won = outcome.playerWon && !outcome.draw
        val news = mutableListOf<NewsItem>()
        var followersDelta = 0
        var moneyLines = emptyList<MoneyLine>()
        var updated = career

        fun compNews(headline: String, body: String) {
            news += NewsItem(
                career.month, career.year, headline, body, NewsKind.TITLE
            )
        }

        fun nextBout(
            base: CareerState,
            nextTag: String,
            month: Int,
            minRating: Int,
            maxRating: Int
        ): CareerState? {
            val seed = seededOpponent(base, base.year, minRating, maxRating)
                ?: return null
            return scheduleTournamentBout(
                base, opponentFor(seed, base.year),
                month, base.year, nextTag
            )
        }

        /** The player's two countrymen fight their bouts. */
        fun teammateWins(minRating: Int, maxRating: Int): Int {
            val mates = bestFromCountry(
                _world.value.fighters, career.fighter.countryCode, 2,
                career.year
            )
            var wins = 0
            for (mate in mates) {
                if (simBout(
                        random, mate.rating,
                        minRating + random.nextInt(
                            0, maxRating - minRating + 1
                        )
                    )
                ) {
                    wins++
                }
            }
            return wins
        }

        when (tag) {
            "CUP_QF" -> {
                updated = if (won) {
                    val next = nextBout(career, "CUP_SF", 2, 65, 80)
                    (next ?: career).copy(
                        competitions = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.SEMI,
                                note = "Won the quarter-final — " +
                                    "semi-final in February."
                            )
                        )
                    )
                } else {
                    career.copy(
                        competitions = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.OUT,
                                note = "Out in the quarter-final."
                            )
                        )
                    )
                }
            }
            "CUP_SF" -> {
                updated = if (won) {
                    val next = nextBout(career, "CUP_FINAL", 3, 75, 90)
                    (next ?: career).copy(
                        competitions = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.FINAL,
                                note = "Won the semi-final — final " +
                                    "in March."
                            )
                        )
                    )
                } else {
                    career.copy(
                        competitions = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.OUT,
                                note = "Out in the semi-final."
                            )
                        )
                    )
                }
            }
            "CUP_FINAL" -> {
                if (won) {
                    updated = career.copy(
                        competitions = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.WON,
                                note = "Cup winner ${career.year}."
                            ),
                            cupWins = comp.cupWins + 1
                        ),
                        careerEarnings = career.careerEarnings + 3000L
                    )
                    moneyLines = listOf(
                        MoneyLine("Knockout Cup prize", 3000L)
                    )
                    followersDelta = 400
                    compNews(
                        "${career.fighter.name} wins the Knockout Cup!",
                        "A cup run for the ages ends with the trophy " +
                            "lifted in March."
                    )
                } else {
                    updated = career.copy(
                        competitions = comp.copy(
                            cup = comp.cup.copy(
                                stage = CupStage.OUT,
                                note = "Lost the final."
                            )
                        )
                    )
                }
            }
            "CHAMP_GROUP_1" -> {
                updated = if (won) {
                    val next = top8Bout(career, 6, "CHAMP_GROUP_2")
                    (next ?: career).copy(
                        competitions = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.GROUP,
                                groupWins = 1,
                                groupBouts = 1,
                                note = "Won the group opener — " +
                                    "second group bout in June."
                            )
                        )
                    )
                } else {
                    career.copy(
                        competitions = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.OUT,
                                groupWins = 0,
                                groupBouts = 1,
                                note = "Lost the group opener — out " +
                                    "of the tournament."
                            )
                        )
                    )
                }
            }
            "CHAMP_GROUP_2" -> {
                updated = if (won && comp.tournament.groupWins >= 1) {
                    val next = top8Bout(career, 7, "CHAMP_FINAL")
                    (next ?: career).copy(
                        competitions = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.FINAL,
                                groupWins = 2,
                                groupBouts = 2,
                                note = "Won the group — final in July."
                            )
                        )
                    )
                } else {
                    career.copy(
                        competitions = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.OUT,
                                groupBouts = 2,
                                note = "Out in the group — the final " +
                                    "needs both group wins."
                            )
                        )
                    )
                }
            }
            "CHAMP_FINAL" -> {
                if (won) {
                    updated = career.copy(
                        competitions = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.WON,
                                note = "Champion of Champions " +
                                    "${career.year}."
                            ),
                            tournamentWins = comp.tournamentWins + 1
                        ),
                        careerEarnings = career.careerEarnings + 5000L
                    )
                    moneyLines = listOf(
                        MoneyLine("Champions Tournament prize", 5000L)
                    )
                    followersDelta = 1000
                    compNews(
                        "${career.fighter.name} is Champion of " +
                            "Champions!",
                        "The Champions Tournament ends with the " +
                            "biggest win of the summer."
                    )
                } else {
                    updated = career.copy(
                        competitions = comp.copy(
                            tournament = comp.tournament.copy(
                                stage = TournamentStage.OUT,
                                note = "Lost the final."
                            )
                        )
                    )
                }
            }
            "NATIONS_SEMI" -> {
                val teamWins = (if (won) 1 else 0) +
                    teammateWins(60, 85)
                updated = if (teamWins >= 2) {
                    val next = nextBout(career, "NATIONS_FINAL", 12, 70, 90)
                    (next ?: career).copy(
                        competitions = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.FINAL,
                                note = "Into the December final — the " +
                                    "team won $teamWins of 3 bouts."
                            )
                        )
                    )
                } else {
                    career.copy(
                        competitions = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.OUT,
                                note = "Out in the semi-final — the " +
                                    "team won $teamWins of 3 bouts."
                            )
                        )
                    )
                }
            }
            "NATIONS_FINAL" -> {
                val teamWins = (if (won) 1 else 0) +
                    teammateWins(70, 90)
                if (teamWins >= 2) {
                    updated = career.copy(
                        competitions = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.WON,
                                note = "World champions ${career.year}."
                            ),
                            nationsWins = comp.nationsWins + 1
                        ),
                        careerEarnings = career.careerEarnings + 4000L
                    )
                    moneyLines = listOf(
                        MoneyLine("Nations Cup prize", 4000L)
                    )
                    followersDelta = 800
                    compNews(
                        "${career.fighter.country} wins the " +
                            "Nations Cup!",
                        "${career.fighter.name} leads his country to " +
                            "the World Cup of boxing."
                    )
                } else {
                    updated = career.copy(
                        competitions = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.OUT,
                                note = "Lost the final — the team won " +
                                    "$teamWins of 3 bouts."
                            )
                        )
                    )
                }
            }
        }
        return TournamentBoutResult(updated, news, followersDelta, moneyLines)
    }

    private fun processCompetitions(
        career: CareerState,
        newMonth: Int,
        newYear: Int
    ): CompResult {
        val world = _world.value
        var comp = career.competitions
        var cashDelta = 0L
        var followersDelta = 0
        var scheduledFights = career.scheduledFights
        val news = mutableListOf<NewsItem>()
        val notes = mutableListOf<String>()
        val moneyLines = mutableListOf<MoneyLine>()
        val playerRating = playerRating()

        fun compNews(headline: String, body: String) {
            news += NewsItem(newMonth, newYear, headline, body, NewsKind.TITLE)
        }

        // v2 competitions: a tournament bout whose month has passed
        // unfought is forfeited — the player is out of that
        // competition, and the booking leaves the list.
        fun forfeitOverdue(
            tagPrefix: String,
            out: (CompetitionState) -> CompetitionState,
            label: String
        ) {
            val overdue = scheduledFights.firstOrNull {
                it.tournamentTag?.startsWith(tagPrefix) == true &&
                    it.monthKey() < newYear * 12 + newMonth
            }
            if (overdue != null) {
                scheduledFights = scheduledFights - overdue
                comp = out(comp)
                notes += "$label: missed the bout — out."
            }
        }
        forfeitOverdue("CUP_", { c ->
            c.copy(
                cup = c.cup.copy(
                    stage = CupStage.OUT,
                    note = "Missed the bout — out of the cup."
                )
            )
        }, "Knockout Cup")
        forfeitOverdue("CHAMP_", { c ->
            c.copy(
                tournament = c.tournament.copy(
                    stage = TournamentStage.OUT,
                    note = "Missed the bout — out of the tournament."
                )
            )
        }, "Champions Tournament")
        forfeitOverdue("NATIONS_", { c ->
            c.copy(
                nations = c.nations.copy(
                    stage = NationsStage.OUT,
                    note = "Missed the bout — out of the Nations Cup."
                )
            )
        }, "Nations Cup")

        when (newMonth) {
            1 -> {
                // A new cup year: last year's run is history.
                if (comp.cup.year != newYear) {
                    comp = comp.copy(
                        cup = CupState(year = newYear)
                    )
                }
            }
            4 -> {
                // Champions Tournament invites: the top 8, in April.
                if (comp.tournament.year != newYear) {
                    comp = comp.copy(
                        tournament = TournamentState(year = newYear)
                    )
                }
                if (career.rank <= 8) {
                    comp = comp.copy(
                        tournament = comp.tournament.copy(
                            stage = TournamentStage.INVITED,
                            note = "Invited — top 8. Answer on the " +
                                "Competitions screen."
                        )
                    )
                    compNews(
                        "${career.fighter.name} invited to the " +
                            "Champions Tournament!",
                        "The top 8 get the call in April, and " +
                            "${career.fighter.name} is ranked " +
                            "#${career.rank}. Two group bouts in May " +
                            "and June, then the July final — and " +
                            "\$5,000 for the winner."
                    )
                    notes += "Champions Tournament: you are INVITED! " +
                        "Answer on the Competitions screen."
                } else {
                    comp = comp.copy(
                        tournament = comp.tournament.copy(
                            stage = TournamentStage.NOT_ENTERED,
                            note = "Top 8 only — rank #${career.rank}."
                        )
                    )
                }
            }
            5 -> {
                // An unanswered invite lapses once May arrives.
                if (comp.tournament.stage == TournamentStage.INVITED) {
                    comp = comp.copy(
                        tournament = comp.tournament.copy(
                            stage = TournamentStage.NOT_ENTERED,
                            note = "Let the invite pass."
                        )
                    )
                    notes += "Champions Tournament: the invite lapsed."
                }
                // Group bout 1 (May), if the player accepted and no
                // bout is on the books yet.
                if (comp.tournament.stage == TournamentStage.GROUP &&
                    comp.tournament.groupBouts == 0 &&
                    scheduledFights.none {
                        it.tournamentTag == "CHAMP_GROUP_1"
                    }
                ) {
                    // v2.3 item 51: the group bout 1 pick goes
                    // through top8Bout, which skips men already
                    // fought or booked — the old random top-8 pick
                    // could bring back a man the player just beat.
                    val boutCareer = top8Bout(
                        career.copy(
                            competitions = comp,
                            scheduledFights = scheduledFights
                        ),
                        5, "CHAMP_GROUP_1"
                    )
                    if (boutCareer != null) {
                        scheduledFights = boutCareer.scheduledFights
                        val oppName = scheduledFights.firstOrNull {
                            it.tournamentTag == "CHAMP_GROUP_1"
                        }?.opponentName
                        if (oppName != null) {
                            notes += "Champions Tournament: group " +
                                "bout 1 vs $oppName — May."
                        }
                    }
                }
            }
            10 -> {
                // Nations Cup call-ups: October, even years, the
                // best-ranked fighter from each country.
                if (comp.nations.year != newYear) {
                    comp = comp.copy(
                        nations = NationsState(year = newYear)
                    )
                }
                if (newYear % 2 == 0) {
                    val bestCountryman = bestFromCountry(
                        world.fighters, career.fighter.countryCode, 1,
                        newYear
                    ).firstOrNull()
                    val bestRank = bestCountryman?.let {
                        world.rankOf(it.name)
                    }
                    val isBest = bestRank == null ||
                        career.rank <= bestRank
                    val hasTeam = nationsTeamCanWin(
                        world.fighters, career.fighter.countryCode, newYear
                    )
                    if (isBest && hasTeam) {
                        comp = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.CALLED_UP,
                                note = "Called up — best-ranked from " +
                                    "${career.fighter.country}."
                            )
                        )
                        compNews(
                            "${career.fighter.name} called up for the " +
                                "Nations Cup!",
                            "${career.fighter.country} wants its " +
                                "best-ranked fighter for the Nations " +
                                "Cup. The semi-final is in November, " +
                                "the final in December."
                        )
                        notes += "Nations Cup: you are CALLED UP! " +
                            "Answer on the Competitions screen."
                    } else {
                        comp = comp.copy(
                            nations = comp.nations.copy(
                                stage = NationsStage.NOT_ENTERED,
                                note = if (!hasTeam) {
                                    "No countrymen in the division — " +
                                        "no team to call up."
                                } else {
                                    "${bestCountryman?.name} is " +
                                        "ranked ahead for " +
                                        "${career.fighter.country}."
                                }
                            )
                        )
                    }
                }
            }
            11 -> {
                // An unanswered call-up lapses once November arrives.
                if (comp.nations.stage == NationsStage.CALLED_UP) {
                    comp = comp.copy(
                        nations = comp.nations.copy(
                            stage = NationsStage.NOT_ENTERED,
                            note = "Missed the call-up."
                        )
                    )
                    notes += "Nations Cup: the call-up lapsed."
                }
                // Semi-final bout (November), if the player answered
                // and no bout is on the books yet.
                if (comp.nations.stage == NationsStage.GROUP &&
                    scheduledFights.none {
                        it.tournamentTag == "NATIONS_SEMI"
                    }
                ) {
                    val opp = seededOpponent(career, newYear, 60, 85)
                    if (opp != null) {
                        val boutCareer = scheduleTournamentBout(
                            career.copy(
                                competitions = comp,
                                scheduledFights = scheduledFights
                            ),
                            opponentFor(opp, newYear),
                            11, newYear, "NATIONS_SEMI"
                        )
                        scheduledFights = boutCareer.scheduledFights
                        notes += "Nations Cup: semi-final vs " +
                            "${opp.name} — November."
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
            moneyLines += MoneyLine("Undisputed champion bonus", 10000L)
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
                    moneyLines += MoneyLine("Stable cut — ${member.name}", cut)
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
            notes = notes + stableNotes,
            moneyLines = moneyLines,
            scheduledFights = scheduledFights
        )
    }

    // ---------- v2 challenges: issued TO the player ----------

    /** One month of challenge ageing and arrivals. */
    private data class ChallengeResult(
        val challenges: List<Challenge>,
        val competitions: CompetitionState,
        val rivalries: List<Rivalry>,
        val news: List<NewsItem>,
        val notes: List<String>,
        val followersDelta: Int,
        val goodwillDelta: Int,
        val notice: String?,
        /** v2.1: belts left vacant by a strip this month. */
        val vacantBelts: List<BeltOrg> = emptyList()
    )

    /**
     * Ages the pending challenges and issues new ones: a rival with
     * Bad Blood >= 40 calls the player out (~40% a month); when the
     * player holds a belt, a top-10 contender challenges (25% +
     * 10% per extra belt); a belt left undefended for 6 months
     * draws a mandatory defence. An unanswered rivalry challenge
     * heats up +5 Bad Blood a month; plain challenges lapse after
     * 3 months; a mandatory warns at 2 months and strips the belt
     * at 3. Arrival is a Boxing News item, a feed post (see the
     * Social.kt patch) and a dashboard notice.
     */
    private fun processChallenges(
        career: CareerState,
        competitions: CompetitionState,
        newMonth: Int,
        newYear: Int
    ): ChallengeResult {
        val key = newYear * 12 + newMonth
        val world = _world.value
        val news = mutableListOf<NewsItem>()
        val notes = mutableListOf<String>()
        var followersDelta = 0
        val goodwillDelta = 0
        var competitionsOut = competitions
        var vacantBelts = career.vacantBelts
        var rivalries = career.rivalries
        val kept = mutableListOf<Challenge>()
        var notice: String? = null

        fun bloodOf(name: String): Int =
            rivalries.firstOrNull { it.opponentName == name }?.badBlood ?: 0

        fun challengeNews(headline: String, body: String, kind: NewsKind) {
            news += NewsItem(newMonth, newYear, headline, body, kind)
        }

        fun recordOf(roster: RosterFighter): String =
            "${roster.wins}-${roster.losses}-${roster.draws} " +
                "(${roster.kos} KOs)"

        // (1) Age what is already pending.
        for (challenge in career.challenges) {
            val pending = challenge.monthsPending(newMonth, newYear)
            when (challenge.kind) {
                ChallengeKind.MANDATORY -> {
                    val belt = challenge.beltOrg
                    val org = belt?.let {
                        BeltOrg.values().firstOrNull { o ->
                            o.displayName == it
                        }
                    }
                    if (pending >= 3) {
                        // STRIP: three months unanswered.
                        if (org != null && org in competitionsOut.beltsHeld) {
                            competitionsOut = competitionsOut.copy(
                                beltsHeld = competitionsOut.beltsHeld - org
                            )
                            // v2.1: the belt is now vacant, and a
                            // top-10 player can fight for it.
                            if (org !in vacantBelts) vacantBelts += org
                            challengeNews(
                                "${career.fighter.name} stripped of the " +
                                    "$belt title!",
                                "The $belt belt is vacant after " +
                                    "${career.fighter.name} went three " +
                                    "months without answering the " +
                                    "mandatory challenge from " +
                                    "${challenge.challengerName}. The " +
                                    "belt is vacant now — a top-10 " +
                                    "contender can fight for it.",
                                NewsKind.TITLE
                            )
                            notes += "Stripped of the $belt belt — the " +
                                "mandatory went unanswered for 3 months. " +
                                "The belt is vacant — fight for it as a " +
                                "top-10 contender."
                            notice = "⚠️ STRIPPED of the $belt belt — " +
                                "the mandatory went unanswered. The belt " +
                                "is vacant now."
                        }
                    } else if (pending >= 2 && !challenge.warned) {
                        kept += challenge.copy(warned = true)
                        challengeNews(
                            "Final warning: defend the $belt belt!",
                            "The sanctioning body has warned " +
                                "${career.fighter.name}: answer the " +
                                "mandatory defence against " +
                                "${challenge.challengerName} or the " +
                                "$belt belt is taken away.",
                            NewsKind.TITLE
                        )
                        notes += "Final warning on the $belt mandatory — " +
                            "answer it or lose the belt."
                        notice = "⚠️ Final warning: defend the $belt " +
                            "belt or lose it."
                    } else {
                        kept += challenge
                    }
                }
                ChallengeKind.RIVALRY -> {
                    // An unanswered grudge heats up: +5 a month.
                    rivalries = updateRivalry(
                        rivalries, challenge.challengerName,
                        (bloodOf(challenge.challengerName) + 5)
                            .coerceAtMost(100)
                    )
                    if (pending >= 3) {
                        notes += "${challenge.challengerName}'s " +
                            "challenge lapsed — he has moved on."
                    } else {
                        kept += challenge
                    }
                }
                ChallengeKind.CONTENDER -> {
                    if (pending >= 3) {
                        notes += "${challenge.challengerName}'s " +
                            "challenge lapsed — he has moved on."
                    } else {
                        kept += challenge
                    }
                }
            }
        }

        // (2) Rivalry: a hot rival calls the player out, ~40% a month.
        // v2.3 item 51: a man fought within the last 6 months cannot
        // call the player out again — a win closes that fight out,
        // and he returns only on an explicit rematch or after the
        // cooldown. Without this, a settled rival at badBlood 40+
        // re-issued every month and the assistant kept pushing the
        // same beaten man as the next fight.
        val hotRival = career.rivalries
            .filter { it.badBlood >= 40 }
            .filter { rival ->
                kept.none { it.challengerName == rival.opponentName }
            }
            .filter { rival ->
                !onRematchCooldown(career.fightHistory, rival.opponentName, key)
            }
            .maxByOrNull { it.badBlood }
        if (hotRival != null && random.nextDouble() < 0.40) {
            val roster = world.fighters
                .find { it.name == hotRival.opponentName }
            if (roster != null) {
                val rank = world.rankOf(roster.name) ?: 500
                kept += Challenge(
                    challengerName = roster.name,
                    challengerRecord = recordOf(roster),
                    challengerRank = rank,
                    kind = ChallengeKind.RIVALRY,
                    beltOrg = null,
                    issuedMonth = newMonth,
                    issuedYear = newYear,
                    purseOffer = purseFor(rank, career.followers)
                )
                // A settled rival calling the player out reignites
                // the grudge: Bad Blood back to at least 40.
                rivalries = updateRivalry(
                    rivalries, roster.name,
                    maxOf(bloodOf(roster.name), 40)
                )
                challengeNews(
                    "${roster.name} has challenged " +
                        "${career.fighter.name}!",
                    "${roster.name} wants the fight, and he is not " +
                        "asking quietly. The grudge is back on — " +
                        "answer it on the Challenges screen.",
                    NewsKind.GENERAL
                )
                notes += "${roster.name} has challenged you — " +
                    "see Challenges."
                if (notice == null) {
                    notice = "⚔️ ${roster.name} has challenged you!"
                }
            }
        }

        // (3) Contender: the player holds a belt, a top-10 contender
        // wants it — 25% a month, +10% per extra belt held.
        // v2.3 item 51: a man fought within the last 6 months is
        // not picked as the contender either.
        if (competitionsOut.beltsHeld.isNotEmpty()) {
            val chance = 0.25 + 0.10 *
                (competitionsOut.beltsHeld.size - 1)
            val contender = topFighters(world.fighters, 10, newYear)
                .filter { c ->
                    kept.none { it.challengerName == c.name }
                }
                .filter { c ->
                    !onRematchCooldown(career.fightHistory, c.name, key)
                }
                .randomOrNull(random)
            if (contender != null && random.nextDouble() < chance) {
                val rank = world.rankOf(contender.name) ?: 500
                val belt = competitionsOut.beltsHeld.first().displayName
                kept += Challenge(
                    challengerName = contender.name,
                    challengerRecord = recordOf(contender),
                    challengerRank = rank,
                    kind = ChallengeKind.CONTENDER,
                    beltOrg = belt,
                    issuedMonth = newMonth,
                    issuedYear = newYear,
                    purseOffer = purseFor(rank, career.followers) * 2
                )
                challengeNews(
                    "${contender.name} wants your $belt belt!",
                    "The contender has put his name forward for the " +
                        "$belt title. The offer is on the table — " +
                        "answer it on the Challenges screen.",
                    NewsKind.TITLE
                )
                notes += "${contender.name} has challenged you for " +
                    "the $belt belt."
                if (notice == null) {
                    notice = "🥊 ${contender.name} has challenged you " +
                        "for the $belt belt!"
                }
            }
        }

        // (4) Mandatory: a belt held 6 months without a defence.
        if (competitionsOut.beltsHeld.isNotEmpty()) {
            val lastKey = if (career.lastDefenceKey < 0) {
                // Old save, belt held before this build: the clock
                // starts now, not six months ago.
                key
            } else {
                career.lastDefenceKey
            }
            val alreadyOrdered = kept.any {
                it.kind == ChallengeKind.MANDATORY
            }
            if (key - lastKey >= 6 && !alreadyOrdered) {
                val belt = competitionsOut.beltsHeld.first().displayName
                val mandatory = topFighters(world.fighters, 5, newYear)
                    .filter { c ->
                        kept.none { it.challengerName == c.name }
                    }
                    // v2.3 item 51: a man fought within the last
                    // 6 months is not ordered as the mandatory —
                    // the next man in the top 5 is picked instead.
                    .filter { c ->
                        !onRematchCooldown(career.fightHistory, c.name, key)
                    }
                    .firstOrNull()
                if (mandatory != null) {
                    val rank = world.rankOf(mandatory.name) ?: 500
                    kept += Challenge(
                        challengerName = mandatory.name,
                        challengerRecord = recordOf(mandatory),
                        challengerRank = rank,
                        kind = ChallengeKind.MANDATORY,
                        beltOrg = belt,
                        issuedMonth = newMonth,
                        issuedYear = newYear,
                        purseOffer = purseFor(rank, career.followers) * 2
                    )
                    challengeNews(
                        "Mandatory defence ordered for the $belt belt!",
                        "The sanctioning body has ordered " +
                            "${career.fighter.name} to defend the " +
                            "$belt title against ${mandatory.name}. " +
                            "Answer within three months or the belt " +
                            "is taken away.",
                        NewsKind.TITLE
                    )
                    notes += "Mandatory defence ordered: " +
                        "${mandatory.name} for the $belt belt."
                    notice = "📜 Mandatory defence ordered — defend " +
                        "the $belt belt!"
                }
            }
        }

        // (5) v2.3 item 54: a title shot, offered TO the player.
        // Ranked in the top 5 with no belt and no title bout booked,
        // the highest-rated champion's camp may offer a shot at his
        // belt — 25% a month. This is the path the owner never saw:
        // before this, the player could only reach a belt by beating
        // the champion himself, and the Arrange list almost never
        // showed the champion. The offer is a CONTENDER challenge
        // for the belt, so the existing accept/decline rules and the
        // Challenges screen need no change; accepting books the
        // fight with the champion's belt at stake (scheduleFight
        // attaches the opponent's belts).
        if (competitionsOut.beltsHeld.isEmpty() && career.rank <= 5) {
            val titleBooked = career.scheduledFights.any {
                it.beltsAtStake.isNotEmpty()
            }
            val titlePending = kept.any {
                it.kind == ChallengeKind.CONTENDER && it.beltOrg != null
            }
            if (!titleBooked && !titlePending &&
                random.nextDouble() < 0.25
            ) {
                val champion = world.belts
                    .mapNotNull { holder ->
                        world.fighters.firstOrNull {
                            it.name == holder.holderName
                        }?.let { it to holder.org }
                    }
                    .sortedByDescending { (fighter, _) -> fighter.rating }
                    .firstOrNull()
                if (champion != null) {
                    val (champ, org) = champion
                    val champRank = world.rankOf(champ.name) ?: 500
                    kept += Challenge(
                        challengerName = champ.name,
                        challengerRecord = recordOf(champ),
                        challengerRank = champRank,
                        kind = ChallengeKind.CONTENDER,
                        beltOrg = org.displayName,
                        issuedMonth = newMonth,
                        issuedYear = newYear,
                        purseOffer = purseFor(champRank, career.followers) * 2
                    )
                    challengeNews(
                        "Title shot! ${champ.name} offers you the " +
                            "${org.displayName} belt",
                        "The ${org.displayName} champion's camp has " +
                            "offered ${career.fighter.name} a shot at " +
                            "the title. Answer within three months — " +
                            "a chance like this does not come every month.",
                        NewsKind.TITLE
                    )
                    notes += "Title shot offered: ${champ.name} for " +
                        "the ${org.displayName} belt."
                    notice = "🏆 Title shot offered — ${champ.name} " +
                        "for the ${org.displayName} belt!"
                }
            }
        }

        return ChallengeResult(
            challenges = kept,
            competitions = competitionsOut,
            rivalries = rivalries,
            news = news,
            notes = notes,
            followersDelta = followersDelta,
            goodwillDelta = goodwillDelta,
            notice = notice,
            vacantBelts = vacantBelts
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
        val moneyLines = mutableListOf<MoneyLine>()
        var ledger = current.moneyLedger
        var cash = current.cash
        fun record(label: String, amount: Long) {
            val posted = postMoney(ledger, newMonth, newYear, cash, label, amount)
            ledger = posted.first
            cash = posted.second
            if (amount != 0L) moneyLines += MoneyLine(label, amount)
        }
        val newWorld = advanceWorld(_world.value)
        var stable = current.stable
        if (stable.isNotEmpty()) {
            stable = stable.map { member ->
                val won = simBout(random, member.rating, 50 + random.nextInt(0, 31))
                if (won) {
                    val cut = member.monthlyPurse / 10L
                    record("Stable cut — ${member.name}", cut)
                    notes += "${member.name} won — your cut: \$$cut."
                    member.copy(wins = member.wins + 1)
                } else {
                    notes += "${member.name} lost his monthly bout."
                    member.copy(losses = member.losses + 1)
                }
            }
        }
        // v2.3 item 55: living expenses grow with fame, same rule
        // as the fighting career.
        val livingPaid = minOf(cash, livingExpensesFor(current.followers))
        record("Living expenses", -livingPaid)
        val newCash = cash
        _career.value = current.copy(
            month = newMonth,
            year = newYear,
            cash = newCash,
            netWorth = newCash,
            stable = stable,
            moneyLedger = ledger
        )
        _world.value = newWorld
        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = moneyLines.sumOf { it.amount },
            conditionChange = 0,
            ageChanged = isJanuaryRollover,
            headlines = newWorld.news.take(3).map { it.headline },
            rankChange = 0,
            notes = notes,
            moneyLines = moneyLines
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
        val closest = world.fighters
            .mapIndexedNotNull { index, rosterFighter ->
                if (rosterFighter.retired || rosterFighter.peakEnd < world.year) {
                    null
                } else {
                    rosterFighter.toOpponent(index + 1, world.year)
                }
            }
            .sortedBy { kotlin.math.abs(it.rank - career.rank) }
            // v2 scheduling: a fighter with a fight already booked
            // cannot be arranged again — one booking per opponent.
            .filter { opponent ->
                career.scheduledFights.none { it.opponentName == opponent.name }
            }
            .take(8)
        // v2.3 item 54: a top-10 fighter can always reach the
        // champions. The 8 closest men by rank almost never include
        // the champion (9 places away), so the call-out rule that
        // already allows challenging him from the top 10 was
        // unreachable in the Arrange list — the belt holders are
        // appended here when ranked in the top 10.
        val withChampions = if (career.rank <= 10) {
            val holderNames = world.belts.map { it.holderName }.toSet()
            val extra = world.fighters
                .mapIndexedNotNull { index, rosterFighter ->
                    if (rosterFighter.name !in holderNames ||
                        rosterFighter.retired ||
                        rosterFighter.peakEnd < world.year
                    ) {
                        null
                    } else {
                        rosterFighter.toOpponent(index + 1, world.year)
                    }
                }
                .filter { opponent ->
                    closest.none { it.name == opponent.name } &&
                        career.scheduledFights.none {
                            it.opponentName == opponent.name
                        }
                }
            closest + extra
        } else {
            closest
        }
        return withChampions.sortedBy { it.rank }
    }

    /** Opponents the player may call out: rank-gated and logical. */
    fun callableOpponents(): List<Opponent> {
        val career = _career.value ?: return emptyList()
        return availableOpponents().filter { opponent ->
            callOutBlockedReason(career.rank, opponent.rank) == null
        }
    }

    /** The next scheduled fight, earliest first, or null. */
    fun nextScheduledFight(): ScheduledFight? {
        val career = _career.value ?: return null
        val key = career.year * 12 + career.month
        return career.scheduledFights
            .filter { it.monthKey() >= key }
            .minByOrNull { it.monthKey() }
    }

    /** The full Opponent behind a booked fight, looked up in the
     * world roster the same way startDueFight does. Booked
     * opponents are excluded from availableOpponents(), so this
     * lookup — not that list — serves the detail and scouting
     * screens. */
    fun opponentForScheduled(fight: ScheduledFight): Opponent? {
        val career = _career.value ?: return null
        return _world.value.fighters
            .mapIndexedNotNull { index, rf ->
                if (rf.name == fight.opponentName) {
                    rf.toOpponent(index + 1, career.year)
                } else {
                    null
                }
            }.firstOrNull()
    }

    /**
     * Simulate rules, second guard (the detail screen hides the
     * button first): an ordinary fight only — no belts on the line
     * (title fights and mandatory defences both carry belts), no
     * real bad blood (30+, a rivalry) — and only in fight week,
     * when the fight is due. Champions Tournament fights are never
     * booked as scheduled fights, so they can never reach here.
     * NOTE: if tournament bouts ever become tagged scheduled
     * fights, this must also reject a non-null tournament tag.
     */
    fun canSimulateFight(fight: ScheduledFight): Boolean {
        val career = _career.value ?: return false
        val due = fight.monthKey() <= career.year * 12 + career.month
        return fight.beltsAtStake.isEmpty() &&
            fight.tournamentTag == null &&
            badBloodWith(fight.opponentName) < 30 && due
    }

    /**
     * Simulates a due ordinary fight: builds the session exactly
     * like fight week does (same purse, hype and judges), then
     * plays every round on the neutral plan with no UI until an
     * outcome attaches, then applies it like a fought fight
     * (purse, rank, record, BOXREC). Weigh-in and corner choices
     * are skipped — a simulated fight has no corner. Returns null
     * when the fight is not eligible to simulate.
     */
    fun simulateFight(fight: ScheduledFight): FightOutcome? {
        if (!canSimulateFight(fight)) return null
        val due = dueScheduledFight() ?: return null
        if (due.opponentName != fight.opponentName) return null
        if (!startDueFight()) return null
        var guard = 0
        while (_fightSession.value?.outcome == null && guard < 15) {
            playRound(FightStrategy.NATURAL)
            guard++
        }
        val outcome = _fightSession.value?.outcome ?: return null
        finishFight()
        return outcome
    }

    /** One forfeited booking, and what it cost. */
    private data class ForfeitResult(
        val career: CareerState,
        val forfeited: List<ScheduledFight>,
        val notes: List<String>,
        val news: List<NewsItem>,
        val notice: String?
    )

    /**
     * v2.2 overdue fights: forfeits the given ordinary bookings.
     * Each one leaves the booked list, counts as a loss on the
     * record (BOXREC entry, rank drop, streak reset), stamps its
     * poster, and makes the news — a fight left unfought pays no
     * purse. The booking is removed by the booking itself (the
     * data-class equality): a fighter can only ever hold one
     * booking against him, so that IS the booking's identity —
     * ScheduledFight carries no id field. Tournament bouts never
     * reach here: they are forfeited inside processCompetitions,
     * with the competition marked out.
     */
    private fun forfeitBookings(
        career: CareerState,
        bookings: List<ScheduledFight>,
        newsMonth: Int,
        newsYear: Int
    ): ForfeitResult {
        if (bookings.isEmpty()) {
            return ForfeitResult(
                career, emptyList(), emptyList(), emptyList(), null
            )
        }
        var updated = career
        val notes = mutableListOf<String>()
        val news = mutableListOf<NewsItem>()
        for (booking in bookings) {
            updated = updated.copy(
                fighter = updated.fighter.copy(
                    record = updated.fighter.record.copy(
                        losses = updated.fighter.record.losses + 1
                    )
                ),
                rank = rankAfterFight(
                    updated.rank, booking.opponentRank,
                    won = false, draw = false
                ),
                winStreak = 0,
                consecutiveLosses = updated.consecutiveLosses + 1,
                scheduledFights = updated.scheduledFights.filterNot {
                    it == booking
                },
                fightHistory = updated.fightHistory + FightRecord(
                    opponentName = booking.opponentName,
                    result = "L",
                    method = "FORFEIT",
                    round = 0,
                    month = booking.month,
                    year = booking.year,
                    rounds = 0,
                    purse = 0L
                ),
                posters = updated.posters.map { poster ->
                    if (poster.opponentName == booking.opponentName &&
                        poster.month == booking.month &&
                        poster.year == booking.year &&
                        poster.result == null
                    ) {
                        poster.copy(result = "L — Forfeit")
                    } else {
                        poster
                    }
                }
            )
            notes += "FORFEIT — vs ${booking.opponentName} " +
                "(${booking.dateLine()}): the fight was left " +
                "unfought past its month, so it counts as a loss. " +
                "No purse — a fight you never fight pays nothing."
            news += NewsItem(
                month = newsMonth,
                year = newsYear,
                headline = "${career.fighter.name} forfeits " +
                    "against ${booking.opponentName}",
                body = "${career.fighter.name} did not show for " +
                    "his ${monthName(booking.month)} ${booking.year} " +
                    "date with ${booking.opponentName} at " +
                    "${booking.venue}. The fight is a forfeit — a " +
                    "loss on his record, and no purse for a fight " +
                    "that never happened.",
                kind = NewsKind.RESULT
            )
        }
        val notice = if (bookings.size == 1) {
            "You missed the fight vs ${bookings[0].opponentName} — " +
                "a fight left unfought counts as a loss. No purse."
        } else {
            "${bookings.size} fights left unfought — each one " +
                "counts as a loss. No purses."
        }
        return ForfeitResult(updated, bookings, notes, news, notice)
    }

    /**
     * v2.2: forfeit one booked fight, on purpose, from fight week.
     * The same price as missing it — the booking leaves the list
     * and the loss goes on the record — but chosen, not suffered.
     * Ordinary fights only: a tournament bout is called off from
     * Career instead, so the competition is marked out too.
     */
    fun forfeitFight(fight: ScheduledFight) {
        val career = _career.value ?: return
        if (fight.tournamentTag != null) return
        if (fight !in career.scheduledFights) return
        val result = forfeitBookings(
            career, listOf(fight), career.month, career.year
        )
        _career.value = result.career
        if (result.notice != null) {
            showNotice(result.notice!!)
        }
        autosave()
    }

    /** The fight whose month has arrived — the one fight week
     * belongs to. v2.2: ONLY a booking dated in the current month
     * is due. A booking from an earlier month is overdue, and an
     * overdue booking is forfeited when the month advances, so it
     * can never be fought — the same man can never be fought twice
     * for a fresh purse. */
    fun dueScheduledFight(): ScheduledFight? {
        val career = _career.value ?: return null
        val key = career.year * 12 + career.month
        return career.scheduledFights
            .filter { it.monthKey() == key }
            .minByOrNull { it.monthKey() }
    }

    /**
     * v2 scheduling: arranging a fight books it for a FUTURE date —
     * never today. A normal fight is 1 month out (4 weeks); a big
     * fight — a title on the line or real bad blood — is 2 months
     * out (8 weeks), so the longer camps fit the gap. A second
     * fight always lands AFTER the last one already booked: no two
     * fights in the same month. The fight itself only happens when
     * its month arrives (startDueFight, from the dashboard's fight
     * week banner). Until then the player prepares: camps, sparring
     * against the opponent's style, and the press conference.
     */
    fun scheduleFight(opponent: Opponent) {
        val career = _career.value ?: return
        // v2.2: one booking per opponent — the same man can never
        // be booked twice, so he can never be fought twice either.
        // The Arrange screen filters booked opponents already, but
        // a challenge accept can still reach here with a man who is
        // already booked, so the guard lives here, not just in the
        // UI. Accepting a challenge against a man already booked is
        // answered by the booking that is already on the books.
        if (career.scheduledFights.any {
                it.opponentName == opponent.name
            }
        ) {
            showNotice(
                "Already booked vs ${opponent.name} — one fight " +
                    "with him is already on the books."
            )
            return
        }
        val currentKey = career.year * 12 + career.month
        val opponentBelts = _world.value.belts
            .filter { it.holderName == opponent.name }
            .map { it.org }
        var beltsAtStake = (opponentBelts + career.competitions.beltsHeld)
            .distinct()
        // v2.1 vacant belt: arranging a fight against a top-10 man
        // while a belt is vacant puts that belt on the line — the
        // player is top 10 too, so the bout is a real title fight.
        var vacantBeltOrg: String? = null
        if (career.vacantBelts.isNotEmpty() && career.rank <= 10 &&
            opponent.rank <= 10
        ) {
            val org = career.vacantBelts.first()
            vacantBeltOrg = org.displayName
            if (org !in beltsAtStake) beltsAtStake += org
        }
        val bigFight = beltsAtStake.isNotEmpty() ||
            badBloodWith(opponent.name) >= 30
        val gapMonths = if (bigFight) 2 else 1
        val lastBookedKey = career.scheduledFights
            .maxOfOrNull { it.monthKey() } ?: currentKey
        var fightKey = maxOf(currentKey + gapMonths, lastBookedKey + 1)
        // v2.1 injury: never book a fight inside the recovery
        // window — push the date out past recovery.
        var injuredPushed = false
        val injury = career.injury
        if (injury != null) {
            val earliestKey = currentKey + injury.monthsLeft
            if (fightKey < earliestKey) {
                fightKey = earliestKey
                injuredPushed = true
            }
        }
        val fightMonth = (fightKey - 1) % 12 + 1
        val fightYear = (fightKey - 1) / 12
        val venue = posterVenue(opponent.name)
        val scheduled = ScheduledFight(
            opponentName = opponent.name,
            opponentRecord = opponent.recordText(),
            opponentRank = opponent.rank,
            opponentStyle = opponent.style,
            month = fightMonth,
            year = fightYear,
            venue = venue,
            beltsAtStake = beltsAtStake.map { it.displayName },
            vacantBeltOrg = vacantBeltOrg
        )
        var updatedCareer = career.copy(
            scheduledFights = (career.scheduledFights + scheduled)
                .sortedBy { it.monthKey() }
        )
        _preselectedOpponent.value = null
        // Milestone 6 (v2): a big fight gets a poster — a title fight,
        // a fight where the player defends a belt, or a grudge fight.
        // Newest first, capped at 30, result stamped in finishFight.
        // The poster carries the FIGHT date, not the booking date.
        if (bigFight) {
            val poster = FightPoster(
                opponentName = opponent.name,
                opponentRecord = opponent.recordText(),
                playerName = career.fighter.name,
                playerRecord = career.fighter.record.display(),
                month = fightMonth,
                year = fightYear,
                venue = venue,
                belts = beltsAtStake.map { it.displayName },
                result = null,
                kind = if (beltsAtStake.isNotEmpty()) "TITLE" else "RIVALRY"
            )
            updatedCareer = updatedCareer.copy(
                posters = (listOf(poster) + career.posters).take(30)
            )
        }
        // The first pro fight ends the amateur phase.
        if (career.amateur.phaseActive) {
            updatedCareer = updatedCareer.copy(
                amateur = career.amateur.copy(phaseActive = false)
            )
        }
        _career.value = updatedCareer
        // The opponent's own preparation, in the news: his camp opens
        // the moment the fight is booked.
        val world = _world.value
        _world.value = world.copy(
            news = listOf(
                NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = "${opponent.name} opens camp for " +
                        "${career.fighter.name}",
                    body = "${opponent.name} has started camp ahead of " +
                        "his ${monthName(fightMonth)} $fightYear date " +
                        "with ${career.fighter.name} at $venue. " +
                        "\"I will be ready,\" he says.",
                    kind = NewsKind.GENERAL
                )
            ) + world.news
        )
        showNotice(
            "Fight scheduled: vs ${opponent.name} — " +
                scheduled.dateLine() +
                if (vacantBeltOrg != null) {
                    " — the vacant $vacantBeltOrg belt is on the line!"
                } else {
                    ""
                } +
                if (injuredPushed) {
                    " — moved out while your " +
                        "${injury?.type?.displayName?.lowercase()} heals."
                } else {
                    ""
                }
        )
        autosave()
    }

    /**
     * Fight week has arrived: turns the due scheduled fight into the
     * live session (weigh-in next). The scheduled fight stays booked
     * until the fight is fought or called off, so quitting mid
     * fight-week loses nothing — it is still there on relaunch.
     * Press-conference hype built during the gap carries into the
     * purse.
     */
    fun startDueFight(): Boolean {
        val career = _career.value ?: return false
        val due = dueScheduledFight() ?: return false
        // Look the opponent up in the world roster directly:
        // availableOpponents() deliberately excludes booked
        // opponents, and this man is booked — against the player.
        val opponent = _world.value.fighters
            .mapIndexedNotNull { index, rf ->
                if (rf.name == due.opponentName) {
                    rf.toOpponent(index + 1, career.year)
                } else {
                    null
                }
            }.firstOrNull()
            ?: return false
        val totalRounds = roundsForRank(career.rank)
        val basePurse = purseFor(career.rank, career.followers)
        val boostedPurse = basePurse *
            (100L + (career.promoter?.purseBoostPct ?: 0)) / 100L
        // Hype from the press conference fattens the purse.
        val hypedPurse = (boostedPurse *
            (1.0 + due.hype / 10.0 * 0.05)).toLong()
        val session = startSession(
            player = career.fighter,
            opponent = opponent,
            totalRounds = totalRounds,
            playerPurse = hypedPurse,
            oppPurse = purseFor(opponent.rank, opponent.wins * 10),
            badBlood = badBloodWith(opponent.name),
            condition = career.condition,
            moraleBoost = entranceMorale(career, opponent.rank),
            judges = JUDGE_POOL.shuffled(random).take(3)
        )
        _fightSession.value = session.copy(
            hype = due.hype,
            pressDone = due.pressDone
        )
        fightApplied = false
        // v2.1 crowd: the crowd bed starts as the fight starts.
        crowdStart()
        return true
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
        // Calling the fight off at the weigh-in cancels the booking
        // too: the scheduled fight leaves the list with the session.
        // v2.2: the booking is removed by the opponent it was made
        // against — one booking per opponent, so that IS the booking —
        // never by the month, so a booking can never survive a
        // cancel just because its date is not this month.
        val session = _fightSession.value
        val career = _career.value
        if (session != null && career != null) {
            _career.value = career.copy(
                scheduledFights = career.scheduledFights.filterNot {
                    it.opponentName == session.opponent.name
                }
            )
        }
        _fightSession.value = null
        // v2.1 crowd: no fight, no crowd.
        crowdStop()
    }

    /**
     * Weigh-in choice. Trash talk backfires on a big-hearted
     * opponent (Heart 70+): he feeds off it and walks in fired up
     * instead of rattled — his round-1 aggression rises instead of
     * falling, and the result says so plainly.
     */
    fun applyWeighIn(choice: WeighInChoice) {
        val session = _fightSession.value ?: return
        val backfires = choice == WeighInChoice.TRASH_TALK &&
            session.opponent.attributes.heart >= 70
        _fightSession.value = session.copy(
            weighInChoice = choice,
            badBlood = (session.badBlood + choice.badBloodDelta).coerceIn(0, 100),
            playerAggression = choice.playerAggression,
            oppAggression = if (backfires) {
                5
            } else {
                choice.oppAggression
            },
            weighInNote = if (backfires) {
                "It backfired — ${session.opponent.name} feeds off " +
                    "trash talk. He walks in fired up, not rattled."
            } else {
                null
            }
        )
    }

    /**
     * Plays the next round with the chosen strategy. When the round ends the
     * fight, or the distance is reached, the outcome is attached to the
     * session. v2.1: an answered instinct prompt forces All Out KO for
     * this round; the picked strategy is remembered for "repeat last";
     * a badly hurt opponent (under 30 health) raises the one-tap
     * instinct prompt once per hurt episode.
     */
    fun playRound(strategy: FightStrategy) {
        val session = _fightSession.value ?: return
        val career = _career.value ?: return
        if (session.outcome != null) return
        val effectiveStrategy = if (session.instinctAllOut) {
            FightStrategy.ALL_OUT_KO
        } else {
            strategy
        }
        val (updated, result) = simulateRound(
            session, career.fighter, effectiveStrategy, career.difficulty, random,
            cutmanLevel = career.cutmanLevel
        )
        var final = updated
        if (result.ended) {
            // v2: a count-out KO and a referee/doctor/corner stoppage
            // both end with the opponent's health above 0, so the
            // health and knockdown checks alone would mis-decide
            // them as losses. countOut is the opponent counted out;
            // oppStopped is the opponent stopped by the referee, the
            // doctor, or his own corner. (The player's own count-out
            // needs no flag: it already decides false here.)
            val playerWon = result.oppHealth <= 0 ||
                result.oppKnockdowns >= 3 ||
                updated.countOut ||
                updated.oppStopped
            val outcome = stoppageOutcome(updated, playerWon, result.endReason)
            final = updated.copy(outcome = outcome)
            // v2.1 crowd: a stoppage is a big moment — the crowd
            // roars, then the bed stops with the fight (finishFight
            // stops it for good).
            if (result.oppKnockdowns > 0 ||
                outcome.method == FightMethod.KO ||
                outcome.method == FightMethod.TKO
            ) {
                crowdStart()
            }
        } else if (updated.currentRound >= updated.totalRounds) {
            val outcome = decideFight(updated, career.difficulty, random)
            final = updated.copy(outcome = outcome)
        }
        // v2.1 instinct moment: he is badly hurt and the prompt has
        // not fired for this episode yet.
        var prompt = final.instinctPrompt
        var promptShown = final.instinctPromptShown
        if (final.outcome == null) {
            if (final.oppHealth >= 50) {
                // He recovered past 50: a fresh episode can prompt.
                promptShown = false
            } else if (final.oppHealth < 30 && !promptShown) {
                prompt = true
                promptShown = true
            }
        }
        _fightSession.value = final.copy(
            lastStrategy = effectiveStrategy,
            instinctPrompt = prompt,
            instinctPromptShown = promptShown,
            instinctAllOut = false
        )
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

    // ================= v2.3 (0.7.3) =================
    // Round-by-round decisions, live round stats, matchup and
    // checklist, championship roadmap, competition brackets,
    // projected training gains, the rematch button, the item-51
    // rematch cooldown, the item-54 title-shot paths, the item-55
    // big buys, and the item-56 mailbox (via coachMailboxForCareer).

    /** v2.3 idea 1: the player's between-rounds decision. The
     * engine reads session.roundPlan in the next simulateRound
     * and clears it there; this only records the choice. */
    fun applyRoundPlan(plan: RoundPlan) {
        val session = _fightSession.value ?: return
        _fightSession.value = session.copy(roundPlan = plan)
    }

    /** v2.3 idea 3: why this opponent is dangerous, in plain
     * language — style against style, then the two biggest stat
     * gaps, then a verdict. Danger follows the rating gap and the
     * style edge together. */
    fun styleMatchup(opponent: Opponent): StyleMatchup {
        val career = _career.value
        val player = career?.fighter
        val playerStyle = player?.style ?: Style.BOXER_PUNCHER
        val (edgeLine, edge) = when (playerStyle to opponent.style) {
            Style.SLUGGER to Style.OUT_BOXER -> "You walk him down — " +
                "he cannot run forever." to 1
            Style.OUT_BOXER to Style.SLUGGER -> "He is built to hunt " +
                "you down — he walks through jabs to land bombs." to -1
            Style.OUT_BOXER to Style.COUNTER_PUNCHER -> "He needs you " +
                "to come to him — and you will not." to 1
            Style.COUNTER_PUNCHER to Style.OUT_BOXER -> "He stays long " +
                "and will not walk into your traps." to -1
            Style.COUNTER_PUNCHER to Style.SLUGGER -> "He throws wide " +
                "and wild — every miss is your opening." to 1
            Style.SLUGGER to Style.COUNTER_PUNCHER -> "He waits for " +
                "your mistakes and punishes them." to -1
            Style.BOXER_PUNCHER to Style.BOXER_PUNCHER -> "Same style " +
                "— this one is decided by who wants it more." to 0
            else -> if (playerStyle == opponent.style) {
                "Same style — this one is decided by who wants " +
                    "it more." to 0
            } else {
                "He is a ${opponent.style.displayName} — " +
                    "${opponent.style.description}" to 0
            }
        }
        val lines = mutableListOf<String>()
        lines += "He is a ${opponent.style.displayName}: " +
            "${opponent.style.description}"
        lines += "You are a ${playerStyle.displayName} — $edgeLine"
        if (player != null) {
            val gaps = AttributeKey.entries.map { key ->
                key to (opponent.attributes.value(key) -
                    player.attributes.value(key))
            }.sortedByDescending { kotlin.math.abs(it.second) }
                .take(2)
            for ((key, gap) in gaps) {
                val opp = opponent.attributes.value(key)
                val mine = player.attributes.value(key)
                when {
                    gap >= 8 -> lines += "His ${key.displayName} " +
                        "($opp) is well above yours ($mine) — respect it."
                    gap >= 4 -> lines += "His ${key.displayName} " +
                        "($opp) edges yours ($mine)."
                    gap <= -8 -> lines += "Your ${key.displayName} " +
                        "($mine) is well above his ($opp) — use it."
                    gap <= -4 -> lines += "Your ${key.displayName} " +
                        "($mine) edges his ($opp)."
                }
            }
        }
        lines += "${opponent.name} is ${opponent.recordText()}, " +
            "ranked #${opponent.rank}."
        val playerRating = if (player != null) {
            AttributeKey.entries.sumOf {
                player.attributes.value(it)
            } / AttributeKey.entries.size
        } else {
            70
        }
        val gap = opponent.rating - playerRating
        val danger = when {
            gap >= 8 || (gap >= 4 && edge < 0) -> MatchupDanger.HIGH
            gap <= -8 || (gap <= -4 && edge > 0) -> MatchupDanger.LOW
            else -> MatchupDanger.EVEN
        }
        val verdict = when (danger) {
            MatchupDanger.HIGH -> "A hard night. Win it with the " +
                "game plan, not a brawl."
            MatchupDanger.LOW -> "You should win this one — but " +
                "never switch off."
            MatchupDanger.EVEN -> "A fair fight. Small things " +
                "decide it."
        }
        return StyleMatchup(
            playerStyle = playerStyle,
            opponentStyle = opponent.style,
            lines = lines,
            verdict = verdict,
            danger = danger
        )
    }

    /** v2.3 idea 4: fight preparation, READY or NEEDS ATTENTION.
     * Strategy is genuinely not set until fight week, so it always
     * reads as not yet on this screen — that is honest, not a bug:
     * the coach sets it after the weigh-in. There is no weight-cut
     * mechanic in the game, so condition is the physical-readiness
     * line (see the honest gaps in BUILD-LOG section 24). */
    fun fightChecklist(
        fight: ScheduledFight,
        opponent: Opponent
    ): List<PrepChecklistItem> {
        val career = _career.value ?: return emptyList()
        return listOf(
            PrepChecklistItem(
                label = "Camp done this month",
                ready = career.campDoneThisMonth,
                detail = if (career.campDoneThisMonth) {
                    "You trained this month."
                } else {
                    "No camp yet this month — start one before " +
                        "fight night."
                }
            ),
            PrepChecklistItem(
                label = "Sparring matched his style",
                ready = career.lastCampSparringStyle ==
                    opponent.style.name,
                detail = if (career.lastCampSparringStyle ==
                    opponent.style.name
                ) {
                    "You sparred a ${opponent.style.displayName} — " +
                        "just like him."
                } else {
                    "No sparring against a " +
                        "${opponent.style.displayName} yet — camp " +
                        "with one who fights like him."
                }
            ),
            PrepChecklistItem(
                label = "No injury",
                ready = career.injury == null,
                detail = if (career.injury == null) {
                    "Fit and ready."
                } else {
                    "Healing from " +
                        "${career.injury!!.type.displayName.lowercase()} " +
                        "— ${career.injury!!.monthsLeft} month(s) left."
                }
            ),
            PrepChecklistItem(
                label = "Fighting shape",
                ready = career.condition >= 50,
                detail = "Condition ${career.condition}% — " +
                    if (career.condition >= 50) {
                        "sharp enough for fight night."
                    } else {
                        "camp to sharpen up before the fight."
                    }
            ),
            PrepChecklistItem(
                label = "Strategy set",
                ready = false,
                detail = "Set in fight week, after the weigh-in — " +
                    "the coach walks you through it."
            )
        )
    }

    /** v2.3 idea 5 (and item 54): the championship roadmap — where
     * the player stands, who is next, and what each belt needs.
     * The man directly above is the roster fighter at index
     * rank - 2 (the roster is rank-ordered and the player's rank
     * counts him among the same 300); it is an approximation, not
     * a live re-sort — see BUILD-LOG section 24. */
    fun championshipRoadmap(): ChampionshipRoadmap {
        val career = _career.value
        val world = _world.value
        val rank = career?.rank ?: 500
        val record = career?.fighter?.record?.display() ?: "0-0 (0)"
        val beltsHeld = career?.competitions?.beltsHeld ?: emptyList()
        val nextTarget = if (rank > 1) {
            world.fighters.getOrNull((rank - 2).coerceAtLeast(0))
        } else {
            null
        }
        val nextTargetNote = if (nextTarget != null) {
            "Beat #${rank - 1} ${nextTarget.name} " +
                "(${nextTarget.wins}-${nextTarget.losses}, " +
                "${nextTarget.kos} KOs) to climb to #${rank - 1}."
        } else {
            "You are #1 in the world — defend the throne."
        }
        val beltRows = MAJOR_BELTS.map { org ->
            when {
                org in beltsHeld -> RoadmapBeltRow(
                    org = org,
                    holderName = career?.fighter?.name ?: "You",
                    holderRank = rank,
                    status = "You hold it — defend it"
                )
                else -> {
                    val holder = world.belts.firstOrNull {
                        it.org == org
                    }
                    if (holder == null) {
                        RoadmapBeltRow(
                            org = org,
                            holderName = "Vacant",
                            holderRank = null,
                            status = "Vacant — a top-10 fighter can " +
                                "fight for it"
                        )
                    } else {
                        val holderRank = world.rankOf(holder.holderName)
                        RoadmapBeltRow(
                            org = org,
                            holderName = holder.holderName,
                            holderRank = holderRank,
                            status = if (holderRank != null) {
                                "Beat #$holderRank ${holder.holderName} " +
                                    "to take it"
                            } else {
                                "Held by ${holder.holderName} — beat " +
                                    "him to take it"
                            }
                        )
                    }
                }
            }
        }
        val undisputedNote = if (beltsHeld.size == 4) {
            "UNDISPUTED CHAMPION — all four belts are yours."
        } else {
            "Undisputed: ${beltsHeld.size}/4 belts."
        }
        val rankNotes = buildList {
            if (rank <= 10) {
                add("Top 10 — title shots are open: call out the " +
                    "champion, or fight for a vacant belt.")
            }
            if (rank <= 8) {
                add("Top 8 — the Champions Tournament invites you " +
                    "in April.")
            }
            if (rank <= 5) {
                add("Top 5 — the champion's camp may offer you a " +
                    "title shot.")
            }
            if (rank == 1) {
                add("Champion — every contender wants your belts.")
            }
        }
        return ChampionshipRoadmap(
            rank = rank,
            record = record,
            beltsHeld = beltsHeld,
            nextTargetName = nextTarget?.name,
            nextTargetRank = if (nextTarget != null) rank - 1 else null,
            nextTargetNote = nextTargetNote,
            beltRows = beltRows,
            undisputedNote = undisputedNote,
            rankNotes = rankNotes
        )
    }

    /** v2.3 idea 7: visual competition brackets — the player's
     * route to the final, round by round. A round is WON/LOST from
     * its fight poster, BOOKED from the scheduled fight, NEXT when
     * it is the next unplayed round, LOCKED until the round before
     * it is won. Only competitions entered this year are shown. */
    fun competitionBrackets(): List<CompetitionBracket> {
        val career = _career.value ?: return emptyList()
        val year = career.year
        val posters = career.posters
        val scheduled = career.scheduledFights
        fun posterFor(month: Int): FightPoster? =
            posters.firstOrNull { it.month == month && it.year == year }
        fun bookedFor(tag: String): ScheduledFight? =
            scheduled.firstOrNull { it.tournamentTag == tag }
        fun roundFromPoster(
            label: String, month: Int, tag: String,
            previousWon: Boolean, prevLabel: String?
        ): BracketRound {
            val poster = posterFor(month)
            val booked = bookedFor(tag)
            val result = poster?.result
            return when {
                result != null && result.startsWith("W") -> BracketRound(
                    label = label,
                    monthLabel = monthName(month),
                    opponentName = poster.opponentName,
                    status = BracketRoundStatus.WON,
                    detail = "Beat ${poster.opponentName}"
                )
                result != null && result.startsWith("L") -> BracketRound(
                    label = label,
                    monthLabel = monthName(month),
                    opponentName = poster.opponentName,
                    status = BracketRoundStatus.LOST,
                    detail = "Lost to ${poster.opponentName}"
                )
                booked != null -> BracketRound(
                    label = label,
                    monthLabel = monthName(month),
                    opponentName = booked.opponentName,
                    status = BracketRoundStatus.BOOKED,
                    detail = "vs ${booked.opponentName} — booked"
                )
                !previousWon -> BracketRound(
                    label = label,
                    monthLabel = monthName(month),
                    opponentName = null,
                    status = BracketRoundStatus.LOCKED,
                    detail = if (prevLabel != null) {
                        "Win the $prevLabel to reach this"
                    } else {
                        "Not reached yet"
                    }
                )
                else -> BracketRound(
                    label = label,
                    monthLabel = monthName(month),
                    opponentName = null,
                    status = BracketRoundStatus.NEXT,
                    detail = "Your next bout"
                )
            }
        }
        val brackets = mutableListOf<CompetitionBracket>()
        val cup = career.competitions.cup
        if (cup.stage != CupStage.NOT_ENTERED && cup.year == year) {
            val qf = roundFromPoster(
                "Quarter-final", 1, "CUP_QF", true, null
            )
            val sf = roundFromPoster(
                "Semi-final", 2, "CUP_SF",
                qf.status == BracketRoundStatus.WON, "quarter-final"
            )
            val final = roundFromPoster(
                "Final", 3, "CUP_FINAL",
                sf.status == BracketRoundStatus.WON, "semi-final"
            )
            // A missed bout (forfeit) leaves no poster: the first
            // unplayed round of a finished run is the lost one.
            val rounds = listOf(qf, sf, final).let { list ->
                if (cup.stage == CupStage.OUT) {
                    val lostIdx = list.indexOfFirst {
                        it.status == BracketRoundStatus.LOST
                    }
                    if (lostIdx == -1) {
                        val firstOpen = list.indexOfFirst {
                            it.status == BracketRoundStatus.NEXT ||
                                it.status == BracketRoundStatus.LOCKED
                        }
                        if (firstOpen >= 0) {
                            list.mapIndexed { idx, round ->
                                if (idx == firstOpen) {
                                    round.copy(
                                        status = BracketRoundStatus.LOST,
                                        detail = "Missed the bout — out."
                                    )
                                } else {
                                    round
                                }
                            }
                        } else {
                            list
                        }
                    } else {
                        list
                    }
                } else {
                    list
                }
            }
            brackets += CompetitionBracket(
                title = "Knockout Cup",
                rounds = rounds,
                prizeNote = if (cup.stage == CupStage.WON) {
                    "Cup winner — $2,000 and the trophy."
                } else {
                    "Win three fights in January, February and " +
                        "March — $2,000 for the winner."
                }
            )
        }
        val tourney = career.competitions.tournament
        if (tourney.stage != TournamentStage.NOT_ENTERED &&
            tourney.year == year
        ) {
            val invited = tourney.stage == TournamentStage.INVITED
            val lockDetail = "Answer the invite to enter"
            fun groupRound(
                label: String, month: Int, tag: String,
                won: Boolean, lost: Boolean, previousWon: Boolean
            ): BracketRound {
                val poster = posterFor(month)
                val booked = bookedFor(tag)
                val result = poster?.result
                return when {
                    result != null && result.startsWith("W") -> BracketRound(
                        label, monthName(month), poster.opponentName,
                        BracketRoundStatus.WON, "Beat ${poster.opponentName}"
                    )
                    result != null && result.startsWith("L") -> BracketRound(
                        label, monthName(month), poster.opponentName,
                        BracketRoundStatus.LOST,
                        "Lost to ${poster.opponentName}"
                    )
                    booked != null -> BracketRound(
                        label, monthName(month), booked.opponentName,
                        BracketRoundStatus.BOOKED,
                        "vs ${booked.opponentName} — booked"
                    )
                    invited -> BracketRound(
                        label, monthName(month), null,
                        BracketRoundStatus.LOCKED, lockDetail
                    )
                    won -> BracketRound(
                        label, monthName(month),
                        poster?.opponentName, BracketRoundStatus.WON,
                        if (poster != null) {
                            "Beat ${poster.opponentName}"
                        } else {
                            "Won"
                        }
                    )
                    lost -> BracketRound(
                        label, monthName(month),
                        poster?.opponentName, BracketRoundStatus.LOST,
                        if (poster != null) {
                            "Lost to ${poster.opponentName}"
                        } else {
                            "Lost"
                        }
                    )
                    !previousWon -> BracketRound(
                        label, monthName(month), null,
                        BracketRoundStatus.LOCKED,
                        "Win the group bout before this to reach it"
                    )
                    else -> BracketRound(
                        label, monthName(month), null,
                        BracketRoundStatus.NEXT, "Your next bout"
                    )
                }
            }
            val bout1 = groupRound(
                "Group bout 1", 5, "CHAMP_GROUP_1",
                won = tourney.groupWins >= 1,
                lost = tourney.groupBouts >= 1 && tourney.groupWins == 0,
                previousWon = true
            )
            val bout2 = groupRound(
                "Group bout 2", 6, "CHAMP_GROUP_2",
                won = tourney.groupWins >= 2,
                lost = tourney.groupBouts >= 2 && tourney.groupWins == 1,
                previousWon = bout1.status == BracketRoundStatus.WON
            )
            val finalWon = tourney.stage == TournamentStage.WON
            val finalLost = tourney.stage == TournamentStage.OUT &&
                tourney.groupBouts >= 2 && tourney.groupWins >= 2
            val final = groupRound(
                "Final", 7, "CHAMP_FINAL",
                won = finalWon, lost = finalLost,
                previousWon = bout2.status == BracketRoundStatus.WON
            )
            brackets += CompetitionBracket(
                title = "Champions Tournament",
                rounds = listOf(bout1, bout2, final),
                prizeNote = if (tourney.stage == TournamentStage.WON) {
                    "Champion of Champions — $5,000 and the trophy."
                } else {
                    "Two group bouts in May and June, then the July " +
                        "final — $5,000 for the winner."
                }
            )
        }
        val nations = career.competitions.nations
        if (nations.stage != NationsStage.NOT_ENTERED &&
            nations.year == year
        ) {
            val calledUp = nations.stage == NationsStage.CALLED_UP
            val semi = if (calledUp) {
                BracketRound(
                    "Semi-final", monthName(11), null,
                    BracketRoundStatus.LOCKED,
                    "Answer the call-up to enter"
                )
            } else {
                roundFromPoster(
                    "Semi-final", 11, "NATIONS_SEMI", true, null
                )
            }
            val final = if (calledUp) {
                BracketRound(
                    "Final", monthName(12), null,
                    BracketRoundStatus.LOCKED,
                    "Answer the call-up to enter"
                )
            } else {
                roundFromPoster(
                    "Final", 12, "NATIONS_FINAL",
                    semi.status == BracketRoundStatus.WON, "semi-final"
                )
            }
            brackets += CompetitionBracket(
                title = "Nations Cup",
                rounds = listOf(semi, final),
                prizeNote = if (nations.stage == NationsStage.WON) {
                    "World champions — your country holds the cup."
                } else {
                    "Semi-final in November, final in December — " +
                        "your country against the world."
                }
            )
        }
        return brackets
    }

    /** v2.3 idea 6: projected training gains BEFORE committing.
     * Built on campBaseDeltas — the same deterministic gains
     * runCamp uses — plus the trainer-bond bonus, at full drill
     * effort (drill factor 1.0). Drills in camp can only lower
     * the number, and a great sparring session can add a little
     * more; the UI says so. Returns current -> projected per
     * attribute, only for attributes that actually move. */
    fun previewCampGains(
        focus: CampFocus,
        length: CampLength,
        sparringStyle: Style?
    ): Map<AttributeKey, Pair<Int, Int>> {
        val career = _career.value ?: return emptyMap()
        val opponentStyle = _fightSession.value?.opponent?.style
            ?: nextScheduledFight()?.opponentStyle
        val base = campBaseDeltas(
            focus, length, sparringStyle, opponentStyle,
            career.trainer, career.gymLevel
        )
        val newBond = if (career.trainer != null) {
            (career.trainerBond + 2).coerceAtMost(100)
        } else {
            career.trainerBond
        }
        val bondBonus = newBond / 25
        val attrs = career.fighter.attributes
        return base.mapValues { (key, gain) ->
            val projected = if (gain > 0) gain + bondBonus else gain
            val current = attrs.value(key)
            current to (current + projected).coerceIn(1, 99)
        }.filter { (_, pair) -> pair.first != pair.second }
    }

    /** v2.3 idea 8: the rematch button books the rematch right
     * here — no preselect, no extra screen. Replaces demandRematch
     * (deleted): same +15 bad blood and the same news line, then
     * the normal scheduling rules (1 month out, 2 for a title or
     * real bad blood, never two fights in the same month, one
     * booking per opponent). */
    fun scheduleRematch(opponentName: String) {
        val career = _career.value ?: return
        val roster = _world.value.fighters
            .mapIndexedNotNull { index, rf ->
                if (rf.name == opponentName) {
                    rf.toOpponent(index + 1, career.year)
                } else {
                    null
                }
            }.firstOrNull() ?: return
        _career.value = career.copy(
            rivalries = updateRivalry(
                career.rivalries,
                opponentName,
                (badBloodWith(opponentName) + 15).coerceAtMost(100)
            )
        )
        scheduleFight(roster)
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
        autosave()
    }

    /** v2.3 item 55: buy a big purchase. One-time, half back on
     * resale, fans and legacy on the spot. Mirrors buyLuxury: the
     * game's net worth counts the spend (see buyHome/buyLuxury),
     * so a big buy lowers net worth by its price — the reward is
     * followers and legacy, not the balance sheet. */
    fun buyBigBuy(defId: String): Boolean {
        val career = _career.value ?: return false
        if (defId in career.bigBuysOwned) return false
        val def = BIG_BUY_DEFS.find { it.id == defId } ?: return false
        if (career.cash < def.cost) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Bought big buy — ${def.name}", -def.cost
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - def.cost,
            bigBuysOwned = career.bigBuysOwned + defId,
            followers = career.followers + def.followers
        )
        val world = _world.value
        _world.value = world.copy(
            news = listOf(
                NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = "${career.fighter.name} buys " +
                        "the ${def.name}",
                    body = "The champion's life, in full view — " +
                        "${def.followers} new fans followed the " +
                        "purchase.",
                    kind = NewsKind.MONEY
                )
            ) + world.news
        )
        autosave()
        return true
    }

    /** v2.3 item 55: sell a big purchase for half what it cost.
     * Fans stay won. Mirrors sellLuxury. */
    fun sellBigBuy(defId: String): Boolean {
        val career = _career.value ?: return false
        if (defId !in career.bigBuysOwned) return false
        val def = BIG_BUY_DEFS.find { it.id == defId } ?: return false
        val value = bigBuySellValue(def)
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Sold big buy — ${def.name}", value
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth + value,
            bigBuysOwned = career.bigBuysOwned - defId
        )
        autosave()
        return true
    }

    /** v2.3 item 56: the coach's mailbox for the dashboard —
     * the same next-action logic as the coach card, via
     * coachMailboxForCareer, so the two can never disagree. */
    fun coachMailbox(): List<MailboxItem> {
        val career = _career.value ?: return emptyList()
        return coachMailboxForCareer(
            career = career,
            dueFight = dueScheduledFight(),
            nextFight = nextScheduledFight(),
            pressConferenceAvailable = pressConferenceAvailable()
        )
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

        // v2: a lingering cut-eye injury from this fight. Only when
        // the player was cut or swollen and has no injury already:
        // a cut is 25%, swelling alone is 15%. Always a cut eye,
        // 1 month. The outcome carries it for the result screen.
        val lingeringInjury: String? =
            if (career.injury != null) {
                null
            } else if (outcome.playerCut) {
                if (random.nextDouble() < 0.25) "cut eye" else null
            } else if (outcome.playerSwelling) {
                if (random.nextDouble() < 0.15) "cut eye" else null
            } else {
                null
            }

        val newRank = rankAfterFight(
            career.rank, opponent.rank, outcome.playerWon, outcome.draw
        )
        // v2 accurate money: the purse split, as it was actually
        // paid. The trainer's cut drops to 5% for one fight once
        // the bond reaches 75 — a loyal trainer gives his man a
        // break, once. No manager means no manager's cut at all.
        val bondDiscount = career.trainer != null &&
            career.trainerBond >= 75 && !career.trainerBondCutUsed
        val trainerCutPct = if (bondDiscount) {
            5
        } else {
            career.trainer?.purseCutPct ?: 0
        }
        val trainerCut = outcome.playerPurse * trainerCutPct / 100L
        // Milestone 5: a promoter takes his cut, but he also replaced the
        // manager's 15% with 5% — the promoter runs the business now.
        val managerCutPct = when {
            career.managerName == "None" -> 0L
            career.promoter != null -> 5L
            else -> 15L
        }
        val managerCut = outcome.playerPurse * managerCutPct / 100L
        val promoterCut = career.promoter
            ?.let { outcome.playerPurse * it.cutPct / 100L } ?: 0L
        val purseNet = outcome.playerPurse - trainerCut - managerCut -
            promoterCut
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
        // Milestone 6 (v2): the poster result, stamped onto the matching
        // poster (same opponent, same month, still unfought).
        val posterResult = when {
            outcome.draw -> "D — Draw"
            outcome.playerWon -> when (outcome.method) {
                FightMethod.KO, FightMethod.TKO ->
                    "W — ${outcome.method.name} R${outcome.endRound}"
                else -> "W — ${outcome.method.name}"
            }
            else -> when (outcome.method) {
                FightMethod.KO, FightMethod.TKO ->
                    "L — ${outcome.method.name} R${outcome.endRound}"
                else -> "L — ${outcome.method.name}"
            }
        }
        // v2 accurate money: the purse lands on the ledger in the
        // order it was paid — gross in, each cut out — so the
        // balance after every line is real cash, and the last line
        // lands exactly on the net the fighter kept. A purse
        // resets the manager's dry spell to zero.
        var purseLedger = career.moneyLedger
        var purseCash = career.cash
        fun postPurse(label: String, amount: Long) {
            val posted = postMoney(
                purseLedger, career.month, career.year, purseCash, label, amount
            )
            purseLedger = posted.first
            purseCash = posted.second
        }
        postPurse("Purse — vs ${opponent.name}", outcome.playerPurse)
        if (trainerCut > 0L) {
            postPurse(
                "Trainer cut — ${career.trainer?.name} ($trainerCutPct%)",
                -trainerCut
            )
        }
        if (managerCut > 0L) {
            postPurse("Manager cut ($managerCutPct%)", -managerCut)
        }
        if (promoterCut > 0L) {
            postPurse(
                "Promoter cut — ${career.promoter?.name}",
                -promoterCut
            )
        }

        // v2 challenges: the fought bout's tournament tag, read before
        // the booking leaves the list. v2.2: matched by opponent —
        // one booking per opponent, so that IS the booking — never
        // by the month, so a fought bout always clears.
        val foughtTag = career.scheduledFights.firstOrNull {
            it.opponentName == opponent.name
        }?.tournamentTag
        // v2 challenges: a beaten rival with real bad blood left
        // demands a rematch, about half the time.
        val rematchChallenge: Challenge? =
            if (outcome.playerWon && !outcome.draw &&
                session.badBlood >= 30 &&
                random.nextDouble() < 0.50
            ) {
                Challenge(
                    challengerName = opponent.name,
                    challengerRecord = opponent.recordText(),
                    challengerRank = opponent.rank,
                    kind = ChallengeKind.RIVALRY,
                    beltOrg = null,
                    issuedMonth = career.month,
                    issuedYear = career.year,
                    purseOffer = purseFor(opponent.rank, career.followers)
                )
            } else {
                null
            }

        val updated = career.copy(
            fighter = career.fighter.copy(record = newRecord),
            cash = purseCash,
            netWorth = career.netWorth + purseNet,
            followers = (career.followers + outcome.followersChange)
                .coerceAtLeast(0),
            rank = newRank,
            condition = (career.condition - 15).coerceAtLeast(30),
            injury = if (lingeringInjury != null) {
                Injury(InjuryType.CUT_EYE, InjuryType.CUT_EYE.baseMonths)
            } else {
                career.injury
            },
            rivalries = updatedRivalries,
            winStreak = newWinStreak,
            consecutiveLosses = newLosses,
            campDoneThisMonth = false,
            lastCampSparringStyle = null,
            // v2 challenges: a rematch demand lands with the result.
            challenges = if (rematchChallenge != null) {
                career.challenges + rematchChallenge
            } else {
                career.challenges
            },
            // v2 scheduling: the fight is fought, so it leaves the
            // booked list — the result now lives in BOXREC instead.
            // v2.2: removed by opponent, never by the month.
            scheduledFights = career.scheduledFights.filterNot {
                it.opponentName == opponent.name
            },
            // Milestone 6 (v2): career earnings and the poster result.
            careerEarnings = career.careerEarnings + purseNet,
            // v2 accurate money: the purse ledger, a fresh start for
            // the manager's dry spell, and the bond discount spent
            // if this fight used it.
            moneyLedger = purseLedger,
            monthsWithoutPurse = 0,
            trainerBondCutUsed = career.trainerBondCutUsed || bondDiscount,
            posters = career.posters.map { poster ->
                if (poster.opponentName == opponent.name &&
                    poster.month == career.month &&
                    poster.year == career.year &&
                    poster.result == null
                ) {
                    poster.copy(result = posterResult)
                } else {
                    poster
                }
            },
            // The record book: every fight, newest last, for BOXREC.
            fightHistory = career.fightHistory + FightRecord(
                opponentName = opponent.name,
                result = when {
                    outcome.draw -> "D"
                    outcome.playerWon -> "W"
                    else -> "L"
                },
                method = outcome.method.name,
                round = outcome.endRound,
                month = career.month,
                year = career.year,
                rounds = session.totalRounds,
                purse = purseNet
            )
        )
        // v2.1 injury: a new lingering injury pushes any booked fight
        // inside the recovery window out past recovery, keeping
        // opponent, venue and belts — and the move makes the news.
        _career.value = run {
            val newInjury = updated.injury
            if (lingeringInjury == null || newInjury == null) {
                updated
            } else {
                val injuryNotes = mutableListOf<String>()
                val postponed = postponeInjuredFights(
                    updated.scheduledFights, newInjury,
                    career.year * 12 + career.month, injuryNotes
                )
                if (injuryNotes.isNotEmpty()) {
                    val worldNow = _world.value
                    _world.value = worldNow.copy(
                        news = listOf(
                            NewsItem(
                                month = worldNow.month,
                                year = worldNow.year,
                                headline = "Fight moved while " +
                                    "${career.fighter.name} heals",
                                body = injuryNotes.joinToString(" "),
                                kind = NewsKind.GENERAL
                            )
                        ) + worldNow.news
                    )
                }
                updated.copy(scheduledFights = postponed)
            }
        }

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
        // v2.1 vacant belt: winning a bout fought for a vacant belt
        // wins that belt. Losing leaves it vacant for another day.
        var vacantBelts = career.vacantBelts
        val foughtVacantOrg = career.scheduledFights.firstOrNull {
            it.opponentName == opponent.name
        }?.vacantBeltOrg
        if (outcome.playerWon && foughtVacantOrg != null) {
            val org = BeltOrg.values().firstOrNull {
                it.displayName == foughtVacantOrg
            }
            if (org != null && org !in newBeltsHeld) {
                newBeltsHeld += org
                vacantBelts = vacantBelts - org
                beltNews += NewsItem(
                    month = world.month,
                    year = world.year,
                    headline = "${career.fighter.name} wins the " +
                        "vacant ${org.displayName} title!",
                    body = "The vacant ${org.displayName} belt has a " +
                        "new holder after ${opponent.name} was beaten.",
                    kind = NewsKind.TITLE
                )
            }
        }
        // v2.3 item 54: the world must remember the PLAYER holds a
        // belt. Before this, winning a belt only removed the old
        // holder from the world list and never wrote the player in,
        // so the next month's belt repair crowned a roster fighter
        // as holder of the player's belt — the game itself forgot
        // the player was champion, and no defence was ever ordered
        // for a belt the world thought someone else held.
        for (org in newBeltsHeld) {
            worldBelts.removeAll { it.org == org }
            worldBelts += BeltHolder(org, career.fighter.name)
        }
        // Milestone 6 (v2): the first belt is the trainer's moment too.
        val firstTitleWon = career.competitions.beltsHeld.isEmpty() &&
            newBeltsHeld.isNotEmpty()
        if (newBeltsHeld != career.competitions.beltsHeld ||
            newTitleDefences != career.competitions.titleDefences
        ) {
            _career.value = (_career.value ?: updated).copy(
                competitions = career.competitions.copy(
                    beltsHeld = newBeltsHeld,
                    titleDefences = newTitleDefences
                ),
                // v2 challenges: a belt won or defended resets the
                // mandatory clock — 6 months from here.
                lastDefenceKey = career.year * 12 + career.month,
                firstTitleWithTrainer = career.firstTitleWithTrainer ||
                    firstTitleWon,
                vacantBelts = vacantBelts
            )
        }
        val updatedFighters = world.fighters.map { rosterFighter ->
            if (rosterFighter.name != opponent.name) {
                rosterFighter
            } else if (outcome.playerWon || outcome.draw) {
                rosterFighter.copy(
                    losses = rosterFighter.losses + if (outcome.draw) 0 else 1,
                    draws = rosterFighter.draws + if (outcome.draw) 1 else 0,
                    rating = (rosterFighter.rating - 1).coerceIn(50, 99),
                    consecutiveLosses = rosterFighter.consecutiveLosses +
                        if (outcome.draw) 0 else 1
                )
            } else {
                rosterFighter.copy(
                    wins = rosterFighter.wins + 1,
                    consecutiveLosses = 0,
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
        val resultBodyBase = if (outcome.controversial) {
            "A controversial decision — the crowd booed the verdict as " +
                "${career.fighter.name} was judged to have lost a fight most " +
                "ringside observers scored the other way. The press is " +
                "calling it a robbery, the fans are furious at the judges, " +
                "and ${career.fighter.name} is already demanding the rematch."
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
        // v2: the fight's story in Boxing News, from the outcome's
        // real numbers — knockdowns, the count, cuts and swelling.
        // Each bit is a full sentence with its own subject.
        val storyBits = mutableListOf<String>()
        if (outcome.countOut) {
            storyBits += "${opponent.name} was counted out at 10 in " +
                "round ${outcome.endRound}."
        } else if (outcome.oppKnockdowns > 0) {
            val times = when (outcome.oppKnockdowns) {
                1 -> "once"
                2 -> "twice"
                else -> "${outcome.oppKnockdowns} times"
            }
            val beaten = if (outcome.lastRiseAt > 0) {
                ", beaten at the count of ${outcome.lastRiseAt}"
            } else {
                ""
            }
            storyBits += "${career.fighter.name} dropped " +
                "${opponent.name} $times$beaten."
        }
        if (outcome.playerCountOut) {
            storyBits += "${career.fighter.name} was counted out at 10 " +
                "in round ${outcome.endRound}."
        } else if (outcome.playerKnockdowns > 0) {
            val times = when (outcome.playerKnockdowns) {
                1 -> "once"
                2 -> "twice"
                else -> "${outcome.playerKnockdowns} times"
            }
            val beaten = if (outcome.lastRiseAt > 0) {
                ", beating the count at ${outcome.lastRiseAt}"
            } else {
                ""
            }
            storyBits += "${opponent.name} dropped " +
                "${career.fighter.name} $times$beaten."
        }
        if (outcome.oppCut) {
            storyBits += "${opponent.name} was cut over the eye."
        }
        if (outcome.playerCut) {
            storyBits += "${career.fighter.name} was cut over the left eye."
        }
        if (outcome.oppSwelling) {
            storyBits += "${opponent.name}'s eye swelled shut."
        }
        if (outcome.playerSwelling) {
            storyBits += "${career.fighter.name}'s eye swelled shut."
        }
        if (lingeringInjury != null) {
            storyBits += "${career.fighter.name} left with a $lingeringInjury."
        }
        val resultBody = if (storyBits.isEmpty()) {
            resultBodyBase
        } else {
            "$resultBodyBase ${storyBits.joinToString(" ")}"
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

        val rankedOutcome = outcome.copy(
            oldRank = career.rank,
            newRank = newRank,
            lingeringInjury = lingeringInjury,
            purseGross = outcome.playerPurse,
            trainerCut = trainerCut,
            trainerCutPct = trainerCutPct,
            managerCut = managerCut,
            managerCutPct = managerCutPct.toInt(),
            promoterCut = promoterCut,
            promoterName = career.promoter?.name,
            purseNet = purseNet
        )
        _fightSession.value = session.copy(outcome = rankedOutcome)
        // v2 competitions: a tournament bout advances the tournament —
        // next bout, prize, or out. Runs on the live career (belts
        // and record already applied above).
        if (foughtTag != null) {
            val afterTournament = advanceTournamentAfterBout(
                _career.value ?: updated, foughtTag, rankedOutcome,
                opponent
            )
            _career.value = afterTournament.career
            if (afterTournament.news.isNotEmpty()) {
                val currentWorld = _world.value
                _world.value = currentWorld.copy(
                    news = afterTournament.news + currentWorld.news
                )
            }
            if (afterTournament.followersDelta != 0) {
                val withFans = _career.value ?: updated
                _career.value = withFans.copy(
                    followers = (withFans.followers +
                        afterTournament.followersDelta).coerceAtLeast(0)
                )
            }
            // v2.1 ledger: a tournament prize is posted through
            // postMoney, so the ledger line and the cash agree.
            if (afterTournament.moneyLines.isNotEmpty()) {
                var prizeCareer = _career.value ?: updated
                var prizeLedger = prizeCareer.moneyLedger
                var prizeCash = prizeCareer.cash
                var prizeNet = prizeCareer.netWorth
                for (line in afterTournament.moneyLines) {
                    val posted = postMoney(
                        prizeLedger, prizeCareer.month, prizeCareer.year,
                        prizeCash, line.label, line.amount
                    )
                    prizeLedger = posted.first
                    prizeCash = posted.second
                    prizeNet += line.amount
                }
                _career.value = prizeCareer.copy(
                    cash = prizeCash,
                    netWorth = prizeNet,
                    moneyLedger = prizeLedger
                )
            }
        }
        // The fight is over and its result is in the career: autosave now.
        autosave()
        // v2.1 crowd: the fight is over, the crowd bed stops.
        crowdStop()
        // v2.1 records: a new #1 in the record book is celebrated once.
        val liveCareer = _career.value ?: updated
        val newRecordLabels = detectNewRecords(liveCareer)
        if (newRecordLabels.isNotEmpty()) {
            _career.value = liveCareer.copy(
                newRecords = liveCareer.newRecords + newRecordLabels
            )
            showNotice(
                "🏆 NEW RECORD! ${newRecordLabels.joinToString(", ")} — " +
                    "you are #1."
            )
        }
        // Milestone 6 (v2): the shared celebration — the trainer finally
        // has his champion. Shown after the autosave so the notice
        // is not overwritten by the "Autosaved" note.
        if (firstTitleWon && career.trainer != null) {
            showNotice(
                "🏆 We did it — ${career.trainer.name} finally has " +
                    "his champion!"
            )
        }
        // Milestone 6 (v2): a fight can complete a goal.
        checkGoals()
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
    /** One call-out per month (OWNER-FEEDBACK item 19): the second
     * call-out in the same month is refused and returns false, so
     * the UI can say why instead of silently spending the heat. */
    fun callOut(opponent: Opponent): Boolean {
        val career = _career.value ?: return false
        val key = career.year * 12 + career.month
        if (career.lastCallOutMonthKey == key) return false
        _career.value = career.copy(
            lastCallOutMonthKey = key,
            rivalries = updateRivalry(
                career.rivalries,
                opponent.name,
                (badBloodWith(opponent.name) + 10).coerceAtMost(100)
            )
        )
        _preselectedOpponent.value = opponent.name
        return true
    }

    fun clearFight() {
        _fightSession.value = null
        fightApplied = false
        // v2.1 crowd: the fight is gone, so is the crowd bed.
        crowdStop()
    }

    /** v2 challenges: accept — books the fight with the normal
     * scheduling rule (1 month out, 2 if a belt or real bad blood
     * is involved, never two fights in the same month). A
     * renegotiated purse rides as hype 50 on the booked fight:
     * startDueFight fattens the purse 5% per 10 hype, so hype 50
     * is exactly the agreed +25%. */
    fun acceptChallenge(challenge: Challenge) {
        val career = _career.value ?: return
        if (challenge !in career.challenges) return
        val roster = _world.value.fighters
            .mapIndexedNotNull { index, rf ->
                if (rf.name == challenge.challengerName) {
                    rf.toOpponent(index + 1, career.year)
                } else {
                    null
                }
            }.firstOrNull()
        if (roster == null) {
            // The challenger has moved on (retired, past his peak):
            // the challenge is simply off.
            _career.value = career.copy(
                challenges = career.challenges - challenge
            )
            showNotice(
                "The challenge from ${challenge.challengerName} " +
                    "is off — he has moved on."
            )
            autosave()
            return
        }
        _career.value = career.copy(
            challenges = career.challenges - challenge
        )
        scheduleFight(roster)
        if (challenge.negotiated) {
            val booked = _career.value ?: return
            _career.value = booked.copy(
                scheduledFights = booked.scheduledFights.map {
                    if (it.opponentName == roster.name && it.hype < 50) {
                        it.copy(hype = 50)
                    } else {
                        it
                    }
                }
            )
        }
        autosave()
    }

    /** v2 challenges: decline costs −100 fans, +15 Bad Blood and
     * −10 goodwill. A mandatory cannot be declined away: the
     * warning is the answer, the challenge stays open, and the
     * strip clock keeps running. */
    fun declineChallenge(challenge: Challenge) {
        val career = _career.value ?: return
        if (challenge !in career.challenges) return
        val name = challenge.challengerName
        val blood = (badBloodWith(name) + 15).coerceAtMost(100)
        val world = _world.value
        if (challenge.kind == ChallengeKind.MANDATORY) {
            _career.value = career.copy(
                challenges = career.challenges.map {
                    if (it == challenge) it.copy(warned = true) else it
                },
                followers = (career.followers - 100).coerceAtLeast(0),
                socialGoodwill = (career.socialGoodwill - 10)
                    .coerceIn(-100, 100),
                rivalries = updateRivalry(career.rivalries, name, blood)
            )
            _world.value = world.copy(
                news = listOf(
                    NewsItem(
                        month = world.month,
                        year = world.year,
                        headline = "${career.fighter.name} turns down " +
                            "the mandatory defence",
                        body = "The champion has put off the ordered " +
                            "defence against $name. The sanctioning " +
                            "body has warned him: answer it, or the " +
                            "belt goes.",
                        kind = NewsKind.TITLE
                    )
                ) + world.news
            )
            showNotice(
                "⚠️ You turned down a mandatory — the sanctioning " +
                    "body has warned you. The challenge stays open."
            )
        } else {
            _career.value = career.copy(
                challenges = career.challenges - challenge,
                followers = (career.followers - 100).coerceAtLeast(0),
                socialGoodwill = (career.socialGoodwill - 10)
                    .coerceIn(-100, 100),
                rivalries = updateRivalry(career.rivalries, name, blood)
            )
            _world.value = world.copy(
                news = listOf(
                    NewsItem(
                        month = world.month,
                        year = world.year,
                        headline = "${career.fighter.name} turns down " +
                            "$name's challenge",
                        body = "$name called the champion out and got " +
                            "silence back. The fans are unimpressed, " +
                            "and the grudge is hotter than ever.",
                        kind = NewsKind.GENERAL
                    )
                ) + world.news
            )
            showNotice(
                "You turned down $name's challenge. " +
                    "−100 fans, goodwill −10."
            )
        }
        autosave()
    }

    /** v2 challenges: negotiate the purse, once per challenge.
     * 50% agree (purse +25%), 25% refuse (Bad Blood +5), 25% go
     * public (goodwill −5, press news, and a feed post while the
     * challenge is pending — see the Social.kt patch). */
    fun negotiateChallenge(challenge: Challenge) {
        val career = _career.value ?: return
        if (challenge !in career.challenges || challenge.negotiated) return
        val name = challenge.challengerName
        val marked = career.challenges.map {
            if (it == challenge) it.copy(negotiated = true) else it
        }
        val roll = random.nextDouble()
        when {
            roll < 0.50 -> {
                val raised = marked.map {
                    if (it.challengerName == name) {
                        it.copy(purseOffer = it.purseOffer * 5 / 4)
                    } else {
                        it
                    }
                }
                _career.value = career.copy(challenges = raised)
                showNotice(
                    "$name agreed to the bigger purse — " +
                        "\$${challenge.purseOffer * 5 / 4} on the " +
                        "table now."
                )
            }
            roll < 0.75 -> {
                _career.value = career.copy(
                    challenges = marked,
                    rivalries = updateRivalry(
                        career.rivalries, name,
                        (badBloodWith(name) + 5).coerceAtMost(100)
                    )
                )
                showNotice(
                    "$name refused to budge on the purse. The " +
                        "grudge is a little hotter."
                )
            }
            else -> {
                val wentPublic = marked.map {
                    if (it.challengerName == name) {
                        it.copy(wentPublic = true)
                    } else {
                        it
                    }
                }
                _career.value = career.copy(
                    challenges = wentPublic,
                    socialGoodwill = (career.socialGoodwill - 5)
                        .coerceIn(-100, 100)
                )
                val world = _world.value
                _world.value = world.copy(
                    news = listOf(
                        NewsItem(
                            month = world.month,
                            year = world.year,
                            headline = "Purse talks break down between " +
                                "${career.fighter.name} and $name",
                            body = "The two camps could not agree on " +
                                "money, and $name took the row public. " +
                                "The fans are picking sides already.",
                            kind = NewsKind.GENERAL
                        )
                    ) + world.news
                )
                showNotice("The talks went public — goodwill −5.")
            }
        }
        autosave()
    }

    /**
     * v2: calls off a booked future fight from the Career FIGHTS tab.
     * The booking leaves the list. Calling off a tournament bout is
     * a forfeit: the player is out of that competition.
     */
    fun callOffFight(fight: ScheduledFight) {
        val career = _career.value ?: return
        val tag = fight.tournamentTag
        var comp = career.competitions
        if (tag != null) {
            comp = when {
                tag.startsWith("CUP_") -> comp.copy(
                    cup = comp.cup.copy(
                        stage = CupStage.OUT,
                        note = "Called the bout off — out of the cup."
                    )
                )
                tag.startsWith("CHAMP_") -> comp.copy(
                    tournament = comp.tournament.copy(
                        stage = TournamentStage.OUT,
                        note = "Called the bout off — out of the " +
                            "tournament."
                    )
                )
                tag.startsWith("NATIONS_") -> comp.copy(
                    nations = comp.nations.copy(
                        stage = NationsStage.OUT,
                        note = "Called the bout off — out of the " +
                            "Nations Cup."
                    )
                )
                else -> comp
            }
        }
        _career.value = career.copy(
            scheduledFights = career.scheduledFights.filterNot {
                it.opponentName == fight.opponentName &&
                    it.monthKey() == fight.monthKey()
            },
            competitions = comp
        )
        showNotice(
            if (tag != null) {
                "Called off vs ${fight.opponentName} — out of the " +
                    "competition."
            } else {
                "Called off: vs ${fight.opponentName} — " +
                    fight.dateLine()
            }
        )
        autosave()
    }


    // ---------- Milestone 4: camps, staff, money, media ----------

    /**
     * Runs one training camp. One camp per month; it costs money and
     * condition, and a sparring partner who mimics the next opponent
     * sharpens the tools for this fight.
     *
     * Milestone 6 (v2): [drillScore] is the player's drill result
     * (0-100), or null when the drills were skipped. A perfect drill
     * gives the full camp bonus and a little extra, a poor one gives
     * less; skipping takes the standard bonus. The trainer bond also
     * grows by 2 per camp (cap 100) and adds +1 to the camp's gains
     * per 25 bond — he learns the player's style.
     */
    fun runTrainingCamp(
        focus: CampFocus,
        length: CampLength,
        sparringStyle: Style?,
        drillScore: Int? = null
    ): CampResult? {
        val career = _career.value ?: return null
        if (career.campDoneThisMonth) return null
        // v2.1 injury: no training with an injury — rest first.
        // The state is left untouched.
        if (career.injury != null) {
            val injuryName = career.injury.type.displayName.lowercase()
            showNotice(
                if (career.injury.type == InjuryType.BROKEN_HAND) {
                    "You cannot train with a broken hand — rest first"
                } else {
                    "You cannot train with a $injuryName — rest first"
                }
            )
            return null
        }
        if (career.cash < length.cost) return null
        val opponentStyle = _fightSession.value?.opponent?.style
            // v2 scheduling: in the gap before a fight there is no
            // session yet — spar against the next booked opponent's
            // style instead, so the mimic bonus works while preparing.
            ?: nextScheduledFight()?.opponentStyle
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
        val drillFactor = when {
            drillScore == null -> 1.0
            drillScore >= 90 -> 1.15
            drillScore >= 70 -> 1.0
            drillScore >= 40 -> 0.75
            else -> 0.5
        }
        val newBond = if (career.trainer != null) {
            (career.trainerBond + 2).coerceAtMost(100)
        } else {
            career.trainerBond
        }
        val bondBonus = newBond / 25
        val scaledDeltas = result.deltas.mapValues { (_, gain) ->
            if (gain > 0) {
                (gain * drillFactor).roundToInt() + bondBonus
            } else {
                gain
            }
        }
        val diary = result.diary.toMutableList()
        // v2 scheduling: the camp diary names the man being prepared
        // for, and sparring against his style is called out.
        val nextFight = nextScheduledFight()
        if (nextFight != null) {
            diary += if (sparringStyle != null) {
                "Sparring with a ${sparringStyle.displayName} who " +
                    "fights like ${nextFight.opponentName} — " +
                    "learning his timing before ${monthName(nextFight.month)}."
            } else {
                "Camp is building towards ${nextFight.opponentName} " +
                    "in ${monthName(nextFight.month)}."
            }
        }
        diary += if (drillScore == null) {
            "Drills skipped — standard camp bonus."
        } else {
            val verdict = when {
                drillScore >= 90 -> "perfect, full camp bonus and a little extra"
                drillScore >= 70 -> "sharp hands, full camp bonus"
                drillScore >= 40 -> "solid work, most of the camp bonus"
                else -> "rusty hands, half the camp bonus"
            }
            "Drills: $drillScore/100 — $verdict."
        }
        if (bondBonus > 0 && career.trainer != null) {
            diary += "Trainer bond $newBond/100 — ${career.trainer.name} " +
                "knows your style now, +$bondBonus to camp gains."
        }
        val adjusted = result.copy(deltas = scaledDeltas, diary = diary)
        val newAttributes = career.fighter.attributes.plus(scaledDeltas)
        // v2.1 ledger: the camp fee is posted, so the ledger shows it.
        val campPosted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Training camp — ${length.displayName}", -length.cost
        )
        _career.value = career.copy(
            fighter = career.fighter.copy(attributes = newAttributes),
            cash = campPosted.second,
            moneyLedger = campPosted.first,
            netWorth = career.netWorth - length.cost,
            condition = (career.condition + result.conditionDelta)
                .coerceIn(0, 100),
            followers = (career.followers + result.followersDelta)
                .coerceAtLeast(0),
            injury = result.injury ?: career.injury,
            campDoneThisMonth = true,
            // v2.3: the sparring partner's style is remembered, so
            // the fight preparation checklist can say whether this
            // camp sparred against the next opponent's style.
            lastCampSparringStyle = sparringStyle?.name,
            trainerBond = newBond
        )
        return adjusted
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
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Hired trainer ${trainer.name} — hiring fee",
            -trainer.monthlyFee
        )
        _career.value = career.copy(
            trainer = trainer,
            trainerName = trainer.name,
            // Milestone 6 (v2): a new trainer starts at bond 10.
            trainerBond = 10,
            // v2 accurate money: a new trainer starts with no unpaid
            // months and a fresh bond discount to earn.
            trainerBondCutUsed = false,
            trainerUnpaidMonths = 0,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - trainer.monthlyFee
        )
        return true
    }

    /** Fires the current trainer. The player's choice only — the
     * trainer never leaves on his own. The bond resets to 0. */
    fun fireTrainer() {
        val career = _career.value ?: return
        _career.value = career.copy(
            trainer = null,
            trainerName = "None",
            trainerBond = 0,
            trainerBondCutUsed = false,
            trainerUnpaidMonths = 0
        )
    }

    /**
     * Hires a new manager from the fresh names, free, after the old
     * one moved on. Returns false when there is already a manager
     * or the name is not on the list.
     */
    fun hireManager(name: String): Boolean {
        val career = _career.value ?: return false
        if (career.managerName != "None") return false
        if (name !in FRESH_MANAGER_NAMES) return false
        _career.value = career.copy(
            managerName = name,
            monthsWithoutPurse = 0
        )
        return true
    }

    /** Hires a cutman at a level. One month's fee is charged as a
     * hiring fee, so hiring Elite, fighting, and firing before
     * month-end is never free. The monthly fee is still charged
     * at each Advance Month. Hiring NONE (letting him go) is free. */
    fun hireCutman(level: StaffLevel): Boolean {
        val career = _career.value ?: return false
        if (career.cash < level.monthlyFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Hired cutman (${level.displayName}) — hiring fee",
            -level.monthlyFee
        )
        _career.value = career.copy(
            cutmanLevel = level,
            cutmanUnpaidMonths = 0,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - level.monthlyFee
        )
        return true
    }

    /** Hires a doctor at a level. One month's fee is charged as a
     * hiring fee, so hiring Elite, fighting, and firing before
     * month-end is never free. The monthly fee is still charged
     * at each Advance Month. Hiring NONE (letting him go) is free. */
    fun hireDoctor(level: StaffLevel): Boolean {
        val career = _career.value ?: return false
        if (career.cash < level.monthlyFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Hired doctor (${level.displayName}) — hiring fee",
            -level.monthlyFee
        )
        _career.value = career.copy(
            doctorLevel = level,
            doctorUnpaidMonths = 0,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - level.monthlyFee
        )
        return true
    }

    /** Buys a gym level. One-time cost, better training gains forever. */
    fun buyGym(level: GymLevel): Boolean {
        val career = _career.value ?: return false
        if (career.cash < level.cost) return false
        if (level.ordinal <= career.gymLevel.ordinal) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Gym — ${level.displayName}", -level.cost
        )
        _career.value = career.copy(
            gymLevel = level,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - level.cost
        )
        return true
    }

    // ---------- Finance actions: markets, business, home, luxury,
    // family, friends, bank. Cash moves shift net worth by the same
    // amount; bank moves (savings/loans) keep net worth unchanged
    // because savings and loans are already part of it. ----------

    /** Buys shares of a market asset at the current price. */
    fun buyMarket(assetId: String, shares: Int): Boolean {
        val career = _career.value ?: return false
        if (shares <= 0) return false
        val asset = MARKET_ASSETS.find { it.id == assetId } ?: return false
        val cost = marketPrice(asset, career.marketReturns) * shares
        if (career.cash < cost) return false
        val held = (career.marketHoldings[assetId] ?: 0) + shares
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Bought $shares × ${asset.name}", -cost
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - cost,
            marketHoldings = career.marketHoldings + (assetId to held),
            marketInvested = career.marketInvested + cost
        )
        return true
    }

    /** Sells shares of a market asset at the current price. */
    fun sellMarket(assetId: String, shares: Int): Boolean {
        val career = _career.value ?: return false
        if (shares <= 0) return false
        val held = career.marketHoldings[assetId] ?: return false
        if (shares > held) return false
        val asset = MARKET_ASSETS.find { it.id == assetId } ?: return false
        val proceeds = marketPrice(asset, career.marketReturns) * shares
        val basis = if (held > 0) {
            career.marketInvested * shares / held
        } else {
            0L
        }
        val holdings = if (held - shares <= 0) {
            career.marketHoldings - assetId
        } else {
            career.marketHoldings + (assetId to (held - shares))
        }
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Sold $shares × ${asset.name}", proceeds
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth + proceeds,
            marketHoldings = holdings,
            marketInvested = (career.marketInvested - basis).coerceAtLeast(0L)
        )
        return true
    }

    /** Buys a business. It pays monthly income from next month. */
    fun buyBusiness(defId: String): Boolean {
        val career = _career.value ?: return false
        if (career.businesses.any { it.id == defId }) return false
        val def = BUSINESS_DEFS.find { it.id == defId } ?: return false
        if (career.cash < def.cost) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Bought business — ${def.name}", -def.cost
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - def.cost,
            businesses = career.businesses + OwnedBusiness(defId, 1)
        )
        return true
    }

    /** Upgrades a business one level (max 3). Income grows with it. */
    fun upgradeBusiness(defId: String): Boolean {
        val career = _career.value ?: return false
        val owned = career.businesses.find { it.id == defId } ?: return false
        if (owned.level >= 3) return false
        val def = BUSINESS_DEFS.find { it.id == defId } ?: return false
        val cost = businessUpgradeCost(def, owned.level)
        if (career.cash < cost) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Upgraded business — ${def.name}", -cost
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - cost,
            businesses = career.businesses.map {
                if (it.id == defId) it.copy(level = it.level + 1) else it
            }
        )
        return true
    }

    /** Sells a business for half what was put into it. */
    fun sellBusiness(defId: String): Boolean {
        val career = _career.value ?: return false
        val owned = career.businesses.find { it.id == defId } ?: return false
        val def = BUSINESS_DEFS.find { it.id == defId } ?: return false
        val value = businessSellValue(def, owned.level)
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Sold business — ${def.name}", value
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth + value,
            businesses = career.businesses.filter { it.id != defId }
        )
        return true
    }

    /** Buys a home. One home at a time — sell the old one first. */
    fun buyHome(defId: String): Boolean {
        val career = _career.value ?: return false
        if (career.homeId != null) return false
        val def = PROPERTY_DEFS.find { it.id == defId } ?: return false
        if (career.cash < def.cost) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Bought home — ${def.name}", -def.cost
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - def.cost,
            homeId = defId
        )
        return true
    }

    /** Sells the current home for 70% of what it cost. */
    fun sellHome(): Boolean {
        val career = _career.value ?: return false
        val def = PROPERTY_DEFS.find { it.id == career.homeId }
            ?: return false
        val value = propertySellValue(def)
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Sold home — ${def.name}", value
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth + value,
            homeId = null
        )
        return true
    }

    /** Buys a luxury item. Costs real money, wins real fans. */
    fun buyLuxury(defId: String): Boolean {
        val career = _career.value ?: return false
        if (defId in career.luxuryOwned) return false
        val def = LUXURY_DEFS.find { it.id == defId } ?: return false
        if (career.cash < def.cost) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Bought luxury — ${def.name}", -def.cost
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - def.cost,
            luxuryOwned = career.luxuryOwned + defId,
            followers = career.followers + def.followers
        )
        return true
    }

    /** Sells a luxury item for half what it cost. Fans stay won. */
    fun sellLuxury(defId: String): Boolean {
        val career = _career.value ?: return false
        if (defId !in career.luxuryOwned) return false
        val def = LUXURY_DEFS.find { it.id == defId } ?: return false
        val value = luxurySellValue(def)
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Sold luxury — ${def.name}", value
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth + value,
            luxuryOwned = career.luxuryOwned - defId
        )
        return true
    }

    /** A day with the family. Once a month: morale and condition up. */
    fun familyTime(): Boolean {
        val career = _career.value ?: return false
        val key = career.year * 12 + career.month
        if (career.familyMonthKey == key) return false
        _career.value = career.copy(
            morale = (career.morale + 8).coerceAtMost(100),
            condition = (career.condition + 5).coerceAtMost(100),
            familyMonthKey = key
        )
        return true
    }

    /** Sends money home to the family. Morale up, and it is remembered. */
    fun sendMoneyHome(amount: Long): Boolean {
        val career = _career.value ?: return false
        if (amount <= 0 || career.cash < amount) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Sent money home", -amount
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - amount,
            familySent = career.familySent + amount,
            morale = (career.morale + 3).coerceAtMost(100)
        )
        return true
    }

    /** Hangs out with a friend. Once a month each: closer, morale up. */
    fun hangOut(friendName: String): Boolean {
        val career = _career.value ?: return false
        val key = career.year * 12 + career.month
        val friend = career.friends.find { it.name == friendName }
            ?: return false
        if (friend.lastHangoutKey == key) return false
        _career.value = career.copy(
            morale = (career.morale + 4).coerceAtMost(100),
            condition = (career.condition + 2).coerceAtMost(100),
            friends = career.friends.map {
                if (it.name == friendName) {
                    it.copy(
                        closeness = (it.closeness + 10).coerceAtMost(100),
                        lastHangoutKey = key
                    )
                } else {
                    it
                }
            }
        )
        return true
    }

    /** Moves cash into savings. Net worth unchanged; interest is 1%/mo. */
    fun depositSavings(amount: Long): Boolean {
        val career = _career.value ?: return false
        if (amount <= 0 || career.cash < amount) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Deposit to savings", -amount
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            savings = career.savings + amount
        )
        return true
    }

    /** Moves savings back into cash. Net worth unchanged. */
    fun withdrawSavings(amount: Long): Boolean {
        val career = _career.value ?: return false
        if (amount <= 0 || career.savings < amount) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Withdrawal from savings", amount
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            savings = career.savings - amount
        )
        return true
    }

    /** Borrows from the bank, up to the limit for the player's rank. */
    fun borrowLoan(amount: Long): Boolean {
        val career = _career.value ?: return false
        if (amount <= 0) return false
        if (career.loan + amount > maxLoan(career.rank)) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Bank loan", amount
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            loan = career.loan + amount
        )
        return true
    }

    /** Repays part of the bank loan. Interest is 2% a month. */
    fun repayLoan(amount: Long): Boolean {
        val career = _career.value ?: return false
        if (amount <= 0) return false
        val paid = minOf(amount, career.loan, career.cash)
        if (paid <= 0) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Loan repayment", -paid
        )
        _career.value = career.copy(
            cash = posted.second,
            moneyLedger = posted.first,
            loan = career.loan - paid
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
        var sponsorMonths = career.sponsorMonths
        if (choice.sponsorRisk && sponsors.isNotEmpty() &&
            random.nextDouble() < 0.5
        ) {
            val dropped = sponsors.last()
            sponsors = sponsors.dropLast(1)
            sponsorMonths = sponsorMonths - dropped.name
        }
        _career.value = career.copy(
            followers = (career.followers + choice.followersDelta)
                .coerceAtLeast(0),
            rivalries = rivalries,
            sponsors = sponsors,
            sponsorMonths = sponsorMonths
        )
    }

    /**
     * Applies a press-conference choice before a big fight. Hype grows the
     * purse: every 10 hype adds 5% to the player's purse.
     */
    /**
     * v2 scheduling: the press conference happens during the gap
     * before the fight, not on fight night. It works on the next
     * scheduled fight: hype builds the purse (applied when fight
     * week starts the session) and Bad Blood rises. Once per fight.
     */
    fun applyPress(choice: PressChoice) {
        val career = _career.value ?: return
        val next = nextScheduledFight() ?: run {
            // Fight week fallback: the session already exists.
            val session = _fightSession.value ?: return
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
            return
        }
        _career.value = career.copy(
            scheduledFights = career.scheduledFights.map { scheduled ->
                if (scheduled.opponentName == next.opponentName &&
                    scheduled.monthKey() == next.monthKey()
                ) {
                    scheduled.copy(
                        hype = (scheduled.hype + choice.hypeDelta)
                            .coerceIn(0, 100),
                        pressDone = true
                    )
                } else {
                    scheduled
                }
            },
            rivalries = updateRivalry(
                career.rivalries,
                next.opponentName,
                (badBloodWith(next.opponentName) + choice.bloodDelta)
                    .coerceIn(0, 100)
            ),
            followers = (career.followers + choice.followersDelta)
                .coerceAtLeast(0)
        )
    }

    /** Whether the next scheduled fight is big enough for a press
     * conference (and it has not had one yet). */
    fun pressConferenceAvailable(): Boolean {
        val career = _career.value ?: return false
        val next = nextScheduledFight()
        if (next != null) {
            if (next.pressDone) return false
            return next.opponentRank <= 10 ||
                badBloodWith(next.opponentName) >= 30 ||
                career.rank <= 10
        }
        // Fight week fallback: the session already exists.
        val session = _fightSession.value ?: return false
        if (session.pressDone) return false
        val opponent = session.opponent
        return opponent.rank <= 10 || session.badBlood >= 30 ||
            career.rank <= 10
    }

    /** Fan buzz from followers and win streak. */
    fun buzzTier(): BuzzTier {
        val career = _career.value ?: return BuzzTier.UNKNOWN
        return buzzTierFor(career.followers, career.winStreak)
    }

    /**
     * Milestone 6 (v2): answers one social feed post. Each post can
     * only be answered once. Respectful cools a rivalry and builds
     * goodwill; confident builds the name; trash talk heats the
     * rivalry and costs goodwill; silence just moves on.
     */
    fun applyFeedReply(postId: String, reply: FeedReply) {
        val career = _career.value ?: return
        if (postId in career.feedReplies) return
        val post = socialFeedPosts(career, _world.value)
            .firstOrNull { it.id == postId } ?: return
        val rivalName = post.rivalName
        var rivalries = career.rivalries
        var goodwill = career.socialGoodwill
        var followersDelta = 0
        when (reply) {
            FeedReply.RESPECTFUL -> {
                goodwill += 5
                followersDelta = 20
                if (rivalName != null) {
                    rivalries = updateRivalry(
                        rivalries,
                        rivalName,
                        (badBloodWith(rivalName) - 5).coerceAtLeast(0)
                    )
                }
            }
            FeedReply.CONFIDENT -> {
                goodwill += 2
                followersDelta = 60
            }
            FeedReply.TRASH_TALK -> {
                goodwill -= 5
                followersDelta = 100
                if (rivalName != null) {
                    rivalries = updateRivalry(
                        rivalries,
                        rivalName,
                        (badBloodWith(rivalName) + 10).coerceAtMost(100)
                    )
                }
            }
            FeedReply.SILENT -> {
                // Nothing, just marks the post answered.
            }
        }
        _career.value = career.copy(
            feedReplies = career.feedReplies + postId,
            socialGoodwill = goodwill.coerceIn(-100, 100),
            followers = (career.followers + followersDelta).coerceAtLeast(0),
            rivalries = rivalries
        )
        autosave()
    }

    /**
     * Milestone 6 (v2): checks the career goals and celebrates any
     * newly completed ones. Each completed goal is worth +10 legacy,
     * shown on the Goals screen. The notice goes out after the
     * autosave so it is not overwritten by the "Autosaved" note.
     */
    private fun checkGoals() {
        val career = _career.value ?: return
        val goals = careerGoals(career, _world.value)
        val newlyDone = goals
            .filter { it.isComplete && it.id !in career.completedGoalIds }
            .map { it.id }
        if (newlyDone.isEmpty()) return
        val titles = goals.filter { it.id in newlyDone }.map { it.title }
        _career.value = career.copy(
            completedGoalIds = career.completedGoalIds + newlyDone
        )
        autosave()
        if (titles.size == 1) {
            showNotice(
                "🏆 Goal complete: ${titles.first()}! Legacy +10."
            )
        } else {
            showNotice(
                "🏆 Goals complete: ${titles.joinToString(", ")}! " +
                    "Legacy +${newlyDone.size * 10}."
            )
        }
    }

    /** Sponsors the player can sign right now (followers-gated). */
    fun availableSponsors(): List<Sponsor> {
        val career = _career.value ?: return emptyList()
        return SPONSOR_POOL.filter {
            it.minFollowers <= career.followers &&
                career.sponsors.none { s -> s.name == it.name }
        }
    }

    /**
     * Signs a sponsor deal. Goodwill applies at once: a controversial
     * sponsor costs fans, a good one wins fans. Loyalty starts at
     * month 0 and builds 5% a month.
     */
    fun signSponsor(sponsor: Sponsor) {
        val career = _career.value ?: return
        if (career.sponsors.any { it.name == sponsor.name }) return
        _career.value = career.copy(
            sponsors = career.sponsors + sponsor,
            sponsorMonths = career.sponsorMonths + (sponsor.name to 0),
            followers = (career.followers + sponsor.goodwill * 10)
                .coerceAtLeast(0)
        )
    }

    /** Retires the fighter. The career stays visible on the dashboard. */
    fun retire() {
        val career = _career.value ?: return
        _career.value = career.copy(retired = true)
    }

    // ---------- Milestone 5: promoters, stable, amateur, dynasty, saves ----------

    /** Signs a promoter: bigger purses, a cut of every purse, no manager cut.
     * Signing costs the promoter's one-off signing fee (see
     * PROMOTER_POOL): free for Silas Grant, $250 for Dana Whitfield,
     * $2,000 for Victor Kane. Returns false when the player cannot
     * afford the fee. */
    fun signPromoter(promoter: Promoter): Boolean {
        val career = _career.value ?: return false
        if (career.cash < promoter.signingFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Signed promoter ${promoter.name} — signing fee",
            -promoter.signingFee
        )
        _career.value = career.copy(
            promoter = promoter,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - promoter.signingFee
        )
        return true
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
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Signed ${fighter.name} to the stable", -500L
        )
        _career.value = career.copy(
            stable = career.stable + StableFighter(
                name = fighter.name,
                rating = fighter.rating,
                wins = fighter.wins,
                losses = fighter.losses,
                monthlyPurse = (fighter.rating * 10).toLong()
            ),
            cash = posted.second,
            moneyLedger = posted.first,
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
            attributes = career.fighter.attributes.plus(mapOf(focus to 1))
        )
        val boutsFought = amateur.boutsFought + 1
        val phaseOver = boutsFought >= 5
        val newAmateurRecord = amateur.record.copy(
            wins = amateur.record.wins + if (won) 1 else 0,
            losses = amateur.record.losses + if (won) 0 else 1
        )
        _career.value = career.copy(
            fighter = newFighter,
            followers = career.followers + if (won) 5 else 0,
            amateur = amateur.copy(
                record = newAmateurRecord,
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
            career.year % 4 != 0 ||
            amateur.olympicsAttemptedYear == career.year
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
        val newAmateurRecord = amateur.record.copy(
            wins = amateur.record.wins + wins,
            losses = amateur.record.losses + if (gold) 0 else 1
        )
        _career.value = career.copy(
            followers = career.followers + if (gold) 1000 else wins * 20,
            amateur = amateur.copy(
                record = newAmateurRecord,
                olympicGold = amateur.olympicGold || gold,
                olympicsAttemptedYear = career.year,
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

    // ---------- Milestone 5: file-based saves + autosave ----------

    /**
     * Set once from MainActivity so autosave can write without a Context
     * being passed into every call.
     */
    private var appContext: Context? = null

    fun attach(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    /** A short-lived "Saved" / "Autosaved" note the dashboard shows. */
    private val _saveNotice = MutableStateFlow<String?>(null)
    val saveNotice: StateFlow<String?> = _saveNotice.asStateFlow()

    /** v2.1 notices queue: notices wait their turn instead of the
     * last one winning — the first-title celebration is no longer
     * overwritten by the goal notice that follows it. The dashboard
     * clears the shown notice after 4s, which pops the next one. */
    private val noticeQueue = ArrayDeque<String>()

    fun clearSaveNotice() {
        _saveNotice.value = if (noticeQueue.isNotEmpty()) {
            noticeQueue.removeFirst()
        } else {
            null
        }
    }

    /** Shows a one-off note on the dashboard (e.g. export results).
     * Queued behind any note already showing; an exact repeat of the
     * note showing (or already queued) is dropped, so the autosave
     * note can never flood the queue. */
    fun showNotice(text: String) {
        if (text == _saveNotice.value || text in noticeQueue) return
        if (_saveNotice.value == null) {
            _saveNotice.value = text
        } else {
            noticeQueue.addLast(text)
        }
    }

    /** Saves the current career and world into a slot (1-3). */
    fun saveGame(context: Context, slot: Int) {
        val career = _career.value ?: return
        val ok = SaveManager.save(context, slot, career, _world.value)
        showNotice(
            if (ok) {
                "Saved to Slot $slot"
            } else {
                "Save failed — try again"
            }
        )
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

    /** One-line summary of the autosave slot, or null when it is empty. */
    fun loadAutosaveInfo(context: Context): SaveManager.SaveInfo? {
        return SaveManager.loadAutosaveInfo(context)
    }

    /** Deletes a save slot. */
    fun deleteSave(context: Context, slot: Int) {
        SaveManager.delete(context, slot)
    }

    /**
     * Autosave: writes the live career into the autosave slot (slot 0),
     * which the title screen offers as Continue. The three manual slots
     * are never touched. Called after every fight result, after every
     * Advance Month, and when the app goes to the background. Silent
     * when there is nothing to save; sets a small "Autosaved" note
     * when it writes.
     */
    fun autosave() {
        val career = _career.value ?: return
        val context = appContext ?: return
        val ok = SaveManager.save(
            context, SaveManager.AUTOSAVE_SLOT, career, _world.value
        )
        if (ok) showNotice("✓ Autosaved")
    }

    /**
     * Copies the most recent save (manual or autosave) into the cache
     * so Settings can share it with the player's own apps. Returns
     * null when there is no save at all.
     */
    fun prepareExport(context: Context): Uri? {
        val latest = (listSaves(context) + listOfNotNull(loadAutosaveInfo(context)))
            .maxByOrNull { it.savedAt } ?: return null
        val text = SaveManager.readRaw(context, latest.slot) ?: return null
        return try {
            val file = java.io.File(context.cacheDir, "title-chase-save.json")
            file.writeText(text)
            FileProvider.getUriForFile(
                context,
                "com.titlechase.boxinglegacy.fileprovider",
                file
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Imports a save file the player picked in Settings. A valid save
     * lands in the autosave slot, so it shows up as Continue on the
     * title screen. Returns false for anything that is not a Title
     * Chase save; nothing is overwritten in that case.
     */
    fun importSave(context: Context, uri: Uri): Boolean {
        val text = try {
            context.contentResolver.openInputStream(uri)
                ?.bufferedReader().use { it?.readText() }
        } catch (e: Exception) {
            null
        } ?: return false
        val ok = SaveManager.importRaw(context, text)
        if (ok) {
            showNotice("Save imported — use Continue on the title screen")
        }
        return ok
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
