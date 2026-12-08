package com.titlechase.boxinglegacy.state

import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Challenge
import com.titlechase.boxinglegacy.model.ChallengeKind
import com.titlechase.boxinglegacy.model.Injury
import com.titlechase.boxinglegacy.model.livingExpensesFor
import com.titlechase.boxinglegacy.model.NationsStage
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.TournamentStage

/**
 * v2.2 (0.7.2) — the in-game assistant. ONE pure function computes
 * exactly one next action from the career state, with a fixed
 * priority order. The dashboard's primary card and the persistent
 * assistant bar both run off this single result, so the game can
 * never tell the player two different things at once.
 *
 * Priority order (owner, 8 Dec 2026: fighting first, arrangement
 * second, competitions third):
 *   (a) Something with a deadline this month — a fight due
 *       (weigh-in) first, then a mandatory-defence warning, then
 *       an expiring challenge, then a tournament invite, then a
 *       Nations Cup call-up.
 *   (b) A money problem that will cost the player something this
 *       month — cash short of the month's bills.
 *   (c) A booked fight with camp still possible: start camp.
 *   (d) A booked fight with a press conference available: do it.
 *   (e) No fight booked: arrange one.
 *   (f) Otherwise: advance the month.
 *
 * Injury is a NOTE on those steps, never a competing top-level
 * instruction. v2.1 already made injury a real gate — injured
 * fights are postponed out of the recovery window and camp is
 * refused while injured — so an injured player with a booked fight
 * gets the camp step with an injury note, and the action becomes
 * advancing the month to heal (camp is closed until then), not a
 * "rest" command that contradicts the fight card. Arranging a
 * fight while injured stays open: scheduleFight books past the
 * recovery window.
 *
 * Pure: no ViewModel, no Android, no I/O. Table-testable.
 */

/** What the assistant's button does. The caller maps each type to
 * its navigation — the dashboard and the bar share one mapping, so
 * the same advice always does the same thing. */
enum class NextActionType {
    WEIGH_IN,
    START_CAMP,
    PRESS_CONFERENCE,
    ARRANGE_FIGHT,
    ANSWER_CHALLENGE,
    ANSWER_TOURNAMENT,
    ANSWER_NATIONS,
    BOOK_FIGHT,
    ADVANCE_MONTH
}

/** One next action: the instruction in plain words, one short
 * reason why, the button label, and what the button does. The
 * injury note, when present, rides along as a note — never as a
 * second instruction. */
data class NextAction(
    val instruction: String,
    val why: String,
    val actionLabel: String,
    val action: NextActionType,
    val injuryNote: String? = null
)

/**
 * The one next action, from plain state. Callers pass the values
 * the ViewModel already exposes (dueScheduledFight,
 * nextScheduledFight, pressConferenceAvailable, campDoneThisMonth,
 * challenges, injury, cash) and the derived deadline flags — this
 * function never touches the ViewModel itself.
 */
