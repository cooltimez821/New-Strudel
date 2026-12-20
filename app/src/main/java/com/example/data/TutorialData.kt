package com.example.data

enum class LessonCategory(val label: String) {
    INTRO("Intro"),
    BASICS("Basics"),
    PATTERNS("Functions"),
    SOUNDS("Sounds"),
    ADVANCED("Advanced"),
    TIMING("Timing"),
    SHORTCUTS("Shortcuts"),
    HELP("Help")
}

data class CodeSnippet(
    val id: String,
    val label: String,
    val code: String
)

data class LessonCardItem(
    val id: String,
    val category: LessonCategory,
    val title: String,
    val description: String,
    val bullets: List<String> = emptyList(),
    val snippets: List<CodeSnippet> = emptyList()
)

data class BuildStep(
    val stepNumber: Int,
    val title: String,
    val explanation: String,
    val code: String
)

enum class ChallengeDifficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    MASTER("Master")
}

data class PracticeChallenge(
    val id: String,
    val difficulty: ChallengeDifficulty,
    val title: String,
    val goal: String,
    val prompt: String,
    val hintCode: String? = null,
    val hintNote: String? = null
)

data class CookbookPattern(
    val id: String,
    val category: String,
    val title: String,
    val code: String
)

data class ShortcutEntry(
    val keys: String,
    val description: String,
    val group: String
)

data class ReplPreset(
    val id: String,
    val title: String,
    val code: String
)

object TutorialRepository {

    val starterBeat = CodeSnippet(
        id = "hero_starter",
        label = "First Strudel Pattern",
        code = """sound("bd hh sd hh")"""
    )

    val sampleReference = listOf(
        "bd" to "Bass drum (kick)",
        "sd" to "Snare drum",
        "hh" to "Hi-hat (closed)",
        "oh" to "Open hi-hat",
        "cp" to "Clap",
        "cy" to "Cymbal",
        "mt" to "Mid tom",
        "lt" to "Low tom"
    )

