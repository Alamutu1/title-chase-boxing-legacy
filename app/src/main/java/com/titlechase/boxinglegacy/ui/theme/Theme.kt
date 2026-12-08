package com.titlechase.boxinglegacy.ui.theme

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Oswald, resolved by NAME at launch, not by R.font: the font files
 * are binaries the connector cannot push, so they may not be in the
 * repo yet. Until they land, OswaldFamily stays the system sans and
 * the build still compiles; the moment they are uploaded, the next
 * launch picks the real Oswald up. MainActivity calls
 * initOswaldFamily() in onCreate, before any composition.
 */
var OswaldFamily: FontFamily = FontFamily.Default
    private set

fun initOswaldFamily(context: Context) {
    try {
        val res = context.resources
        val pkg = context.packageName
        val boldId = res.getIdentifier("oswald_bold", "font", pkg)
        if (boldId == 0) return
        val semiId = res.getIdentifier("oswald_semibold", "font", pkg)
        OswaldFamily = if (semiId != 0) {
            FontFamily(
                Font(semiId, FontWeight.SemiBold),
                Font(boldId, FontWeight.Bold)
            )
        } else {
            FontFamily(Font(boldId, FontWeight.Bold))
        }
    } catch (_: Exception) {
    }
}

val NavyBackground = Color(0xFF0A1B33)
val NavySurface = Color(0xFF12294D)
val NavySurfaceLight = Color(0xFF1B3A66)
val Gold = Color(0xFFF2C230)
val GoldDark = Color(0xFFC79A1B)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB8C4D6)

private val TitleChaseColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color.Black,
    secondary = GoldDark,
    onSecondary = Color.Black,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceLight,
    onSurfaceVariant = TextSecondary
)

/**
 * Fonts: Oswald for headings, buttons and big numbers; the Android
 * system sans (Roboto) for body text. Oswald is a condensed bold
 * sports-poster face (Google Fonts, open OFL licence) — our own free
 * font, not theirs. Only two weights are bundled, both subset to
 * Latin + punctuation, so the pair costs ~46 KB in the APK.
 * (Built per composition from the current OswaldFamily, so a font
 * resolved at launch is picked up; see initOswaldFamily above.)
 */
private fun titleChaseTypography(): Typography = run {
    val base = Typography()
    fun TextStyle.oswald(weight: FontWeight) =
        copy(fontFamily = OswaldFamily, fontWeight = weight)
    base.copy(
        displayLarge = base.displayLarge.oswald(FontWeight.Bold),
        displayMedium = base.displayMedium.oswald(FontWeight.Bold),
        displaySmall = base.displaySmall.oswald(FontWeight.Bold),
        headlineLarge = base.headlineLarge.oswald(FontWeight.Bold),
        headlineMedium = base.headlineMedium.oswald(FontWeight.Bold),
        headlineSmall = base.headlineSmall.oswald(FontWeight.Bold),
        titleLarge = base.titleLarge.oswald(FontWeight.Bold),
        titleMedium = base.titleMedium.oswald(FontWeight.SemiBold),
        titleSmall = base.titleSmall.oswald(FontWeight.SemiBold),
        labelLarge = base.labelLarge.oswald(FontWeight.Bold),
        labelMedium = base.labelMedium.oswald(FontWeight.SemiBold),
        labelSmall = base.labelSmall.oswald(FontWeight.SemiBold)
    )
}

/**
 * The big gold title style: Oswald Bold with a slight shadow, in
 * the condensed bold sports-poster style. Colour and shadow are
 * styling, not the font — the font itself is ours.
 */
fun titleTextStyle(size: TextUnit): TextStyle = TextStyle(
    fontFamily = OswaldFamily,
    fontWeight = FontWeight.Bold,
    fontSize = size,
    color = Gold,
    shadow = Shadow(
        color = Color.Black,
        offset = Offset(2f, 3f),
        blurRadius = 4f
    )
)

@Composable
fun TitleChaseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TitleChaseColors,
        typography = titleChaseTypography(),
        content = content
    )
}

