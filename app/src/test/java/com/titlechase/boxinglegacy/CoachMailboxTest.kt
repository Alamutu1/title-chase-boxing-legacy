package com.titlechase.boxinglegacy

import com.titlechase.boxinglegacy.model.Challenge
import com.titlechase.boxinglegacy.model.ChallengeKind
import com.titlechase.boxinglegacy.model.Injury
import com.titlechase.boxinglegacy.model.InjuryType
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.state.NextActionType
import com.titlechase.boxinglegacy.state.coachMailbox
import com.titlechase.boxinglegacy.state.computeNextAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM unit tests for the v2.3 coach's mailbox (item 56): the
 * dashboard's time-sensitive list, in priority order, each row
 * with a WHY and a jump to the right screen — and never
 * contradicting the coach card's single next action.
 *
 * Run in CI with: ./gradlew testDebugUnitTest
 *
 * BLOCKER, read first: app/build.gradle.kts declares NO test
 * dependency, so these tests cannot compile until one line is added
 * there (outside Worker G's file ownership — the coordinator owns
 * that file):
 *     testImplementation("junit:junit:4.13.2")
 * They were written by hand-reading the code, not run anywhere:
 * there is no local Android compiler in this environment, so
 * nothing here is claimed to pass until CI runs it.
 */
class CoachMailboxTest {

    /** The "now" every test shares: March 1962. */
    private val month = 3
    private val year = 1962

    private fun bookedFight(
        fightMonth: Int = 4,
        opponentName: String = "Rough Riley"
    ) = ScheduledFight(
        opponentName = opponentName,
        opponentRecord = "10-2-0",
        opponentRank = 8,
        opponentStyle = Style.BOXER_PUNCHER,
        month = fightMonth,
        year = year,
        venue = "Test Hall"
    )

    private fun challenge(
        challengerName: String = "Cal Carter",
        kind: ChallengeKind = ChallengeKind.CONTENDER,
        issuedMonth: Int = 1,
        warned: Boolean = false,
        beltOrg: String? = null
    ) = Challenge(
        challengerName = challengerName,
        challengerRecord = "12-1-0",
        challengerRank = 5,
        kind = kind,
        beltOrg = beltOrg,
        issuedMonth = issuedMonth,
        issuedYear = year,
        purseOffer = 1_000L,
        warned = warned
    )

    /** Every coachMailbox input, defaulting to "nothing pending":
     * no fights, no challenges, cash well clear of the bills, no
     * injury, no invites, no press. Each test overrides only what
     * its situation needs. */
    private fun mailbox(
        dueFight: ScheduledFight? = null,
        nextFight: ScheduledFight? = null,
        campDoneThisMonth: Boolean = false,
        pressConferenceAvailable: Boolean = false,
        tournamentInvitePending: Boolean = false,
        nationsCallUpPending: Boolean = false,
        cash: Long = 5_000L,
        monthlyBillsDue: Long = 500L,
        injury: Injury? = null,
        rank: Int = 10,
        beltsHeld: List<String> = emptyList(),
        challenges: List<Challenge> = emptyList()
    ) = coachMailbox(
        currentMonth = month,
        currentYear = year,
        dueFight = dueFight,
        nextFight = nextFight,
        campDoneThisMonth = campDoneThisMonth,
        pressConferenceAvailable = pressConferenceAvailable,
        tournamentInvitePending = tournamentInvitePending,
        nationsCallUpPending = nationsCallUpPending,
        // The mailbox derives these from the challenges list, the
        // same way nextActionForCareer does.
        expiringChallenge = null,
        mandatoryChallenge = null,
        cash = cash,
        monthlyBillsDue = monthlyBillsDue,
        injury = injury,
        rank = rank,
        beltsHeld = beltsHeld,
        challenges = challenges
    )

