package com.spankyourdroid.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.spankyourdroid.R
import com.spankyourdroid.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

/**
 * Main Activity — the single-screen, immersive impact experience.
 *
 * Responsibilities:
 * - Manages sensor lifecycle (start in onResume, stop in onPause)
 * - Observes ViewModel UiState and renders all visual changes
 * - Handles settings button → BottomSheet
 * - Handles share button → Intent
 * - Shows safety warning dialogs
 *
 * The Activity is purely a render layer — all logic lives in the ViewModel.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeUiState()
    }

    override fun onResume() {
        super.onResume()
        viewModel.sensorEngine.start()
    }

    override fun onPause() {
        super.onPause()
        viewModel.sensorEngine.stop()
    }

    /**
     * Set up button click listeners.
     */
    private fun setupClickListeners() {
        // Settings button → show bottom sheet
        binding.settingsButton.setOnClickListener {
            SettingsSheet().show(supportFragmentManager, SettingsSheet.TAG)
        }

        // Share button → share intent
        binding.shareButton.setOnClickListener {
            shareScore()
        }
    }

    /**
     * Observe ViewModel UiState and update all UI elements.
     * Uses lifecycleScope + repeatOnLifecycle for proper lifecycle handling.
     */
    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    /**
     * Render the complete UI state. Called on every state change.
     * Optimized to only trigger animations/effects on actual changes.
     */
    private var lastComboCount = 0
    private var lastReactionText = ""
    private var lastSafetyWarning: String? = null

    private fun renderState(state: UiState) {
        // === Combo Counter ===
        if (state.comboCount > 0) {
            binding.comboCounter.text = state.comboCount.toString()
            binding.comboLabel.alpha = 1f
            binding.tapHint.alpha = 0f

            // Combo pop animation on change
            if (state.comboCount != lastComboCount) {
                ScreenEffects.comboPopEffect(binding.comboCounter)
            }

            // Combo tier color
            val comboColor = when (state.comboTier) {
                ComboTier.NORMAL -> R.color.combo_normal
                ComboTier.HOT -> R.color.combo_hot
                ComboTier.FIRE -> R.color.combo_fire
                ComboTier.INSANE -> R.color.combo_insane
            }
            binding.comboCounter.setTextColor(ContextCompat.getColor(this, comboColor))

        } else {
            binding.comboCounter.text = "0"
            binding.comboCounter.setTextColor(ContextCompat.getColor(this, R.color.combo_normal))
            binding.comboLabel.alpha = 0f
            binding.tapHint.alpha = 1f
        }
        lastComboCount = state.comboCount

        // === Rage Meter ===
        binding.rageMeter.progress = state.rageMeter.toInt()
        binding.ragePercent.text = "${state.rageMeter.toInt()}%"

        // === Level & XP ===
        binding.levelText.text = "LVL ${state.level}"
        binding.xpBar.max = state.xpToNext
        binding.xpBar.progress = state.xp

        // === Personality Label ===
        binding.personalityLabel.text = "${state.currentPersonality.emoji} ${state.currentPersonality.displayName.uppercase()} MODE"

        // === Reaction Text ===
        if (state.showReaction && state.reactionText != lastReactionText) {
            ScreenEffects.showReactionText(binding.reactionText, state.reactionText)
            lastReactionText = state.reactionText
        }

        // === Visual Effects ===
        if (state.comboCount > lastComboCount || (state.showReaction && state.reactionText != lastReactionText)) {
            // Determine intensity for effects (normalize combo)
            val effectIntensity = (state.comboCount / 50f).coerceIn(0.3f, 1f)

            ScreenEffects.triggerEffect(
                animationType = state.animationType,
                container = binding.mainContainer,
                crackOverlay = binding.crackOverlay,
                glowCircle = binding.glowCircle,
                intensity = effectIntensity
            )
        }

        // === Achievement Toast ===
        state.achievementText?.let { text ->
            ScreenEffects.showAchievementToast(binding.achievementToast, text)
        }

        // === Safety Warning ===
        if (state.safetyWarning != null && state.safetyWarning != lastSafetyWarning) {
            showSafetyWarning(state.safetyWarning)
            lastSafetyWarning = state.safetyWarning
        }
    }

    /**
     * Show a safety warning dialog.
     */
    private fun showSafetyWarning(message: String) {
        AlertDialog.Builder(this, com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
            .setTitle(getString(R.string.safety_warning_title))
            .setMessage(message)
            .setPositiveButton(getString(R.string.safety_ok)) { dialog, _ ->
                dialog.dismiss()
                viewModel.dismissSafetyWarning()
            }
            .setCancelable(false)
            .show()
    }

    /**
     * Share the current score via Android share sheet.
     */
    private fun shareScore() {
        val shareText = viewModel.getShareText()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_title)))
    }
}
