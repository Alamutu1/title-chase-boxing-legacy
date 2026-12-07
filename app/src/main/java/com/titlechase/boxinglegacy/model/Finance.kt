package com.titlechase.boxinglegacy.model

/**
 * Milestone 4: finance — sponsors and the gym.
 *
 * Sponsors pay monthly. Bigger brands need more followers; a scandal answer
 * in an impromptu interview can cost a deal. The gym has three levels:
 * better equipment means better training gains.
 */

/** A sponsor deal: monthly pay, gated on followers. */
data class Sponsor(
    val name: String,
    val category: String,
    val monthlyPay: Long,
    val minFollowers: Int
)

/** Brands that will sponsor the player, in follower order. */
val SPONSOR_POOL: List<Sponsor> = listOf(
    Sponsor("Corner Store Gloves", "Local gym gear", 100L, 100),
    Sponsor("Ace Sports Drinks", "Drinks", 250L, 500),
    Sponsor("Ironwear Apparel", "Clothing", 500L, 1500),
    Sponsor("Champion Watches", "Luxury", 1200L, 4000),
    Sponsor("National Bank", "Banking", 2500L, 8000),
    Sponsor("Global Airways", "Airline", 5000L, 15000)
)

/** Gym levels: better equipment, better training gains. */
enum class GymLevel(
    val displayName: String,
    val cost: Long,
    /** Extra points added to every camp focus gain. */
    val campBonus: Int,
    val description: String
) {
    NONE("No gym", 0L, 0, "You train wherever you can."),
    BASIC("Basic gym", 1000L, 1, "Heavy bags, a ring, and a skipping rope."),
    PRO("Pro gym", 5000L, 2, "Full equipment, sparring partners on call."),
    ELITE("Elite gym", 20000L, 3, "Physio room, film room, the best of everything.")
}
