package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

private val ORG_FILTERS = listOf(
    "All", "RING", "WBC", "WBA", "IBF", "WBO", "NABF",
    "European", "Cwealth", "British", "ABU", "OPBF", "PABA"
)

private val LINEAGE_ORGS = listOf(
    "WBC", "WBA", "IBF", "WBO", "NABF",
    "European", "Cwealth", "British", "ABU", "OPBF", "PABA"
)

private enum class RankingsTab(val label: String) {
    RANKINGS("Rankings"),
    RETIRED("Retired"),
    HOF("HOF"),
    RECORDS("Records"),
    LINEAGE("Lineage")
}

/** Rank ranges that exist for a roster of [total] fighters. */
private fun rankRanges(total: Int): List<Pair<String, IntRange>> {
    val ranges = mutableListOf<Pair<String, IntRange>>()
    if (total >= 1) ranges += "1-100" to 1..100
    if (total > 100) ranges += "101-200" to 101..200
    if (total > 200) ranges += "201-300" to 201..300
    if (total > 300) ranges += "301+" to 301..Int.MAX_VALUE
    return ranges
}

@Composable
private fun ChipRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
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
                label = { Text(text = option) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Gold,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.Black,
                    containerColor = NavySurface,
                    labelColor = TextPrimary
                )
            )
        }
    }
}

@Composable
private fun FighterRow(rank: Int, fighter: RosterFighter) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                    append("#$rank  ${fighter.name}")
                    if (fighter.nickname.isNotBlank()) {
                        append(" \"${fighter.nickname}\"")
                    }
                }
                append("  •  ${flagEmoji(fighter.countryCode)} ${fighter.country}")
                append("  •  ${fighter.wins}-${fighter.losses}-${fighter.draws} (${fighter.kos} KOs)")
                append("  •  Rating ${fighter.rating}")
            },
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(12.dp)
        )
    }
}

/**
 * World rankings: the full living division with org filters and rank
 * ranges, plus Retired, Hall of Fame, Records and Lineage tabs.
 */
@Composable
fun RankingsScreen(
    world: WorldState,
    playerName: String,
    playerRank: Int,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(RankingsTab.RANKINGS) }
    var selectedOrg by remember { mutableStateOf("All") }
    var selectedRange by remember { mutableStateOf("1-100") }

    val ranked = world.fighters.withIndex().toList()
    val ranges = rankRanges(world.fighters.size)
    val range = ranges.firstOrNull { it.first == selectedRange } ?: ranges.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(text = "Back", color = Gold, fontSize = 14.sp)
        }

        Text(
            text = "RANKINGS",
            color = Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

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
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ChipRow(
                    options = ranges.map { it.first },
                    selected = range?.first ?: "",
                    onSelect = { selectedRange = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Pinned player card.
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavySurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold)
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
                    FighterRow(rank = index + 1, fighter = fighter)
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
                    FighterRow(rank = index + 1, fighter = fighter)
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
                    FighterRow(rank = index + 1, fighter = fighter)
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
                SectionTitle(text = "Most Wins")
                Spacer(modifier = Modifier.height(8.dp))
                val mostWins = ranked.sortedByDescending { (_, fighter) -> fighter.wins }.take(10)
                for ((index, fighter) in mostWins) {
                    FighterRow(rank = index + 1, fighter = fighter)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                SectionTitle(text = "Most Knockouts")
                Spacer(modifier = Modifier.height(8.dp))
                val mostKos = ranked.sortedByDescending { (_, fighter) -> fighter.kos }.take(10)
                for ((index, fighter) in mostKos) {
                    FighterRow(rank = index + 1, fighter = fighter)
                    Spacer(modifier = Modifier.height(8.dp))
                }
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

        Spacer(modifier = Modifier.height(16.dp))

        GoldButton(
            text = "Back",
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
