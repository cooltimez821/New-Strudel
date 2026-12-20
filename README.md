# Learn Strudel (Android)

An interactive Android tutorial and offline live-coding playground for **Strudel** drum patterns, built with **Kotlin** and **Jetpack Compose**.

## Features

- **Learn**: Hero studio banner, quick starter beat, category filter chips, lessons covering patterns, samples, rests, variations, speed, reverse, repetition, subdivision, effects, timing, shortcuts, and troubleshooting.
- **Build**: 10-step progressive drum track builder with completion tracking, instant auditioning, and mini step visualizer.
- **Cookbook**: 20 proven patterns organized by style plus 10 guided practice challenges with expandable solution hints.
- **Live REPL**: Offline Strudel pattern editor, real-time 16-step drum sequencer matrix, BPM tempo slider (60–190 BPM), 10 quick presets, copy-to-clipboard, and quick link to `strudel.cc`.
- **On-Device Audio Engine**: Synthesizes drum voices (`bd`, `sd`, `hh`, `oh`, `cp`, `cy`, `mt`, `lt`, `piano`) with pitch, gain, `.room()` feedback reverb, `.fast()`, `.slow()`, `.rev()`, and `.sometimes()` modifiers via Android `AudioTrack`.

## Project Structure

- `app/src/main/java/com/example/audio/` — `StrudelParser.kt` and `StrudelAudioEngine.kt`
- `app/src/main/java/com/example/data/` — `TutorialData.kt`
- `app/src/main/java/com/example/ui/components/` — `CodePatternCard.kt`, `StepSequencerGrid.kt`
- `app/src/main/java/com/example/ui/screens/` — `LearnScreen.kt`, `BuildScreen.kt`, `CookbookScreen.kt`, `ReplScreen.kt`
- `app/src/main/java/com/example/ui/theme/` — `Color.kt`, `Type.kt`, `Theme.kt`
- `app/src/main/java/com/example/MainActivity.kt` — Adaptive `NavigationBar`/`NavigationRail` shell

## Build

Requires JDK 21 and Android SDK 36. Run:

```bash
./gradlew assembleDebug
```
