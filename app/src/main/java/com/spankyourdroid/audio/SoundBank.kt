package com.spankyourdroid.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.spankyourdroid.R
import com.spankyourdroid.sensor.ImpactType

/**
 * Maps sound categories and impact intensities to sound resource IDs.
 *
 * Categories:
 * - IMPACT: Physical hit sounds (slaps, thuds, cracks)
 * - VOICE: Character voice reactions
 * - MEME: Meme sound effects
 * - AMBIENT: Background ambience (optional)
 *
 * In production, replace placeholder resource IDs with real audio assets.
 * The architecture supports easy asset swapping via the resource ID mapping.
 */
object SoundBank {

    enum class SoundCategory {
        IMPACT,
        VOICE,
        MEME,
        AMBIENT
    }

    /**
     * Get resource IDs for a given category and impact type.
     * Returns a list for randomization — AudioEngine picks one randomly.
     *
     * NOTE: These use a single placeholder sound. In production, you would
     * have separate .ogg files for each entry. The placeholder approach
     * lets the project compile and run without requiring audio assets.
     */
    fun getSounds(category: SoundCategory, impactType: ImpactType): List<Int> {
        // All categories return the placeholder sound resources
        // Replace these with real categorized audio files
        return when (category) {
            SoundCategory.IMPACT -> when (impactType) {
                ImpactType.LIGHT -> listOf(R.raw.impact_light)
                ImpactType.MEDIUM -> listOf(R.raw.impact_medium)
                ImpactType.HARD -> listOf(R.raw.impact_hard)
            }
            SoundCategory.VOICE -> when (impactType) {
                ImpactType.LIGHT -> listOf(R.raw.voice_light)
                ImpactType.MEDIUM -> listOf(R.raw.voice_medium)
                ImpactType.HARD -> listOf(R.raw.voice_hard)
            }
            SoundCategory.MEME -> when (impactType) {
                ImpactType.LIGHT -> listOf(R.raw.meme_light)
                ImpactType.MEDIUM -> listOf(R.raw.meme_medium)
                ImpactType.HARD -> listOf(R.raw.meme_hard)
            }
            SoundCategory.AMBIENT -> listOf(R.raw.ambient_loop)
        }
    }
}
