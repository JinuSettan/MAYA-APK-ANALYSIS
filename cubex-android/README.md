# CubeX AI — 2026 Edition

A native Android AI assistant workspace crafted by **CubeX Labs Inc.** with Jetpack Compose, Material 3, Liquid Glass optics, and an interactive 3D articulated Rubik's Cube centerpiece (`CubeLoader`).

---

## Visual Identity
- **Obsidian Void (`#03050A`)** OLED-optimized deep black backdrop.
- **Liquid Glass** translucent surfaces with specular top-edge rims and customizable optical intensity.
- **Electric Blue (`#2997FF`)** & **Ice Cyan (`#64D2FF`)** highlights (with additional selectable accent presets in **Appearance**).
- Custom bundled Google Fonts: **Space Grotesk** (display/headers), **Plus Jakarta Sans** (conversation reading), **JetBrains Mono** (specs & code).
- Adaptive layout switching seamlessly between a Liquid Glass slide-over drawer (phones) and a side `NavigationRail` (tablets/foldables ≥ 840.dp).

---

## Screens & Features
1. **Main Chat Screen** — Interactive 3D Rubik's Cube centerpiece (drag to orbit, state-reactive Idle/Thinking/Streaming/Solved choreography), streaming-style preview animation, New Chat button, Photo Picker attachment staging (`PickVisualMedia`), system voice input (`RecognizerIntent`), Stop/Regenerate/Copy actions, inline bold/code formatting.
2. **Chat History** — On-device Room SQLite persistence with real-time search, pin/unpin, rename dialog, delete, and Clear All.
3. **Model Manager** — Honest integration placeholder slots for:
   - **CubeX Nano 1.0 — 0.5B GGUF** (`LocalGgufRuntimeBridge`)
   - **FANG Engine** (`FangEngineBridge`)
   - **External AI Providers** (`ExternalProviderClient`)
   - Toggleable **Preview Stream Mode** so unavailable models are never falsely presented as connected.
4. **AI Settings** — DataStore-backed system prompt, temperature, max tokens, context window, streaming pacing, local history toggle, haptic preference, and reset defaults.
5. **Appearance** — Live interactive `CubeLoader` preview, Void Black / Midnight Glass / Frost Light modes, accent presets, glass reflection intensity, cube speed, ambient caustic bloom, and reduce motion toggles.
6. **About CubeX** — Brand overview, hero prism render, release metadata, and honest architecture principles.
7. **Developer Information** — CubeX Labs Inc. crest, repository/branch metadata (`cubex-ui` isolated from `main`), and interface readiness checklist.

---

## Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── core/
│   ├── database/          # Room entities, reactive DAO, CubeXDatabase
│   ├── preferences/       # Jetpack DataStore preferences
│   └── inference/         # UI-independent engine contracts & honest placeholders
│       ├── ModelProviderContracts.kt
│       ├── PlaceholderAdapters.kt
│       └── PreviewStreamSimulator.kt
├── data/repository/       # ConversationRepository
└── ui/
    ├── theme/             # Obsidian Void, Liquid Glass tokens, typography
    ├── components/        # CubeLoader (3D Rubik's Cube), LiquidGlassComponents, ChatComponents, ModelSelectorSheet
    ├── navigation/        # CubeXDestination, CubeXAppShell (adaptive + BackHandler)
    ├── state/             # CubeXViewModel
    └── screens/           # Chat, History, ModelManager, Settings, Appearance, About, Developer
```

No API keys are hardcoded anywhere in source code.

---

## Note on `CubeLoader.tsx` & Git Branch `cubex-ui`
Because the remote repository `https://github.com/JinuSettan/MAYA-APK-ANALYSIS` is not accessible from this isolated build container, `CubeLoader.kt` implements an original, physically articulated 27-cubie 3D Rubik's Cube engine in Jetpack Compose `Canvas` with a clean state/prop contract (`size`, `mode`, `speedMultiplier`, `interactive`) so exact move sequences, timings, or sticker colors from `main/CubeLoader.tsx` can be copied in directly once checked out locally.

To keep `main` completely untouched when pushing this project to GitHub:

```bash
git clone https://github.com/JinuSettan/MAYA-APK-ANALYSIS.git
cd MAYA-APK-ANALYSIS
git checkout -b cubex-ui
# Copy the exported Android project files into this branch (do not modify main)
git status
git add .
git commit -m "Add CubeX AI 2026 Edition native Android UI"
git push -u origin cubex-ui
```

---

## Build Instructions

- **Android Studio**: Open the project root, let Gradle sync, select a device/emulator running API 24–37 (Android 17 ready), and click **Run**.
- **Command Line**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Unit / Robolectric Tests**:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```

---

© 2026 **CubeX Labs Inc.** All rights reserved.
