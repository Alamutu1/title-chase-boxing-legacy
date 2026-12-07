package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

private val ORG_FILTERS = listOf(
    "All", "RING", "WBC", "WBA", "IBF", "WBO", "NABF",
    "European", "Commonwealth", "British", "ABU", "OPBF", "PABA"
)

private val LINEAGE_ORGS = listOf(
    "WBC", "WBA", "IBF", "WBO", "NABF",
    "European", "Commonwealth", "British", "ABU", "OPBF", "PABA"
)

private enum class RankingsTab(val label: String) {
    RANKINGS("Rankings"),
    RETIRED("Retired"),
    HOF("HOF"),
    RECORDS("Records"),
    LINEAGE("Lineage")
}

/** Rank ranges for a 300-fighter roster. */
private fun rankRanges(total: Int): List<Pair<String, IntRange>> {
    val ranges = mutableListOf<Pair<String, IntRange>>()
    if (total >= 1) ranges += "1-100" to 1..100
    if (total > 100) ranges += "101-200" to 101..200
    if (total > 200) ranges += "201-300" to 201..300
    return ranges
}

private fun rangeLabelFor(rank: Int): String = when {
    rank <= 100 -> "1-100"
    rank <= 200 -> "101-200"
    else -> "201-300"
}

@Composable
private fun ChipRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    enabled: (String) -> Boolean = { true }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (option in options) {
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                enabled = enabled(option),
                label = { Text(text = option) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Gold,
                    selectedLabelColor = Color.Black,
                    containerColor = NavySurface,
                    labelColor = TextPrimary,
                    disabledContainerColor = NavySurface,
                    disabledLabelColor = TextSecondary
                )
            )
        }
    }
}

/** One fighter row: rank, flag, name, age/style, record, belt chips.
 * Tapping it opens the fighter's full profile. */
