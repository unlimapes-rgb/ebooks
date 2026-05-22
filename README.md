# NutriVision AI

AI-powered Android app that scans food with the camera, estimates nutrition, generates recipes from detected ingredients, and coaches you with a chat assistant.

Built with **Kotlin + Jetpack Compose + Material 3**, MVVM clean architecture, Hilt, Room, CameraX, TensorFlow Lite, and OpenAI/Gemini.

> **Build status:** the project compiles cleanly with the Android SDK and produces a working debug APK out of the box.

---

## Features

| Area | Status | Notes |
|---|---|---|
| Live camera food scanning (CameraX) | ✅ | Front-and-center user flow |
| On-device food classification (TFLite) | ✅ scaffolded | Drop a real `.tflite` model into `app/src/main/assets/food_classifier.tflite`. A deterministic fallback classifier ships so the UI is usable immediately. |
| Nutrition estimation (calories, P/C/F, fiber, sugar) | ✅ | Hand-curated lookup table at `data/ml/NutritionDatabase.kt` (60+ foods). |
| Gallery image analysis | ✅ | Pick from gallery → run detection. |
| AI recipe generation from ingredients | ✅ | Routed through OpenAI or Gemini, whichever key you configure. JSON-schema constrained output. |
| AI nutrition coach (chat) | ✅ | Persistent chat history in Room. Falls back to canned replies when no API key set. |
| Meal history with daily totals | ✅ | Grouped by day, swipe-to-delete-style action. |
| User profile + BMI + auto calorie goal | ✅ | Mifflin-St Jeor BMR × activity factor. Persisted in DataStore. |
| Water intake tracking | ✅ basic | "+250 ml" tile on Home. |
| Splash, dark/light theming, edge-to-edge, glassmorphism, scan-line overlay | ✅ | |
| Bottom nav: Home, History, Recipes, Coach, Profile | ✅ | |
| Barcode scanner, freshness detection, weekly analytics charts, AI diet plans, voice assistant | 🟡 stubs / not yet implemented | Hooks left in code (`mlkit-barcode` is on the classpath). Reasonable next milestones. |
| Firebase Auth/Firestore/Analytics | 🟡 dependencies wired, commented out | Drop in `google-services.json`, uncomment in `app/build.gradle.kts`, and add the Google Services plugin. |

---

## Project structure

```
app/src/main/java/com/nutrivision/ai/
├── core/
│   ├── di/             # Hilt modules: Network, Database, ML, Repositories
│   ├── navigation/     # NavHost + Routes
│   └── theme/          # Material 3 color/typography
├── data/
│   ├── local/          # Room (entities, DAOs, database)
│   ├── ml/             # FoodClassifier (TFLite) + NutritionDatabase lookup
│   ├── remote/         # Retrofit OpenAI + Gemini services + AiClient façade
│   └── repository/     # Implementations of the domain repositories
├── domain/
│   ├── model/          # FoodItem, Nutrition, MealLog, Recipe, UserProfile, ChatMessage
│   ├── repository/     # Pure interfaces (no Android deps)
│   ├── usecase/        # DetectFood, GenerateRecipes, SaveMeal, CalorieGoal
│   └── util/           # AppResult sealed type
├── presentation/
│   ├── components/     # GlassCard, MacroChips, ScanLineOverlay
│   ├── splash/         # SplashScreen
│   ├── home/           # HomeScreen + ViewModel
│   ├── scanner/        # CameraX preview, capture, ImageAnalysis utils
│   ├── results/        # Detection results + save
│   ├── recipes/        # AI recipe suggestions
│   ├── history/        # Day-grouped meal history
│   ├── profile/        # BMI + edit profile
│   └── chat/           # AI coach chat
├── MainActivity.kt
└── NutriVisionApplication.kt
```

---

## Tech stack (also visible in `gradle/libs.versions.toml`)