    // (1) Rank 10, no belts, fight booked, camp not done: a camp
    // item is present.
    @Test
    fun mailbox_bookedFightCampNotDone_hasCampItem() {
        val items = mailbox(
            nextFight = bookedFight(fightMonth = 4),
            campDoneThisMonth = false,
            rank = 10,
            beltsHeld = emptyList()
        )
        assertTrue(items.any { it.action == NextActionType.START_CAMP })
        assertEquals("Camp before fight night",
            items.first { it.action == NextActionType.START_CAMP }.title)
    }

    // (2) A challenge with monthsPending 2 sorts before a camp item.
    @Test
    fun mailbox_expiringChallenge_sortsBeforeCamp() {
        // Issued January, now March: 2 months pending — expiring.
        val items = mailbox(
            nextFight = bookedFight(fightMonth = 4),
            challenges = listOf(challenge(issuedMonth = 1))
        )
        val challengeAt = items.indexOfFirst {
            it.action == NextActionType.ANSWER_CHALLENGE
        }
        val campAt = items.indexOfFirst {
            it.action == NextActionType.START_CAMP
        }
        assertTrue(challengeAt >= 0)
        assertTrue(campAt >= 0)
        assertTrue(challengeAt < campAt)
    }

    // (3) A MANDATORY challenge is first — ahead of the camp item.
    @Test
    fun mailbox_mandatoryChallenge_isFirst() {
        val items = mailbox(
            nextFight = bookedFight(fightMonth = 4),
            challenges = listOf(
                challenge(
                    challengerName = "Mandatory Man",
                    kind = ChallengeKind.MANDATORY,
                    issuedMonth = month,
                    warned = true,
                    beltOrg = "WBC"
                )
            )
        )
        assertEquals(NextActionType.ANSWER_CHALLENGE, items.first().action)
        assertEquals("Defend your belt or lose it", items.first().title)
    }

    // (4) An injury produces an injury item — and with no fight
    // booked its button arranges one past recovery, as the coach
    // would.
    @Test
    fun mailbox_injury_producesInjuryItem() {
        val items = mailbox(
            injury = Injury(InjuryType.BROKEN_HAND, monthsLeft = 2)
        )
        val injuryItem = items.firstOrNull { it.id == "injury" }
        assertTrue(injuryItem != null)
        assertEquals(NextActionType.ARRANGE_FIGHT, injuryItem!!.action)
        assertEquals("You are healing", injuryItem.title)
    }

    // (5) Nothing pending: the mailbox is empty.
    @Test
    fun mailbox_nothingPending_isEmpty() {
        assertTrue(mailbox(campDoneThisMonth = true).isEmpty())
    }

    // (6) The mailbox never contradicts the coach card: whenever
    // it has anything to say, its first item's action equals
    // computeNextAction's action for the same inputs. The due
    // fight + mandatory case is the sharp one — the coach says
    // WEIGH IN first, so the mailbox must too.
    @Test
    fun mailbox_firstItem_neverContradictsCoachCard() {
        // Camp only.
        assertAgrees(nextFight = bookedFight(fightMonth = 4))
        // Mandatory ahead of camp.
        assertAgrees(
            nextFight = bookedFight(fightMonth = 4),
            challenges = listOf(
                challenge(
                    kind = ChallengeKind.MANDATORY,
                    issuedMonth = month,
                    warned = true,
                    beltOrg = "WBC"
                )
            )
        )
        // Expiring challenge ahead of camp.
        assertAgrees(
            nextFight = bookedFight(fightMonth = 4),
            challenges = listOf(challenge(issuedMonth = 1))
        )
        // Due fight + mandatory: weigh-in first, on both.
        val due = bookedFight(fightMonth = month)
        assertAgrees(
            dueFight = due,
            nextFight = due,
            challenges = listOf(
                challenge(
                    kind = ChallengeKind.MANDATORY,
                    issuedMonth = month,
                    warned = true,
                    beltOrg = "WBC"
                )
            )
        )
        // Money short of the bills, camp waiting: book a fight.
        assertAgrees(
            nextFight = bookedFight(fightMonth = 4),
            cash = 100L,
            monthlyBillsDue = 500L
        )
        // Injured, fight booked, camp not done: advance to heal.
        assertAgrees(
            nextFight = bookedFight(fightMonth = 4),
            injury = Injury(InjuryType.BROKEN_HAND, monthsLeft = 2)
        )
        // Injured, no fight booked: arrange one past recovery.
        assertAgrees(
            injury = Injury(InjuryType.BROKEN_HAND, monthsLeft = 2)
        )
        // Tournament invite ahead of camp.
        assertAgrees(
            nextFight = bookedFight(fightMonth = 4),
            tournamentInvitePending = true
        )
        // Nations call-up on its own.
        assertAgrees(nationsCallUpPending = true)
        // Press conference once camp is done.
        assertAgrees(
            nextFight = bookedFight(fightMonth = 4),
            campDoneThisMonth = true,
            pressConferenceAvailable = true
        )
    }

