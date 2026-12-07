package com.titlechase.boxinglegacy.data

import com.titlechase.boxinglegacy.model.Ability
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.WeightDivision
import kotlin.random.Random

val COUNTRIES: List<Pair<String, String>> = listOf(
    "USA" to "US",
    "United Kingdom" to "GB",
    "Mexico" to "MX",
    "Canada" to "CA",
    "Nigeria" to "NG",
    "Ghana" to "GH",
    "Germany" to "DE",
    "France" to "FR",
    "Italy" to "IT",
    "Spain" to "ES",
    "Brazil" to "BR",
    "Argentina" to "AR",
    "Cuba" to "CU",
    "Puerto Rico" to "PR",
    "Philippines" to "PH",
    "Japan" to "JP",
    "Russia" to "RU",
    "Ukraine" to "UA",
    "Poland" to "PL",
    "Ireland" to "IE",
    "Australia" to "AU",
    "South Africa" to "ZA",
    "Jamaica" to "JM",
    "Panama" to "PA",
    "Venezuela" to "VE",
    "Colombia" to "CO",
    "Sweden" to "SE",
    "Denmark" to "DK",
    "Netherlands" to "NL",
    "Belgium" to "BE",
    "Hungary" to "HU",
    "Croatia" to "HR",
    "Kazakhstan" to "KZ",
    "Uzbekistan" to "UZ",
    "Egypt" to "EG",
    "Morocco" to "MA",
    "Kenya" to "KE",
    "Cameroon" to "CM",
    "DR Congo" to "CD",
    "Thailand" to "TH"
)

fun flagEmoji(countryCode: String): String {
    val code = countryCode.uppercase()
    if (code.length != 2 || !code.all { it in 'A'..'Z' }) return ""
    return code.map { letter ->
        String(Character.toChars(0x1F1E6 + (letter - 'A')))
    }.joinToString("")
}

fun rollAttributes(ability: Ability, origin: Origin): Attributes {
    fun roll(): Int = Random.nextInt(ability.baseMin, ability.baseMax + 1)
    val base = Attributes(
        power = roll(),
        killerInstinct = roll(),
        speed = roll(),
        accuracy = roll(),
        counterpunching = roll(),
        stamina = roll(),
        defence = roll(),
        chin = roll(),
        durability = roll(),
        recovery = roll(),
        heart = roll(),
        clinch = roll()
    )
    return base.plus(origin.bonuses)
}

fun talentLabel(ability: Ability): String = when (ability) {
    Ability.RAW_BEGINNER -> "Raw Beginner"
    Ability.PROMISING -> "Promising Prospect"
    Ability.GIFTED -> "Gifted Talent"
    Ability.GENERATIONAL -> "Generational Talent"
}

fun startingWeightLbs(division: WeightDivision): Int = when (division) {
    WeightDivision.HEAVYWEIGHT -> 225
    WeightDivision.CRUISERWEIGHT -> 195
    WeightDivision.LIGHT_HEAVYWEIGHT -> 172
    WeightDivision.MIDDLEWEIGHT -> 158
    WeightDivision.WELTERWEIGHT -> 145
    WeightDivision.LIGHTWEIGHT -> 133
    WeightDivision.FEATHERWEIGHT -> 124
    WeightDivision.BANTAMWEIGHT -> 116
}

fun heightCmRange(division: WeightDivision): IntRange = when (division) {
    WeightDivision.HEAVYWEIGHT -> 185..200
    WeightDivision.CRUISERWEIGHT -> 180..195
    WeightDivision.LIGHT_HEAVYWEIGHT -> 178..192
    WeightDivision.MIDDLEWEIGHT -> 175..188
    WeightDivision.WELTERWEIGHT -> 172..185
    WeightDivision.LIGHTWEIGHT -> 168..180
    WeightDivision.FEATHERWEIGHT -> 165..178
    WeightDivision.BANTAMWEIGHT -> 162..175
}
