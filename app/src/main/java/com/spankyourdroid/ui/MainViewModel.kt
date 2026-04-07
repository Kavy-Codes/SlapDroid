package com.spankyourdroid.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.spankyourdroid.audio.AudioEngine
import com.spankyourdroid.engine.SafetyMonitor
import com.spankyourdroid.game.AchievementSystem
import com.spankyourdroid.game.GameEngine
import com.spankyourdroid.game.StreakManager
import com.spankyourdroid.haptics.HapticsEngine
import com.spankyourdroid.personality.PersonalityEngine
import com.spankyourdroid.personality.PersonalityMode
import com.spankyourdroid.sensor.ImpactEvent
import com.spankyourdroid.sensor.SensorEngine
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/**
 * Main ViewModel — the central orchestrator connecting all engines to the UI.
 *
 * Data flow:
 * SensorEngine → ImpactEvent → GameEngine (state update)
 *                             → PersonalityEngine (reaction)
 *                             → AudioEngine (play sound)
 *                             → HapticsEngine (vibrate)
 *                             → SafetyMonitor (check)
 *                             → UiState update → Activity observes
 *
 * The ViewModel owns all engine instances and manages their lifecycle
 * through coroutine scopes.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    // === Engine Instances ===
    val sensorEngine = SensorEngine(application)
    val audioEngine = AudioEngine(application)
    val hapticsEngine = HapticsEngine(application)
    private val gameEngine = GameEngine()
    private val personalityEngine = PersonalityEngine()
    private val safetyMonitor = SafetyMonitor()
    private val achievementSystem = AchievementSystem(application)
    private val streakManager = StreakManager(application)

    // === UI State ===
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // === Combo timeout ===
    private var comboTimeoutJob: Job? = null
    private val comboTimeoutMs = 1500L

    // === Rage decay ===
    private var rageDecayJob: Job? = null

    init {
        // Initialize audio
        audioEngine.initialize()

        // Observe sensor impacts
        viewModelScope.launch {
            sensorEngine.impactFlow.collect { event ->
                processImpact(event)
            }
        }

        // Start rage decay loop (~30fps update rate)
        rageDecayJob = viewModelScope.launch {
            while (isActive) {
                delay(33) // ~30fps
                gameEngine.decayRage()
                updateUiFromGameState()
            }
        }

        // Load streak data
        viewModelScope.launch {
            val streak = streakManager.recordPlay()
            gameEngine.setStreak(streak)

            val achievements = achievementSystem.getUnlocked()
            gameEngine.setUnlockedAchievements(achievements)

            updateUiFromGameState()
        }
    }

    /**
     * Process an impact event through all engines and update UI state.
     * This is the main event handler — called for every detected hit.
     */
    private fun processImpact(event: ImpactEvent) {
        // 1. Update game state
        val gameState = gameEngine.processImpact(event)

        // 2. Get personality reaction
        val reaction = personalityEngine.getReaction(
            impactType = event.type,
            rageMeter = gameState.rageMeter,
            comboCount = event.comboCount
        )

        // 3. Play audio
        if (_uiState.value.soundEnabled) {
            audioEngine.playImpact(event.type, event.intensity, reaction.soundCategory)
        }

        // 4. Trigger haptics
        if (_uiState.value.hapticsEnabled) {
            hapticsEngine.onImpact(event.type, event.comboCount, event.intensity)
        }

        // 5. Check safety
        val safetyWarning = safetyMonitor.evaluate(event)

        // 6. Check achievements
        viewModelScope.launch {
            val newAchievements = achievementSystem.evaluateAndUnlock(gameState)
            if (newAchievements.isNotEmpty()) {
                val achievementText = "${newAchievements.first().icon} ${newAchievements.first().title}!"
                _uiState.update { it.copy(achievementText = "🏆 Achievement Unlocked: $achievementText") }

                // Clear achievement text after delay
                delay(4000)
                _uiState.update { it.copy(achievementText = null) }
            }
        }

        // 7. Update UI state
        _uiState.update { current ->
            current.copy(
                comboCount = event.comboCount,
                rageMeter = gameState.rageMeter,
                level = gameState.level,
                xp = gameState.xp,
                xpToNext = gameState.xpToNextLevel,
                totalHits = gameState.totalHits,
                reactionText = reaction.text,
                showReaction = true,
                screenShake = reaction.animationType.name != "PULSE",
                showCrack = reaction.animationType.name == "CRACK" || reaction.animationType.name == "EXPLOSION",
                animationType = reaction.animationType,
                comboTier = ComboTier.fromCombo(event.comboCount),
                safetyWarning = safetyWarning?.message
            )
        }

        // 8. Reset combo timeout
        resetComboTimeout()
    }

    /**
     * Reset the combo timeout timer.
     * If no hit arrives within comboTimeoutMs, combo resets.
     */
    private fun resetComboTimeout() {
        comboTimeoutJob?.cancel()
        comboTimeoutJob = viewModelScope.launch {
            delay(comboTimeoutMs)
            gameEngine.resetCombo()
            sensorEngine.resetCombo()
            _uiState.update { it.copy(comboCount = 0) }
        }
    }

    /**
     * Update UI state from game engine state (for rage decay).
     */
    private fun updateUiFromGameState() {
        val gameState = gameEngine.state.value
        _uiState.update { current ->
            current.copy(rageMeter = gameState.rageMeter)
        }
    }

    // === Settings ===

    fun setPersonality(mode: PersonalityMode) {
        personalityEngine.setMode(mode)
        _uiState.update { it.copy(currentPersonality = mode) }
    }

    fun setSensitivity(value: Float) {
        sensorEngine.setSensitivity(value)
        _uiState.update { it.copy(sensitivity = value) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        audioEngine.setEnabled(enabled)
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        hapticsEngine.setEnabled(enabled)
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    fun setVibrationStrength(strength: Float) {
        hapticsEngine.setStrength(strength)
        _uiState.update { it.copy(vibrationStrength = strength) }
    }

    fun dismissSafetyWarning() {
        _uiState.update { it.copy(safetyWarning = null) }
    }

    fun getPersonalityModes(): List<PersonalityMode> = personalityEngine.getAvailableModes()

    fun getShareText(): String {
        val state = _uiState.value
        return "I just hit a ${state.comboCount}x combo at Level ${state.level} in SpankYourDroid! 🔥 Can you beat that?"
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        hapticsEngine.cancelAll()
        rageDecayJob?.cancel()
        comboTimeoutJob?.cancel()
    }
}
