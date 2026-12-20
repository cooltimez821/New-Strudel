package com.example.audio

import kotlin.random.Random

data class StrudelEvent(
    val sample: String,
    val variation: Int,
    val startFraction: Double,
    val gain: Float = 0.85f,
    val speed: Float = 1.0f,
    val room: Float = 0.0f
)

data class ParsedTrack(
    val label: String,
    val baseEvents: List<StrudelEvent>,
    val speedFactor: Double = 1.0,
    val reversed: Boolean = false,
    val gainPattern: List<Float> = listOf(1.0f),
    val pitchPattern: List<Float> = listOf(1.0f),
    val room: Float = 0.0f,
    val sometimesFast: Boolean = false,
    val sometimesRev: Boolean = false,
    val sometimesRoom: Float? = null,
    val stepCount: Int = 4
)

sealed interface ParseResult {
    data class Success(
        val tracks: List<ParsedTrack>,
        val globalSpeedFactor: Double = 1.0
    ) : ParseResult

    data class Error(val message: String) : ParseResult
}

/**
 * Lightweight parser for Strudel mini-notation & drum patterns:
 * - sound("bd hh sd hh")
 * - stack(sound("..."), sound("..."))
 * - rests (~), repetitions (*n), sample variations (:n), nested groups ([...])
 * - chained modifiers: .fast(n), .slow(n), .rev(), .gain(x | "..."), .speed(x | "..."), .room(x), .sometimes(x => ...)
 */
object StrudelParser {

    fun parse(rawCode: String): ParseResult {
        val cleaned = stripComments(rawCode).trim()
        if (cleaned.isEmpty()) {
            return ParseResult.Error("Enter a pattern such as sound(\"bd hh sd hh\")")
        }

        return try {
            if (cleaned.startsWith("stack(")) {
                val closeIdx = findMatchingParen(cleaned, cleaned.indexOf('('))
                if (closeIdx == -1) {
                    return ParseResult.Error("Missing closing ')' for stack(...) expression")
                }
                val inner = cleaned.substring(cleaned.indexOf('(') + 1, closeIdx)
                val trailing = cleaned.substring(closeIdx + 1).trim()
                val globalSpeed = parseGlobalSpeed(trailing)
                val globalRev = trailing.contains(".rev()")

                val argStrings = splitTopLevelArgs(inner).filter { it.isNotBlank() }
                if (argStrings.isEmpty()) {
                    return ParseResult.Error("stack() needs at least one sound(\"...\") layer")
                }
                val tracks = argStrings.map { arg ->
                    val track = parseSingleSoundChain(arg.trim())
                        ?: return ParseResult.Error("Could not parse layer: ${arg.trim().take(36)}")
                    if (globalRev) track.copy(reversed = !track.reversed) else track
                }
                ParseResult.Success(tracks = tracks, globalSpeedFactor = globalSpeed)
            } else {
                val track = parseSingleSoundChain(cleaned)
                    ?: return ParseResult.Error("Start your pattern with sound(\"bd hh sd hh\") or stack(...)")
                ParseResult.Success(tracks = listOf(track), globalSpeedFactor = 1.0)
            }
        } catch (e: Exception) {
            ParseResult.Error(e.message ?: "Invalid Strudel syntax")
        }
    }

