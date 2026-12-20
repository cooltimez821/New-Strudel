package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ParseResult
import com.example.audio.StrudelParser
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.voiceColor

@Composable
fun StepSequencerGrid(
    parsed: ParseResult.Success?,
    activeStep: Int,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val rows = remember(parsed) {
        if (parsed == null) return@remember emptyList()
        val events = StrudelParser.evaluateCycleEvents(parsed, cycleIndex = 0)
        val voices = events.map { it.sample }.distinct().ifEmpty { listOf("bd") }
        voices.take(6).map { voice ->
            val steps = BooleanArray(16)
            events.filter { it.sample == voice }.forEach { ev ->
                val idx = (ev.startFraction * 16.0).toInt().coerceIn(0, 15)
                steps[idx] = true
            }
            voice to steps
        }
    }

    if (rows.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Enter a valid sound(\"...\") pattern to visualize steps",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Beat header numbers 1-4
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(34.dp))
            for (step in 0 until 16) {
                val isCurrent = isPlaying && step == activeStep
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (step % 4 == 0) "${(step / 4) + 1}" else "·",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = if (step % 4 == 0 || isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            isCurrent -> PlayEmerald
                            step % 4 == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
                }
            }
        }

        rows.forEach { (voice, steps) ->
            val padColor = voiceColor(voice)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = voice.take(3).uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = padColor,
                    modifier = Modifier.width(34.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (step in 0 until 16) {
                        val active = steps[step]
                        val isPlayhead = isPlaying && step == activeStep
                        val cellColor by animateColorAsState(
                            targetValue = when {
                                active && isPlayhead -> PlayEmerald
                                active -> padColor.copy(alpha = 0.88f)
                                isPlayhead -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f)
                                step % 4 == 0 -> MaterialTheme.colorScheme.surfaceContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            animationSpec = tween(durationMillis = 70),
                            label = "pad_$voice"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(cellColor)
                                .then(
                                    if (isPlayhead) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = if (active) MaterialTheme.colorScheme.onBackground else PlayEmerald.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}
