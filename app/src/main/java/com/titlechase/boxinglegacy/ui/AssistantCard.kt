package com.titlechase.boxinglegacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titlechase.boxinglegacy.state.NextAction
import com.titlechase.boxinglegacy.ui.theme.Gold
import com.titlechase.boxinglegacy.ui.theme.NavySurfaceLight
import com.titlechase.boxinglegacy.ui.theme.TextPrimary
import com.titlechase.boxinglegacy.ui.theme.TextSecondary

/**
 * v2.2 (0.7.2) — the in-game assistant, as one card. It renders a
 * [NextAction]: the instruction in plain words, the reason why, and
 * the action button right there.
 *
 * Advisory only: the card never blocks navigation and never forces
 * the action. It is a suggestion with a button — the player can
 * always tap anything else instead, including doing the exact
 * opposite of what it says.
 *
 * Two shapes: the full card (dashboard primary action) and the
 * compact bar (above every other screen). Both are gold-tinted so
 * the advice is recognisable at a glance.
 */
@Composable
fun AssistantCard(
    action: NextAction,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    /** Fight context under the instruction — opponent, date and
     * countdown. Full card only. */
    contextLine: String? = null,
    /** Tapping the context line opens the booked fight's detail. */
    onContextClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(
            containerColor = NavySurfaceLight
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        if (compact) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 10.dp, vertical = 8.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "💡", fontSize = 16.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = action.instruction,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (action.injuryNote != null) {
                        Text(
                            text = action.injuryNote,
                            color = Gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = action.why,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(
                        horizontal = 10.dp, vertical = 0.dp
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = action.actionLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "💡 YOUR COACH SAYS",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = action.instruction,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (contextLine != null) {
                            Text(
                                text = contextLine,
                                color = Gold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = if (onContextClick != null) {
                                    Modifier.clickable {
                                        onContextClick()
                                    }
                                } else {
                                    Modifier
                                }
                            )
                        }
                        Text(
                            text = action.why,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (action.injuryNote != null) {
                            Text(
                                text = action.injuryNote,
                                color = Gold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(
                        onClick = onAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp, vertical = 0.dp
                        ),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = action.actionLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