    fun evaluateCycleEvents(parsed: ParseResult.Success, cycleIndex: Int): List<StrudelEvent> {
        val events = mutableListOf<StrudelEvent>()
        val rng = Random(cycleIndex * 31L + 7L)

        for (track in parsed.tracks) {
            val applyFast = track.sometimesFast && rng.nextBoolean()
            val applyRev = track.sometimesRev && rng.nextBoolean()
            val effectiveRoom = if (track.sometimesRoom != null && rng.nextBoolean()) {
                track.sometimesRoom
            } else {
                track.room
            }

            val totalFactor = (track.speedFactor * parsed.globalSpeedFactor * if (applyFast) 2.0 else 1.0)
                .coerceIn(0.125, 8.0)
            val shouldReverse = track.reversed xor applyRev

            if (totalFactor >= 1.0) {
                val reps = totalFactor.toInt().coerceAtLeast(1)
                val fractional = totalFactor - reps
                for (r in 0 until reps) {
                    val baseOffset = r.toDouble() / totalFactor
                    emitTransformed(track, baseOffset, 1.0 / totalFactor, shouldReverse, effectiveRoom, events)
                }
                if (fractional > 0.01) {
                    val baseOffset = reps.toDouble() / totalFactor
                    track.baseEvents.forEachIndexed { idx, ev ->
                        val localStart = if (shouldReverse) (1.0 - ev.startFraction - 0.001).coerceIn(0.0, 0.999) else ev.startFraction
                        val pos = baseOffset + localStart / totalFactor
                        if (pos < 1.0) {
                            val g = track.gainPattern[idx % track.gainPattern.size]
                            val sp = track.pitchPattern[idx % track.pitchPattern.size]
                            events += ev.copy(
                                startFraction = pos,
                                gain = (ev.gain * g).coerceIn(0.0f, 1.4f),
                                speed = (ev.speed * sp).coerceIn(0.25f, 4.0f),
                                room = effectiveRoom
                            )
                        }
                    }
                }
            } else {
                // Slow factor < 1: span across multiple cycles
                val spanCycles = (1.0 / totalFactor).coerceAtLeast(1.0)
                val cycleStart = (cycleIndex % spanCycles.toInt().coerceAtLeast(1)).toDouble() / spanCycles
                val cycleEnd = cycleStart + (1.0 / spanCycles)
                track.baseEvents.forEachIndexed { idx, ev ->
                    val localStart = if (shouldReverse) (1.0 - ev.startFraction - 0.001).coerceIn(0.0, 0.999) else ev.startFraction
                    if (localStart >= cycleStart && localStart < cycleEnd) {
                        val pos = ((localStart - cycleStart) * spanCycles).coerceIn(0.0, 0.999)
                        val g = track.gainPattern[idx % track.gainPattern.size]
                        val sp = track.pitchPattern[idx % track.pitchPattern.size]
                        events += ev.copy(
                            startFraction = pos,
                            gain = (ev.gain * g).coerceIn(0.0f, 1.4f),
                            speed = (ev.speed * sp).coerceIn(0.25f, 4.0f),
                            room = effectiveRoom
                        )
                    }
                }
            }
        }
        return events.sortedBy { it.startFraction }
    }

    private fun emitTransformed(
        track: ParsedTrack,
        offset: Double,
        scale: Double,
        reverse: Boolean,
        room: Float,
        out: MutableList<StrudelEvent>
    ) {
        track.baseEvents.forEachIndexed { idx, ev ->
            val localPos = if (reverse) (1.0 - ev.startFraction - (1.0 / (track.stepCount * 2.0))).coerceIn(0.0, 0.999) else ev.startFraction
            val pos = (offset + localPos * scale).coerceIn(0.0, 0.999)
            val g = track.gainPattern[idx % track.gainPattern.size]
            val sp = track.pitchPattern[idx % track.pitchPattern.size]
            out += ev.copy(
                startFraction = pos,
                gain = (ev.gain * g).coerceIn(0.0f, 1.4f),
                speed = (ev.speed * sp).coerceIn(0.25f, 4.0f),
                room = room
            )
        }
    }

