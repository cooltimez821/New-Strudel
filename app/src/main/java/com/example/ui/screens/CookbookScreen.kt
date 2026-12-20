package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.ChallengeDifficulty
import com.example.data.TutorialRepository
import com.example.ui.MainUiState
import com.example.ui.components.CodePatternCard
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.SequencerAmber
import com.example.ui.theme.SynthCyan

@Composable
fun CookbookScreen(
    uiState: MainUiState,
    playbackState: AudioPlaybackState,
    onSelectTab: (Int) -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleHint: (String) -> Unit,
    onTogglePlayPattern: (String, String) -> Unit,
    onCopyPattern: (String) -> Unit,
    onOpenInRepl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember {
        listOf("All") + TutorialRepository.cookbookPatterns.map { it.category }.distinct()
    }
    val filteredPatterns = remember(uiState.selectedCookbookCategory) {
        if (uiState.selectedCookbookCategory == "All") {
            TutorialRepository.cookbookPatterns
        } else {
            TutorialRepository.cookbookPatterns.filter { it.category == uiState.selectedCookbookCategory }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.cookbook_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.cookbook_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = uiState.cookbookTab == 0,
                            onClick = { onSelectTab(0) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("cookbook_tab_patterns")
                        ) {
                            Text(stringResource(R.string.tab_patterns))
                        }
                        SegmentedButton(
                            selected = uiState.cookbookTab == 1,
                            onClick = { onSelectTab(1) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("cookbook_tab_challenges")
                        ) {
                            Text(stringResource(R.string.tab_challenges))
                        }
                    }
                }
            }

            if (uiState.cookbookTab == 0) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { category ->
                            FilterChip(
                                selected = uiState.selectedCookbookCategory == category,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("cookbook_filter_${category.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredPatterns, key = { it.id }) { pattern ->
                    val isPlaying = playbackState.isPlaying && playbackState.activePatternId == pattern.id
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isPlaying) 1.5.dp else 1.dp,
                            color = if (isPlaying) PlayEmerald else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = pattern.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = pattern.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            CodePatternCard(
                                patternId = pattern.id,
                                label = pattern.title,
                                code = pattern.code,
                                isPlaying = isPlaying,
                                isCopied = uiState.lastCopiedId == pattern.id,
                                onTogglePlay = { onTogglePlayPattern(pattern.id, pattern.code) },
                                onCopy = { onCopyPattern(pattern.id) },
                                onOpenInRepl = { onOpenInRepl(pattern.code) }
                            )
                        }
                    }
                }
            } else {
                items(TutorialRepository.challenges, key = { it.id }) { ch ->
                    val hintExpanded = ch.id in uiState.expandedHints
                    val diffColor = when (ch.difficulty) {
                        ChallengeDifficulty.BEGINNER -> PlayEmerald
                        ChallengeDifficulty.INTERMEDIATE -> SequencerAmber
                        ChallengeDifficulty.ADVANCED -> MaterialTheme.colorScheme.error
                        ChallengeDifficulty.MASTER -> SynthCyan
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = diffColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = ch.difficulty.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = diffColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Goal: ${ch.goal}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ch.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            TextButton(
                                onClick = { onToggleHint(ch.id) },
                                modifier = Modifier.testTag("challenge_hint_${ch.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = SequencerAmber
                                )
                                Text(
                                    text = if (hintExpanded) " Hide Hint" else " Show Hint",
                                    color = SequencerAmber
                                )
                                Icon(
                                    imageVector = if (hintExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = stringResource(R.string.cd_toggle_hint),
                                    tint = SequencerAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = hintExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ch.hintCode?.let { code ->
                                        val hid = "${ch.id}_hint"
                                        val playing = playbackState.isPlaying && playbackState.activePatternId == hid
                                        CodePatternCard(
                                            patternId = hid,
                                            label = "Solution Hint",
                                            code = code,
                                            isPlaying = playing,
                                            isCopied = uiState.lastCopiedId == hid,
                                            onTogglePlay = { onTogglePlayPattern(hid, code) },
                                            onCopy = { onCopyPattern(hid) },
                                            onOpenInRepl = { onOpenInRepl(code) }
                                        )
                                    }
                                    ch.hintNote?.let { note ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Text(
                                                text = note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
