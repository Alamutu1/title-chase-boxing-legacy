package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.BIG_BUY_DEFS
import com.titlechase.boxinglegacy.model.BUSINESS_DEFS
import com.titlechase.boxinglegacy.model.BuzzTier
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.LUXURY_DEFS
import com.titlechase.boxinglegacy.model.MARKET_ASSETS
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.PROPERTY_DEFS
import com.titlechase.boxinglegacy.model.Sponsor
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Trainer
import com.titlechase.boxinglegacy.model.TrainerTier
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.bigBuySellValue
import com.titlechase.boxinglegacy.model.businessIncome
import com.titlechase.boxinglegacy.model.businessSellValue
import com.titlechase.boxinglegacy.model.businessUpgradeCost
import com.titlechase.boxinglegacy.model.luxurySellValue
import com.titlechase.boxinglegacy.model.marketPrice
import com.titlechase.boxinglegacy.model.maxLoan
import com.titlechase.boxinglegacy.model.propertySellValue
import com.titlechase.boxinglegacy.model.sponsorMonthlyPay
import com.titlechase.boxinglegacy.state.FRESH_MANAGER_NAMES
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary
import com.titlechase.boxinglegacy.ui.theme.compactMoney
import com.titlechase.boxinglegacy.ui.theme.compactNumber

/**
 * Finance (own layout and wording), built deep: net worth card, a
 * visible Money Sense grade that reacts to the player's real money
 * state, and FOURTEEN functional tabs. Every tab does something real
 * and carries a clear upgrade — no empty tabs, no dead screens:
 *
 * Overview — the money snapshot, monthly money, team shares, assets.
 * Sponsors — real offers with a choice and a trade-off (big money
 *   that costs fan goodwill vs smaller money that boosts buzz),
 *   sponsor loyalty that pays more every month, and the deal the
 *   manager brings.
 * Markets — investments with visible risk and reward; the grade
 *   reacts to them, so bad investments show up.
 * Business — businesses the player owns that pay monthly income,
 *   with upgrade and sell choices.
 * Property — homes that affect lifestyle and recovery, bought and sold.
 * Luxury — luxury buys that raise reputation and fan buzz but cost
 *   real money: a genuine trade-off.
 * Big Buys — the champion's shop: mansions, machines and a jet that
 *   cost millions, win fans, build legacy and cost upkeep.
 * Family — family moments that affect morale and condition, and tie
 *   into the dynasty story (money sent home is remembered).
 * Friends — friendships that affect morale, gym life and opportunities.
 * Home — the home base: rest, recovery and the home gym.
 * Trainer — your trainer's take, with real advice tied to the
 *   player's current state, camp bonuses and trainer personality.
 * Bank — savings with interest, loans, and a clear overdraft warning.
 * News — money news that actually moves the markets.
 * Ledger — every dollar in and out, newest first, with the running
 * balance after each move, so no money ever appears or disappears
 * without a line to show for it.
 *
 * The Back button is fixed at the bottom, outside the scroll area.
 */
private enum class FinanceTab(val label: String) {
    OVERVIEW("Overview"),
    SPONSORS("Sponsors"),
    MARKETS("Markets"),
    BUSINESS("Business"),
    PROPERTY("Property"),
    LUXURY("Luxury"),
    BIG_BUYS("Big Buys"),
    FAMILY("Family"),
    FRIENDS("Friends"),
    HOME("Home"),
    TRAINER("Trainer"),
    BANK("Bank"),
    NEWS("News"),
    LEDGER("Ledger")
}

