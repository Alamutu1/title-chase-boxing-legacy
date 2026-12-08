package com.titlechase.boxinglegacy.model

/**
 * Milestone 4: finance — sponsors and the gym.
 *
 * Sponsors pay monthly. Bigger brands need more followers; a scandal answer
 * in an impromptu interview can cost a deal. The gym has three levels:
 * better equipment means better training gains.
 */

/**
 * v2 accurate money: one ledger line per dollar that moves. amount
 * is positive when money comes in, negative when it goes out;
 * balanceAfter is the cash balance right after the move. The ledger
 * lives on the career, newest last, capped at 60 entries.
 */
data class MoneyEntry(
    val month: Int,
    val year: Int,
    val label: String,
    val amount: Long,
    val balanceAfter: Long
)

/** One line of a month's money breakdown (month summary). */
data class MoneyLine(val label: String, val amount: Long)

/** A sponsor deal: monthly pay, gated on followers. */
data class Sponsor(
    val name: String,
    val category: String,
    val monthlyPay: Long,
    val minFollowers: Int,
    /**
     * Fan-goodwill effect. Negative costs fans (a payday lender pays
     * big but the crowd hates it); positive wins fans (a charity pays
     * little but the crowd loves it). Applied on signing and every
     * month the deal runs.
     */
    val goodwill: Int = 0,
    /** True when this deal comes through the manager, not the open market. */
    val managerDeal: Boolean = false
)

/**
 * What a signed sponsor actually pays this month: base pay, scaled
 * by fan buzz, plus loyalty — 5% more for every month the deal has
 * run, capped at +50%. Loyal sponsors are worth keeping.
 */
fun sponsorMonthlyPay(
    sponsor: Sponsor,
    monthsHeld: Int,
    buzz: BuzzTier
): Long {
    val loyalty = 1.0 + (monthsHeld.coerceIn(0, 10) * 0.05)
    return (sponsor.monthlyPay * buzz.sponsorMult * loyalty).toLong()
}

/** Brands that will sponsor the player, in follower order. */
val SPONSOR_POOL: List<Sponsor> = listOf(
    Sponsor("Corner Store Gloves", "Local gym gear", 100L, 100),
    Sponsor("Youth Boxing Charity", "Charity", 150L, 200, goodwill = 10),
    Sponsor("Ace Sports Drinks", "Drinks", 250L, 500),
    Sponsor("Ironwear Apparel", "Clothing", 500L, 1500),
    Sponsor("Champion Watches", "Luxury", 1200L, 4000),
    Sponsor("Lucky Cigarettes", "Tobacco", 2000L, 2000, goodwill = -10),
    Sponsor("National Bank", "Banking", 2500L, 8000),
    Sponsor("Harbor Whiskey", "Spirits", 3500L, 3000, goodwill = -15, managerDeal = true),
    Sponsor("Global Airways", "Airline", 5000L, 15000)
)

/** Gym levels: better equipment, better training gains. */
enum class GymLevel(
    val displayName: String,
    val cost: Long,
    /** Extra points added to every camp focus gain. */
    val campBonus: Int,
    /** v2 accurate money: monthly upkeep for the gym. */
    val monthlyFee: Long,
    val description: String
) {
    NONE("No gym", 0L, 0, 0L, "You train wherever you can."),
    BASIC("Basic gym", 1000L, 1, 25L, "Heavy bags, a ring, and a skipping rope."),
    PRO("Pro gym", 5000L, 2, 75L, "Full equipment, sparring partners on call."),
    ELITE("Elite gym", 20000L, 3, 200L, "Physio room, film room, the best of everything.")
}

// ---------- Finance tabs: markets, business, property, luxury ----------

/** The market: stocks move a lot, bonds barely move. Prices are era-flavoured fiction. */
enum class MarketKind { STOCK, BOND }

data class MarketAsset(
    val id: String,
    val name: String,
    val kind: MarketKind,
    val basePrice: Long,
    /** How far the price can swing in a month (0.14 = up to 14%). */
    val volatility: Double,
    /** The slow upward drift of a healthy asset. */
    val drift: Double
)

val MARKET_ASSETS: List<MarketAsset> = listOf(
    MarketAsset("steel", "Liberty Steel", MarketKind.STOCK, 50L, 0.14, 0.02),
    MarketAsset("rail", "Transcontinental Rail", MarketKind.STOCK, 80L, 0.10, 0.015),
    MarketAsset("radio", "Star Radio Corp", MarketKind.STOCK, 30L, 0.18, 0.03),
    MarketAsset("film", "Meridian Pictures", MarketKind.STOCK, 120L, 0.12, 0.02),
    MarketAsset("motors", "Atlas Motors", MarketKind.STOCK, 65L, 0.11, 0.015),
    MarketAsset("bonds", "US Treasury Bonds", MarketKind.BOND, 100L, 0.03, 0.01)
)

/** The current price of an asset from its cumulative return. Never below $1. */
fun marketPrice(asset: MarketAsset, returns: Map<String, Double>): Long =
    (asset.basePrice * (1.0 + (returns[asset.id] ?: 0.0)))
        .toLong().coerceAtLeast(1L)

/** A business the player owns. Level 1-3; income scales with level. */
data class OwnedBusiness(val id: String, val level: Int)

data class BusinessDef(
    val id: String,
    val name: String,
    val cost: Long,
    val monthlyIncome: Long,
    val description: String
)

val BUSINESS_DEFS: List<BusinessDef> = listOf(
    BusinessDef("stall", "Merch Stall", 800L, 60L, "T-shirts and gloves outside the arena."),
    BusinessDef("gym", "Corner Gym", 2000L, 150L, "Your own gym — members pay monthly."),
    BusinessDef("bar", "Sports Bar", 5000L, 400L, "Fight nights pack the house."),
    BusinessDef("club", "Boxing Club", 8000L, 700L, "A members' club for the fight crowd.")
)

