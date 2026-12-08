package com.titlechase.boxinglegacy.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.model.CommentaryLine
import com.titlechase.boxinglegacy.model.FightAction
import com.titlechase.boxinglegacy.model.FightStrategy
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
 * v2 visuals: DISTANCE follows the round strategy (inside = chest to
 * chest, outside = long range, all-out = pressing forward), and every
 * event moves the fighters — a big punch steps the attacker forward
 * and staggers the victim back, a hurt man retreats to the ropes, a
 * tired man backs away, a clinch locks them together, a knockdown
 * puts one man flat with the other in a neutral corner and the
 * referee counting over him. Positions glide (600ms tween) instead
 * of jumping, so the movement reads as a fight flowing, not slides.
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
    modifier: Modifier = Modifier,
    /** The round's strategy: sets the base distance between the men. */
    strategy: FightStrategy? = null,
    playerStamina: Int = 100,
    oppStamina: Int = 100
) {
    val action = lastLine?.action ?: FightAction.NONE
    val good = lastLine?.goodForPlayer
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
        action == FightAction.BEAT_COUNT ||
        action == FightAction.CUT) && good == false
    val oppHurt = (action == FightAction.HURT ||
        action == FightAction.BEAT_COUNT ||
        action == FightAction.CUT) && good == true
    // Count stages: a high-Heart man visibly fights to rise (RISING)
    // — half-raised, pushing up on his hands — while a badly hurt man
    // stays flat through the whole count.
    val playerRising = action == FightAction.RISING && good == false
    val oppRising = action == FightAction.RISING && good == true

    // ---- Positions, as fractions of the canvas width. ----
    // Base distance comes from the round strategy: inside strategies
    // fight chest to chest, outside strategies fight at long range,
    // all-out strategies press forward, balanced sits mid-range.
    val (basePlayer, baseOpp) = when (strategy) {
        FightStrategy.INSIDE_OFF, FightStrategy.INSIDE_DEF,
        FightStrategy.BODY_ATTACK -> 0.42f to 0.58f
        FightStrategy.JAB_AND_MOVE, FightStrategy.OUTSIDE_OFF,
        FightStrategy.OUTSIDE_DEF -> 0.26f to 0.74f
        FightStrategy.ALL_OUT_KO, FightStrategy.GO_FOR_KO -> 0.40f to 0.60f
        else -> 0.32f to 0.68f
    }
    var playerTarget = basePlayer
    var oppTarget = baseOpp
    // Losing ground: the man whose opponent is weakening advances.
    playerTarget += (100 - oppHealth) * 0.001f
    oppTarget -= (100 - playerHealth) * 0.001f
    // A big punch steps the attacker forward and staggers the
    // victim back; a hurt man retreats to the ropes; a dodge steps
    // the defender back; a tired man backs away and circles.
    if (lastLine?.big == true && action in listOf(
            FightAction.JAB, FightAction.CROSS, FightAction.HOOK,
            FightAction.UPPERCUT, FightAction.BODY_SHOT,
            FightAction.COMBINATION, FightAction.COUNTER
        )
    ) {
        if (good == true) {
            playerTarget += 0.03f
            oppTarget += 0.04f
        } else if (good == false) {
            oppTarget -= 0.03f
            playerTarget -= 0.04f
        }
    }
    if (playerHurt) playerTarget -= 0.05f
    if (oppHurt) oppTarget += 0.05f
    if (action == FightAction.DODGE) {
        // The defender is the man the line is good for: he slipped
        // it and steps back out of range.
        if (good == true) playerTarget -= 0.02f else oppTarget += 0.02f
    }
    if (playerStamina < 40) playerTarget -= 0.03f
    if (oppStamina < 40) oppTarget += 0.03f
    // A fresh man presses forward when the other man is hurt.
    if (playerStamina >= 85 && oppHurt) playerTarget += 0.02f
    if (oppStamina >= 85 && playerHurt) oppTarget -= 0.02f
    // The knockdown is the biggest moment: the downed man stays
    // where he fell, flat; the standing man steps back to a neutral
    // corner while the referee counts. A man trying to rise keeps
    // the same neutral corner — the other man does not crowd him.
    if (oppDown) playerTarget = 0.18f
    if (playerDown) oppTarget = 0.82f
    if (oppRising) playerTarget = 0.18f
    if (playerRising) oppTarget = 0.82f
    if (action == FightAction.CLINCH) {
        playerTarget = 0.44f
        oppTarget = 0.56f
    }
    // Keep the men on the canvas, in order, at least a glove apart.
    playerTarget = playerTarget.coerceIn(0.10f, 0.46f)
    oppTarget = oppTarget.coerceIn(0.54f, 0.90f)
    // Glide to the new spots instead of jumping: the fight flows.
    val playerXFraction by animateFloatAsState(
        targetValue = playerTarget,
        animationSpec = tween(durationMillis = 600),
        label = "playerX"
    )
    val oppXFraction by animateFloatAsState(
        targetValue = oppTarget,
        animationSpec = tween(durationMillis = 600),
        label = "oppX"
    )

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
            val playerCut = action == FightAction.CUT && good == false
            val oppCut = action == FightAction.CUT && good == true

            // v2.3 (item 52): a tired or hurt man LOOKS it. Under 40
            // stamina he slumps; at 30 health or less he wobbles. A
            // GASSED line gasses the man the line is bad for: good
            // for the player means the opponent is gassed, and the
            // other way round (a neutral GASSED line gasses nobody).
            val playerGassed = action == FightAction.GASSED && good == false
            val oppGassed = action == FightAction.GASSED && good == true
            val playerSlumped = playerStamina < 40 || playerGassed
            val oppSlumped = oppStamina < 40 || oppGassed
            val playerWobbling = playerHealth <= 30
            val oppWobbling = oppHealth <= 30

            val playerX = w * playerXFraction
            val oppX = w * oppXFraction
            val midY = h * 0.55f
            // Player (gold) on the left, opponent (red) on the right.
            drawBoxer(
                centerX = playerX, centerY = midY,
                bodyColor = Gold, name = playerName,
                facingRight = true,
                armExtended = playerAttacks,
                armLow = action == FightAction.BODY_SHOT && playerAttacks,
                armHigh = action == FightAction.UPPERCUT && playerAttacks,
                // A slumped man's guard is dropped, even on a block.
                guardUp = action == FightAction.BLOCK && good == true &&
                    !playerSlumped,
                leanBack = when {
                    action == FightAction.DODGE && good == true -> 16f
                    // A wobbling man leans further back than a hurt one.
                    playerWobbling -> 18f
                    playerHurt -> 9f
                    else -> 0f
                },
                down = playerDown,
                rising = playerRising,
                hurt = playerHurt,
                cut = playerCut,
                slumped = playerSlumped,
                wobbling = playerWobbling
            )
            drawBoxer(
                centerX = oppX, centerY = midY,
                bodyColor = Color(0xFFFF6B5E), name = oppName,
                facingRight = false,
                armExtended = oppAttacks,
                armLow = action == FightAction.BODY_SHOT && oppAttacks,
                armHigh = action == FightAction.UPPERCUT && oppAttacks,
                guardUp = action == FightAction.BLOCK && good == false &&
                    !oppSlumped,
                leanBack = when {
                    action == FightAction.DODGE && good == false -> 16f
                    oppWobbling -> 18f
                    oppHurt -> 9f
                    else -> 0f
                },
                down = oppDown,
                rising = oppRising,
                hurt = oppHurt,
                cut = oppCut,
                slumped = oppSlumped,
                wobbling = oppWobbling
            )
            // A big moment: a punch star bursts on the man who got hit.
            if (lastLine?.big == true) {
                val starX = if (lastLine.goodForPlayer == true) oppX - 28f else playerX + 28f
                drawStar(starX, midY - 30f, 26f, Color(0xFFFFFF00))
            }
            // The referee: beside the downed man through the
            // knockdown and the count; beside the wobbly man checking
            // him when he beats the count; waving his arms to stop it
            // when the man stays down at ten.
            val refTargetX: Float? = when {
                (action == FightAction.COUNT ||
                    action == FightAction.KNOCKDOWN) && playerDown -> playerX
                (action == FightAction.COUNT ||
                    action == FightAction.KNOCKDOWN) && oppDown -> oppX
                action == FightAction.BEAT_COUNT && playerHurt -> playerX
                action == FightAction.BEAT_COUNT && oppHurt -> oppX
                (action == FightAction.KNOCKOUT ||
                    action == FightAction.TKO) && playerDown -> playerX
                (action == FightAction.KNOCKOUT ||
                    action == FightAction.TKO) && oppDown -> oppX
                else -> null
            }
            if (refTargetX != null) {
                val refX = if (refTargetX == playerX) {
                    (refTargetX + 78f).coerceAtMost(w - 26f)
                } else {
                    (refTargetX - 78f).coerceAtLeast(26f)
                }
                drawReferee(
                    refX, midY,
                    waving = action == FightAction.KNOCKOUT ||
                        action == FightAction.TKO
                )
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
    rising: Boolean = false,
    hurt: Boolean,
    cut: Boolean,
    /** v2.3 (item 52): stamina under 40 (or a GASSED line) — the man
     * sags lower and his gloves hang at his waist, guard dropped. */
    slumped: Boolean = false,
    /** v2.3 (item 52): health at 30 or less — the man staggers, leaning
     * further back than a hurt man, with a ghost head trailing. */
    wobbling: Boolean = false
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
    if (rising) {
        // Trying to get up: half-raised, on one knee, pushing up on
        // one hand — visibly different from flat (failed) and from
        // standing (up). The body is a diagonal from knee to head.
        drawLine(
            color = bodyColor,
            start = Offset(centerX - 22f, centerY + 32f),
            end = Offset(centerX + 8f, centerY - 8f),
            strokeWidth = 24f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        // Kneeling leg, bent on the canvas.
        drawLine(
            color = Color(0xFF222222),
            start = Offset(centerX - 22f, centerY + 32f),
            end = Offset(centerX - 38f, centerY + 40f),
            strokeWidth = 10f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        // Head up, looking for his feet.
        drawCircle(
            color = skin,
            radius = 13f,
            center = Offset(centerX + 14f, centerY - 18f)
        )
        // One glove planted on the canvas, pushing him up.
        drawCircle(
            color = glove,
            radius = 9f,
            center = Offset(centerX - 4f, centerY + 34f)
        )
        return
    }
    // Lean away from the opponent when dodging or hurt.
    val lean = if (facingRight) -leanBack else leanBack
    // A slumped man sinks lower on his legs: head, body and gloves
    // all drop together, so the whole figure reads as sagging.
    val bodyY = centerY + if (slumped) 12f else 0f
    val headX = centerX + lean
    // Head.
    drawCircle(
        color = skin,
        radius = 16f,
        center = Offset(headX, bodyY - 34f)
    )
    if (wobbling) {
        // The stagger: a faint ghost head trailing behind the real
        // one, so the wobble reads even at 150dp height.
        drawCircle(
            color = skin.copy(alpha = 0.35f),
            radius = 16f,
            center = Offset(headX - lean * 0.5f, bodyY - 34f)
        )
    }
    if (hurt) {
        drawStar(headX, bodyY - 62f, 14f, Color(0xFFFFFF00))
    }
    if (cut) {
        drawCircle(
            color = Color(0xFFD32F2F),
            radius = 5f,
            center = Offset(headX + 10f, bodyY - 26f)
        )
    }
    // Body.
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(centerX - 18f + lean * 0.5f, bodyY - 16f),
        size = androidx.compose.ui.geometry.Size(36f, 52f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )
    // Gloves. The lead glove reaches for the other man when punching
    // (low for a body shot, high for an uppercut); both gloves come
    // up to the face on a block. A slumped man's gloves hang low at
    // his waist instead — a dropped guard — unless he is punching.
    val direction = if (facingRight) 1f else -1f
    val reach = if (armExtended) 46f else 22f
    val leadGloveY = when {
        guardUp -> bodyY - 24f
        slumped && !armExtended -> bodyY + 24f
        armLow -> bodyY + 18f
        armHigh -> bodyY - 14f
        armExtended -> bodyY + 2f
        else -> bodyY + 6f
    }
    val leadGloveX = centerX + direction * reach + lean
    val rearGloveX = centerX - direction * 22f + lean
    val rearGloveY = when {
        guardUp -> bodyY - 24f
        slumped -> bodyY + 24f
        else -> bodyY + 6f
    }
    if (armExtended) {
        drawLine(
            color = skin,
            start = Offset(centerX + lean, bodyY - 2f),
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
 * flat boxer whenever the last line is a knockdown or a count, beside
 * the wobbly man checking him when he beats the count, and waving
 * both arms high to stop the fight when the man stays down.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawReferee(
    centerX: Float,
    centerY: Float,
    waving: Boolean = false
) {
    val skin = Color(0xFFE8B98A)
    // Head.
    drawCircle(
        color = skin,
        radius = 11f,
        center = Offset(centerX, centerY - 42f)
    )
    // Arms: down at his sides while counting, both raised high when
    // he waves the fight off.
    if (waving) {
        drawLine(
            color = skin,
            start = Offset(centerX - 13f, centerY - 26f),
            end = Offset(centerX - 26f, centerY - 54f),
            strokeWidth = 7f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = skin,
            start = Offset(centerX + 13f, centerY - 26f),
            end = Offset(centerX + 26f, centerY - 54f),
            strokeWidth = 7f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    } else {
        drawLine(
            color = skin,
            start = Offset(centerX - 13f, centerY - 26f),
            end = Offset(centerX - 17f, centerY + 2f),
            strokeWidth = 7f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = skin,
            start = Offset(centerX + 13f, centerY - 26f),
            end = Offset(centerX + 17f, centerY + 2f),
            strokeWidth = 7f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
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