@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = Color.Black,
            disabledContainerColor = GoldDark,
            disabledContentColor = Color.Black
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AttributeBar(label: String, value: Int, modifier: Modifier = Modifier) {
    val clamped = value.coerceIn(0, 100)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.width(140.dp),
            color = TextPrimary,
            fontSize = 14.sp
        )
        LinearProgressIndicator(
            progress = { clamped / 100f },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Gold,
            trackColor = NavySurfaceLight
        )
        Text(
            text = clamped.toString(),
            modifier = Modifier.width(36.dp),
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    glyph: String = "",
    valueColor: Color = TextPrimary
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (glyph.isNotEmpty()) {
                Text(
                    text = glyph,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Long values (a big follower count, a rank range) shrink
            // instead of breaking mid-number across lines: a tile a
            // quarter of the screen wide has no room for "12,400" at
            // 20sp, and a split number reads as two numbers.
            val valueSize = when {
                value.length > 7 -> 15.sp
                value.length > 5 -> 17.sp
                else -> 20.sp
            }
            Text(
                text = value,
                color = valueColor,
                fontSize = valueSize,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact attribute cell for the dashboard's two-column attributes
 * panel: label and value on top, a thin bar below. Bar colour by
 * value tier, so the panel reads at a glance: sky for elite (90+),
 * green for strong (70+), gold for average (50+), orange below that.
 */
@Composable
fun AttributeBarCompact(label: String, value: Int, modifier: Modifier = Modifier) {
    val clamped = value.coerceIn(0, 100)
    val barColor = when {
        clamped >= 90 -> Color(0xFF4FC3F7)
        clamped >= 70 -> Color(0xFF2ECC71)
        clamped >= 50 -> Gold
        else -> Color(0xFFFF8A3D)
    }
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label.uppercase(),
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = clamped.toString(),
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = OswaldFamily
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { clamped / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = NavySurfaceLight
        )
    }
}

/** Short money for tiles and cards: $500, $6K, $23K, $1.2M. */
fun compactMoney(amount: Long): String {
    val abs = kotlin.math.abs(amount)
    return when {
        abs >= 1_000_000 -> "$${"%.1f".format(amount / 1_000_000.0)}M"
        abs >= 1_000 -> "$${amount / 1_000}K"
        else -> "$$amount"
    }
}

/**
 * Plain number for fan/follower counts: 850, 12,400, 1,250,000.
 * Never a $ sign — followers are people, not money.
 */
fun compactNumber(amount: Long): String {
    val grouped = kotlin.math.abs(amount).toString()
        .reversed().chunked(3).joinToString(",").reversed()
    return if (amount < 0) "-$grouped" else grouped
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Gold
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = OswaldFamily
    )
}

/**
 * Per-section visual identity. Every major section of the game has its
 * own accent colour, its own dark-tinted background, its own glyph badge
 * and tagline, and its own header treatment — so tapping Training feels
 * like a different place from tapping Finance. One shared dark base keeps
 * it one game; all accents are light enough for white text on the dark
 * backgrounds, and all onAccent colours are checked against their accent.
 */
enum class HeaderStyle { BANNER, STRIP, PLATE }

enum class SectionId(
    val accent: Color,
    val onAccent: Color,
    val background: Color,
    val glyph: String,
    val tagline: String,
    val headerStyle: HeaderStyle
) {
    DASHBOARD(
        Gold, Color.Black, NavyBackground, "TC",
        "Your career. Your chase.", HeaderStyle.BANNER
    ),
    TRAINING(
        Color(0xFFFF8A3D), Color.Black, Color(0xFF1D130B), "TR",
        "Sweat now, shine later.", HeaderStyle.BANNER
    ),
    FIGHT(
        Color(0xFFFF5252), Color.White, Color(0xFF220E12), "VS",
        "Twelve rounds. One winner.", HeaderStyle.BANNER
    ),
    RANKINGS(
        Color(0xFF4FC3F7), Color.Black, Color(0xFF0B1622), "#1",
        "300 fighters. One champion.", HeaderStyle.STRIP
    ),
    FINANCE(
        Color(0xFF2ECC71), Color.Black, Color(0xFF0B1F16), "$",
        "Every dollar has a job.", HeaderStyle.PLATE
    ),
    NEWS(
        Color(0xFFEC407A), Color.White, Color(0xFF1F0E18), "NW",
        "The boxing world never sleeps.", HeaderStyle.STRIP
    ),
    COMPETITIONS(
        Color(0xFFAB47BC), Color.White, Color(0xFF180F22), "CP",
        "Belts, cups and glory.", HeaderStyle.BANNER
    ),
    DYNASTY(
        Color(0xFFCFD8DC), Color.Black, Color(0xFF14181D), "LG",
        "Legends never retire. They pass it on.", HeaderStyle.PLATE
    ),
    SAVES(
        Color(0xFF26A69A), Color.Black, Color(0xFF0B1B19), "SV",
        "Your career, safe and sound.", HeaderStyle.STRIP
    ),
    AMATEUR(
        Color(0xFF9CCC65), Color.Black, Color(0xFF141B0B), "AM",
        "From the gym to the Games.", HeaderStyle.BANNER
    ),
    STABLE(
        Color(0xFFBCAAA4), Color.Black, Color(0xFF1A130F), "ST",
        "Your fighters, your stable.", HeaderStyle.PLATE
    ),
    PROMOTER(
        Color(0xFF00E5FF), Color.Black, Color(0xFF0A1A20), "PR",
        "Big fights. Bigger purses.", HeaderStyle.BANNER
    ),
    RING_WALK(
        Color(0xFFF48FB1), Color.Black, Color(0xFF1F1017), "RW",
        "Make them remember the walk.", HeaderStyle.STRIP
    ),
    FEED(
        Color(0xFF5C6BC0), Color.White, Color(0xFF101A33), "FD",
        "The fight world talks back.", HeaderStyle.BANNER
    ),
    POSTERS(
        Color(0xFFFF7043), Color.Black, Color(0xFF22100B), "PT",
        "Every big night, framed in gold.", HeaderStyle.BANNER
    ),
    TIMELINE(
        Color(0xFF7E57C2), Color.White, Color(0xFF160F24), "TL",
        "Every step of the chase, in order.", HeaderStyle.STRIP
    ),
    GOALS(
        Color(0xFF43A047), Color.Black, Color(0xFF0B1A0E), "GL",
        "Chase them down, one by one.", HeaderStyle.PLATE
    ),
    CREATION(
        Gold, Color.Black, NavyBackground, "BX",
        "Every legend starts with a single fight.", HeaderStyle.BANNER
    )
}

/** The section banner: glyph badge + title + tagline, in the section's own style. */
@Composable
fun SectionHeader(section: SectionId, title: String, modifier: Modifier = Modifier) {
    when (section.headerStyle) {
        HeaderStyle.BANNER -> Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(section.accent.copy(alpha = 0.16f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(section.accent, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = section.glyph,
                        color = section.onAccent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        color = section.accent,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OswaldFamily
                    )
                    Text(
                        text = section.tagline,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(section.accent)
            )
        }
        HeaderStyle.STRIP -> Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(56.dp)
                    .background(section.accent, RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    color = section.accent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily
                )
                Text(
                    text = section.tagline,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
        HeaderStyle.PLATE -> Column(modifier = modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .background(
                        section.accent.copy(alpha = 0.14f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = title,
                    color = section.accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OswaldFamily
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = section.tagline,
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
    }
}

/**
 * Item 43 (v2.1): a one-line "what to do here" hint bar, shown at the
 * top of a screen so the player always knows what the screen is for.
 * A compact gold-tinted bar with a light-bulb glyph and one short
 * line of plain text. Screens pass their hint through
 * [ScreenScaffold]'s `hint` parameter, or call this directly when
 * they do not use the scaffold.
 */
@Composable
fun ScreenHint(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Gold.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "💡", fontSize = 15.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = TextPrimary,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Standing UX rule: the BACK button is FIXED at the bottom of every
 * screen, outside the scroll area, so the player can tap it at any
 * time without scrolling to the end. Screens put their scrollable
 * content in [content] and never add their own scrolling Back button.
 * The button is gold on every screen, matching the game's Back style.
 */
@Composable
fun ScreenScaffold(
    section: SectionId,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backText: String = "← BACK",
    hint: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(section.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (hint != null) {
                ScreenHint(text = hint)
                Spacer(modifier = Modifier.height(12.dp))
            }
            content()
        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = backText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** A primary button in the section's own colour. */
@Composable
fun SectionButton(
    section: SectionId,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = section.accent,
            contentColor = section.onAccent,
            disabledContainerColor = section.accent.copy(alpha = 0.4f),
            disabledContentColor = section.onAccent
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold
        )
    }
}

/** A card with the section's colour as its border. */
@Composable
fun SectionCard(
    section: SectionId,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, section.accent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), content = content)
    }
}

@Composable
fun MenuButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = NavySurface,
    accent: Color? = null,
    glyph: String? = null,
    glyphColor: Color = Color.Black
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = TextPrimary
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        if (glyph != null && accent != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accent, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = glyph,
                        color = glyphColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Text(
                text = label,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SelectableCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        border = if (selected) {
            BorderStroke(2.dp, Gold)
        } else {
            BorderStroke(1.dp, NavySurfaceLight)
        },
        colors = CardDefaults.cardColors(
            containerColor = if (selected) NavySurfaceLight else NavySurface
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}