    private fun parseSingleSoundChain(expr: String): ParsedTrack? {
        val soundRegex = Regex("""(?:sound|s)\s*\(\s*["']([^"']*)["']\s*\)""")
        val match = soundRegex.find(expr) ?: return null
        val patternText = match.groupValues[1].trim()
        if (patternText.isEmpty()) return null

        val trailing = expr.substring(match.range.last + 1)
        val tokens = tokenizeMiniNotation(patternText)
        val events = mutableListOf<StrudelEvent>()
        expandSequence(tokens, 0.0, 1.0, events)

        val stepCount = tokens.size.coerceAtLeast(1)
        var speedFactor = 1.0
        var reversed = false
        var gainPattern = listOf(1.0f)
        var pitchPattern = listOf(1.0f)
        var room = 0.0f
        var sometimesFast = false
        var sometimesRev = false
        var sometimesRoom: Float? = null

        Regex("""\.fast\(\s*([^)]+)\s*\)""").findAll(trailing).forEach {
            speedFactor *= parseFractionOrDouble(it.groupValues[1]) ?: 1.0
        }
        Regex("""\.slow\(\s*([^)]+)\s*\)""").findAll(trailing).forEach {
            val d = parseFractionOrDouble(it.groupValues[1]) ?: 1.0
            if (d != 0.0) speedFactor /= d
        }
        if (trailing.contains(".rev()")) {
            reversed = true
        }
        Regex("""\.gain\(\s*["']?([^"')]+)["']?\s*\)""").findAll(trailing).forEach {
            val vals = it.groupValues[1].trim().split(Regex("\\s+")).mapNotNull { v -> v.toFloatOrNull() }
            if (vals.isNotEmpty()) gainPattern = vals
        }
        Regex("""\.speed\(\s*["']?([^"')]+)["']?\s*\)""").findAll(trailing).forEach {
            val vals = it.groupValues[1].trim().split(Regex("\\s+")).mapNotNull { v -> v.toFloatOrNull() }
            if (vals.isNotEmpty()) pitchPattern = vals
        }
        Regex("""\.room\(\s*([0-9.]+)\s*\)""").findAll(trailing).forEach {
            room = (it.groupValues[1].toFloatOrNull() ?: 0f).coerceIn(0f, 1f)
        }
        Regex("""\.sometimes\(([^)]+)\)""").findAll(trailing).forEach {
            val body = it.groupValues[1]
            if (body.contains("fast")) sometimesFast = true
            if (body.contains("rev")) sometimesRev = true
            val rm = Regex("""room\(\s*([0-9.]+)\s*\)""").find(body)
            if (rm != null) sometimesRoom = rm.groupValues[1].toFloatOrNull()?.coerceIn(0f, 1f)
        }

        // If .sometimes() appears with .fast inside trailing regex missing closing paren
        if (trailing.contains("sometimes(") && trailing.contains(".fast(") && !sometimesFast) {
            if (Regex("""sometimes\([^)]*fast""").containsMatchIn(trailing)) {
                sometimesFast = true
            }
        }

        val primaryLabel = events.map { it.sample }.distinct().joinToString("/")
            .ifEmpty { "rest" }

        return ParsedTrack(
            label = primaryLabel,
            baseEvents = events,
            speedFactor = speedFactor.coerceIn(0.125, 8.0),
            reversed = reversed,
            gainPattern = gainPattern,
            pitchPattern = pitchPattern,
            room = room,
            sometimesFast = sometimesFast,
            sometimesRev = sometimesRev,
            sometimesRoom = sometimesRoom,
            stepCount = stepCount
        )
    }

    private fun parseGlobalSpeed(trailing: String): Double {
        var factor = 1.0
        Regex("""\.fast\(\s*([^)]+)\s*\)""").findAll(trailing).forEach {
            factor *= parseFractionOrDouble(it.groupValues[1]) ?: 1.0
        }
        Regex("""\.slow\(\s*([^)]+)\s*\)""").findAll(trailing).forEach {
            val d = parseFractionOrDouble(it.groupValues[1]) ?: 1.0
            if (d != 0.0) factor /= d
        }
        return factor.coerceIn(0.125, 8.0)
    }

    private fun parseFractionOrDouble(raw: String): Double? {
        val trimmed = raw.trim()
        if (trimmed.contains('/')) {
            val parts = trimmed.split('/')
            if (parts.size == 2) {
                val n = parts[0].trim().toDoubleOrNull()
                val d = parts[1].trim().toDoubleOrNull()
                if (n != null && d != null && d != 0.0) return n / d
            }
        }
        return trimmed.toDoubleOrNull()
    }

    private sealed interface MiniToken {
        data class Atom(val text: String, val repeat: Int = 1) : MiniToken
        data class Group(val tokens: List<MiniToken>, val repeat: Int = 1) : MiniToken
    }

