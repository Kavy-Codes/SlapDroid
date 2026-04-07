# 🔥 SpankYourDroid

A production-ready, sensor-based interactive Android app that detects physical impacts (spanks/slaps/taps) on the phone using motion sensors and responds with dynamic audio, haptics, animations, and personality-driven reactions.

## Architecture

```
┌──────────────────────────────────────────────────────────────────────┐
│                          MainActivity                                │
│                     (UI rendering layer)                             │
├──────────────────────────────────────────────────────────────────────┤
│                         MainViewModel                                │
│                     (Central orchestrator)                           │
├──────────┬──────────┬──────────┬───────────┬──────────┬──────────────┤
│  Sensor  │   Game   │Personality│  Audio   │ Haptics  │   Safety     │
│  Engine  │  Engine  │  Engine   │  Engine  │ Engine   │  Monitor     │
├──────────┼──────────┼──────────┼───────────┼──────────┼──────────────┤
│ImpactDet.│ GameState│ React.DB │SoundBank │VibEffect │   Drop       │
│DropDet.  │Achievem. │ Reaction │SoundPool │ Pattern  │  Detector    │
│HighPass  │ Streak   │ AnimType │  Pitch   │ Illusion │  Threshold   │
└──────────┴──────────┴──────────┴───────────┴──────────┴──────────────┘
```

## Packages

| Package | Description |
|---------|-------------|
| `com.spankyourdroid.sensor` | Motion detection: accelerometer, gyroscope, linear acceleration, high-pass filtering, peak detection, drop filtering |
| `com.spankyourdroid.game` | Game progression: combo counter, rage meter, XP/leveling, achievements, daily streaks |
| `com.spankyourdroid.personality` | Personality engine: 6 modes × 3 intensities × 6+ reactions = 108+ unique responses with escalation |
| `com.spankyourdroid.audio` | SoundPool-based low-latency playback with pitch variation, layered audio, randomized pools |
| `com.spankyourdroid.haptics` | Intensity-based vibration with combo patterns and "feedback illusion" effect |
| `com.spankyourdroid.engine` | Safety monitoring: detects dangerous impact patterns and warns users |
| `com.spankyourdroid.ui` | MVVM UI layer: MainActivity, ViewModel, ScreenEffects, SettingsSheet |

## Features

### 🎯 Impact Detection
- **High-pass filtering** removes gravity/drift from accelerometer data
- **Dynamic thresholding** adapts to ambient vibration baseline
- **Peak detection** identifies local maxima in signal
- **Cooldown system** (120ms) prevents double-triggers
- **Drop detection** filters free-fall → impact patterns (not intentional hits)
- **Multi-hit combo** tracking with 1.5s timeout

### 🎮 Game System
- **Combo counter**: x1 → x100+ with visual tier escalation (Normal → Hot → Fire → Insane)
- **Rage meter**: fills with hits, decays over time, influences reaction escalation
- **XP + Leveling**: exponential curve (base 100 XP, 1.5x scaling)
- **10 Achievements**: First Blood, Combo King, Centurion, Hulk Smash, etc.
- **Daily streaks**: consecutive day tracking with bonus XP

### 🧠 Personality Modes
| Mode | Light | Medium | Hard |
|------|-------|--------|------|
| 🔥 Angry | Taunting | Threatening | EXPLOSIVE |
| 😏 Sarcastic | Dismissive | Condescending | Roasting |
| 🌀 Chaotic | Giggly | Manic | REALITY BREAKING |
| 🐸 Meme Lord | Wholesome memes | Internet culture | MAXIMUM MEME |
| 🖤 Dark Humor | Existential | Philosophical | Nihilistic |
| ⚡ Anime | Tsundere | Power reveal | ULTRA INSTINCT |

### 🎨 Visual Effects
- Screen shake animation
- Crack overlay vector drawable
- Pulse glow on impact zone
- Combo pop animation with overshoot
- Reaction text fade-in/slide/fade-out
- Achievement toast with golden glow
- Combo tier color escalation (cyan → orange → red → purple)

### 📳 Haptics
- Intensity-proportional vibration (amplitude 1–255)
- Combo rhythmic pulse patterns
- "Feedback illusion": 2-phase vibration that feels like the phone reacting back

## Setup & Build

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- A physical Android device (sensors don't work on emulator)

### Build

```bash
# Clone the project
git clone <repo-url>
cd SpankYourDroid

# Build debug APK
./gradlew assembleDebug

# The APK will be at:
# app/build/outputs/apk/debug/app-debug.apk
```

Or open in Android Studio and click **Run**.

### Audio Assets

The project ships with placeholder sine-wave `.ogg` files. For production, replace the files in `app/src/main/res/raw/` with real audio:

| File | Purpose |
|------|---------|
| `impact_light.ogg` | Gentle tap sound |
| `impact_medium.ogg` | Medium slap sound |
| `impact_hard.ogg` | Heavy impact/crack |
| `voice_light.ogg` | Playful voice reaction |
| `voice_medium.ogg` | Annoyed voice reaction |
| `voice_hard.ogg` | Dramatic voice reaction |
| `meme_light.ogg` | Light meme sound |
| `meme_medium.ogg` | Medium meme sound |
| `meme_hard.ogg` | Dramatic meme sound |
| `ambient_loop.ogg` | Background ambient (optional) |

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin 1.9 |
| Architecture | MVVM |
| Min SDK | 26 (Android 8.0) |
| Sensors | SensorManager (accelerometer, gyroscope, linear acceleration) |
| Audio | SoundPool (low-latency) |
| Haptics | VibrationEffect API |
| Persistence | DataStore Preferences |
| UI | ViewBinding + Material Design 3 |
| Concurrency | Kotlin Coroutines + StateFlow |

## License

MIT