fun computeNextAction(
    currentMonth: Int,
    currentYear: Int,
    dueFight: ScheduledFight?,
    nextFight: ScheduledFight?,
    campDoneThisMonth: Boolean,
    pressConferenceAvailable: Boolean,
    tournamentInvitePending: Boolean,
    nationsCallUpPending: Boolean,
    /** The most urgent challenge with a month or less left before
     * it lapses (mandatory first, then longest-waiting), or null. */
    expiringChallenge: Challenge?,
    /** The mandatory defence the body has warned about, or null. */
    mandatoryChallenge: Challenge?,
    cash: Long,
    monthlyBillsDue: Long,
    injury: Injury?,
    rank: Int,
    beltsHeld: List<String>
): NextAction {
    // (a) Deadlines this month — fighting first.
    if (dueFight != null) {
        return NextAction(
            instruction = "Fight week is here — weigh in tonight " +
                "against ${dueFight.opponentName}.",
            why = "The fight is due now. The weigh-in comes first, " +
                "then the ring.",
            actionLabel = "WEIGH IN",
            action = NextActionType.WEIGH_IN,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    if (mandatoryChallenge != null) {
        val belt = mandatoryChallenge.beltOrg ?: "title"
        val pending = mandatoryChallenge.monthsPending(
            currentMonth, currentYear
        )
        return NextAction(
            instruction = "Your $belt belt is on the line — answer " +
                "${mandatoryChallenge.challengerName}'s mandatory " +
                "defence.",
            why = "The body warned you. Unanswered for $pending " +
                "month" + (if (pending == 1) "" else "s") +
                " — a third month costs you the belt.",
            actionLabel = "ANSWER",
            action = NextActionType.ANSWER_CHALLENGE,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    if (expiringChallenge != null) {
        return NextAction(
            instruction = "${expiringChallenge.challengerName} " +
                "challenged you — answer before it lapses.",
            why = "Unanswered challenges lapse after 3 months, and " +
                "the heat only grows while you wait.",
            actionLabel = "ANSWER",
            action = NextActionType.ANSWER_CHALLENGE,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    if (tournamentInvitePending) {
        return NextAction(
            instruction = "You are invited to the Champions " +
                "Tournament — answer before May.",
            why = "Top 8 only. The invite lapses when May arrives.",
            actionLabel = "ANSWER INVITE",
            action = NextActionType.ANSWER_TOURNAMENT,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    if (nationsCallUpPending) {
        return NextAction(
            instruction = "Your country called you up for the " +
                "Nations Cup — answer before November.",
            why = "The call-up lapses when November arrives.",
            actionLabel = "ANSWER CALL-UP",
            action = NextActionType.ANSWER_NATIONS,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    // (b) Money that will cost the player something this month.
    // Arrangement is the fix — second priority, after fighting.
    if (cash < monthlyBillsDue) {
        return NextAction(
            instruction = "Money is tight — $$cash in hand against " +
                "$$monthlyBillsDue due this month. Book a quick " +
                "fight for a purse.",
            why = "Unpaid team bills cost you staff. A purse " +
                "fixes it.",
            actionLabel = "BOOK A FIGHT",
            action = NextActionType.BOOK_FIGHT,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    // (c) A booked fight with camp still possible: start camp.
    // While injured the camp step stands — with the injury as a
    // note and the action becoming the month advance that heals
    // it — because camp itself is refused until the injury heals.
    if (nextFight != null && !campDoneThisMonth) {
        if (injury != null) {
            return NextAction(
                instruction = "Your fight against " +
                    "${nextFight.opponentName} is booked — heal up " +
                    "first, then start camp.",
                why = "Camp is closed while you heal. Advancing the " +
                    "month brings the fight closer.",
                actionLabel = "ADVANCE MONTH",
                action = NextActionType.ADVANCE_MONTH,
                injuryNote = "🩹 Healing from " +
                    "${injury.type.displayName.lowercase()} — " +
                    "${injury.monthsLeft} month" +
                    (if (injury.monthsLeft == 1) "" else "s") +
                    " left. Camp stays closed until you heal."
            )
        }
        val weeks = nextFight.weeksAway(currentMonth, currentYear)
        val timing = if (weeks == 0) {
            "is this week"
        } else {
            "is $weeks weeks away"
        }
        return NextAction(
            instruction = "Your fight against " +
                "${nextFight.opponentName} $timing — start your " +
                "training camp.",
            why = "Camp sharpens you for this opponent. One camp " +
                "a month.",
            actionLabel = "START CAMP",
            action = NextActionType.START_CAMP
        )
    }
    // (d) A booked fight with a press conference available.
    if (pressConferenceAvailable) {
        return NextAction(
            instruction = "A press conference is waiting — build " +
                "the hype before fight week.",
            why = "Hype sells the fight and builds your name.",
            actionLabel = "PRESS",
            action = NextActionType.PRESS_CONFERENCE,
            injuryNote = injury?.let { genericInjuryNote(it) }
        )
    }
    // (e) No fight booked: arrange one.
    if (nextFight == null) {
        val instruction = if (beltsHeld.isEmpty() && rank <= 10) {
            "You are ranked #$rank with no belt — arrange a fight " +
                "against a top man and chase a title."
        } else {
            "No fight booked — arrange your next fight and climb " +
                "the rankings."
        }
        return NextAction(
            instruction = instruction,
            why = "No fight, no purse, no climb. The ring is " +
                "where it happens.",
            actionLabel = "ARRANGE FIGHT",
            action = NextActionType.ARRANGE_FIGHT,
            injuryNote = injury?.let {
                "🩹 Healing from " +
                    "${it.type.displayName.lowercase()} — " +
                    "${it.monthsLeft} month" +
                    (if (it.monthsLeft == 1) "" else "s") +
                    " left. New fights are booked past your recovery."
            }
        )
    }
    // (f) Otherwise: advance the month.
    return NextAction(
        instruction = "Everything is set — advance to next month.",
        why = "Your fight is booked and camp is done. The month " +
            "moves on.",
        actionLabel = "ADVANCE MONTH",
        action = NextActionType.ADVANCE_MONTH,
        injuryNote = injury?.let { genericInjuryNote(it) }
    )
}

private fun genericInjuryNote(injury: Injury): String =
    "🩹 Healing from ${injury.type.displayName.lowercase()} — " +
        "${injury.monthsLeft} month" +
        (if (injury.monthsLeft == 1) "" else "s") + " left."

/**
 * Assembles the pure function's inputs from a career plus the
 * three values only the ViewModel can supply (due fight, next
 * fight, press-conference availability). Mirrors the ViewModel's
 * own helpers: a challenge counts as expiring once it has waited
 * 2 months (it lapses at 3; a mandatory strips the belt at 3),
 * and the month's bills are the $200 living costs plus the
 * trainer, cutman, doctor and gym fees — the same sum the old
 * dashboard step used.
 */
fun nextActionForCareer(
    career: CareerState,
    dueFight: ScheduledFight?,
    nextFight: ScheduledFight?,
    pressConferenceAvailable: Boolean
): NextAction {
    val month = career.month
    val year = career.year
    val mandatoryChallenge = career.challenges.firstOrNull {
        it.kind == ChallengeKind.MANDATORY &&
            (it.warned || it.monthsPending(month, year) >= 2)
    }
    val expiringChallenge = career.challenges
        .filter { it.monthsPending(month, year) >= 2 }
        .sortedWith(
            compareByDescending<Challenge> {
                it.kind == ChallengeKind.MANDATORY
            }.thenByDescending { it.monthsPending(month, year) }
        )
        .firstOrNull()
    // v2.3 item 55: living expenses grow with fame, so the bills
    // the coach warns about match the bills the month actually
    // charges (see livingExpensesFor).
    val monthlyBillsDue = livingExpensesFor(career.followers) +
        (career.trainer?.monthlyFee ?: 0L) +
        (if (career.cutmanLevel != StaffLevel.NONE) {
            career.cutmanLevel.monthlyFee
        } else {
            0L
        }) +
        (if (career.doctorLevel != StaffLevel.NONE) {
            career.doctorLevel.monthlyFee
        } else {
            0L
        }) +
        career.gymLevel.monthlyFee
    return computeNextAction(
        currentMonth = month,
        currentYear = year,
        dueFight = dueFight,
        nextFight = nextFight,
        campDoneThisMonth = career.campDoneThisMonth,
        pressConferenceAvailable = pressConferenceAvailable,
        tournamentInvitePending =
            career.competitions.tournament.stage == TournamentStage.INVITED,
        nationsCallUpPending =
            career.competitions.nations.stage == NationsStage.CALLED_UP,
        expiringChallenge = expiringChallenge,
        mandatoryChallenge = mandatoryChallenge,
        cash = career.cash,
        monthlyBillsDue = monthlyBillsDue,
        injury = career.injury,
        rank = career.rank,
        beltsHeld = career.competitions.beltsHeld.map { it.displayName }
    )
}

/**
 * v2.3 (0.7.3, item 56) — the coach's mailbox. The coach card is
 * one instruction; the mailbox is everything time-sensitive the
 * player still owes an answer to, in priority order, each with its
 * own WHY and its own jump button. Pure, like computeNextAction.
 *
 * The mailbox NEVER contradicts the coach card: its order follows
 * computeNextAction's branch order exactly (deadline first, then
 * money, then camp, then press), and the injury item's action is
 * the one the coach would give in the same spot — so whenever the
 * mailbox is non-empty, its first item's action equals
 * computeNextAction's action for the same inputs. Two
 * consequences worth knowing:
 *   - A fight due this month surfaces as the weigh-in item, not a
 *     camp item: the coach's first step for a due fight is the
 *     weigh-in, and camp is for the next booked fight after it.
 *   - The money item uses the coach's own rule (cash short of the
 *     month's bills), not a flat $500: a flat threshold would let
 *     the mailbox say BOOK_FIGHT while the coach card says
 *     START_CAMP.
 * A mandatory or expiring challenge is derived from the
 * challenges list when it is supplied, with the same rules
 * nextActionForCareer uses (mandatory counts once warned or 2+
 * months pending; a challenge counts as expiring at 2+ months
 * pending, lapsing at 3); the explicit expiringChallenge /
 * mandatoryChallenge parameters are the fallback for callers
 * that already computed them. At most 5 items; empty when
 * nothing is pending.
 */

/** One mailbox row: what needs the player, why, and where its
 * button jumps. The id is stable per kind, for the UI and tests. */
data class MailboxItem(
    val id: String,
    val title: String,
    val why: String,
    val actionLabel: String,
    val action: NextActionType
)

fun coachMailbox(
    currentMonth: Int,
    currentYear: Int,
    dueFight: ScheduledFight?,
    nextFight: ScheduledFight?,
    campDoneThisMonth: Boolean,
    pressConferenceAvailable: Boolean,
    tournamentInvitePending: Boolean,
    nationsCallUpPending: Boolean,
    expiringChallenge: Challenge?,
    mandatoryChallenge: Challenge?,
    cash: Long,
    monthlyBillsDue: Long,
    injury: Injury?,
    /** Carried for parity with computeNextAction; the mailbox
     * items do not need rank or belts to decide themselves. */
    rank: Int,
    beltsHeld: List<String>,
    /** The career's challenges, when the caller has them: the
     * mandatory / expiring items are derived from this list. */
    challenges: List<Challenge> = emptyList()
): List<MailboxItem> {
    val mandatory = if (challenges.isNotEmpty()) {
        challenges.firstOrNull {
            it.kind == ChallengeKind.MANDATORY &&
                (it.warned || it.monthsPending(currentMonth, currentYear) >= 2)
        }
    } else {
        mandatoryChallenge
    }
    val expiring = if (challenges.isNotEmpty()) {
        challenges
            .filter { it.monthsPending(currentMonth, currentYear) >= 2 }
            .sortedWith(
                compareByDescending<Challenge> {
                    it.kind == ChallengeKind.MANDATORY
                }.thenByDescending {
                    it.monthsPending(currentMonth, currentYear)
                }
            )
            .firstOrNull()
    } else {
        expiringChallenge
    }
    val items = mutableListOf<MailboxItem>()
    // (a) Deadlines this month — the coach's order.
    if (dueFight != null) {
        items += MailboxItem(
            id = "weigh-in",
            title = "Fight week is here",
            why = "Weigh in tonight against " +
                "${dueFight.opponentName} — the ring comes next.",
            actionLabel = "WEIGH IN",
            action = NextActionType.WEIGH_IN
        )
    }
    if (mandatory != null) {
        val belt = mandatory.beltOrg ?: "title"
        items += MailboxItem(
            id = "mandatory",
            title = "Defend your belt or lose it",
            why = "The $belt body warned you — answer " +
                "${mandatory.challengerName}'s mandatory defence " +
                "before the belt is stripped.",
            actionLabel = "ANSWER",
            action = NextActionType.ANSWER_CHALLENGE
        )
    }
    if (expiring != null && expiring != mandatory) {
        val pending = expiring.monthsPending(currentMonth, currentYear)
        items += MailboxItem(
            id = "challenge",
            title = "Answer before it lapses",
            why = "${expiring.challengerName} challenged you " +
                "$pending month" + (if (pending == 1) "" else "s") +
                " ago — unanswered challenges lapse after 3 months.",
            actionLabel = "ANSWER",
            action = NextActionType.ANSWER_CHALLENGE
        )
    }
    if (tournamentInvitePending) {
        items += MailboxItem(
            id = "tournament",
            title = "Answer the invite",
            why = "You are invited to the Champions Tournament — " +
                "the invite lapses when May arrives.",
            actionLabel = "ANSWER INVITE",
            action = NextActionType.ANSWER_TOURNAMENT
        )
    }
    if (nationsCallUpPending) {
        items += MailboxItem(
            id = "nations",
            title = "Answer the call-up",
            why = "Your country called you up for the Nations Cup " +
                "— the call-up lapses when November arrives.",
            actionLabel = "ANSWER CALL-UP",
            action = NextActionType.ANSWER_NATIONS
        )
    }
    // (b) Money that will cost the player something this month.
    if (cash < monthlyBillsDue) {
        items += MailboxItem(
            id = "money",
            title = "Money is tight",
            why = "$$cash in hand against $$monthlyBillsDue due " +
                "this month — a fight purse fixes it.",
            actionLabel = "BOOK A FIGHT",
            action = NextActionType.BOOK_FIGHT
        )
    }
    // (c) A booked fight with camp still possible — and only
    // while healthy: camp is refused until an injury heals, so
    // an injured player gets the injury item below instead.
    // A due fight is covered by the weigh-in item above.
    if (nextFight != null && !campDoneThisMonth && injury == null &&
        dueFight == null
    ) {
        val weeks = nextFight.weeksAway(currentMonth, currentYear)
        items += MailboxItem(
            id = "camp",
            title = "Camp before fight night",
            why = "Your fight against ${nextFight.opponentName} " +
                "is $weeks weeks away — camp sharpens you for him.",
            actionLabel = "START CAMP",
            action = NextActionType.START_CAMP
        )
    }
    // (d) A booked fight with a press conference available.
    if (pressConferenceAvailable) {
        items += MailboxItem(
            id = "press",
            title = "Build the hype",
            why = "A press conference is waiting for your booked " +
                "fight — hype sells it.",
            actionLabel = "PRESS",
            action = NextActionType.PRESS_CONFERENCE
        )
    }
    // Injury is a note on the coach's steps, never a competing
    // instruction — so its button does what the coach would do in
    // the same spot: arrange the next fight when none is booked
    // (new fights are booked past recovery), advance the month
    // to heal when one is.
    if (injury != null) {
        val arrange = nextFight == null
        items += MailboxItem(
            id = "injury",
            title = "You are healing",
            why = "Healing from " +
                "${injury.type.displayName.lowercase()} — " +
                "${injury.monthsLeft} month" +
                (if (injury.monthsLeft == 1) "" else "s") +
                " left. Fights are booked past your recovery.",
            actionLabel = if (arrange) "ARRANGE FIGHT" else "ADVANCE MONTH",
            action = if (arrange) {
                NextActionType.ARRANGE_FIGHT
            } else {
                NextActionType.ADVANCE_MONTH
            }
        )
    }
    return items.take(5)
}

/**
 * The mailbox from a career plus the three values only the
 * ViewModel can supply (due fight, next fight, press-conference
 * availability). Mirrors nextActionForCareer, so the two stay in
 * agreement for the same career.
 */
fun coachMailboxForCareer(
    career: CareerState,
    dueFight: ScheduledFight?,
    nextFight: ScheduledFight?,
    pressConferenceAvailable: Boolean
): List<MailboxItem> {
    val month = career.month
    val year = career.year
    // v2.3 item 55: living expenses grow with fame, so the bills
    // the mailbox warns about match the bills the month actually
    // charges (see livingExpensesFor).
    val monthlyBillsDue = livingExpensesFor(career.followers) +
        (career.trainer?.monthlyFee ?: 0L) +
        (if (career.cutmanLevel != StaffLevel.NONE) {
            career.cutmanLevel.monthlyFee
        } else {
            0L
        }) +
        (if (career.doctorLevel != StaffLevel.NONE) {
            career.doctorLevel.monthlyFee
        } else {
            0L
        }) +
        career.gymLevel.monthlyFee
    return coachMailbox(
        currentMonth = month,
        currentYear = year,
        dueFight = dueFight,
        nextFight = nextFight,
        campDoneThisMonth = career.campDoneThisMonth,
        pressConferenceAvailable = pressConferenceAvailable,
        tournamentInvitePending =
            career.competitions.tournament.stage == TournamentStage.INVITED,
        nationsCallUpPending =
            career.competitions.nations.stage == NationsStage.CALLED_UP,
        expiringChallenge = null,
        mandatoryChallenge = null,
        cash = career.cash,
        monthlyBillsDue = monthlyBillsDue,
        injury = career.injury,
        rank = career.rank,
        beltsHeld = career.competitions.beltsHeld.map { it.displayName },
        challenges = career.challenges
    )
}
