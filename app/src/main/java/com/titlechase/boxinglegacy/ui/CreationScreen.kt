package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.data.COUNTRIES
import com.titlechase.boxinglegacy.data.flagEmoji
import com.titlechase.boxinglegacy.data.heightCmRange
import com.titlechase.boxinglegacy.data.rollAttributes
import com.titlechase.boxinglegacy.data.startingWeightLbs
import com.titlechase.boxinglegacy.data.talentLabel
import com.titlechase.boxinglegacy.model.Ability
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.Stance
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.Trait
import com.titlechase.boxinglegacy.model.WeightDivision
import com.titlechase.boxinglegacy.ui.theme.AttributeBar
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.SectionTitle
import com.titlechase.boxinglegacy.ui.theme.SelectableCard
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

@Composable
fun CreationScreen(
    onCareerCreated: (Fighter, Difficulty) -> Unit,
    onQuickStartCreated: (Fighter, Difficulty) -> Unit = onCareerCreated
) {
    var name by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var selectedCountry by remember {
        mutableStateOf(
            COUNTRIES.firstOrNull { it.second == "US" }
                ?: COUNTRIES.first()
        )
    }
    var age by remember { mutableIntStateOf(20) }
    var division by remember {
        mutableStateOf(
            WeightDivision.entries.firstOrNull { it == WeightDivision.HEAVYWEIGHT }
                ?: WeightDivision.entries.first()
        )
    }
    var style by remember {
        mutableStateOf(
            Style.entries.firstOrNull { it == Style.BOXER_PUNCHER }
                ?: Style.entries.first()
        )
    }
    var stance by remember { mutableStateOf(Stance.ORTHODOX) }
    var ability by remember {
        mutableStateOf(
            Ability.entries.firstOrNull { it == Ability.PROMISING }
                ?: Ability.entries.first()
        )
    }
    var origin by remember {
        mutableStateOf(
            Origin.entries.firstOrNull { it == Origin.STREET_KID }
                ?: Origin.entries.first()
        )
    }
    var selectedTraits by remember { mutableStateOf(emptyList<Trait>()) }
    var difficulty by remember { mutableStateOf(Difficulty.NORMAL) }

    val attributes = remember(ability, origin) { rollAttributes(ability, origin) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Gold,
        unfocusedBorderColor = NavySurfaceLight,
        focusedLabelColor = Gold,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = Gold
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SectionId.CREATION.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(SectionId.CREATION, "Create Your Boxer")

        // QUICK START: one tap, a ready-made balanced boxer, straight
        // to the first fight. The full form below stays for players
        // who want to build their own man from scratch.
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = NavySurface
            ),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Gold)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "⚡ Short on time?",
                    color = Gold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Jump in with Marcus Hale, a balanced young " +
                        "heavyweight with a big heart and fast hands, " +
                        "ready to fight tonight.",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                GoldButton(
                    text = "QUICK START",
                    onClick = {
                        onQuickStartCreated(
                            quickStartFighter(),
                            Difficulty.NORMAL
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // (1) Name and nickname
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Boxer name") },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("Nickname (optional)") },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        // (2) Country
        SectionTitle("Country")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(COUNTRIES) { country ->
                FilterChip(
                    selected = country == selectedCountry,
                    onClick = { selectedCountry = country },
                    label = { Text("${flagEmoji(country.second)} ${country.first}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = androidx.compose.ui.graphics.Color.Black,
                        containerColor = NavySurface,
                        labelColor = TextPrimary
                    )
                )
            }
        }

        // (3) Age
        SectionTitle("Age")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { if (age > 18) age-- },
                enabled = age > 18,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurface,
                    contentColor = TextPrimary
                )
            ) {
                Text(text = "−", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "$age years old",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { if (age < 32) age++ },
                enabled = age < 32,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurface,
                    contentColor = TextPrimary
                )
            ) {
                Text(text = "+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // (4) Weight division
        SectionTitle("Weight Division")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in WeightDivision.entries) {
                SelectableCard(
                    title = entry.displayName,
                    description = "Up to ${entry.limitLbs} lbs",
                    selected = entry == division,
                    onClick = { division = entry }
                )
            }
        }

        // (5) Style
        SectionTitle("Fighting Style")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in Style.entries) {
                SelectableCard(
                    title = entry.displayName,
                    description = entry.description,
                    selected = entry == style,
                    onClick = { style = entry }
                )
            }
        }

        // (6) Stance
        SectionTitle("Stance")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in Stance.entries) {
                SelectableCard(
                    title = entry.displayName,
                    description = if (entry == Stance.ORTHODOX) {
                        "Left hand leads, right hand is the power hand."
                    } else {
                        "Right hand leads, left hand is the power hand."
                    },
                    selected = entry == stance,
                    onClick = { stance = entry },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // (7) Ability
        SectionTitle("Ability")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in Ability.entries) {
                SelectableCard(
                    title = entry.displayName,
                    description = entry.description,
                    selected = entry == ability,
                    onClick = { ability = entry }
                )
            }
        }

        // (8) Origin story
        SectionTitle("Origin Story")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in Origin.entries) {
                val bonusText = entry.bonuses.entries.joinToString(", ") { (key, value) ->
                    "${if (value >= 0) "+" else ""}$value ${key.displayName}"
                }
                SelectableCard(
                    title = entry.displayName,
                    description = "${entry.description}\n$bonusText",
                    selected = entry == origin,
                    onClick = { origin = entry }
                )
            }
        }

        // (9) Traits — pick up to 2
        SectionTitle("Traits (pick up to 2)")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in Trait.entries) {
                SelectableCard(
                    title = entry.displayName,
                    description = entry.description,
                    selected = entry in selectedTraits,
                    onClick = {
                        selectedTraits = when {
                            entry in selectedTraits -> selectedTraits - entry
                            selectedTraits.size < 2 -> selectedTraits + entry
                            else -> selectedTraits
                        }
                    }
                )
            }
        }

        // (10) Difficulty
        SectionTitle("Difficulty")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in Difficulty.entries) {
                SelectableCard(
                    title = entry.displayName,
                    description = "Starting cash: $${entry.startingCash}",
                    selected = entry == difficulty,
                    onClick = { difficulty = entry },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // (11) Live attribute preview
        SectionTitle("Your Attributes")
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (key in AttributeKey.entries) {
                AttributeBar(
                    label = key.displayName,
                    value = attributes.value(key)
                )
            }
        }

        // (12) Start career
        Spacer(modifier = Modifier.height(8.dp))
        GoldButton(
            text = "START CAREER",
            onClick = {
                val fighter = Fighter(
                    name = name.trim(),
                    nickname = nickname.trim(),
                    country = selectedCountry.first,
                    countryCode = selectedCountry.second,
                    age = age,
                    division = division,
                    style = style,
                    stance = stance,
                    origin = origin,
                    traits = selectedTraits.toList(),
                    attributes = attributes,
                    heightCm = heightCmRange(division).random(),
                    weightLbs = startingWeightLbs(division),
                    hometown = selectedCountry.first,
                    talentLabel = talentLabel(ability),
                    record = Record()
                )
                onCareerCreated(fighter, difficulty)
            },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * The Quick Start boxer: a ready-made, balanced heavyweight at
 * Normal difficulty, so one tap puts a new player straight into
 * the chase. Mid-range numbers across the board — no freak
 * strength, no glaring hole — with a big heart and fast hands.
 * Built here, then created through the same onCareerCreated path
 * as a hand-built fighter, so nothing about the career differs.
 */
private fun quickStartFighter(): Fighter = Fighter(
    name = "Marcus Hale",
    nickname = "The Hammer",
    country = "USA",
    countryCode = "US",
    age = 20,
    division = WeightDivision.HEAVYWEIGHT,
    style = Style.BOXER_PUNCHER,
    stance = Stance.ORTHODOX,
    origin = Origin.STREET_KID,
    traits = listOf(Trait.BIG_HEART, Trait.FAST_HANDS),
    attributes = Attributes(
        power = 58,
        killerInstinct = 55,
        speed = 57,
        accuracy = 56,
        counterpunching = 54,
        stamina = 60,
        defence = 56,
        chin = 58,
        durability = 57,
        recovery = 55,
        heart = 60,
        clinch = 54
    ),
    heightCm = 190,
    weightLbs = 225,
    hometown = "USA",
    talentLabel = "Promising Prospect",
    record = Record()
)
