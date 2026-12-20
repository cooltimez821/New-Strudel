package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.audio.AudioPlaybackState
import com.example.audio.ParseResult
import com.example.audio.StrudelAudioEngine
import com.example.audio.StrudelParser
import com.example.data.LessonCategory
import com.example.data.TutorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainUiState(
    val selectedDestination: AppDestination = AppDestination.LEARN,
    val selectedLessonCategory: LessonCategory? = null,
    val selectedCookbookCategory: String = "All",
    val cookbookTab: Int = 0, // 0 = Patterns, 1 = Challenges
    val completedBuildSteps: Set<Int> = emptySet(),
    val expandedHints: Set<String> = emptySet(),
    val replCode: String = TutorialRepository.replPresets.first().code,
    val replParseError: String? = null,
    val replParsedResult: ParseResult.Success? = StrudelParser.parse(TutorialRepository.replPresets.first().code) as? ParseResult.Success,
    val lastCopiedId: String? = null
)

enum class AppDestination(val route: String) {
    LEARN("learn"),
    BUILD("build"),
    COOKBOOK("cookbook"),
    REPL("repl")
}

class MainViewModel : ViewModel() {

    val audioEngine = StrudelAudioEngine()
    val playbackState: StateFlow<AudioPlaybackState> = audioEngine.state

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(selectedDestination = destination) }
    }

    fun selectLessonCategory(category: LessonCategory?) {
        _uiState.update { it.copy(selectedLessonCategory = category) }
    }

    fun selectCookbookCategory(category: String) {
        _uiState.update { it.copy(selectedCookbookCategory = category) }
    }

    fun selectCookbookTab(tab: Int) {
        _uiState.update { it.copy(cookbookTab = tab) }
    }

    fun toggleBuildStepComplete(stepNumber: Int) {
        _uiState.update { state ->
            val next = if (stepNumber in state.completedBuildSteps) {
                state.completedBuildSteps - stepNumber
            } else {
                state.completedBuildSteps + stepNumber
            }
            state.copy(completedBuildSteps = next)
        }
    }

    fun toggleChallengeHint(challengeId: String) {
        _uiState.update { state ->
            val next = if (challengeId in state.expandedHints) {
                state.expandedHints - challengeId
            } else {
                state.expandedHints + challengeId
            }
            state.copy(expandedHints = next)
        }
    }

    fun updateReplCode(newCode: String) {
        val parse = StrudelParser.parse(newCode)
        _uiState.update {
            it.copy(
                replCode = newCode,
                replParseError = (parse as? ParseResult.Error)?.message,
                replParsedResult = (parse as? ParseResult.Success) ?: it.replParsedResult
            )
        }
        audioEngine.updateLiveCodeIfPlaying(REPL_PLAY_ID, newCode)
    }

    fun loadIntoRepl(code: String, autoPlay: Boolean = false) {
        updateReplCode(code)
        _uiState.update { it.copy(selectedDestination = AppDestination.REPL) }
        if (autoPlay) {
            audioEngine.play(REPL_PLAY_ID, code)
        }
    }

    fun togglePlayRepl() {
        audioEngine.togglePlay(REPL_PLAY_ID, _uiState.value.replCode)
    }

    fun togglePlayPattern(patternId: String, code: String) {
        audioEngine.togglePlay(patternId, code)
    }

    fun stopAudio() {
        audioEngine.stop()
    }

    fun setBpm(bpm: Int) {
        audioEngine.setBpm(bpm)
    }

    fun markCopied(id: String) {
        _uiState.update { it.copy(lastCopiedId = id) }
    }

    override fun onCleared() {
        audioEngine.release()
        super.onCleared()
    }

    companion object {
        const val REPL_PLAY_ID = "live_repl_editor"
    }
}
