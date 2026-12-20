package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StrudelDarkColorScheme = darkColorScheme(
    primary = SynthCyan,
    onPrimary = SynthCyanDark,
    primaryContainer = SynthCyanContainer,
    onPrimaryContainer = SynthCyan,
    secondary = SequencerAmber,
    onSecondary = StudioBackground,
    secondaryContainer = SequencerAmberContainer,
    onSecondaryContainer = SequencerAmber,
    tertiary = PlayEmerald,
    onTertiary = StudioBackground,
    tertiaryContainer = PlayEmeraldContainer,
    onTertiaryContainer = PlayEmerald,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioBackground,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceVariant,
    surfaceContainerHigh = StudioSurfaceHigh,
    outline = StudioBorder,
    outlineVariant = StudioBorder,
    error = ErrorCoral,
    onError = StudioBackground,
    errorContainer = ErrorCoralContainer,
    onErrorContainer = ErrorCoral
)

val StrudelShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun LearnStrudelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StrudelDarkColorScheme,
        typography = StrudelTypography,
        shapes = StrudelShapes,
        content = content
    )
}
