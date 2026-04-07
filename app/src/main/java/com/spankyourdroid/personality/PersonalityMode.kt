package com.spankyourdroid.personality

/**
 * Available personality modes that change the app's character behavior.
 * Each mode has distinct reactions, tone, and escalation patterns.
 */
enum class PersonalityMode(val displayName: String, val emoji: String) {
    ANGRY("Angry", "🔥"),
    SARCASTIC("Sarcastic", "😏"),
    CHAOTIC("Chaotic", "🌀"),
    MEME_LORD("Meme Lord", "🐸"),
    DARK_HUMOR("Dark Humor", "🖤"),
    ANIME("Anime", "⚡");

    fun displayLabel(): String = "$emoji $displayName"
}
