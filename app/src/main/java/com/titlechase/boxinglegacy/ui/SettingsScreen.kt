package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.state.CommentarySpeed
import com.titlechase.boxinglegacy.state.FontSizeOption
import com.titlechase.boxinglegacy.state.GameSettings
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurface
import com.titlechase.boxinglegacy.ui.theme.ScreenScaffold
import com.titlechase.boxinglegacy.ui.theme.SectionCard
import com.titlechase.boxinglegacy.ui.theme.SectionHeader
import com.titlechase.boxinglegacy.ui.theme.SectionId
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Settings (own layout and wording): commentary speed, font size,
 * music on/off and volume, and career save management. Every
 * control is real: speed drives the fight commentary, font size
 * rescales the game's text, volume drives the theme music, and
 * export/import move a real save file. The Back button is fixed at
 * the bottom.
 */
@Composable
fun SettingsScreen(
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    musicVolumePct: Int,
    onVolumeChange: (Int) -> Unit,
    commentarySpeed: CommentarySpeed,
    onSpeedChange: (CommentarySpeed) -> Unit,
    fontSize: FontSizeOption,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onNewFighter: () -> Unit,
    onExportSave: () -> Unit,
    onImportSave: () -> Unit,
    saveNotice: String?,
    onReplayTutorial: () -> Unit = {},
    /** Start a fresh career from scratch. Wired by the game-logic
     * workstream in MainActivity, mirroring what the dashboard's
     * old "Start a new career" link did (abandon the current career
     * and go back to the dashboard). Behind a warning dialog. */
    onNewCareer: () -> Unit = {},
    onBack: () -> Unit
) {
    // Sound volume lives in GameSettings, like the music volume, and
    // this screen reads it directly — no new parameter, so the screen
    // keeps the signature its caller already uses. Haptics reads the
    // same way.
    val context = LocalContext.current
    var soundVolumePct by remember {
        mutableStateOf(GameSettings.soundVolumePct(context))
    }
    var hapticsEnabled by remember {
        mutableStateOf(GameSettings.isHapticsEnabled(context))
    }
    // New career sits behind a warning: ending the current career
    // is not undoable from here.
    var showNewCareerConfirm by remember { mutableStateOf(false) }
    ScreenScaffold(section = SectionId.DASHBOARD, onBack = onBack) {
        SectionHeader(section = SectionId.DASHBOARD, title = "Settings")

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "⚡ Commentary Speed",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Six speeds in two rows of three.
            for (row in CommentarySpeed.entries.chunked(3)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (speed in row) {
                        SettingsOptionButton(
                            label = speed.label,
                            selected = speed == commentarySpeed,
                            onClick = { onSpeedChange(speed) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "📝 Font Size",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            for (row in FontSizeOption.entries.chunked(3)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (option in row) {
                        SettingsOptionButton(
                            label = option.label,
                            selected = option == fontSize,
                            onClick = { onFontSizeChange(option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size < 3) {
                        for (i in 0 until (3 - row.size)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "🔊 Music",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Theme music",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Button(
                    onClick = onToggleMusic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (musicEnabled) {
                            Color(0xFF2ECC71)
                        } else {
                            NavySurface
                        },
                        contentColor = if (musicEnabled) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (musicEnabled) "On" else "Off",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🔇", fontSize = 16.sp)
                Slider(
                    value = musicVolumePct / 100f,
                    onValueChange = { onVolumeChange((it * 100).toInt()) },
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Gold,
                        activeTrackColor = Color(0xFF2ECC71),
                        inactiveTrackColor = NavySurface
                    )
                )
                Text(text = "🔊", fontSize = 16.sp)
                Text(
                    text = "$musicVolumePct%",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = "Controls the theme music volume.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "🔔 Sound Effects",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🔇", fontSize = 16.sp)
                Slider(
                    value = soundVolumePct / 100f,
                    onValueChange = {
                        soundVolumePct = (it * 100).toInt()
                        GameSettings.setSoundVolumePct(context, soundVolumePct)
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Gold,
                        activeTrackColor = Color(0xFF2ECC71),
                        inactiveTrackColor = NavySurface
                    )
                )
                Text(text = "🔊", fontSize = 16.sp)
                Text(
                    text = "$soundVolumePct%",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = "Controls the ring bell and crowd noise volume. " +
                    "Separate from music — the bell still rings with " +
                    "music off.",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vibration (haptics)",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Button(
                    onClick = {
                        hapticsEnabled = !hapticsEnabled
                        GameSettings.setHapticsEnabled(
                            context, hapticsEnabled
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hapticsEnabled) {
                            Color(0xFF2ECC71)
                        } else {
                            NavySurface
                        },
                        contentColor = if (hapticsEnabled) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (hapticsEnabled) "On" else "Off",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your phone buzzes when a big punch lands, on " +
                    "a knockdown, on a knockout, and at the bell. " +
                    "Off means silence — and it stays off if your " +
                    "phone has vibration off.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "📖 Tutorial",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onReplayTutorial,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurface,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "📖  REPLAY THE TUTORIAL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The six-card guide from your first launch — " +
                    "dashboard, arranging a fight, training, fighting, " +
                    "climbing, and money.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(section = SectionId.DASHBOARD) {
            Text(
                text = "🥊 Career",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onNewFighter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7C4DFF),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "➕  START A NEW FIGHTER",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showNewCareerConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5252),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "🔄  START A NEW CAREER",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onExportSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurface,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "💾  SHARE MY SAVE FILE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onImportSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavySurface,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "📥  LOAD A SAVE FILE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Title Chase v0.7.0 (build 7)",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "A new fighter starts fresh while your current " +
                    "one stays saved. Pick it back up any time from " +
                    "Load Game. A save file you load shows up as " +
                    "Continue on the title screen.",
                color = TextSecondary,
                fontSize = 13.sp
            )
            if (saveNotice != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = saveNotice,
                    color = Color(0xFF66BB6A),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showNewCareerConfirm) {
            AlertDialog(
                onDismissRequest = { showNewCareerConfirm = false },
                title = {
                    Text(
                        text = "Start a new career?",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Your current career ends and a new one " +
                            "begins from scratch. This cannot be undone.",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showNewCareerConfirm = false
                            onNewCareer()
                        }
                    ) {
                        Text(
                            text = "Start new career",
                            color = Color(0xFFFF5252),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showNewCareerConfirm = false }
                    ) {
                        Text(
                            text = "Keep my career",
                            color = Gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}

/** One option in a Settings option row: green when selected. */
@Composable
private fun SettingsOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                Color(0xFF2ECC71)
            } else {
                NavySurface
            },
            contentColor = if (selected) {
                Color.Black
            } else {
                TextPrimary
            }
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