    private fun tokenizeMiniNotation(input: String): List<MiniToken> {
        val result = mutableListOf<MiniToken>()
        var i = 0
        while (i < input.length) {
            while (i < input.length && input[i].isWhitespace()) i++
            if (i >= input.length) break

            if (input[i] == '[') {
                val close = findMatchingBracket(input, i)
                if (close == -1) {
                    throw IllegalArgumentException("Unclosed '[' bracket in pattern")
                }
                val inner = input.substring(i + 1, close)
                i = close + 1
                val repeat = readRepeatSuffix(input, i)
                i = repeat.second
                result += MiniToken.Group(tokenizeMiniNotation(inner), repeat.first)
            } else {
                val start = i
                while (i < input.length && !input[i].isWhitespace() && input[i] != '[' && input[i] != ']') {
                    i++
                }
                val raw = input.substring(start, i)
                val starIdx = raw.indexOf('*')
                if (starIdx != -1) {
                    val base = raw.substring(0, starIdx)
                    val mult = raw.substring(starIdx + 1).toIntOrNull()?.coerceIn(1, 16) ?: 1
                    result += MiniToken.Atom(base, mult)
                } else {
                    result += MiniToken.Atom(raw, 1)
                }
            }
        }
        return result
    }

    private fun readRepeatSuffix(input: String, startIndex: Int): Pair<Int, Int> {
        var i = startIndex
        if (i < input.length && input[i] == '*') {
            i++
            val numStart = i
            while (i < input.length && input[i].isDigit()) i++
            val mult = input.substring(numStart, i).toIntOrNull()?.coerceIn(1, 16) ?: 1
            return mult to i
        }
        return 1 to startIndex
    }

    private fun expandSequence(
        tokens: List<MiniToken>,
        start: Double,
        duration: Double,
        out: MutableList<StrudelEvent>
    ) {
        if (tokens.isEmpty()) return
        val slotDuration = duration / tokens.size
        tokens.forEachIndexed { idx, token ->
            val slotStart = start + idx * slotDuration
            when (token) {
                is MiniToken.Atom -> {
                    val subDur = slotDuration / token.repeat
                    repeat(token.repeat) { r ->
                        val raw = token.text.trim()
                        if (raw != "~" && raw.isNotEmpty()) {
                            val parts = raw.split(':')
                            val sample = parts[0].lowercase()
                            val variation = parts.getOrNull(1)?.toIntOrNull() ?: 0
                            out += StrudelEvent(
                                sample = sample,
                                variation = variation,
                                startFraction = slotStart + r * subDur
                            )
                        }
                    }
                }
                is MiniToken.Group -> {
                    val subDur = slotDuration / token.repeat
                    repeat(token.repeat) { r ->
                        expandSequence(token.tokens, slotStart + r * subDur, subDur, out)
                    }
                }
            }
        }
    }

    private fun stripComments(code: String): String =
        code.lines()
            .joinToString("\n") { line ->
                val idx = line.indexOf("//")
                if (idx != -1) line.substring(0, idx) else line
            }

    private fun findMatchingParen(s: String, openIdx: Int): Int {
        var depth = 0
        for (i in openIdx until s.length) {
            when (s[i]) {
                '(' -> depth++
                ')' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    private fun findMatchingBracket(s: String, openIdx: Int): Int {
        var depth = 0
        for (i in openIdx until s.length) {
            when (s[i]) {
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    private fun splitTopLevelArgs(s: String): List<String> {
        val args = mutableListOf<String>()
        var depth = 0
        var inQuote: Char? = null
        var start = 0
        for (i in s.indices) {
            val c = s[i]
            if (inQuote != null) {
                if (c == inQuote) inQuote = null
            } else {
                when (c) {
                    '"', '\'' -> inQuote = c
                    '(' -> depth++
                    ')' -> depth--
                    ',' -> if (depth == 0) {
                        args += s.substring(start, i)
                        start = i + 1
                    }
                }
            }
        }
        args += s.substring(start)
        return args
    }
}