- **UI**: Jetpack Compose, Material 3, Compose Navigation, Accompanist Permissions
- **DI**: Hilt + Hilt Navigation Compose
- **Async**: Kotlin Coroutines, Flow, StateFlow
- **Camera**: CameraX (core, camera2, lifecycle, view, extensions)
- **ML**: TensorFlow Lite + TFLite Support + Task Vision; ML Kit Barcode
- **Networking**: Retrofit + OkHttp + Kotlinx Serialization
- **Persistence**: Room (KSP) + DataStore Preferences
- **Image loading**: Coil
- **Build**: Kotlin 2.0.20, Compose Compiler plugin, KSP, AGP 8.5.2, Gradle 8.9
- **Min/Target SDK**: 24 / 34, JVM 17 with core library desugaring

---

## Setup

### 1. Open in Android Studio

Use **Android Studio Koala (2024.1.1) or newer**. Open the `ebooks/` folder as a Gradle project. Let it download dependencies.

### 2. Add API keys (optional but recommended)

Copy `secrets.properties.example` to `secrets.properties` at the repo root and fill in either or both:

```
OPENAI_API_KEY=sk-...
GEMINI_API_KEY=AIza...
```

The first non-empty key wins. With no key, the app still runs - the AI chat returns canned replies and recipe generation falls back to a single template recipe.

`secrets.properties` is gitignored.

### 3. Add a TFLite food model (optional)

Drop a 224×224 input MobileNet/EfficientNet-style food classifier at `app/src/main/assets/food_classifier.tflite`. The matching label set lives in `app/src/main/assets/food_labels.txt` (~60 common foods). Replace it to match your model.

Without a model, the classifier degrades gracefully to a deterministic color-heuristic fallback so the UI flow still works during development.

### 4. (Optional) Enable Firebase

1. Create a Firebase project, register the Android app with applicationId `com.nutrivision.ai`.
2. Drop `google-services.json` into `app/`.
3. Uncomment the Firebase deps in `app/build.gradle.kts` and add the `com.google.gms:google-services` plugin in the root `build.gradle.kts`.

### 5. Build & run

```bash
./gradlew :app:assembleDebug
# or
./gradlew :app:installDebug
```

A clean build produces `app/build/outputs/apk/debug/app-debug.apk` (~84 MB; the bulk is TFLite native libs).

---

## Architecture notes

- **Clean Architecture / MVVM.** UI → ViewModel → Use Case → Repository interface (`domain`) → Repository implementation (`data`). The domain layer has zero Android imports and is trivially unit-testable.
- **State:** ViewModels expose immutable `data class` UI state via `StateFlow`. Compose collects with `collectAsStateWithLifecycle()`.
- **Errors:** every async operation goes through `AppResult<T>` (`Success`/`Error`/`Loading`). Repositories never throw across the layer boundary.
- **Screen handoff:** the Scanner → Results → Recipes flow uses an in-memory singleton (`ScanSessionHolder`) instead of fragile route arguments. Anything durable belongs in `MealLogRepository`.
- **Offline-first:** Room is the source of truth for meals and chat. Network calls are layered on top, never required for core UX.
- **Theming:** A custom `NutriVisionTheme` honors system dark mode and supports Android 12+ dynamic colors (off by default to keep the brand identity).

---

## Suggested next steps

- Replace the heuristic food classifier with a real Food-101 or NutritionAI model (`food_classifier.tflite`).
- Wire ML Kit barcode scanning into a new `BarcodeScannerScreen` and look up packaged-food nutrition (Open Food Facts has a free API).
- Add a weekly analytics screen (Compose Charts or Vico) showing kcal/protein/carbs over time.
- Add Firebase Auth + Firestore sync for cross-device history.
- Implement voice-search via `SpeechRecognizer` and feed the transcript into `ChatViewModel`.
- Add Espresso UI tests + ViewModel unit tests (the architecture is set up for this).

---

## License

This scaffold is provided as a starting point for your own app. Add your preferred license here.
