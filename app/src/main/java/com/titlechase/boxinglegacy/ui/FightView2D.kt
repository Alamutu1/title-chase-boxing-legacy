package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CommentaryLine
import com.titlechase.boxinglegacy.model.FightAction
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 5, reworked for the playtest feedback: the 2D view is now
 * driven by the SAME event stream as the commentary text. Every
 * commentary line carries a FightAction, and this view draws exactly
 * that action — a jab shows a jab, a knockdown shows a fall. One
 * stream, one picture, one story: the text and the graphics can never
 * disagree, because there is only one source of truth.
 *
 * The boxer who is losing ground still drifts back towards his
 * corner, and a big moment still flashes a punch star on the man
 * who got hit.
 */
@Composable
fun FightView2D(
    playerHealth: Int,
    oppHealth: Int,
    lastLine: CommentaryLine?,
    playerName: String,
    oppName: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val w = size.width
            val h = size.height
            // Ring floor and ropes.
            drawRoundRect(
                color = Color(0xFF1B3A66),
                topLeft = Offset(0f, h * 0.12f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.76f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
            )
            for (ropeY in listOf(0.22f, 0.38f, 0.54f)) {
                drawLine(
                    color = Color(0xFF8A94A6),
                    start = Offset(8f, h * ropeY),
                    end = Offset(w - 8f, h * ropeY),
                    strokeWidth = 3f
                )
            }

            val action = lastLine?.action ?: FightAction.NONE
            val good = lastLine?.goodForPlayer
            // Who threw the punch in this line? For a block or a dodge
            // the ATTACKER is the other man: he swung, his man stopped
            // it or slipped it.
            val playerAttacks = when (action) {
                FightAction.JAB, FightAction.CROSS, FightAction.HOOK,
                FightAction.UPPERCUT, FightAction.BODY_SHOT,
                FightAction.COMBINATION, FightAction.COUNTER ->
                    good == true
                FightAction.BLOCK, FightAction.DODGE -> good == false
                else -> false
            }
            val oppAttacks = when (action) {
                FightAction.JAB, FightAction.CROSS, FightAction.HOOK,
                FightAction.UPPERCUT, FightAction.BODY_SHOT,
                FightAction.COMBINATION, FightAction.COUNTER ->
                    good == false
                FightAction.BLOCK, FightAction.DODGE -> good == true
                else -> false
            }
            val playerDown = action in listOf(
                FightAction.KNOCKDOWN, FightAction.KNOCKOUT, FightAction.TKO,
                // v2: through the count the downed man stays flat on the
                // canvas — the count lines keep him down, and the referee
                // stands over him.
                FightAction.COUNT
            ) && good == false
            val oppDown = action in listOf(
                FightAction.KNOCKDOWN, FightAction.KNOCKOUT, FightAction.TKO,
                FightAction.COUNT
            ) && good == true
            val playerHurt = (action == FightAction.HURT ||
                action == FightAction.CUT) && good == false
            val oppHurt = (action == FightAction.HURT ||
                action == FightAction.CUT) && good == true
            val playerCut = action == FightAction.CUT && good == false
            val oppCut = action == FightAction.CUT && good == true

            // Positions: the man who is hurt drifts back towards his
            // corner. In a clinch the two men come together.
            var playerX = w * (0.32f + (100 - oppHealth) * 0.001f)
            var oppX = w * (0.68f - (100 - playerHealth) * 0.001f)
            if (action == FightAction.CLINCH) {
                playerX = w * 0.44f
                oppX = w * 0.56f
            }
            val midY = h * 0.55f
            // Player (gold) on the left, opponent (red) on the right.
            drawBoxer(
                centerX = playerX, centerY = midY,
                bodyColor = Gold, name = playerName,
                facingRight = true,
                armExtended = playerAttacks,
                armLow = action == FightAction.BODY_SHOT && playerAttacks,
                armHigh = action == FightAction.UPPERCUT && playerAttacks,
                guardUp = action == FightAction.BLOCK && good == true,
                leanBack = when {
                    action == FightAction.DODGE && good == true -> 16f
                    playerHurt -> 9f
                    else -> 0f
                },
                down = playerDown,
                hurt = playerHurt,
                cut = playerCut
            )
            drawBoxer(
                centerX = oppX, centerY = midY,
                bodyColor = Color(0xFFFF6B5E), name = oppName,
                facingRight = false,
                armExtended = oppAttacks,
                armLow = action == FightAction.BODY_SHOT && oppAttacks,
                armHigh = action == FightAction.UPPERCUT && oppAttacks,
                guardUp = action == FightAction.BLOCK && good == false,
                leanBack = when {
                    action == FightAction.DODGE && good == false -> 16f
                    oppHurt -> 9f
                    else -> 0f
                },
                down = oppDown,
                hurt = oppHurt,
                cut = oppCut
            )
            // A big moment: a punch star bursts on the man who got hit.
            if (lastLine?.big == true) {
                val starX = if (lastLine.goodForPlayer == true) oppX - 28f else playerX + 28f
                drawStar(starX, midY - 30f, 26f, Color(0xFFFFFF00))
            }
            // v2: the referee stands beside the downed man through the
            // knockdown and the count, striped shirt and all.
            if ((action == FightAction.COUNT ||
                    action == FightAction.KNOCKDOWN) &&
                (playerDown || oppDown)
            ) {
                val downX = if (playerDown) playerX else oppX
                val refX = if (playerDown) {
                    (downX + 78f).coerceAtMost(w - 26f)
                } else {
                    (downX - 78f).coerceAtLeast(26f)
                }
                drawReferee(refX, midY)
            }
        }
        Text(
            text = "2D view — ${playerName.trim()} vs ${oppName.trim()}",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/**
 * One boxer, in the pose the current action asks for. A punch extends
 * the lead glove towards the other man (low for a body shot, rising
 * for an uppercut); a block brings both gloves up to the face; a
 * dodge leans the body away; a knockdown lays the man flat on the
 * canvas with stars above him.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBoxer(
    centerX: Float,
    centerY: Float,
    bodyColor: androidx.compose.ui.graphics.Color,
    name: String,
    facingRight: Boolean,
    armExtended: Boolean,
    armLow: Boolean,
    armHigh: Boolean,
    guardUp: Boolean,
    leanBack: Float,
    down: Boolean,
    hurt: Boolean,
    cut: Boolean
) {
    val skin = Color(0xFFE8B98A)
    val glove = Color(0xFF8B1A1A)
    if (down) {
        // Flat on the canvas: body horizontal, head to one side.
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(centerX - 34f, centerY + 14f),
            size = androidx.compose.ui.geometry.Size(64f, 24f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
        )
        drawCircle(
            color = skin,
            radius = 14f,
            center = Offset(centerX + 40f, centerY + 26f)
        )
        drawStar(centerX, centerY - 26f, 18f, Color(0xFFFFFF00))
        return
    }
    // Lean away from the opponent when dodging or hurt.
    val lean = if (facingRight) -leanBack else leanBack
    val headX = centerX + lean
    // Head.
    drawCircle(
        color = skin,
        radius = 16f,
        center = Offset(headX, centerY - 34f)
    )
    if (hurt) {
        drawStar(headX, centerY - 62f, 14f, Color(0xFFFFFF00))
    }
    if (cut) {
        drawCircle(
            color = Color(0xFFD32F2F),
            radius = 5f,
            center = Offset(headX + 10f, centerY - 26f)
        )
    }
    // Body.
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(centerX - 18f + lean * 0.5f, centerY - 16f),
        size = androidx.compose.ui.geometry.Size(36f, 52f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )
    // Gloves. The lead glove reaches for the other man when punching
    // (low for a body shot, high for an uppercut); both gloves come
    // up to the face on a block.
    val direction = if (facingRight) 1f else -1f
    val reach = if (armExtended) 46f else 22f
    val leadGloveY = when {
        guardUp -> centerY - 24f
        armLow -> centerY + 18f
        armHigh -> centerY - 14f
        armExtended -> centerY + 2f
        else -> centerY + 6f
    }
    val leadGloveX = centerX + direction * reach + lean
    val rearGloveX = centerX - direction * 22f + lean
    val rearGloveY = if (guardUp) centerY - 24f else centerY + 6f
    if (armExtended) {
        drawLine(
            color = skin,
            start = Offset(centerX + lean, centerY - 2f),
            end = Offset(leadGloveX, leadGloveY),
            strokeWidth = 7f
        )
    }
    drawCircle(
        color = glove,
        radius = 9f,
        center = Offset(leadGloveX, leadGloveY)
    )
    drawCircle(
        color = glove,
        radius = 9f,
        center = Offset(rearGloveX, rearGloveY)
    )
}

/**
 * The referee, standing over a downed man: striped shirt (a small
 * vertical-striped box), dark trousers, head above. Drawn beside the
 * flat boxer whenever the last line is a knockdown or a count.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawReferee(
    centerX: Float,
    centerY: Float
) {
    val skin = Color(0xFFE8B98A)
    // Head.
    drawCircle(
        color = skin,
        radius = 11f,
        center = Offset(centerX, centerY - 42f)
    )
    // Striped shirt: white box with black vertical stripes.
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(centerX - 13f, centerY - 30f),
        size = androidx.compose.ui.geometry.Size(26f, 34f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
    for (stripeX in listOf(-6.5f, 0f, 6.5f)) {
        drawLine(
            color = Color.Black,
            start = Offset(centerX + stripeX, centerY - 30f),
            end = Offset(centerX + stripeX, centerY + 4f),
            strokeWidth = 4f
        )
    }
    // Dark trousers.
    drawRoundRect(
        color = Color(0xFF222222),
        topLeft = Offset(centerX - 11f, centerY + 4f),
        size = androidx.compose.ui.geometry.Size(22f, 26f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    centerX: Float,
    centerY: Float,
    radius: Float,
    color: androidx.compose.ui.graphics.Color
) {
    // A simple four-point starburst for a big punch.
    for (angle in listOf(0f, 45f, 90f, 135f)) {
        val rad = Math.toRadians(angle.toDouble()).toFloat()
        val dx = kotlin.math.cos(rad) * radius
        val dy = kotlin.math.sin(rad) * radius
        drawLine(
            color = color,
            start = Offset(centerX - dx, centerY - dy),
            end = Offset(centerX + dx, centerY + dy),
            strokeWidth = 5f
        )
    }
    drawCircle(color = color, radius = 7f, center = Offset(centerX, centerY))
}

/**
 * The highlight reel on the victory screen: the best punch of the fight,
 * replayed in the 2D view with the punch star frozen on the moment.
 */
@Composable
fun HighlightReel2D(
    bestPunch: String,
    playerName: String,
    oppName: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "HIGHLIGHT REEL",
            color = Gold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        FightView2D(
            playerHealth = 100,
            oppHealth = 35,
            lastLine = CommentaryLine(
                time = "",
                text = bestPunch,
                goodForPlayer = true,
                big = true
            ),
            playerName = playerName,
            oppName = oppName
        )
        Text(
            text = bestPunch,
            color = TextSecondary,
            fontSize = 13.sp,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
    }
}