@Composable
fun FinanceScreen(
    career: CareerState,
    world: WorldState,
    buzz: BuzzTier,
    hireableTrainers: List<Trainer>,
    availableSponsors: List<Sponsor>,
    onHireTrainer: (Trainer) -> Boolean,
    onFireTrainer: () -> Unit,
    onHireCutman: (StaffLevel) -> Unit,
    onHireDoctor: (StaffLevel) -> Unit,
    onBuyGym: (GymLevel) -> Boolean,
    onSignSponsor: (Sponsor) -> Unit,
    onBuyMarket: (String, Int) -> Boolean,
    onSellMarket: (String, Int) -> Boolean,
    onBuyBusiness: (String) -> Boolean,
    onUpgradeBusiness: (String) -> Boolean,
    onSellBusiness: (String) -> Boolean,
    onBuyHome: (String) -> Boolean,
    onSellHome: () -> Boolean,
    onBuyLuxury: (String) -> Boolean,
    onSellLuxury: (String) -> Boolean,
    onFamilyTime: () -> Boolean,
    onSendMoneyHome: (Long) -> Boolean,
    onHangOut: (String) -> Boolean,
    onDeposit: (Long) -> Boolean,
    onWithdraw: (Long) -> Boolean,
    onBorrow: (Long) -> Boolean,
    onRepay: (Long) -> Boolean,
    onBack: () -> Unit,
    /** Hires a new manager after the old one moved on. Defaulted so
     * existing callers keep working; MainActivity wires the real one. */
    onHireManager: (String) -> Boolean = { false },
    /** Big Buys callbacks. Defaulted so existing callers keep
     * working; MainActivity wires the real ones. */
    onBuyBigBuy: (String) -> Boolean = { false },
    onSellBigBuy: (String) -> Boolean = { false }
) {
    var tab by remember { mutableStateOf(FinanceTab.OVERVIEW) }
    val trainer = career.trainer
    val monthlySponsorPay = career.sponsors.sumOf {
        sponsorMonthlyPay(it, career.sponsorMonths[it.name] ?: 0, buzz)
    }
    val monthlyBusiness = career.businesses.sumOf { owned ->
        val def = BUSINESS_DEFS.find { it.id == owned.id } ?: return@sumOf 0L
        businessIncome(def, owned.level)
    }
    val homeDef = PROPERTY_DEFS.find { it.id == career.homeId }
    val monthlyIncome = monthlySponsorPay + monthlyBusiness
    val monthlyOut = 200L + (trainer?.monthlyFee ?: 0L) +
        (if (career.cutmanLevel != StaffLevel.NONE) career.cutmanLevel.monthlyFee else 0L) +
        (if (career.doctorLevel != StaffLevel.NONE) career.doctorLevel.monthlyFee else 0L) +
        career.gymLevel.monthlyFee +
        (homeDef?.upkeep ?: 0L)
    val monthlyNet = monthlyIncome - monthlyOut
    val grade = moneyGrade(career, buzz, monthlyIncome, monthlyOut)

    ScreenScaffold(
        section = SectionId.FINANCE,
        onBack = onBack,
        hint = "Look at what comes in and goes out each month, then " +
            "spend only where it earns its keep."
    ) {
        SectionHeader(section = SectionId.FINANCE, title = "Finance")

        Spacer(modifier = Modifier.height(16.dp))

        // Net worth card: the big numbers first.
        SectionCard(section = SectionId.FINANCE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "NET WORTH",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = compactMoney(career.netWorth),
                        color = Gold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (monthlyNet >= 0) {
                            "+${compactMoney(monthlyNet)}/month"
                        } else {
                            "-${compactMoney(-monthlyNet)}/month"
                        },
                        color = if (monthlyNet >= 0) {
                            Color(0xFF66BB6A)
                        } else {
                            Color(0xFFFF8A65)
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "CASH",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = compactMoney(career.cash),
                        color = Color(0xFF66BB6A),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (career.loan > 0) {
                        Text(
                            text = "Owes ${compactMoney(career.loan)}",
                            color = Color(0xFFFF5252),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Money Sense: the visible grade. Computed from real money
        // state — markets, loans, businesses, savings — so bad choices
        // show up here and can be learned from.
        SectionCard(section = SectionId.FINANCE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MONEY SENSE",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = grade.label,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = grade.reason,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = grade.letter,
                    color = grade.color,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            for (line in grade.feedback) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• $line",
                    color = TextPrimary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs: horizontally scrollable — thirteen tabs, only the parts
        // that are actually built.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (option in FinanceTab.entries) {
                Button(
                    onClick = { tab = option },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tab == option) {
                            SectionId.FINANCE.accent
                        } else {
                            NavySurface
                        },
                        contentColor = if (tab == option) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = option.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (tab) {
            FinanceTab.OVERVIEW -> FinanceOverviewTab(
                career = career,
                buzz = buzz,
                monthlyIncome = monthlyIncome,
                monthlyOut = monthlyOut,
                monthlySponsorPay = monthlySponsorPay,
                monthlyBusiness = monthlyBusiness
            )
            FinanceTab.SPONSORS -> FinanceSponsorsTab(
                career = career,
                buzz = buzz,
                availableSponsors = availableSponsors,
                onSignSponsor = onSignSponsor,
                onHireManager = onHireManager
            )
            FinanceTab.MARKETS -> FinanceMarketsTab(
                career = career,
                onBuyMarket = onBuyMarket,
                onSellMarket = onSellMarket
            )
            FinanceTab.BUSINESS -> FinanceBusinessTab(
                career = career,
                onBuyBusiness = onBuyBusiness,
                onUpgradeBusiness = onUpgradeBusiness,
                onSellBusiness = onSellBusiness
            )
            FinanceTab.PROPERTY -> FinancePropertyTab(
                career = career,
                onBuyHome = onBuyHome,
                onSellHome = onSellHome
            )
            FinanceTab.LUXURY -> FinanceLuxuryTab(
                career = career,
                onBuyLuxury = onBuyLuxury,
                onSellLuxury = onSellLuxury
            )
            FinanceTab.BIG_BUYS -> FinanceBigBuysTab(
                career = career,
                onBuyBigBuy = onBuyBigBuy,
                onSellBigBuy = onSellBigBuy
            )
            FinanceTab.FAMILY -> FinanceFamilyTab(
                career = career,
                onFamilyTime = onFamilyTime,
                onSendMoneyHome = onSendMoneyHome
            )
            FinanceTab.FRIENDS -> FinanceFriendsTab(
                career = career,
                onHangOut = onHangOut
            )
            FinanceTab.HOME -> FinanceHomeTab(
                career = career,
                onBuyGym = onBuyGym
            )
            FinanceTab.TRAINER -> FinanceTrainerTab(
                career = career,
                hireableTrainers = hireableTrainers,
                onHireTrainer = onHireTrainer,
                onFireTrainer = onFireTrainer,
                onHireCutman = onHireCutman,
                onHireDoctor = onHireDoctor
            )
            FinanceTab.BANK -> FinanceBankTab(
                career = career,
                monthlyOut = monthlyOut,
                onDeposit = onDeposit,
                onWithdraw = onWithdraw,
                onBorrow = onBorrow,
                onRepay = onRepay
            )
            FinanceTab.NEWS -> FinanceNewsTab(world = world)
            FinanceTab.LEDGER -> FinanceLedgerTab(career = career)
        }
    }
}

/** Overview: manager, trainer, monthly money, team shares, assets. */
@Composable
private fun FinanceOverviewTab(
    career: CareerState,
    buzz: BuzzTier,
    monthlyIncome: Long,
    monthlyOut: Long,
    monthlySponsorPay: Long,
    monthlyBusiness: Long
) {
    val trainer = career.trainer
    val managerCutPct = when {
        career.managerName == "None" -> 0L
        career.promoter != null -> 5L
        else -> 15L
    }
    val homeDef = PROPERTY_DEFS.find { it.id == career.homeId }
    val monthlyTeam = monthlyOut

    // Broke banner: never a silent bankruptcy. When the cash cannot
    // cover one month of bills, say what is owed and the way out.
    if (career.cash < monthlyTeam) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF4A1111)
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "⚠️ Money is tight",
                    color = Color(0xFFFF8A65),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "You have ${compactMoney(career.cash)} in hand " +
                        "against ${compactMoney(monthlyTeam)} due this " +
                        "month — living costs, gym and team fees.",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                val owed = buildList {
                    if (career.trainerUnpaidMonths > 0 && trainer != null) {
                        add(
                            "trainer ${trainer.name}: " +
                                "${career.trainerUnpaidMonths} month" +
                                (if (career.trainerUnpaidMonths == 1) "" else "s") +
                                " unpaid"
                        )
                    }
                    if (career.cutmanUnpaidMonths > 0) {
                        add(
                            "cutman: ${career.cutmanUnpaidMonths} month" +
                                (if (career.cutmanUnpaidMonths == 1) "" else "s") +
                                " unpaid"
                        )
                    }
                    if (career.doctorUnpaidMonths > 0) {
                        add(
                            "doctor: ${career.doctorUnpaidMonths} month" +
                                (if (career.doctorUnpaidMonths == 1) "" else "s") +
                                " unpaid"
                        )
                    }
                }
                if (owed.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Owed right now: ${owed.joinToString("; ")}.",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Way out: book a quick fight for a purse, " +
                        "or switch to a cheaper trainer and cutman on " +
                        "the Trainer tab.",
                    color = Color(0xFF66BB6A),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (career.managerName == "None") {
        Text(
            text = "💼 No manager right now",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your last manager moved on. You keep every dollar " +
                "of the manager's cut until you hire a new one — free — " +
                "on the Sponsors tab.",
            color = TextSecondary,
            fontSize = 14.sp
        )
    } else {
        Text(
            text = "💼 ${career.managerName}",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your manager · takes $managerCutPct% off the top of " +
                "every purse${if (career.promoter != null) " (your promoter runs the business now, so the manager takes less)" else ""}.",
            color = TextSecondary,
            fontSize = 14.sp
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (trainer != null) {
        SectionCard(section = SectionId.FINANCE) {
            Text(
                text = "🥊 ${trainer.name} ★",
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Trainer · ${trainer.tier.displayName} · " +
                    "Age ${trainer.age} · +${trainer.tier.campBonus} " +
                    "${trainer.specialty.displayName} · " +
                    "${trainer.purseCutPct}% cut",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "\"${trainer.quote}\"",
                color = TextPrimary,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic
            )
        }
    } else {
        Text(
            text = "You have no trainer. Hire one on the Trainer tab.",
            color = TextSecondary,
            fontSize = 14.sp
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "💰 Monthly money",
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        MoneyRow("Living expenses", -200L)
        if (career.gymLevel.monthlyFee > 0L) {
            MoneyRow(
                "Gym (${career.gymLevel.displayName})",
                -career.gymLevel.monthlyFee
            )
        }
        if (trainer != null) {
            MoneyRow("Trainer ${trainer.name}", -trainer.monthlyFee)
        }
        if (career.cutmanLevel != StaffLevel.NONE) {
            MoneyRow(
                "Cutman (${career.cutmanLevel.displayName})",
                -career.cutmanLevel.monthlyFee
            )
        }
        if (career.doctorLevel != StaffLevel.NONE) {
            MoneyRow(
                "Doctor (${career.doctorLevel.displayName})",
                -career.doctorLevel.monthlyFee
            )
        }
        if (homeDef != null) {
            MoneyRow("Home upkeep (${homeDef.name})", -homeDef.upkeep)
        }
        for (sponsor in career.sponsors) {
            MoneyRow(
                sponsor.name,
                sponsorMonthlyPay(
                    sponsor,
                    career.sponsorMonths[sponsor.name] ?: 0,
                    buzz
                )
            )
        }
        if (monthlyBusiness > 0) {
            MoneyRow("Business income", monthlyBusiness)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Net per month",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${if (monthlyIncome - monthlyOut >= 0) "+" else "-"}" +
                    compactMoney(
                        kotlin.math.abs(monthlyIncome - monthlyOut)
                    ),
                color = if (monthlyIncome - monthlyOut >= 0) {
                    Color(0xFF66BB6A)
                } else {
                    Color(0xFFFF8A65)
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "🧾 Team shares",
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your manager, trainer and promoter each take a " +
                "slice of what you earn — it comes straight off every " +
                "purse and sponsorship payment, before the money " +
                "reaches you.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (career.managerName != "None") {
            MoneyRow(
                "Manager's cut — $managerCutPct% of purses",
                null,
                valueText = "$managerCutPct%"
            )
        } else {
            MoneyRow(
                "Manager's cut — no manager right now",
                null,
                valueText = "0%"
            )
        }
        if (trainer != null) {
            MoneyRow(
                "Trainer's cut — ${trainer.purseCutPct}% of every purse " +
                    "(${trainer.tier.displayName})",
                null,
                valueText = "${trainer.purseCutPct}%"
            )
        }
        val promoter = career.promoter
        if (promoter != null) {
            MoneyRow(
                "Promoter's cut — ${promoter.cutPct}% of every purse",
                null,
                valueText = "${promoter.cutPct}%"
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "💵 Assets",
            color = Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        MoneyRow("Cash", career.cash)
        MoneyRow("Savings", career.savings)
        if (career.loan > 0) MoneyRow("Bank loan", -career.loan)
        val holdingsValue = MARKET_ASSETS.sumOf { asset ->
            marketPrice(asset, career.marketReturns) *
                (career.marketHoldings[asset.id] ?: 0)
        }
        if (holdingsValue > 0) MoneyRow("Investments", holdingsValue)
        if (career.businesses.isNotEmpty()) {
            MoneyRow(
                "Businesses (${career.businesses.size})",
                career.businesses.sumOf { owned ->
                    val def = BUSINESS_DEFS.find { it.id == owned.id }
                        ?: return@sumOf 0L
                    businessSellValue(def, owned.level)
                }
            )
        }
        if (homeDef != null) {
            MoneyRow("Home (${homeDef.name})", propertySellValue(homeDef))
        }
        MoneyRow("Gym — ${career.gymLevel.displayName}", null, valueText = "—")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TOTAL NET WORTH",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = compactMoney(career.netWorth),
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MoneyRow(label: String, amount: Long?, valueText: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextPrimary, fontSize = 14.sp)
        Text(
            text = valueText ?: when {
                amount == null -> "—"
                amount >= 0 -> "+${compactMoney(amount)}"
                else -> "-${compactMoney(-amount)}"
            },
            color = when {
                valueText != null -> TextPrimary
                amount == null -> TextSecondary
                amount >= 0 -> Color(0xFF66BB6A)
                else -> Color(0xFFFF8A65)
            },
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Sponsors: the choice and the trade-off. Big money that costs fan
 * goodwill sits next to smaller money that wins fans; loyalty pays
 * more every month; the manager's deal is marked as his.
 */
@Composable
private fun FinanceSponsorsTab(
    career: CareerState,
    buzz: BuzzTier,
    availableSponsors: List<Sponsor>,
    onSignSponsor: (Sponsor) -> Unit,
    onHireManager: (String) -> Boolean = { false }
) {
    Text(
        text = "Sponsors",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Fan buzz: ${buzz.displayName} — sponsors pay " +
            "x${buzz.sponsorMult} at this level, plus 5% loyalty for " +
            "every month a deal has run (max +50%).",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    // Manager re-hire: free, from this tab, once the old manager
    // has moved on. A manager takes 15% of purses (5% with a
    // promoter), so hiring one is a real choice, not a chore.
    if (career.managerName == "None") {
        SectionCard(section = SectionId.FINANCE) {
            Text(
                text = "💼 No manager right now",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Your last manager moved on after three months " +
                    "with no purse. Hire a new one — free. A manager " +
                    "takes 15% of every purse (5% once you have a " +
                    "promoter), but he also brings the big deals.",
                color = TextSecondary,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            for (name in FRESH_MANAGER_NAMES) {
                Button(
                    onClick = { onHireManager(name) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Hire $name — free")
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
    if (career.sponsors.isEmpty() && availableSponsors.isEmpty()) {
        Text(
            text = "No sponsors yet. Win fights and grow your following " +
                "to attract brands.",
            color = TextPrimary,
            fontSize = 14.sp
        )
    }
    for (sponsor in career.sponsors) {
        val months = career.sponsorMonths[sponsor.name] ?: 0
        val pay = sponsorMonthlyPay(sponsor, months, buzz)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = sponsor.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${compactMoney(pay)}/mo",
                        color = Color(0xFF66BB6A),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Signed · $months month${if (months == 1) "" else "s"} " +
                        "· loyalty +${(months.coerceIn(0, 10) * 5)}%",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                if (sponsor.goodwill > 0) {
                    Text(
                        text = "🕊️ Wins you ${sponsor.goodwill} fans a month.",
                        color = Color(0xFF66BB6A),
                        fontSize = 13.sp
                    )
                } else if (sponsor.goodwill < 0) {
                    Text(
                        text = "😠 Costs you ${-sponsor.goodwill} fans a month — " +
                            "big money, bad look.",
                        color = Color(0xFFFF8A65),
                        fontSize = 13.sp
                    )
                }
                if (sponsor.managerDeal) {
                    Text(
                        text = "🤝 Brought by your manager, ${career.managerName}.",
                        color = Gold,
                        fontSize = 13.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
    for (sponsor in availableSponsors) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = sponsor.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${sponsor.category} · " +
                        "${compactMoney(sponsor.monthlyPay)}/month at base buzz · " +
                        "Needs ${compactNumber(sponsor.minFollowers.toLong())} followers",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                if (sponsor.goodwill > 0) {
                    Text(
                        text = "🕊️ Small money, but the crowd loves it: " +
                            "+${sponsor.goodwill} fans a month.",
                        color = Color(0xFF66BB6A),
                        fontSize = 13.sp
                    )
                } else if (sponsor.goodwill < 0) {
                    Text(
                        text = "😠 Big money, bad look: " +
                            "${-sponsor.goodwill} fans a month. Your call.",
                        color = Color(0xFFFF8A65),
                        fontSize = 13.sp
                    )
                }
                if (sponsor.managerDeal) {
                    Text(
                        text = "🤝 Your manager brought this deal.",
                        color = Gold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { onSignSponsor(sponsor) }) {
                    Text(text = "Sign deal")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Markets: every asset shows its price, its move, what you hold and
 * what it is worth. Buy and sell in 1/5/10 share lots. The grade
 * reacts to wins and losses here.
 */
@Composable
private fun FinanceMarketsTab(
    career: CareerState,
    onBuyMarket: (String, Int) -> Boolean,
    onSellMarket: (String, Int) -> Boolean
) {
    Text(
        text = "Markets",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    val holdingsValue = MARKET_ASSETS.sumOf { asset ->
        marketPrice(asset, career.marketReturns) *
            (career.marketHoldings[asset.id] ?: 0)
    }
    val gain = holdingsValue - career.marketInvested
    Text(
        text = "Invested ${compactMoney(career.marketInvested)} · " +
            "now worth ${compactMoney(holdingsValue)} " +
            "(${if (gain >= 0) "+" else "-"}${compactMoney(kotlin.math.abs(gain))}). " +
            "Prices move every month — stocks swing, bonds barely move.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    for (asset in MARKET_ASSETS) {
        val price = marketPrice(asset, career.marketReturns)
        val ret = career.marketReturns[asset.id] ?: 0.0
        val held = career.marketHoldings[asset.id] ?: 0
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = asset.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$${price}/share",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = (if (ret >= 0) "▲ +" else "▼ ") +
                        "${(kotlin.math.abs(ret) * 100).toInt()}% all time · " +
                        if (asset.kind.name == "BOND") "Bond — steady" else "Stock — swings",
                    color = if (ret >= 0) Color(0xFF66BB6A) else Color(0xFFFF8A65),
                    fontSize = 13.sp
                )
                if (held > 0) {
                    Text(
                        text = "You hold $held shares " +
                            "(${compactMoney(price * held)}).",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (lot in listOf(1, 5, 10)) {
                        OutlinedButton(
                            onClick = { onBuyMarket(asset.id, lot) },
                            enabled = career.cash >= price * lot
                        ) {
                            Text(
                                text = if (career.cash >= price * lot) {
                                    "Buy $lot"
                                } else {
                                    "Can't afford — " +
                                        compactMoney(price * lot)
                                }
                            )
                        }
                        if (held >= lot) {
                            OutlinedButton(
                                onClick = { onSellMarket(asset.id, lot) }
                            ) {
                                Text(text = "Sell $lot")
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Business: the player owns businesses that pay monthly income.
 * Buy, upgrade (income grows), sell (half back).
 */
@Composable
private fun FinanceBusinessTab(
    career: CareerState,
    onBuyBusiness: (String) -> Boolean,
    onUpgradeBusiness: (String) -> Boolean,
    onSellBusiness: (String) -> Boolean
) {
    Text(
        text = "Business",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Businesses pay every month, win or lose. Upgrade them " +
            "for more income; sell for half what you put in.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    for (def in BUSINESS_DEFS) {
        val owned = career.businesses.find { it.id == def.id }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = def.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${compactMoney(def.monthlyIncome)}/mo",
                        color = Color(0xFF66BB6A),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(text = def.description, color = TextSecondary, fontSize = 13.sp)
                if (owned != null) {
                    Text(
                        text = "You own it · Level ${owned.level} · " +
                            "pays ${compactMoney(businessIncome(def, owned.level))}/mo.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (owned.level < 3) {
                            val upgradeCost =
                                businessUpgradeCost(def, owned.level)
                            Button(
                                onClick = { onUpgradeBusiness(def.id) },
                                enabled = career.cash >= upgradeCost
                            ) {
                                Text(
                                    text = if (career.cash >= upgradeCost) {
                                        "Upgrade — ${compactMoney(upgradeCost)}"
                                    } else {
                                        "Can't afford — " +
                                            compactMoney(upgradeCost)
                                    }
                                )
                            }
                        }
                        OutlinedButton(onClick = { onSellBusiness(def.id) }) {
                            Text(
                                text = "Sell — " +
                                    compactMoney(businessSellValue(def, owned.level))
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onBuyBusiness(def.id) },
                        enabled = career.cash >= def.cost
                    ) {
                        Text(
                            text = if (career.cash >= def.cost) {
                                "Buy — ${compactMoney(def.cost)}"
                            } else {
                                "Can't afford — ${compactMoney(def.cost)}"
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Property: homes that affect lifestyle and recovery. One home at a
 * time; selling returns 70%.
 */
@Composable
private fun FinancePropertyTab(
    career: CareerState,
    onBuyHome: (String) -> Boolean,
    onSellHome: () -> Boolean
) {
    Text(
        text = "Property",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Better homes rest better: a bigger house recovers more " +
            "condition every month, but the upkeep costs real money.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    for (def in PROPERTY_DEFS) {
        val owned = career.homeId == def.id
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = def.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = compactMoney(def.cost),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(text = def.description, color = TextSecondary, fontSize = 13.sp)
                Text(
                    text = "Upkeep ${compactMoney(def.upkeep)}/mo · " +
                        "+${def.recoveryBonus} condition a month.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (owned) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "🏠 You live here.",
                            color = Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = { onSellHome() }) {
                            Text(
                                text = "Sell — " +
                                    compactMoney(propertySellValue(def))
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { onBuyHome(def.id) },
                        enabled = career.cash >= def.cost &&
                            career.homeId == null
                    ) {
                        Text(
                            text = if (career.homeId != null) {
                                "Sell your current home first"
                            } else if (career.cash < def.cost) {
                                "Can't afford — ${compactMoney(def.cost)}"
                            } else {
                                "Buy — ${compactMoney(def.cost)}"
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Luxury: buys that raise reputation and fan buzz but cost real
 * money. Selling returns half; the fans stay won.
 */
@Composable
private fun FinanceLuxuryTab(
    career: CareerState,
    onBuyLuxury: (String) -> Boolean,
    onSellLuxury: (String) -> Boolean
) {
    Text(
        text = "Luxury",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Flash buys win fans and build the champion's image — " +
            "but every dollar here is a dollar that is not in the " +
            "bank. A real trade-off.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    for (def in LUXURY_DEFS) {
        val owned = def.id in career.luxuryOwned
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = def.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = compactMoney(def.cost),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(text = def.description, color = TextSecondary, fontSize = 13.sp)
                Text(
                    text = "+${def.followers} fans.",
                    color = Color(0xFF66BB6A),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (owned) {
                    OutlinedButton(onClick = { onSellLuxury(def.id) }) {
                        Text(
                            text = "Sell — " +
                                compactMoney(luxurySellValue(def))
                        )
                    }
                } else {
                    Button(
                        onClick = { onBuyLuxury(def.id) },
                        enabled = career.cash >= def.cost
                    ) {
                        Text(
                            text = if (career.cash >= def.cost) {
                                "Buy — ${compactMoney(def.cost)}"
                            } else {
                                "Can't afford — ${compactMoney(def.cost)}"
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Big Buys: the champion's shop — mansions, machines and a jet.
 * Costs millions, so only a genuinely rich career can afford one.
 * Every buy wins fans and builds legacy, and costs upkeep every
 * month; the arena pays a little back. Selling returns half.
 */
@Composable
private fun FinanceBigBuysTab(
    career: CareerState,
    onBuyBigBuy: (String) -> Boolean,
    onSellBigBuy: (String) -> Boolean
) {
    Text(
        text = "Big Buys",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "The champion's shop — mansions, machines and a jet. " +
            "These cost millions, so only a genuinely rich career can " +
            "afford them. Every one wins fans, builds legacy, and " +
            "costs upkeep every month.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    for (def in BIG_BUY_DEFS) {
        val owned = def.id in career.bigBuysOwned
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = def.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = compactMoney(def.cost),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(text = def.description, color = TextSecondary, fontSize = 13.sp)
                Text(
                    text = "+${def.followers} fans · +${def.legacy} legacy · " +
                        "upkeep ${compactMoney(def.monthlyUpkeep)}/mo.",
                    color = Color(0xFF66BB6A),
                    fontSize = 13.sp
                )
                if (def.monthlyIncome > 0L) {
                    Text(
                        text = "Pays ${compactMoney(def.monthlyIncome)}/mo.",
                        color = Color(0xFF66BB6A),
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (owned) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "OWNED",
                            color = Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = { onSellBigBuy(def.id) }) {
                            Text(
                                text = "Sell — " +
                                    compactMoney(bigBuySellValue(def))
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { onBuyBigBuy(def.id) },
                        enabled = career.cash >= def.cost
                    ) {
                        Text(
                            text = if (career.cash >= def.cost) {
                                "Buy — ${compactMoney(def.cost)}"
                            } else {
                                "Can't afford — ${compactMoney(def.cost)}"
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Family: family moments that affect morale and condition, and tie
 * into the dynasty story — money sent home is remembered.
 */
@Composable
private fun FinanceFamilyTab(
    career: CareerState,
    onFamilyTime: () -> Boolean,
    onSendMoneyHome: (Long) -> Boolean
) {
    val key = career.year * 12 + career.month
    val doneThisMonth = career.familyMonthKey == key
    Text(
        text = "Family",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Morale: ${career.morale}/100. Family keeps you grounded — " +
            "and one day, the son carries the name on.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "❤️ A day with the family",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Once a month: +8 morale, +5 condition. The road is " +
                "long — home is where you recharge.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onFamilyTime() },
            enabled = !doneThisMonth
        ) {
            Text(
                text = if (doneThisMonth) {
                    "Already spent time together this month"
                } else {
                    "Spend the day with family"
                }
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "💌 Send money home",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Sent so far: ${compactMoney(career.familySent)}. " +
                "Every dollar home lifts morale (+3) — and the family " +
                "remembers who provided.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (amount in listOf(100L, 250L, 500L)) {
                OutlinedButton(
                    onClick = { onSendMoneyHome(amount) },
                    enabled = career.cash >= amount
                ) {
                    Text(
                        text = if (career.cash >= amount) {
                            compactMoney(amount)
                        } else {
                            "Can't afford"
                        }
                    )
                }
            }
        }
    }
}

/**
 * Friends: friendships that affect morale, gym life and
 * opportunities. Close friends sometimes help out.
 */
@Composable
private fun FinanceFriendsTab(
    career: CareerState,
    onHangOut: (String) -> Boolean
) {
    val key = career.year * 12 + career.month
    Text(
        text = "Friends",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Hang out once a month with each friend: +10 closeness, " +
            "+4 morale, +2 condition. Close friends (60+) sometimes " +
            "slip you a little help.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    for (friend in career.friends) {
        val done = friend.lastHangoutKey == key
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = friend.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Closeness ${friend.closeness}/100",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = friend.role,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onHangOut(friend.name) },
                    enabled = !done
                ) {
                    Text(
                        text = if (done) {
                            "Already hung out this month"
                        } else {
                            "Hang out"
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Home: the home base. Rest, recovery and the home gym live here —
 * the house you own decides how fast you recover each month.
 */
@Composable
private fun FinanceHomeTab(
    career: CareerState,
    onBuyGym: (GymLevel) -> Boolean
) {
    val homeDef = PROPERTY_DEFS.find { it.id == career.homeId }
    Text(
        text = "Home",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Your base. Rest here, recover here, train here.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "🏠 Where you live",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        if (homeDef != null) {
            Text(
                text = "${homeDef.name} — ${homeDef.description}",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "+${homeDef.recoveryBonus} condition a month · " +
                    "upkeep ${compactMoney(homeDef.upkeep)}/mo.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        } else {
            Text(
                text = "No home yet — you sleep where you can. Buy one " +
                    "on the Property tab: a better house recovers " +
                    "more condition every month.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Condition: ${career.condition}/100 · " +
                "Morale: ${career.morale}/100",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "🏋️ Home gym — ${career.gymLevel.displayName}",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = career.gymLevel.description +
                " Camp bonus +${career.gymLevel.campBonus} to every focus.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        for (level in GymLevel.entries) {
            if (level == GymLevel.NONE) continue
            if (level.ordinal <= career.gymLevel.ordinal) continue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${level.displayName} (+${level.campBonus})",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Button(
                    onClick = { onBuyGym(level) },
                    enabled = career.cash >= level.cost
                ) {
                    Text(
                        text = if (career.cash >= level.cost) {
                            "Buy — ${compactMoney(level.cost)}"
                        } else {
                            "Can't afford — ${compactMoney(level.cost)}"
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        if (GymLevel.entries.none {
                it != GymLevel.NONE &&
                    it.ordinal > career.gymLevel.ordinal
            }
        ) {
            Text(
                text = "You own the best gym there is.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * Trainer: your trainer's take — real advice tied to the player's
 * current state — plus hiring, firing and the corner team.
 */
@Composable
private fun FinanceTrainerTab(
    career: CareerState,
    hireableTrainers: List<Trainer>,
    onHireTrainer: (Trainer) -> Boolean,
    onFireTrainer: () -> Unit,
    onHireCutman: (StaffLevel) -> Unit,
    onHireDoctor: (StaffLevel) -> Unit
) {
    val trainer = career.trainer
    Text(
        text = "Trainer",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))
    if (trainer != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${trainer.name} — ${trainer.tier.displayName}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${trainer.specialty.displayName} specialist · " +
                        "${trainer.personality.displayName}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Fee $${trainer.monthlyFee}/month · " +
                        "${trainer.purseCutPct}% of purses · " +
                        "Camp bonus +${trainer.tier.campBonus}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "🎓 YOUR TRAINER'S TAKE",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"${trainerAdvice(career)}\"",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic
                )
                if (trainer.tier == TrainerTier.LEGENDARY) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Special: camps with a Legendary trainer never " +
                            "cause injuries.",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onFireTrainer) {
                    Text(text = "Fire trainer")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    } else {
        Text(
            text = "You have no trainer. Hire one below.",
            color = TextPrimary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
    for (candidate in hireableTrainers) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${candidate.name} — " +
                        candidate.tier.displayName,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${candidate.specialty.displayName} · " +
                        "${candidate.personality.displayName} · " +
                        "Age ${candidate.age}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Fee $${candidate.monthlyFee}/month · " +
                        "${candidate.purseCutPct}% of purses · " +
                        "Camp bonus +${candidate.tier.campBonus}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                val blocked = candidate.tier == TrainerTier.LEGENDARY &&
                    career.rank > 100
                Button(
                    onClick = { onHireTrainer(candidate) },
                    enabled = !blocked &&
                        career.cash >= candidate.monthlyFee
                ) {
                    Text(
                        text = if (blocked) {
                            "Legendary trainers only talk to top-100 fighters"
                        } else if (career.cash < candidate.monthlyFee) {
                            "Can't afford — $${candidate.monthlyFee}/mo"
                        } else {
                            "Hire"
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Corner team",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "A good cutman stops cuts ending fights. A good doctor " +
            "speeds injury recovery and advises between rounds.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Cutman: ${career.cutmanLevel.displayName}", color = TextPrimary)
            for (level in StaffLevel.entries) {
                if (level == StaffLevel.NONE) continue
                OutlinedButton(
                    onClick = { onHireCutman(level) },
                    enabled = career.cash >= level.monthlyFee,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (career.cash >= level.monthlyFee) {
                            "${level.displayName} ($${level.monthlyFee}/mo)"
                        } else {
                            "Can't afford — $${level.monthlyFee}/mo"
                        }
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Doctor: ${career.doctorLevel.displayName}", color = TextPrimary)
            for (level in StaffLevel.entries) {
                if (level == StaffLevel.NONE) continue
                OutlinedButton(
                    onClick = { onHireDoctor(level) },
                    enabled = career.cash >= level.monthlyFee,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (career.cash >= level.monthlyFee) {
                            "${level.displayName} ($${level.monthlyFee}/mo)"
                        } else {
                            "Can't afford — $${level.monthlyFee}/mo"
                        }
                    )
                }
            }
        }
    }
}

/** Advice tied to the player's real state, not a generic line. */
private fun trainerAdvice(career: CareerState): String {
    val trainer = career.trainer
    val name = trainer?.name ?: "Champ"
    return when {
        career.injury != null ->
            "That ${career.injury.type.displayName.lowercase()} needs " +
                "rest, $name. No hard sparring until it heals — I would " +
                "rather lose a month than lose you."
        career.condition < 50 ->
            "You are running on empty at ${career.condition}% " +
                "condition. Rest, eat, sleep — the fight can wait a " +
                "week, your body cannot."
        career.consecutiveLosses >= 2 ->
            "Two defeats in a row. Forget the noise — back to basics. " +
                "Jab, footwork, defence. We rebuild one round at a time."
        career.rank <= 10 && career.competitions.beltsHeld.isEmpty() ->
            "Top 10, $name. The champions are looking over their " +
                "shoulder now. One more big win and we are calling " +
                "one of them out."
        career.competitions.beltsHeld.isNotEmpty() ->
            "Champion. Now the hard part: everybody wants what you " +
                "have. Stay sharp, stay hungry, defend it like you " +
                "stole it."
        career.fighter.record.wins == 0 ->
            "First fight coming. Hands up, chin down, jab out. " +
                "The rest we build in the gym, one day at a time."
        else ->
            trainer?.quote ?: "Keep your hands up, work the jab, and " +
                "let the rest come. The fundamentals win fights."
    }
}

/**
 * Bank: savings with interest, loans, and a clear overdraft warning
 * when the monthly bills are bigger than the cash on hand.
 */
@Composable
private fun FinanceBankTab(
    career: CareerState,
    monthlyOut: Long,
    onDeposit: (Long) -> Boolean,
    onWithdraw: (Long) -> Boolean,
    onBorrow: (Long) -> Boolean,
    onRepay: (Long) -> Boolean
) {
    val limit = maxLoan(career.rank)
    Text(
        text = "Bank",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    if (career.cash < monthlyOut) {
        Text(
            text = "⚠️ OVERDRAFT WARNING: your cash " +
                "(${compactMoney(career.cash)}) does not cover one month " +
                "of bills (${compactMoney(monthlyOut)}). Win a fight or " +
                "trim the team before the money runs out.",
            color = Color(0xFFFF5252),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "💰 Savings — ${compactMoney(career.savings)}",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Savings earn 1% interest every month. Money in the " +
                "bank is money that cannot be spent on a whim.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (amount in listOf(100L, 500L, 1000L)) {
                OutlinedButton(
                    onClick = { onDeposit(amount) },
                    enabled = career.cash >= amount
                ) {
                    Text(
                        text = if (career.cash >= amount) {
                            "Save ${compactMoney(amount)}"
                        } else {
                            "Can't afford — ${compactMoney(amount)}"
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (amount in listOf(100L, 500L, 1000L)) {
                OutlinedButton(
                    onClick = { onWithdraw(amount) },
                    enabled = career.savings >= amount
                ) {
                    Text(text = "Take ${compactMoney(amount)}")
                }
            }
            if (career.savings > 0) {
                OutlinedButton(onClick = { onWithdraw(career.savings) }) {
                    Text(text = "Take all")
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    SectionCard(section = SectionId.FINANCE) {
        Text(
            text = "🏦 Loan — owes ${compactMoney(career.loan)}",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Borrow up to ${compactMoney(limit)} at your rank " +
                "(#${career.rank}). Loans charge 2% interest every month — " +
                "borrow only what the next purse can cover.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (amount in listOf(500L, 1000L)) {
                OutlinedButton(
                    onClick = { onBorrow(amount) },
                    enabled = career.loan + amount <= limit
                ) {
                    Text(text = "Borrow ${compactMoney(amount)}")
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (amount in listOf(100L, 500L)) {
                OutlinedButton(
                    onClick = { onRepay(amount) },
                    enabled = career.loan > 0 && career.cash >= 100
                ) {
                    Text(text = "Repay ${compactMoney(amount)}")
                }
            }
            if (career.loan > 0) {
                OutlinedButton(
                    onClick = { onRepay(minOf(career.loan, career.cash)) },
                    enabled = career.cash > 0
                ) {
                    Text(text = "Repay all")
                }
            }
        }
    }
}

/**
 * News: money news that actually moves the markets — the same items
 * the monthly finance step generates when a market swings.
 */
@Composable
private fun FinanceNewsTab(world: WorldState) {
    Text(
        text = "Money News",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "When a market swings hard, it makes the news — and the " +
            "news is your warning to buy low or sell high.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    val moneyNews = world.news.filter { it.kind == NewsKind.MONEY }
        .sortedWith(
            compareByDescending<com.titlechase.boxinglegacy.model.NewsItem> { it.year }
                .thenByDescending { it.month }
        )
    if (moneyNews.isEmpty()) {
        Text(
            text = "No money news yet. The markets are quiet — for now.",
            color = TextPrimary,
            fontSize = 14.sp
        )
    }
    for (item in moneyNews) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.headline,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.body,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${monthName(item.month)} ${item.year}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Ledger: every dollar in and out, newest first, with the balance
 * after each move. The ledger is the proof — if money moved, it
 * has a line here.
 */
@Composable
private fun FinanceLedgerTab(career: CareerState) {
    Text(
        text = "Ledger",
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Cash on hand: ${compactMoney(career.cash)}. Newest " +
            "first — the last 60 money moves.",
        color = TextSecondary,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))
    if (career.moneyLedger.isEmpty()) {
        Text(
            text = "No money moves yet. Fight, sign sponsors, pay the " +
                "team — every dollar will show up here.",
            color = TextPrimary,
            fontSize = 14.sp
        )
        return
    }
    for (entry in career.moneyLedger.asReversed()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavySurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.label,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = (if (entry.amount >= 0) "+" else "-") +
                            compactMoney(kotlin.math.abs(entry.amount)),
                        color = if (entry.amount >= 0) {
                            Color(0xFF66BB6A)
                        } else {
                            Color(0xFFFF8A65)
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${monthName(entry.month)} ${entry.year}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Balance: ${compactMoney(entry.balanceAfter)}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * The Money Sense grade. Scored 0-100 from real money state:
 * cash runway against monthly bills, monthly balance, sponsor income,
 * team costs, gym, markets (holdings value vs what was invested),
 * loans, businesses and savings. The feedback lines name the exact
 * problem and the fix, so a bad grade teaches.
 */
private data class MoneyGrade(
    val letter: String,
    val label: String,
    val reason: String,
    val color: Color,
    val feedback: List<String>
)

private fun moneyGrade(
    career: CareerState,
    buzz: BuzzTier,
    monthlyIncome: Long,
    monthlyOut: Long
): MoneyGrade {
    val monthlyNet = monthlyIncome - monthlyOut
    val runwayMonths = if (monthlyOut > 0) career.cash / monthlyOut else 99L
    var score = 50
    score += when {
        runwayMonths >= 12 -> 20
        runwayMonths >= 6 -> 12
        runwayMonths >= 3 -> 5
        runwayMonths >= 1 -> 0
        else -> -15
    }
    score += when {
        monthlyNet >= 500 -> 15
        monthlyNet >= 0 -> 8
        monthlyNet >= -300 -> 0
        else -> -15
    }
    if (career.sponsors.isNotEmpty()) score += 5
    if (career.gymLevel != GymLevel.NONE) score += 5
    if (monthlyIncome == 0L && monthlyOut > 500) score -= 10
    // Markets: the grade reacts to investments, so bad ones show up.
    val holdingsValue = MARKET_ASSETS.sumOf { asset ->
        marketPrice(asset, career.marketReturns) *
            (career.marketHoldings[asset.id] ?: 0)
    }
    if (career.marketInvested > 0) {
        score += when {
            holdingsValue >= career.marketInvested * 12 / 10 -> 5
            holdingsValue >= career.marketInvested * 8 / 10 -> 0
            else -> -10
        }
    }
    // Loans drag the grade; savings lift it; businesses lift it.
    if (career.loan > 0) {
        score -= if (career.loan > maxLoan(career.rank) * 8 / 10) 10 else 5
    }
    if (career.savings >= 1000) score += 5
    if (career.businesses.isNotEmpty()) score += 5
    score = score.coerceIn(0, 100)

    val (letter, label, color) = when {
        score >= 90 -> Triple("A+", "Excellent", Color(0xFF66BB6A))
        score >= 80 -> Triple("A", "Excellent", Color(0xFF66BB6A))
        score >= 70 -> Triple("B", "Solid", Color(0xFF66BB6A))
        score >= 55 -> Triple("C", "Getting by", Gold)
        score >= 40 -> Triple("D", "Slipping", Color(0xFFFF8A3D))
        else -> Triple("F", "In trouble", Color(0xFFFF5252))
    }
    val reason = "Cash covers $runwayMonths month" +
        (if (runwayMonths == 1L) "" else "s") +
        " of bills · sponsors pay ${compactMoney(monthlyIncome)}/mo"
    val feedback = mutableListOf<String>()
    if (runwayMonths < 2) {
        feedback += "Cash covers less than 2 months of bills — one bad " +
            "month and you are broke. Bank fight purses instead of " +
            "spending them."
    }
    if (monthlyNet < 0) {
        feedback += "You spend ${compactMoney(-monthlyNet)}/month more " +
            "than you bring in — sign sponsors, or trim the team."
    }
    if (career.sponsors.isEmpty() && career.fighter.record.wins > 0) {
        feedback += "No sponsors yet — grow your following to attract brands."
    }
    if (career.gymLevel == GymLevel.NONE && career.cash > 5000) {
        feedback += "You have cash sitting idle — a gym is an asset " +
            "that improves every training camp."
    }
    if (career.marketInvested > 0 &&
        holdingsValue < career.marketInvested * 8 / 10
    ) {
        feedback += "Your investments are down more than 20% — the " +
            "grade sees it. Sell, or hold and wait for the market " +
            "to turn."
    }
    if (career.loan > 0) {
        feedback += "You owe the bank ${compactMoney(career.loan)} at 2% " +
            "a month — repay it before the interest eats the purse."
    }
    if (feedback.isEmpty()) {
        feedback += "Your money is working — keep it that way."
    }
    return MoneyGrade(letter, label, reason, color, feedback)
}

private fun monthName(month: Int): String = when (month) {
    1 -> "January"
    2 -> "February"
    3 -> "March"
    4 -> "April"
    5 -> "May"
    6 -> "June"
    7 -> "July"
    8 -> "August"
    9 -> "September"
    10 -> "October"
    11 -> "November"
    else -> "December"
}
