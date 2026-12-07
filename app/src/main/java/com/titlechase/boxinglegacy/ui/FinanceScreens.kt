package com.titlechase.boxinglegacy.ui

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.BuzzTier
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.Sponsor
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.Trainer
import com.titlechase.boxinglegacy.model.TrainerTier

/**
 * Milestone 4: the finance screen. Net worth, monthly money in and out,
 * the trainer (hire and fire), the corner team (cutman and doctor), the
 * gym, and sponsors gated on followers and scaled by fan buzz.
 */
@Composable
fun FinanceScreen(
    career: CareerState,
    buzz: BuzzTier,
    hireableTrainers: List<Trainer>,
    availableSponsors: List<Sponsor>,
    onHireTrainer: (Trainer) -> Boolean,
    onFireTrainer: () -> Unit,
    onHireCutman: (StaffLevel) -> Unit,
    onHireDoctor: (StaffLevel) -> Unit,
    onBuyGym: (GymLevel) -> Boolean,
    onSignSponsor: (Sponsor) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Finance",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(text = "Cash: $${career.cash}", fontSize = 18.sp)
        Text(text = "Net worth: $${career.netWorth}", fontSize = 18.sp)
        Text(
            text = "Fan buzz: ${buzz.displayName} — sponsors pay " +
                "x${buzz.sponsorMult} at this level.",
            fontSize = 14.sp
        )

        Text(text = "Monthly money", fontWeight = FontWeight.Bold)
        Text(text = "Living expenses: -$200", fontSize = 14.sp)
        val trainer = career.trainer
        if (trainer != null) {
            Text(
                text = "Trainer ${trainer.name}: -$${trainer.monthlyFee}",
                fontSize = 14.sp
            )
        }
        if (career.cutmanLevel != StaffLevel.NONE) {
            Text(
                text = "Cutman (${career.cutmanLevel.displayName}): " +
                    "-$${career.cutmanLevel.monthlyFee}",
                fontSize = 14.sp
            )
        }
        if (career.doctorLevel != StaffLevel.NONE) {
            Text(
                text = "Doctor (${career.doctorLevel.displayName}): " +
                    "-$${career.doctorLevel.monthlyFee}",
                fontSize = 14.sp
            )
        }
        for (sponsor in career.sponsors) {
            Text(
                text = "${sponsor.name}: +$" +
                    (sponsor.monthlyPay * buzz.sponsorMult).toLong(),
                fontSize = 14.sp
            )
        }

        Text(text = "Trainer", fontWeight = FontWeight.Bold)
        if (trainer != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${trainer.name} — ${trainer.tier.displayName}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${trainer.specialty.displayName} specialist · " +
                            "${trainer.personality.displayName}",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Fee $${trainer.monthlyFee}/month · " +
                            "${trainer.purseCutPct}% of purses · " +
                            "Camp bonus +${trainer.tier.campBonus}",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "\"${trainer.quote}\"",
                        fontSize = 13.sp
                    )
                    if (trainer.tier == TrainerTier.LEGENDARY) {
                        Text(
                            text = "Special: camps with a Legendary trainer " +
                                "never cause injuries.",
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onFireTrainer) {
                        Text(text = "Fire trainer")
                    }
                }
            }
        } else {
            Text(
                text = "You have no trainer. Hire one below.",
                fontSize = 14.sp
            )
        }
        for (candidate in hireableTrainers) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${candidate.name} — " +
                            candidate.tier.displayName,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${candidate.specialty.displayName} · " +
                            "${candidate.personality.displayName} · " +
                            "Age ${candidate.age}",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Fee $${candidate.monthlyFee}/month · " +
                            "${candidate.purseCutPct}% of purses · " +
                            "Camp bonus +${candidate.tier.campBonus}",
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
                            } else {
                                "Hire"
                            }
                        )
                    }
                }
            }
        }

        Text(text = "Corner team", fontWeight = FontWeight.Bold)
        Text(
            text = "A good cutman stops cuts ending fights. A good doctor " +
                "speeds injury recovery and advises between rounds.",
            fontSize = 14.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Cutman: ${career.cutmanLevel.displayName}")
                for (level in StaffLevel.entries) {
                    if (level == StaffLevel.NONE) continue
                    OutlinedButton(
                        onClick = { onHireCutman(level) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "${level.displayName} ($${level.monthlyFee})")
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Doctor: ${career.doctorLevel.displayName}")
                for (level in StaffLevel.entries) {
                    if (level == StaffLevel.NONE) continue
                    OutlinedButton(
                        onClick = { onHireDoctor(level) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "${level.displayName} ($${level.monthlyFee})")
                    }
                }
            }
        }

        Text(text = "Gym", fontWeight = FontWeight.Bold)
        Text(
            text = "Current: ${career.gymLevel.displayName} — " +
                career.gymLevel.description,
            fontSize = 14.sp
        )
        for (level in GymLevel.entries) {
            if (level == GymLevel.NONE) continue
            if (level.ordinal <= career.gymLevel.ordinal) continue
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = level.displayName, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${level.description} Camp bonus " +
                            "+${level.campBonus} to every focus.",
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = { onBuyGym(level) },
                        enabled = career.cash >= level.cost
                    ) {
                        Text(text = "Buy — $${level.cost}")
                    }
                }
            }
        }

        Text(text = "Sponsors", fontWeight = FontWeight.Bold)
        if (career.sponsors.isEmpty() && availableSponsors.isEmpty()) {
            Text(
                text = "No sponsors yet. Win fights and grow your following " +
                    "to attract brands.",
                fontSize = 14.sp
            )
        }
        for (sponsor in availableSponsors) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = sponsor.name, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${sponsor.category} · " +
                            "$${sponsor.monthlyPay}/month at base buzz · " +
                            "Needs ${sponsor.minFollowers} followers",
                        fontSize = 13.sp
                    )
                    Button(onClick = { onSignSponsor(sponsor) }) {
                        Text(text = "Sign deal")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }
}