    val lessons: List<LessonCardItem> = listOf(
        LessonCardItem(
            id = "intro_what",
            category = LessonCategory.INTRO,
            title = "What is Strudel?",
            description = "Strudel is a live-coding environment for creating algorithmic music patterns. Inspired by TidalCycles, it lets you turn concise lines of code into looping rhythms in real time.",
            bullets = listOf(
                "Live Coding: Edit code and hear rhythms update continuously",
                "Pattern-Based: Build rich grooves from compact sequences",
                "Offline Synthesis: Every pattern in this app plays right on your device"
            ),
            snippets = listOf(
                CodeSnippet("intro_1", "Kick, hat, snare, hat", """sound("bd hh sd hh")""")
            )
        ),
        LessonCardItem(
            id = "basics_patterns",
            category = LessonCategory.BASICS,
            title = "Patterns",
            description = "Everything in Strudel is a pattern. Patterns describe sequences of sound events arranged evenly across a musical cycle.",
            snippets = listOf(
                CodeSnippet("b_pat_1", "Simple drum pattern", """// A simple drum pattern
sound("bd sd bd sd")""")
            )
        ),
        LessonCardItem(
            id = "basics_samples",
            category = LessonCategory.BASICS,
            title = "Samples",
            description = "Strudel ships with crisp built-in drum samples you can combine by short name:",
            bullets = sampleReference.map { (k, v) -> "$k — $v" },
            snippets = listOf(
                CodeSnippet("b_samp_1", "Mix drum voices", """// Try different sounds
sound("bd cp hh oh")""")
            )
        ),
        LessonCardItem(
            id = "basics_rests",
            category = LessonCategory.BASICS,
            title = "Rests (~)",
            description = "Use the tilde (~) symbol to insert silence and keep your groove spaced cleanly.",
            snippets = listOf(
                CodeSnippet("b_rest_1", "Pattern with rests", """// Pattern with rests
sound("bd ~ sd ~")""")
            )
        ),
        LessonCardItem(
            id = "basics_variations",
            category = LessonCategory.BASICS,
            title = "Multiple Samples (:n)",
            description = "Pick alternate tones or hits of the same sample bank by adding a colon and index.",
            snippets = listOf(
                CodeSnippet("b_var_1", "Kick variations", """// Different bass drums
sound("bd:0 bd:1 bd:2 bd:3")"""),
                CodeSnippet("b_var_2", "Snare variations", """// Mix different snares
sound("sd:0 sd:1 sd:2 sd:3")""")
            )
        ),
        LessonCardItem(
            id = "func_speed",
            category = LessonCategory.PATTERNS,
            title = "Speed Control",
            description = "Multiply or divide a pattern's tempo inside each cycle using .fast() and .slow().",
            snippets = listOf(
                CodeSnippet("f_spd_1", "Double speed", """// Double speed
sound("bd hh sd hh").fast(2)"""),
                CodeSnippet("f_spd_2", "Half speed", """// Half speed
sound("bd hh sd hh").slow(2)""")
            )
        ),
        LessonCardItem(
            id = "func_rev",
            category = LessonCategory.PATTERNS,
            title = "Reverse & Chance",
            description = "Play a sequence backwards with .rev(), or transform it unpredictably with .sometimes().",
            snippets = listOf(
                CodeSnippet("f_rev_1", "Reversed pattern", """// Reversed pattern
sound("bd hh sd hh").rev()"""),
                CodeSnippet("f_rev_2", "Sometimes reverse", """// Sometimes reverse
sound("bd hh sd hh").sometimes(x => x.rev())""")
            )
        ),
        LessonCardItem(
            id = "func_repeat",
            category = LessonCategory.PATTERNS,
            title = "Repetition (*)",
            description = "Repeat any sound or bracketed group inside a single step using * followed by a count.",
            snippets = listOf(
                CodeSnippet("f_rep_1", "Repeat elements", """// Repeat each element
sound("bd*2 sd hh*3")"""),
                CodeSnippet("f_rep_2", "Complex repetition", """// Complex repetition
sound("bd*2 [sd cp]*2 hh*4")""")
            )
        ),
        LessonCardItem(
            id = "func_subdiv",
            category = LessonCategory.PATTERNS,
            title = "Subdivision ([ ])",
            description = "Square brackets divide one step into equal sub-steps—even nested inside other brackets.",
            snippets = listOf(
                CodeSnippet("f_sub_1", "Subdivide beats", """// Subdivide beats
sound("bd [hh hh] sd [hh oh]")"""),
                CodeSnippet("f_sub_2", "Nested subdivisions", """// Nested subdivisions
sound("bd [hh [cp cp]] sd [hh oh]")""")
            )
        ),
        LessonCardItem(
            id = "sounds_banks",
            category = LessonCategory.SOUNDS,
            title = "Sample Banks",
            description = "Combine numbered variations across different drum and tonal banks.",
            snippets = listOf(
                CodeSnippet("s_bnk_1", "Piano bank", """// Piano samples
sound("piano:0 piano:1 piano:2")"""),
                CodeSnippet("s_bnk_2", "Kick bank", """// Bass drum bank
sound("bd:0 bd:1 bd:2")""")
            )
        ),
        LessonCardItem(
            id = "sounds_fx",
            category = LessonCategory.SOUNDS,
            title = "Reverb (.room)",
            description = "Add spacious ambience to snares, claps, and cymbals using .room(amount).",
            snippets = listOf(
                CodeSnippet("s_fx_1", "Add reverb", """// Add reverb
sound("bd sd").room(0.5)"""),
                CodeSnippet("s_fx_2", "Snare room", """// Reverb effect
sound("sd").room(0.5)""")
            )
        ),
        LessonCardItem(
            id = "sounds_gain",
            category = LessonCategory.SOUNDS,
            title = "Volume (.gain)",
            description = "Balance loud kicks against softer hi-hats by scaling each layer's gain from 0.0 to 1.0.",
            snippets = listOf(
                CodeSnippet("s_gn_1", "Scaled pattern", """// Quiet hi-hats
sound("bd hh*4 sd hh*4").gain(0.7)"""),
                CodeSnippet("s_gn_2", "Dynamic volume", """// Dynamic volume
sound("bd sd").gain(0.8)""")
            )
        ),
        LessonCardItem(
            id = "sounds_pitch",
            category = LessonCategory.SOUNDS,
            title = "Pitch (.speed)",
            description = "Adjust playback speed to pitch drum samples higher or lower.",
            snippets = listOf(
                CodeSnippet("s_pt_1", "Higher pitch", """// Higher pitch
sound("bd sd").speed(1.5)"""),
                CodeSnippet("s_pt_2", "Crisp hi-hats", """// Pitched hi-hats
sound("hh*4").speed(1.2)""")
            )
        ),
        LessonCardItem(
            id = "adv_complex",
            category = LessonCategory.ADVANCED,
            title = "Complex Layered Rhythms",
            description = "Stack sparse kicks, syncopated snares, and textured hi-hats into driving multi-layer grooves.",
            snippets = listOf(
                CodeSnippet("a_cpx_1", "Sparse kick", """// Sparse kick pattern
sound("bd ~ ~ bd ~ ~ bd ~")"""),
                CodeSnippet("a_cpx_2", "Layered rhythms", """// Layered drum rhythms
stack(
  sound("bd ~ ~ bd ~ ~ bd ~"),
  sound("~ sd ~ sd ~ sd ~ ~"),
  sound("hh hh ~ hh hh ~ hh hh").gain(0.4)
)"""),
                CodeSnippet("a_cpx_3", "16-step groove", """// Different drum patterns
stack(
  sound("bd ~ ~ ~ bd ~ ~ ~ bd ~ ~ ~ bd ~ ~ ~"),
  sound("~ ~ sd ~ ~ sd ~ ~ sd ~ ~ sd ~ ~ sd ~"),
  sound("hh ~ hh hh ~ hh hh ~ hh hh ~ hh hh ~ hh ~").gain(0.3)
)""")
            )
        ),
        LessonCardItem(
            id = "adv_transform",
            category = LessonCategory.ADVANCED,
            title = "Pattern Transformations",
            description = "Blend speed changes and random fills to keep loops alive over long performances.",
            snippets = listOf(
                CodeSnippet("a_tr_1", "Random speed burst", """// Random variations
sound("bd sd").sometimes(x => x.fast(2))"""),
                CodeSnippet("a_tr_2", "Gradual room", """// Gradual changes
sound("bd sd").sometimes(x => x.room(0.5))""")
            )
        ),
        LessonCardItem(
            id = "adv_poly",
            category = LessonCategory.ADVANCED,
            title = "Consistent Layering",
            description = "Matching step counts keeps layered patterns locked neatly on the bar line.",
            snippets = listOf(
                CodeSnippet("a_ply_1", "4-step sync", """// Consistent pattern lengths
stack(
  sound("bd sd bd sd"),
  sound("hh hh hh hh").gain(0.45),
  sound("cp ~ cp ~").gain(0.6)
)""")
            )
        ),
        LessonCardItem(
            id = "timing_steps",
            category = LessonCategory.TIMING,
            title = "Counting Steps",
            description = "Every space-separated token (including ~) occupies an equal slice of the cycle.",
            bullets = listOf(
                "4 steps: bd hh sd hh — classic four-beat foundation",
                "8 steps: bd ~ sd ~ bd ~ sd hh — extended phrase",
                "2 steps: bd sd — tight fast alternating loop"
            ),
            snippets = listOf(
                CodeSnippet("t_stp_1", "4-step groove", """sound("bd hh sd hh")"""),
                CodeSnippet("t_stp_2", "8-step groove", """sound("bd ~ sd ~ bd ~ sd hh")"""),
                CodeSnippet("t_stp_3", "2-step loop", """sound("bd sd")""")
            )
        ),
        LessonCardItem(
            id = "timing_sync",
            category = LessonCategory.TIMING,
            title = "Pattern Sync",
            description = "Layering equal step lengths locks downbeats together; mixing 4 against 3 creates shifting polyrhythms.",
            snippets = listOf(
                CodeSnippet("t_snc_1", "Good sync (4 vs 4)", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh hh hh").gain(0.45)
)"""),
                CodeSnippet("t_snc_2", "Polyrhythm drift (4 vs 3)", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh hh").gain(0.45)
)""")
            )
        ),
        LessonCardItem(
            id = "help_audio",
            category = LessonCategory.HELP,
            title = "No Sound / Audio Issues",
            description = "Checklist if playback sounds quiet or unexpectedly paused:",
            bullets = listOf(
                "Verify device media volume is turned up",
                "Use headphones to hear sub-bass kick frequencies clearly",
                "Tap Stop and Play again after making major edits",
                "Check .gain() values aren't set to 0"
            )
        ),
        LessonCardItem(
            id = "help_errors",
            category = LessonCategory.HELP,
            title = "Fixing Pattern Syntax Errors",
            description = "Most syntax errors come from one of these quick typos:",
            bullets = listOf(
                "Use short names: bd, sd, hh, oh, cp, cy, mt, lt",
                "Always wrap patterns in quotes: sound(\"bd hh\")",
                "Wrap arguments in parentheses: sound(...) and stack(...)",
                "Use ~ for rests instead of blank spaces",
                "Close every [ ] bracket and ( ) parenthesis"
            ),
            snippets = listOf(
                CodeSnippet("h_fix_1", "Reliable fallback beat", """sound("bd hh sd hh")""")
            )
        )
    )

    val buildSteps: List<BuildStep> = listOf(
        BuildStep(
            1,
            "Start with a Kick",
            "Every good beat starts with a solid four-on-the-floor kick drum.",
            """sound("bd bd bd bd")"""
        ),
        BuildStep(
            2,
            "Add Some Space",
            "Swap two kicks for rests (~) to give the rhythm breathing room.",
            """sound("bd ~ bd ~")"""
        ),
        BuildStep(
            3,
            "Add a Snare",
            "Place a snare on beats 2 and 4 for the classic backbeat.",
            """sound("bd sd bd sd")"""
        ),
        BuildStep(
            4,
            "Layer with Hi-Hats",
            "Use stack() to play hi-hats simultaneously over the kick and snare.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh hh hh")
)"""
        ),
        BuildStep(
            5,
            "Make Hi-Hats Quieter",
            "Dial back the hi-hats with .gain(0.4) so the kick and snare punch through.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh hh hh").gain(0.4)
)"""
        ),
        BuildStep(
            6,
            "Add Variation",
            "Replace one closed hat with an open hi-hat (oh) for shimmer.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh oh hh").gain(0.4)
)"""
        ),
        BuildStep(
            7,
            "Double the Hi-Hats",
            "Chain .fast(2) onto the hat layer to drive the groove forward.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh oh hh").gain(0.4).fast(2)
)"""
        ),
        BuildStep(
            8,
            "Add Claps & Cymbals",
            "Layer sparse claps on beat 3 and a cymbal accent on beat 4.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh oh hh").gain(0.4).fast(2),
  sound("~ ~ cp ~").gain(0.6),
  sound("~ ~ ~ cy").gain(0.3)
)"""
        ),
        BuildStep(
            9,
            "Add Reverb Effects",
            "Use .room() to give claps and cymbals a natural studio tail.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh oh hh").gain(0.4).fast(2),
  sound("~ ~ cp ~").gain(0.6).room(0.3),
  sound("~ ~ ~ cy").gain(0.3).room(0.5)
)"""
        ),
        BuildStep(
            10,
            "Make it Groove",
            "Finish with .sometimes(x => x.fast(2)) so hi-hats burst unpredictably.",
            """stack(
  sound("bd sd bd sd"),
  sound("hh hh oh hh").gain(0.4).fast(2).sometimes(x => x.fast(2)),
  sound("~ ~ cp ~").gain(0.6).room(0.3),
  sound("~ ~ ~ cy").gain(0.3).room(0.5)
)"""
        )
    )

    val cookbookPatterns: List<CookbookPattern> = listOf(
        CookbookPattern("cb_1", "Basic Beats", "Classic House", """sound("bd ~ sd ~")"""),
        CookbookPattern("cb_2", "Basic Beats", "Four on Floor", """sound("bd bd bd bd")"""),
        CookbookPattern("cb_3", "Basic Beats", "Breakbeat", """sound("bd ~ sd bd ~ sd ~ ~")"""),
        CookbookPattern("cb_4", "Basic Beats", "Hip Hop", """sound("bd ~ sd ~ bd sd ~ ~")"""),

        CookbookPattern("cb_5", "Layered", "Basic Techno", """stack(
  sound("bd bd bd bd"),
  sound("~ ~ sd ~"),
  sound("hh hh hh hh").gain(0.4)
)"""),
        CookbookPattern("cb_6", "Layered", "Garage Beat", """stack(
  sound("bd ~ ~ bd ~ ~ bd ~"),
  sound("~ sd ~ ~ ~ sd ~ sd"),
  sound("hh ~ hh ~ hh ~ hh ~").gain(0.3)
)"""),
        CookbookPattern("cb_7", "Layered", "Drum & Bass", """stack(
  sound("bd ~ ~ ~ bd ~ ~ ~"),
  sound("~ ~ sd ~ ~ ~ sd ~"),
  sound("hh hh ~ hh hh hh ~ hh").gain(0.4)
).fast(2)"""),
        CookbookPattern("cb_8", "Layered", "Minimal House", """stack(
  sound("bd ~ ~ ~ bd ~ ~ ~"),
  sound("~ ~ sd ~ ~ ~ sd ~"),
  sound("~ hh ~ hh ~ hh ~ hh").gain(0.5)
)"""),

        CookbookPattern("cb_9", "Advanced", "Polyrhythm", """stack(
  sound("bd ~ bd ~"),
  sound("~ sd ~ sd ~").fast(4/3),
  sound("hh hh hh").gain(0.4)
)"""),
        CookbookPattern("cb_10", "Advanced", "Swing Beat", """sound("bd [~ hh] sd [hh ~]")"""),
        CookbookPattern("cb_11", "Advanced", "Triplet Feel", """sound("bd ~ ~ sd ~ ~ bd ~ ~ sd ~ ~")"""),
        CookbookPattern("cb_12", "Advanced", "Glitch Beat", """sound("bd sd*2 ~ [bd sd] ~ sd bd ~")"""),

        CookbookPattern("cb_13", "Effects", "Reverb Drums", """stack(
  sound("bd ~ sd ~"),
  sound("~ ~ cp ~").room(0.8),
  sound("hh hh hh hh").gain(0.3).room(0.2)
)"""),
        CookbookPattern("cb_14", "Effects", "Dynamic Volume", """stack(
  sound("bd bd bd bd"),
  sound("hh hh hh hh").gain("0.8 0.3 0.6 0.4")
)"""),
        CookbookPattern("cb_15", "Effects", "Speed Changes", """sound("bd hh sd hh").sometimes(x => x.fast(2))"""),
        CookbookPattern("cb_16", "Effects", "Pitched Drums", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh hh hh").speed("1 1.2 0.8 1.1").gain(0.4)
)"""),

        CookbookPattern("cb_17", "Starters", "Simple Start", """sound("bd hh sd hh")"""),
        CookbookPattern("cb_18", "Starters", "Add Claps", """stack(
  sound("bd hh sd hh"),
  sound("~ ~ cp ~").gain(0.6)
)"""),
        CookbookPattern("cb_19", "Starters", "More Hi-Hats", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh hh hh").gain(0.4)
)"""),
        CookbookPattern("cb_20", "Starters", "Full Kit", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh oh hh").gain(0.4),
  sound("~ ~ cp ~").gain(0.6),
  sound("~ ~ ~ cy").gain(0.3)
)""")
    )

    val challenges: List<PracticeChallenge> = listOf(
        PracticeChallenge("ch_1", ChallengeDifficulty.BEGINNER, "Challenge 1: Basic Beat", "Create a simple 4-step drum pattern", "Try: Kick - Hi-hat - Snare - Hi-hat", """sound("bd hh sd hh")"""),
        PracticeChallenge("ch_2", ChallengeDifficulty.BEGINNER, "Challenge 2: Add Rests", "Create space in your pattern", "Try: Kick - Rest - Snare - Rest", """sound("bd ~ sd ~")"""),
        PracticeChallenge("ch_3", ChallengeDifficulty.BEGINNER, "Challenge 3: Speed It Up", "Play your pattern twice as fast", "Start with sound(\"bd hh sd hh\")", """sound("bd hh sd hh").fast(2)"""),
        PracticeChallenge("ch_4", ChallengeDifficulty.INTERMEDIATE, "Challenge 4: Layer Two Patterns", "Play kick/snare and hi-hats together", "Layer \"bd ~ sd ~\" with \"hh hh hh hh\"", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh hh hh")
)"""),
        PracticeChallenge("ch_5", ChallengeDifficulty.INTERMEDIATE, "Challenge 5: Add Effects", "Make hi-hats quieter using gain", "Start with sound(\"hh hh hh hh\")", """sound("hh hh hh hh").gain(0.4)"""),
        PracticeChallenge("ch_6", ChallengeDifficulty.INTERMEDIATE, "Challenge 6: Repetition", "Make kick play twice per step", "Use bd*2 instead of bd", """sound("bd*2 ~ sd ~")"""),
        PracticeChallenge("ch_7", ChallengeDifficulty.ADVANCED, "Challenge 7: Complex Layering", "Create a full drum kit with 4 layers", "Combine kick, snare, hats, claps, and cymbals", """stack(
  sound("bd ~ sd ~"),
  sound("hh hh hh hh").gain(0.4),
  sound("~ ~ cp ~").gain(0.6),
  sound("~ ~ ~ cy").gain(0.3)
)"""),
        PracticeChallenge("ch_8", ChallengeDifficulty.ADVANCED, "Challenge 8: Random Changes", "Add sometimes() for unpredictability", "Make a beat that sometimes plays faster", """sound("bd hh sd hh").sometimes(x => x.fast(2))"""),
        PracticeChallenge("ch_9", ChallengeDifficulty.ADVANCED, "Challenge 9: Create Your Style", "Combine layers, effects, and timing", "Remix any cookbook beat in the Live REPL", hintNote = "Try adding .room(0.4) or changing hh to oh on the off-beat."),
        PracticeChallenge("ch_10", ChallengeDifficulty.MASTER, "Challenge 10: Live Performance", "Modify a pattern continuously without stopping", "Start playing in the REPL, then swap rests, layers, and effects live!", hintNote = "Edit code in the REPL while playback is running—valid changes apply seamlessly on the next cycle!")
    )

    val shortcuts: List<ShortcutEntry> = listOf(
        ShortcutEntry("Ctrl + Enter", "Play / Execute pattern (desktop REPL)", "REPL"),
        ShortcutEntry("Ctrl + .", "Stop all sounds (panic button)", "REPL"),
        ShortcutEntry("Cmd + Enter", "Play / Execute pattern (Mac)", "REPL"),
        ShortcutEntry("Cmd + .", "Stop all sounds (Mac)", "REPL"),
        ShortcutEntry("Ctrl + A", "Select all text", "Editing"),
        ShortcutEntry("Ctrl + C / V", "Copy and paste code", "Editing"),
        ShortcutEntry("Ctrl + Z", "Undo last edit", "Editing")
    )

    val replPresets: List<ReplPreset> = listOf(
        ReplPreset("p_1", "Basic Beat", """sound("bd hh sd hh")"""),
        ReplPreset("p_2", "Fast Beat", """sound("bd sd").fast(2)"""),
        ReplPreset("p_3", "Quiet Hats", """sound("hh*4").gain(0.6)"""),
        ReplPreset("p_4", "Layered Drums", """stack(
  sound("bd ~ bd ~"),
  sound("~ sd ~ sd"),
  sound("hh*4").gain(0.3)
)"""),
        ReplPreset("p_5", "8-Step Groove", """sound("bd hh sd hh bd hh sd hh")"""),
        ReplPreset("p_6", "Sparse Rhythm", """sound("bd ~ ~ bd ~ ~ bd ~")"""),
        ReplPreset("p_7", "Full Drum Kit", """stack(
  sound("bd sd bd sd"),
  sound("hh hh oh hh").gain(0.4).fast(2),
  sound("~ ~ cp ~").gain(0.6).room(0.3)
)"""),
        ReplPreset("p_8", "Bass Pulse", """sound("bd ~ bd cp")"""),
        ReplPreset("p_9", "Half Speed", """sound("bd sd bd sd").slow(2)"""),
        ReplPreset("p_10", "Live Coding", """sound("bd sd").sometimes(x => x.fast(2))""")
    )
}
