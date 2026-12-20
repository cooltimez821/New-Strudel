package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeNumber
import com.example.ui.theme.CodeString
import com.example.ui.theme.CodeTextDefault
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlayEmerald

fun copyCodeToClipboard(context: Context, label: String, code: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, code))
}

fun highlightStrudelCode(code: String): AnnotatedString = buildAnnotatedString {
    val lines = code.split("\n")
    lines.forEachIndexed { lineIndex, line ->
        if (lineIndex > 0) append("\n")
        val commentIdx = line.indexOf("//")
        val codePart = if (commentIdx >= 0) line.substring(0, commentIdx) else line
        val commentPart = if (commentIdx >= 0) line.substring(commentIdx) else ""

        var i = 0
        while (i < codePart.length) {
            when {
                codePart[i] == '"' || codePart[i] == '\'' -> {
                    val quote = codePart[i]
                    val end = codePart.indexOf(quote, i + 1)
                    val sliceEnd = if (end == -1) codePart.length else end + 1
                    pushStyle(SpanStyle(color = CodeString))
                    append(codePart.substring(i, sliceEnd))
                    pop()
                    i = sliceEnd
                }
                codePart[i].isDigit() -> {
                    val start = i
                    while (i < codePart.length && (codePart[i].isDigit() || codePart[i] == '.')) i++
                    pushStyle(SpanStyle(color = CodeNumber))
                    append(codePart.substring(start, i))
                    pop()
                }
                codePart[i].isLetter() || codePart[i] == '.' -> {
                    val start = i
                    while (i < codePart.length && (codePart[i].isLetterOrDigit() || codePart[i] == '_')) i++
                    val word = codePart.substring(start, i)
                    val isKeyword = word in setOf(
                        "sound", "stack", "fast", "slow", "rev", "gain", "room",
                        "speed", "sometimes", "s", "note", "lpf", "delay"
                    )
                    if (isKeyword) {
                        pushStyle(SpanStyle(color = CodeKeyword, fontWeight = FontWeight.SemiBold))
                        append(word)
                        pop()
                    } else {
                        pushStyle(SpanStyle(color = CodeTextDefault))
                        append(word)
                        pop()
                    }
                }
                else -> {
                    pushStyle(SpanStyle(color = CodeTextDefault))
                    append(codePart[i])
                    pop()
                    i++
                }
            }
        }

        if (commentPart.isNotEmpty()) {
            pushStyle(SpanStyle(color = CodeComment))
            append(commentPart)
            pop()
        }
    }
}

@Composable
fun CodePatternCard(
    patternId: String,
    label: String?,
    code: String,
    isPlaying: Boolean,
    isCopied: Boolean,
    onTogglePlay: () -> Unit,
    onCopy: () -> Unit,
    onOpenInRepl: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val borderColor by animateColorAsState(
        targetValue = if (isPlaying) PlayEmerald else MaterialTheme.colorScheme.outline,
        animationSpec = spring(),
        label = "code_card_border"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(if (isPlaying) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPlaying) PlayEmerald else MaterialTheme.colorScheme.outline
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label ?: "Strudel Pattern",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPlaying) PlayEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )

                IconButton(
                    onClick = {
                        copyCodeToClipboard(context, label ?: "Strudel Pattern", code)
                        onCopy()
                    },
                    modifier = Modifier.testTag("copy_btn_$patternId")
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_code),
                        tint = if (isCopied) PlayEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onOpenInRepl,
                    modifier = Modifier.testTag("repl_btn_$patternId")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = stringResource(R.string.cd_load_repl),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isPlaying) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (isPlaying) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    ),
                    modifier = Modifier.testTag("play_btn_$patternId")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) {
                            stringResource(R.string.cd_stop_pattern)
                        } else {
                            stringResource(R.string.cd_play_pattern)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = highlightStrudelCode(code),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun MiniStepBar(
    code: String,
    activeStep: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val highlighted = if (activeStep in 0..15) activeStep else -1
        for (s in 0 until 16) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(
                        when {
                            s == highlighted -> PlayEmerald
                            highlighted >= 0 && s < highlighted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    )
                    .border(0.dp, MaterialTheme.colorScheme.surfaceContainerHigh)
            )
        }
    }
}
