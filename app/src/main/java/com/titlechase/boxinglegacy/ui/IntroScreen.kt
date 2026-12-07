package com.titlechase.boxinglegacy.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.R
import com.titlechase.boxinglegacy.state.GameSettings
import com.titlechase.boxinglegacy.state.SaveManager
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.GoldButton
import com.titlechase.boxinglegacy.ui.theme.NavyBackground
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.OswaldFamily
import com.titlechase.boxinglegacy.ui.theme.titleTextStyle
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * The splash screen: the first impression of the game, shown on
 * EVERY launch, new player or existing player.
 *
 * Full screen, deep navy with a gold trim frame and a soft glow
 * behind the centre. The championship belt with red gloves (the
 * launcher icon art) sits large above the name in huge gold Oswald
 * Bold. One hype line rotates each launch so it stays fresh.
 *
 * It STAYS on screen until the player taps — there is no timer and
 * no auto-advance, by the owner's correction. "TAP TO CONTINUE"
 * pulses gently at the bottom. The tap handler covers the whole
 * screen (never a small button), answers instantly, and the music
 * keeps playing straight through the tap.
 *
 * After the tap: first launch ever goes to the story intro, then
 * boxer creation; later launches go to the start choices, where
 * Continue and Load are offered whenever a save exists.
 */
val SPLASH_LINES = listOf(
    "Every legend starts with one fight.",
    "From the gym to the Hall of Fame.",
    "Chase the title. Become the legacy.",
    "Your name. Your gloves. Your legacy.",
    "One punch can change everything."
)

@Composable
fun SplashScreen(
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val hypeLine = remember {
        SPLASH_LINES[
            GameSettings.nextSplashLineIndex(context, SPLASH_LINES.size)
        ]
    }
    var done by remember { mutableStateOf(false) }
    val finish = {
        if (!done) {
            done = true
            onDone()
        }
    }
    val pulse by rememberInfiniteTransition(label = "tap-pulse")
        .animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tap-alpha"
        )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .clickable { finish() }
            .padding(12.dp)
            .border(2.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
    ) {
        // Music toggle, top right: obvious at a glance.
        Button(
            onClick = onToggleMusic,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavySurface,
                contentColor = Gold
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = if (musicEnabled) "🔊 Music On" else "🔇 Music Off",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            // Soft gold glow behind the belt art.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .background(
                            Gold.copy(alpha = 0.10f),
                            CircleShape
                        )
                )
                Image(
                    painter = painterResource(R.mipmap.ic_launcher_foreground),
                    contentDescription = "Championship belt",
                    modifier = Modifier.size(180.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "TITLE CHASE",
                style = titleTextStyle(44.sp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "BOXING LEGACY",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = hypeLine,
                color = TextPrimary,
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "TAP TO CONTINUE",
                color = Gold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(pulse)
            )
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/**
 * First launch ever, after the splash: the fuller story intro — a
 * few short lines about the journey from unknown to champion — then
 * TAP TO START takes the player to boxer creation. Shown once only.
 */
@Composable
fun StoryIntroScreen(
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onStart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(24.dp)
    ) {
        Button(
            onClick = onToggleMusic,
            modifier = Modifier.align(Alignment.TopEnd),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavySurface,
                contentColor = Gold
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = if (musicEnabled) "🔊 Music On" else "🔇 Music Off",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Image(
                painter = painterResource(R.mipmap.ic_launcher_foreground),
                contentDescription = "Championship belt",
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "TITLE CHASE",
                style = titleTextStyle(36.sp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "BOXING LEGACY",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "A young fighter with nothing but fast hands " +
                    "and a big dream walks into a small gym.",
                color = TextPrimary,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No money. No name. Just the belts — and the " +
                    "long road to them.",
                color = TextPrimary,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Win fights. Earn the belts. Chase the title " +
                    "until the whole world knows your name.",
                color = TextPrimary,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "This is where the chase begins.",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(36.dp))
            GoldButton(
                text = "TAP TO START",
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
        }
    }
}

/**
 * Later launches, after the splash: the start choices. When any
 * save exists, Continue (the most recently played career) and Load
 * are offered: creating a new career is never the only option.
 * The player is never trapped here — every path leads onwards.
 */
@Composable
fun StartChoicesScreen(
    saves: List<SaveManager.SaveInfo>,
    autosave: SaveManager.SaveInfo?,
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onContinue: (Int) -> Unit,
    onLoadList: () -> Unit,
    onNewCareer: () -> Unit
) {
    val latest = remember(saves, autosave) {
        (saves + listOfNotNull(autosave)).maxByOrNull { it.savedAt }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(24.dp)
    ) {
        Button(
            onClick = onToggleMusic,
            modifier = Modifier.align(Alignment.TopEnd),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavySurface,
                contentColor = Gold
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = if (musicEnabled) "🔊 Music On" else "🔇 Music Off",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Image(
                painter = painterResource(R.mipmap.ic_launcher_foreground),
                contentDescription = "Championship belt",
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "TITLE CHASE",
                style = titleTextStyle(36.sp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "BOXING LEGACY",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Every legend starts with a single fight.",
                color = TextSecondary,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(36.dp))
            if (latest != null) {
                GoldButton(
                    text = "CONTINUE — ${latest.fighterName}",
                    onClick = { onContinue(latest.slot) },
                    modifier = Modifier.fillMaxWidth(0.85f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Rank #${latest.rank} · " +
                        "${monthName(latest.month)} ${latest.year}",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (saves.isNotEmpty() || autosave != null) {
                OutlinedButton(
                    onClick = onLoadList,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Gold
                    )
                ) {
                    Text(
                        text = "LOAD GAME",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            Button(
                onClick = onNewCareer,
                modifier = Modifier.fillMaxWidth(0.85f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = TextSecondary
                )
            ) {
                Text(
                    text = "NEW CAREER",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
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