    /**
     * Runs coachMailbox and computeNextAction on the same inputs
     * and asserts the no-contradiction rule: when the mailbox has
     * anything to say, its first item does what the coach card
     * says. An empty mailbox is not a contradiction — the coach
     * still names a default next step (arrange a fight, advance
     * the month) when nothing is owed an answer.
     */
    private fun assertAgrees(
        dueFight: ScheduledFight? = null,
        nextFight: ScheduledFight? = null,
        campDoneThisMonth: Boolean = false,
        pressConferenceAvailable: Boolean = false,
        tournamentInvitePending: Boolean = false,
        nationsCallUpPending: Boolean = false,
        cash: Long = 5_000L,
        monthlyBillsDue: Long = 500L,
        injury: Injury? = null,
        rank: Int = 10,
        beltsHeld: List<String> = emptyList(),
        challenges: List<Challenge> = emptyList()
    ) {
        val items = mailbox(
            dueFight = dueFight,
            nextFight = nextFight,
            campDoneThisMonth = campDoneThisMonth,
            pressConferenceAvailable = pressConferenceAvailable,
            tournamentInvitePending = tournamentInvitePending,
            nationsCallUpPending = nationsCallUpPending,
            cash = cash,
            monthlyBillsDue = monthlyBillsDue,
            injury = injury,
            rank = rank,
            beltsHeld = beltsHeld,
            challenges = challenges
        )
        if (items.isEmpty()) return
        // The coach's own mandatory / expiring derivation, copied
        // from nextActionForCareer, so both functions see the same
        // challenge state.
        val mandatoryChallenge = challenges.firstOrNull {
            it.kind == ChallengeKind.MANDATORY &&
                (it.warned || it.monthsPending(month, year) >= 2)
        }
        val expiringChallenge = challenges
            .filter { it.monthsPending(month, year) >= 2 }
            .sortedWith(
                compareByDescending<Challenge> {
                    it.kind == ChallengeKind.MANDATORY
                }.thenByDescending { it.monthsPending(month, year) }
            )
            .firstOrNull()
        val coachAction = computeNextAction(
            currentMonth = month,
            currentYear = year,
            dueFight = dueFight,
            nextFight = nextFight,
            campDoneThisMonth = campDoneThisMonth,
            pressConferenceAvailable = pressConferenceAvailable,
            tournamentInvitePending = tournamentInvitePending,
            nationsCallUpPending = nationsCallUpPending,
            expiringChallenge = expiringChallenge,
            mandatoryChallenge = mandatoryChallenge,
            cash = cash,
            monthlyBillsDue = monthlyBillsDue,
            injury = injury,
            rank = rank,
            beltsHeld = beltsHeld
        ).action
        assertEquals(
            "Mailbox first item (${items.first().id}) disagrees " +
                "with the coach card",
            coachAction, items.first().action
        )
    }
}
