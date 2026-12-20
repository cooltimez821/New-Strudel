package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val StudioBackground = Color(0xFF0F1117)
val StudioSurface = Color(0xFF171A24)
val StudioSurfaceVariant = Color(0xFF212536)
val StudioSurfaceHigh = Color(0xFF282D42)
val StudioBorder = Color(0xFF30364F)

val SynthCyan = Color(0xFF38BDF8)
val SynthCyanDark = Color(0xFF082F49)
val SynthCyanContainer = Color(0xFF112A3E)

val SequencerAmber = Color(0xFFF59E0B)
val SequencerAmberContainer = Color(0xFF332610)

val PlayEmerald = Color(0xFF34D399)
val PlayEmeraldContainer = Color(0xFF103028)

val DrumKickOrange = Color(0xFFF97316)
val DrumSnareCyan = Color(0xFF38BDF8)
val DrumHatAmber = Color(0xFFFBBF24)
val DrumClapMagenta = Color(0xFFE879F9)
val DrumCymbalEmerald = Color(0xFF34D399)
val DrumTomIndigo = Color(0xFF818CF8)

val ErrorCoral = Color(0xFFF87171)
val ErrorCoralContainer = Color(0xFF3B1A1E)

val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)
val CodeTextDefault = Color(0xFFE2E8F0)
val CodeKeyword = Color(0xFF7DD3FC)
val CodeString = Color(0xFFFCD34D)
val CodeComment = Color(0xFF64748B)
val CodeNumber = Color(0xFF6EE7B7)

fun voiceColor(sample: String): Color = when (sample.substringBefore(":").lowercase()) {
    "bd" -> DrumKickOrange
    "sd" -> DrumSnareCyan
    "hh", "oh" -> DrumHatAmber
    "cp" -> DrumClapMagenta
    "cy" -> DrumCymbalEmerald
    "mt", "lt", "piano", "sawtooth" -> DrumTomIndigo
    else -> SynthCyan
}