@Composable
private fun FighterRow(
    rank: Int,
    fighter: RosterFighter,
    year: Int,
    onOpenFighter: (String) -> Unit = {}
) {
    val age = year - fighter.birthYear
    val record = if (fighter.draws > 0) {
        "${fighter.wins}-${fighter.losses}-${fighter.draws} (${fighter.kos})"
    } else {
        "${fighter.wins}-${fighter.losses} (${fighter.kos})"
    }
    val holdsMajor = fighter.orgs.any { org ->
        BeltOrg.entries.firstOrNull { it.displayName == org }?.major == true
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenFighter(fighter.name) },
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$rank",
                    color = Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = flagEmoji(fighter.countryCode),
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildString {
                            if (fighter.nickname.isNotBlank()) {
                                append("\"${fighter.nickname}\" ")
                            }
                            append(fighter.name)
                            if (holdsMajor) append(" 👑")
                        },
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${age}y | ${fighter.style.displayName} | " +
                            "Rating ${fighter.rating}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = record,
                    color = Color(0xFF66BB6A),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily
                )
            }
            if (fighter.orgs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (org in fighter.orgs) {
                        Box(
                            modifier = Modifier
                                .background(Gold, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = org,
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One record category: a gold header and the top 5 rows.
 * Tapping a row opens that fighter's profile. v2.1: the player's
 * own row is highlighted with a gold border and a YOU tag. */
@Composable
private fun RecordsSection(
    title: String,
    rows: List<Pair<RosterFighter, String>>,
    playerName: String = "",
    onOpenFighter: (String) -> Unit = {}
) {
    if (rows.isEmpty()) return
    SectionTitle(text = title)
    Spacer(modifier = Modifier.height(8.dp))
    for ((place, pair) in rows.withIndex()) {
        val (fighter, value) = pair
        val isPlayer = playerName.isNotBlank() && fighter.name == playerName
        val medal = when (place) {
            0 -> "🥇"
            1 -> "🥈"
            2 -> "🥉"
            else -> "${place + 1}."
        }
        val record = if (fighter.draws > 0) {
            "${fighter.wins}-${fighter.losses}-${fighter.draws} (${fighter.kos})"
        } else {
            "${fighter.wins}-${fighter.losses} (${fighter.kos})"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isPlayer) {
                        Color(0x33FFD700)
                    } else {
                        Color.Transparent
                    },
                    RoundedCornerShape(8.dp)
                )
                .then(
                    if (isPlayer) {
                        Modifier.border(2.dp, Gold, RoundedCornerShape(8.dp))
                    } else {
                        Modifier
                    }
                )
                .clickable { onOpenFighter(fighter.name) }
                .padding(vertical = 4.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = medal,
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = flagEmoji(fighter.countryCode),
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = fighter.name,
                        color = if (place < 3 || isPlayer) {
                            Gold
                        } else {
                            TextPrimary
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isPlayer) {
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Box(
                            modifier = Modifier
                                .background(Gold, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "YOU",
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = record + if (fighter.retired) " (ret)" else "",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Text(
                text = value,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

/**
 * World rankings (own layout and wording): tabs (Rankings / Retired
 * / HOF / Records / Lineage), belt filters, rank ranges, and rich
 * fighter rows. Orgs with no holder are shown dimmed, never as a
 * dead filter. The Back button is fixed at the bottom, outside the
 * scroll area.
 */
@Composable
fun RankingsScreen(
    world: WorldState,
    playerName: String,
    playerRank: Int,
    /** v2.1: the player's fighter, so his own row can appear in
     * the Records tab (he is not part of the world roster). */
    playerFighter: Fighter? = null,
    onOpenFighter: (String) -> Unit = {},
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(RankingsTab.RANKINGS) }
    var selectedOrg by remember { mutableStateOf("All") }
    var selectedRange by remember { mutableStateOf(rangeLabelFor(playerRank)) }

    val ranked = world.fighters.withIndex().toList()
    val ranges = rankRanges(world.fighters.size)
    val range = ranges.firstOrNull { it.first == selectedRange } ?: ranges.firstOrNull()
    // Orgs that actually have a holder: the rest are shown dimmed.
    val orgsWithHolders = ranked
        .flatMap { (_, fighter) -> fighter.orgs }
        .toSet()

    ScreenScaffold(section = SectionId.RANKINGS, onBack = onBack) {
        SectionHeader(section = SectionId.RANKINGS, title = "Heavyweight Rankings")

        Spacer(modifier = Modifier.height(16.dp))

        ChipRow(
            options = RankingsTab.entries.map { it.label },
            selected = selectedTab.label,
            onSelect = { label ->
                selectedTab = RankingsTab.entries.first { it.label == label }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            RankingsTab.RANKINGS -> {
                ChipRow(
                    options = ORG_FILTERS,
                    selected = selectedOrg,
                    onSelect = {
                        selectedOrg = it
                        selectedRange = "1-100"
                    },
                    enabled = { option ->
                        option == "All" || option == "RING" ||
                            orgsWithHolders.contains(option)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ChipRow(
                    options = ranges.map { it.first },
                    selected = range?.first ?: "",
                    onSelect = { selectedRange = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Pinned player card — tap to open your own profile.
                Card(
                    onClick = { onOpenFighter(playerName) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
                    ),
                    border = BorderStroke(1.dp, Gold)
                ) {
                    Text(
                        text = "YOU — $playerName — Rank #$playerRank",
                        color = Gold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val filtered = ranked.filter { (index, fighter) ->
                    val rank = index + 1
                    val orgOk = when (selectedOrg) {
                        "All" -> true
                        "RING" -> rank <= 10
                        else -> fighter.orgs.contains(selectedOrg)
                    }
                    val rangeOk = range?.second?.contains(rank) ?: true
                    orgOk && rangeOk
                }
                for ((index, fighter) in filtered) {
                    FighterRow(rank = index + 1, fighter = fighter, year = world.year, onOpenFighter = onOpenFighter)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (filtered.isEmpty()) {
                    Text(
                        text = "No fighters in this range.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            RankingsTab.RETIRED -> {
                val retired = ranked.filter { (_, fighter) -> fighter.retired }
                for ((index, fighter) in retired) {
                    FighterRow(rank = index + 1, fighter = fighter, year = world.year, onOpenFighter = onOpenFighter)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (retired.isEmpty()) {
                    Text(
                        text = "No retired fighters yet.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            RankingsTab.HOF -> {
                SectionTitle(text = "Hall of Fame")
                Spacer(modifier = Modifier.height(8.dp))
                val hallOfFame = ranked.filter { (_, fighter) -> fighter.hallOfFame }
                for ((index, fighter) in hallOfFame) {
                    FighterRow(rank = index + 1, fighter = fighter, year = world.year, onOpenFighter = onOpenFighter)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (hallOfFame.isEmpty()) {
                    Text(
                        text = "No Hall of Fame members yet.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            RankingsTab.RECORDS -> {
                // Every category is computed live from the roster.
                // Categories the original has but our data cannot
                // support (longest reigns, title-fight counts, fastest
                // stoppage, career earnings) stay hidden, never faked.
                // v2.1: the player joins the pool as his own row, so
                // a #1 of his is visible and highlighted with YOU.
                val playerRoster = playerFighter?.let { pf ->
                    RosterFighter(
                        name = pf.name,
                        nickname = pf.nickname,
                        country = pf.country,
                        countryCode = pf.countryCode,
                        birthYear = world.year - pf.age,
                        peakStart = world.year - pf.age + 20,
                        peakEnd = world.year - pf.age + 35,
                        style = pf.style,
                        stance = pf.stance,
                        recordKnown = false,
                        orgs = emptyList(),
                        rating = 50,
                        wins = pf.record.wins,
                        losses = pf.record.losses,
                        draws = pf.record.draws,
                        kos = pf.record.kos,
                        retired = false,
                        hallOfFame = false
                    )
                }
                val recordPool = world.fighters + listOfNotNull(playerRoster)
                RecordsSection(
                    title = "🥊 Most Career Wins",
                    rows = recordPool.sortedByDescending { it.wins }
                        .take(5)
                        .map { it to "${it.wins} wins" },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
                RecordsSection(
                    title = "💥 Most Career Knockouts",
                    rows = recordPool.sortedByDescending { it.kos }
                        .take(5)
                        .map { it to "${it.kos} KOs" },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
                RecordsSection(
                    title = "🎯 Highest KO Percentage (min 10W)",
                    rows = recordPool.filter { it.wins >= 10 }
                        .sortedByDescending { f ->
                            f.kos.toDouble() / f.wins
                        }
                        .take(5)
                        .map { f ->
                            val pct = (f.kos * 100 / f.wins)
                            f to "$pct%"
                        },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
                RecordsSection(
                    title = "📋 Most Career Fights",
                    rows = recordPool.sortedByDescending { f ->
                        f.wins + f.losses + f.draws
                    }
                        .take(5)
                        .map { f ->
                            f to "${f.wins + f.losses + f.draws} fights"
                        },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
                RecordsSection(
                    title = "📈 Best Win Percentage (min 15F)",
                    rows = recordPool.filter { f ->
                        f.wins + f.losses + f.draws >= 15
                    }
                        .sortedByDescending { f ->
                            f.wins.toDouble() /
                                (f.wins + f.losses + f.draws)
                        }
                        .take(5)
                        .map { f ->
                            val total = f.wins + f.losses + f.draws
                            val pct = f.wins * 100 / total
                            f to "$pct% (${f.wins}-$total)"
                        },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
                RecordsSection(
                    title = "🏆 Retired with Fewest Defeats (min 30F, 25W)",
                    rows = recordPool.filter { f ->
                        f.retired &&
                            f.wins + f.losses + f.draws >= 30 &&
                            f.wins >= 25
                    }
                        .sortedBy { f -> f.losses }
                        .take(5)
                        .map { f -> f to "${f.wins}-${f.losses}" },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
                RecordsSection(
                    title = "👴 Oldest Active Boxer",
                    rows = recordPool.filter { f -> !f.retired }
                        .sortedByDescending { f -> world.year - f.birthYear }
                        .take(5)
                        .map { f ->
                            f to "Age ${world.year - f.birthYear}"
                        },
                    playerName = playerName,
                    onOpenFighter = onOpenFighter
                )
            }

            RankingsTab.LINEAGE -> {
                SectionTitle(text = "Current Belt Holders")
                Spacer(modifier = Modifier.height(8.dp))
                for (org in LINEAGE_ORGS) {
                    val holder = ranked
                        .filter { (_, fighter) -> fighter.orgs.contains(org) }
                        .maxByOrNull { (_, fighter) -> fighter.rating }
                    if (holder != null) {
                        val (index, fighter) = holder
                        Card(
                            onClick = { onOpenFighter(fighter.name) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NavySurface)
                        ) {
                            Text(
                                text = "$org: ${fighter.name} (#${index + 1})",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