fun businessIncome(def: BusinessDef, level: Int): Long =
    def.monthlyIncome * level.coerceIn(1, 3)

/** Upgrading to the next level costs half the base price per level owned. */
fun businessUpgradeCost(def: BusinessDef, level: Int): Long =
    def.cost / 2 * level.coerceIn(1, 3)

/** Selling a business returns half what was put into it. */
fun businessSellValue(def: BusinessDef, level: Int): Long =
    def.cost * level.coerceIn(1, 3) / 2

/** A home: the player lives in one at a time. Better homes rest better. */
data class PropertyDef(
    val id: String,
    val name: String,
    val cost: Long,
    val upkeep: Long,
    /** Extra condition recovered every month. */
    val recoveryBonus: Int,
    val description: String
)

val PROPERTY_DEFS: List<PropertyDef> = listOf(
    PropertyDef("flat", "Small Flat", 3000L, 30L, 0, "A roof over your head."),
    PropertyDef("house", "Family House", 12000L, 80L, 3, "Room for the family — and better rest."),
    PropertyDef("mansion", "Mansion", 40000L, 200L, 5, "The champion's house. Everyone knows it.")
)

/** Selling a home returns 70% of what it cost. */
fun propertySellValue(def: PropertyDef): Long = def.cost * 7 / 10

/** A luxury buy: costs real money, wins real fans. Followers stay if it is sold. */
data class LuxuryDef(
    val id: String,
    val name: String,
    val cost: Long,
    val followers: Int,
    val description: String
)

val LUXURY_DEFS: List<LuxuryDef> = listOf(
    LuxuryDef("watch", "Gold Watch", 1500L, 100, "Flash it at the weigh-in."),
    LuxuryDef("suits", "Tailored Suits", 2500L, 150, "Look like a champion everywhere."),
    LuxuryDef("ring", "Diamond Ring", 5000L, 250, "For the finger that holds the belt."),
    LuxuryDef("car", "Classic Car", 8000L, 400, "Arrive like you own the town.")
)

/** Selling a luxury item returns half what it cost. */
fun luxurySellValue(def: LuxuryDef): Long = def.cost / 2

// ---------- Big Buys: the champion's shop (item 55) ----------

/**
 * A big purchase: mansions, machines, a jet. Costs millions, so
 * only a genuinely rich career can afford one. Every one wins fans
 * and builds legacy; most cost upkeep every month, and the arena
 * pays a little back — a prestige buy, not a money machine.
 */
data class BigBuyDef(
    val id: String,
    val name: String,
    val cost: Long,
    val monthlyUpkeep: Long,
    val monthlyIncome: Long = 0L,
    val followers: Int,
    val legacy: Int,
    val description: String
)

val BIG_BUY_DEFS: List<BigBuyDef> = listOf(
    BigBuyDef(
        "thunderbolt", "Thunderbolt GT", 250000L, 500L, 0L, 1500, 10,
        "A low, loud machine that turns heads on every street."
    ),
    BigBuyDef(
        "champions-mansion", "Champion's Mansion", 750000L, 1500L, 0L, 3000, 25,
        "A house with a gate, a pool and a view. Everyone knows whose house it is."
    ),
    BigBuyDef(
        "championship-arena", "Championship Arena", 1200000L, 2000L, 5000L, 5000, 40,
        "Your own arena — fight nights pay you now. (Pays \$5,000 a month, a prestige buy, not a money machine.)"
    ),
    BigBuyDef(
        "golden-tide", "Yacht \"Golden Tide\"", 2500000L, 4000L, 0L, 8000, 50,
        "A floating palace. The press photographs it every summer."
    ),
    BigBuyDef(
        "private-jet", "Private Jet", 5000000L, 8000L, 0L, 15000, 100,
        "Your own jet. The champion does not wait for flights any more."
    )
)

/** Selling a big buy returns half what it cost. */
fun bigBuySellValue(def: BigBuyDef): Long = def.cost / 2

/** Monthly upkeep for the big buys owned. Unknown ids count 0. */
fun bigBuyMonthlyUpkeep(owned: List<String>): Long =
    owned.sumOf { id -> BIG_BUY_DEFS.find { it.id == id }?.monthlyUpkeep ?: 0L }

/** Monthly income for the big buys owned. Unknown ids count 0. */
fun bigBuyMonthlyIncome(owned: List<String>): Long =
    owned.sumOf { id -> BIG_BUY_DEFS.find { it.id == id }?.monthlyIncome ?: 0L }

/**
 * Living costs grow gently with fame: $200 base, +$1 per 200
 * followers, capped at $1,000. Never punishing — a rich champion
 * lives a little larger, not a lot poorer.
 */
fun livingExpensesFor(followers: Int): Long =
    (200L + followers / 200).coerceAtMost(1000L)

/** A friend in the player's circle. Closeness 0-100; close friends bring tips. */
data class FriendState(
    val name: String,
    val role: String,
    val closeness: Int,
    /** year*12+month of the last hang-out, so it is once a month. */
    val lastHangoutKey: Int = -1
)

fun defaultFriends(): List<FriendState> = listOf(
    FriendState("Eddie", "Cutman at the gym", 30),
    FriendState("Sam", "Sparring partner", 30),
    FriendState("Rosa", "Boxing reporter", 30)
)

/** The most the bank will lend, by ranking: contenders borrow more. */
fun maxLoan(rank: Int): Long =
    1000L + (500 - rank).coerceAtLeast(0) * 10L
