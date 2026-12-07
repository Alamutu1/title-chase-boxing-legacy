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
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * Milestone 5: the simple 2D fight view. Two boxers in a ring, drawn on a
 * canvas. The boxer who is losing ground drifts back towards his corner;
 * a big moment flashes a punch star. It is a picture of the fight, not a
 * playable game: the commentary underneath still tells the story.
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
            // Positions: the man who is hurt drifts back to his corner.
            val playerX = w * (0.32f + (100 - oppHealth) * 0.001f)
            val oppX = w * (0.68f - (100 - playerHealth) * 0.001f)
            val midY = h * 0.55f
            // Player (gold) on the left, opponent (red) on the right.
            drawBoxer(
                centerX = playerX, centerY = midY,
                bodyColor = Gold, name = playerName
            )
            drawBoxer(
                centerX = oppX, centerY = midY,
                bodyColor = Color(0xFFFF6B5E), name = oppName
            )
            // A big moment: a punch star bursts between the two men.
            if (lastLine?.big == true) {
                val starX = if (lastLine.goodForPlayer == true) oppX - 28f else playerX + 28f
                drawStar(starX, midY - 30f, 26f, Color(0xFFFFFF00))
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

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBoxer(
    centerX: Float,
    centerY: Float,
    bodyColor: androidx.compose.ui.graphics.Color,
    name: String
) {
    // Head.
    drawCircle(
        color = Color(0xFFE8B98A),
        radius = 16f,
        center = Offset(centerX, centerY - 34f)
    )
    // Body.
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(centerX - 18f, centerY - 16f),
        size = androidx.compose.ui.geometry.Size(36f, 52f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )
    // Gloves.
    drawCircle(
        color = Color(0xFF8B1A1A),
        radius = 9f,
        center = Offset(centerX - 22f, centerY + 6f)
    )
    drawCircle(
        color = Color(0xFF8B1A1A),
        radius = 9f,
        center = Offset(centerX + 22f, centerY + 6f)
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
