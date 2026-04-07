package com.spankyourdroid.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.spankyourdroid.sensor.ImpactType

/**
 * Low-latency audio engine using SoundPool.
 *
 * Features:
 * - Pre-loads all sounds on initialization for zero-latency playback
 * - Pitch variation based on impact intensity (0.8–1.4x)
 * - Volume scaling based on intensity
 * - Randomized sound selection from pools
 * - Layered playback (impact + voice simultaneously)
 * - Sound enable/disable toggle
 *
 * Max simultaneous streams: 10 (handles combo-rapid-fire scenarios)
 */
class AudioEngine(private val context: Context) {

    companion object {
        private const val MAX_STREAMS = 10
        private const val MIN_PITCH = 0.8f
        private const val MAX_PITCH = 1.4f
        private const val BASE_VOLUME = 0.8f
    }

    private var soundPool: SoundPool? = null
    private val loadedSounds = mutableMapOf<Int, Int>() // resId → soundPool ID
    private var isEnabled = true
    private var isLoaded = false

    /**
     * Initialize SoundPool and pre-load all sound assets.
     * Call once during Activity.onCreate().
     */
    fun initialize() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool?.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                isLoaded = true
            }
        }

        // Pre-load all sound categories
        preloadSounds()
    }

    /**
     * Load all sounds from SoundBank into the SoundPool.
     */
    private fun preloadSounds() {
        val pool = soundPool ?: return

        for (category in SoundBank.SoundCategory.entries) {
            for (impactType in ImpactType.entries) {
                val resIds = SoundBank.getSounds(category, impactType)
                for (resId in resIds) {
                    if (resId !in loadedSounds) {
                        try {
                            val soundId = pool.load(context, resId, 1)
                            loadedSounds[resId] = soundId
                        } catch (e: Exception) {
                            // Sound resource not found — skip gracefully
                        }
                    }
                }
            }
        }
    }

    /**
     * Play an impact sound with intensity-based pitch and volume variation.
     *
     * @param impactType Impact classification
     * @param intensity Raw magnitude for pitch/volume calculation
     * @param soundCategory Optional override for sound category
     */
    fun playImpact(
        impactType: ImpactType,
        intensity: Float,
        soundCategory: String = "impact"
    ) {
        if (!isEnabled) return
        val pool = soundPool ?: return

        // Determine category
        val category = when (soundCategory) {
            "voice" -> SoundBank.SoundCategory.VOICE
            "meme" -> SoundBank.SoundCategory.MEME
            else -> SoundBank.SoundCategory.IMPACT
        }

        // Get random sound from pool
        val resIds = SoundBank.getSounds(category, impactType)
        if (resIds.isEmpty()) return
        val resId = resIds.random()
        val soundId = loadedSounds[resId] ?: return

        // Calculate pitch variation based on intensity
        // Higher intensity → higher pitch (more dramatic)
        val normalizedIntensity = (intensity / 50f).coerceIn(0f, 1f)
        val pitch = MIN_PITCH + (normalizedIntensity * (MAX_PITCH - MIN_PITCH))

        // Volume scaling
        val volume = (BASE_VOLUME + normalizedIntensity * 0.2f).coerceIn(0f, 1f)

        pool.play(soundId, volume, volume, 1, 0, pitch)

        // For HARD impacts, also layer a voice/meme sound
        if (impactType == ImpactType.HARD && category == SoundBank.SoundCategory.IMPACT) {
            playLayered(impactType, intensity)
        }
    }

    /**
     * Play a layered voice sound on top of the impact sound.
     */
    private fun playLayered(impactType: ImpactType, intensity: Float) {
        val pool = soundPool ?: return
        val voiceResIds = SoundBank.getSounds(SoundBank.SoundCategory.VOICE, impactType)
        if (voiceResIds.isEmpty()) return
        val resId = voiceResIds.random()
        val soundId = loadedSounds[resId] ?: return

        val volume = 0.7f
        pool.play(soundId, volume, volume, 0, 0, 1.0f)
    }

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
    }

    fun isEnabled(): Boolean = isEnabled

    /**
     * Release SoundPool resources.
     * Call in Activity.onDestroy().
     */
    fun release() {
        soundPool?.release()
        soundPool = null
        loadedSounds.clear()
        isLoaded = false
    }
}
