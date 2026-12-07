package com.titlechase.boxinglegacy.model

/**
 * v2 challenges: challenges issued TO the player — a rival calling
 * him out, a contender chasing his belt, or a sanctioning body
 * ordering a mandatory defence. A challenge is answered from the
 * Challenges screen (accept, decline, negotiate) or it ages: rivalry
 * challenges heat up while they wait, plain challenges lapse after
 * 3 months, and an ignored mandatory costs the belt.
 *
 * Every line of challenge text in the game is written fresh for
 * Title Chase, from the challenge's real state — nothing is copied
 * from any other game.
 */

/** What kind of challenge this is. */
enum class ChallengeKind(val displayName: String) {
    RIVALRY("Rivalry challenge"),
    CONTENDER("Contender challenge"),
    MANDATORY("Mandatory defence")
}

data class Challenge(
    val challengerName: String,
    val challengerRecord: String,
    val challengerRank: Int,
    val kind: ChallengeKind,
    /** The belt at stake, e.g. "WBC", or null for a non-title grudge. */
    val beltOrg: String?,
    val issuedMonth: Int,
    val issuedYear: Int,
    /** The purse on the table, in dollars. Renegotiation raises it. */
    val purseOffer: Long,
    /** True once the sanctioning body has warned about a mandatory. */
    val warned: Boolean = false,
    /** True once the purse has been renegotiated (once per challenge). */
    val negotiated: Boolean = false,
    /** True when failed talks went public — the press is talking. */
    val wentPublic: Boolean = false
) {
    /** Whole months since the challenge arrived. */
    fun monthsPending(month: Int, year: Int): Int =
        (year * 12 + month) - (issuedYear * 12 + issuedMonth)

    fun issuedLine(): String = "${monthName(issuedMonth)} $issuedYear"
}
