package com.spankyourdroid.ui

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import com.spankyourdroid.R
import com.spankyourdroid.personality.AnimationType

/**
 * Utility class for visual screen effects.
 *
 * All effects are designed for 60fps smoothness:
 * - Screen shake: physical translation animation on the main container
 * - Crack overlay: fade-in vector drawable with timeout
 * - Pulse glow: scaling/alpha animation on glow circle
 * - Combo pop: overshoot scale animation on combo counter
 * - Reaction text: fade-in/out with slide
 */
object ScreenEffects {

    /**
     * Apply screen shake to a container view.
     * Uses XML animation resource for consistent timing.
     */
    fun shakeScreen(container: View) {
        val anim = AnimationUtils.loadAnimation(container.context, R.anim.screen_shake)
        container.startAnimation(anim)
    }

    /**
     * Show the crack overlay with fade-in, then auto-fade-out after delay.
     */
    fun showCrack(crackOverlay: ImageView, durationMs: Long = 2000L) {
        crackOverlay.alpha = 0f
        crackOverlay.visibility = View.VISIBLE

        // Fade in
        crackOverlay.animate()
            .alpha(0.7f)
            .setDuration(150)
            .withEndAction {
                // Hold, then fade out
                crackOverlay.animate()
                    .alpha(0f)
                    .setStartDelay(durationMs)
                    .setDuration(500)
                    .withEndAction {
                        crackOverlay.visibility = View.GONE
                    }
                    .start()
            }
            .start()
    }

    /**
     * Pulse glow effect on the glow circle ImageView.
     */
    fun pulseGlow(glowCircle: ImageView, intensity: Float = 1f) {
        val scale = 0.8f + (intensity * 0.4f)
        val alpha = 0.3f + (intensity * 0.5f)

        glowCircle.animate().cancel()

        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, scale)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, scale)
        val alphaHolder = PropertyValuesHolder.ofFloat(View.ALPHA, alpha)

        ObjectAnimator.ofPropertyValuesHolder(glowCircle, scaleX, scaleY, alphaHolder).apply {
            duration = 200
            interpolator = OvershootInterpolator(1.5f)
            start()
        }

        // Fade back
        glowCircle.postDelayed({
            glowCircle.animate()
                .alpha(0f)
                .scaleX(0.5f)
                .scaleY(0.5f)
                .setDuration(600)
                .start()
        }, 300)
    }

    /**
     * Pop animation on the combo counter text.
     */
    fun comboPopEffect(comboText: TextView) {
        comboText.animate().cancel()
        comboText.scaleX = 0.5f
        comboText.scaleY = 0.5f

        comboText.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(200)
            .setInterpolator(OvershootInterpolator(2.0f))
            .start()
    }

    /**
     * Show reaction text with fade-in, hold, then fade-out.
     */
    fun showReactionText(textView: TextView, text: String, holdMs: Long = 1500L) {
        textView.animate().cancel()
        textView.text = text
        textView.alpha = 0f
        textView.translationY = 20f

        textView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(150)
            .withEndAction {
                textView.animate()
                    .alpha(0f)
                    .translationY(-10f)
                    .setStartDelay(holdMs)
                    .setDuration(300)
                    .start()
            }
            .start()
    }

    /**
     * Show achievement toast with gold glow fade-in.
     */
    fun showAchievementToast(textView: TextView, text: String) {
        textView.animate().cancel()
        textView.text = text
        textView.alpha = 0f
        textView.scaleX = 0.8f
        textView.scaleY = 0.8f

        textView.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(300)
            .setInterpolator(OvershootInterpolator(1.5f))
            .withEndAction {
                textView.animate()
                    .alpha(0f)
                    .setStartDelay(3000)
                    .setDuration(500)
                    .start()
            }
            .start()
    }

    /**
     * Trigger the appropriate visual effect based on AnimationType.
     */
    fun triggerEffect(
        animationType: AnimationType,
        container: View,
        crackOverlay: ImageView,
        glowCircle: ImageView,
        intensity: Float = 1f
    ) {
        when (animationType) {
            AnimationType.PULSE -> {
                pulseGlow(glowCircle, intensity)
            }
            AnimationType.SHAKE -> {
                shakeScreen(container)
                pulseGlow(glowCircle, intensity)
            }
            AnimationType.CRACK -> {
                shakeScreen(container)
                showCrack(crackOverlay)
                pulseGlow(glowCircle, intensity)
            }
            AnimationType.EXPLOSION -> {
                shakeScreen(container)
                showCrack(crackOverlay, 3000L)
                pulseGlow(glowCircle, 1f)
            }
        }
    }
}
