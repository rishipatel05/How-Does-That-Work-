# How Does That Work?

*How Does That Work?* is an interactive Android learning app that explains everyday objects through virtual disassembly. Learners select or generate an object, inspect its parts, remove the parts one at a time, and complete a quiz about what each part does.

## Current features

- Interactive, hand-authored disassembly experiences for a cooling fan, desktop PC, and smart TV
- Clickable component illustrations and descriptions
- Completion messages, reassembly, and return-to-home navigation
- Object-specific quizzes with locally stored score history
- Gemini-powered search for other physical objects
- CameraX camera capture with Gemini object identification
- Confirmation or correction of an object identified from a photo
- Gemini-generated exploded schematics, part descriptions, and one quiz question per generated part
- An in-app **API Key** tab for saving and testing a Gemini Developer API key
- Layouts designed for medium-sized phone screens

AI-generated content can be inaccurate. Generated guides are educational schematics, not repair instructions, and the app warns users not to open hazardous or mains-powered equipment.

## Technology and dependencies

The app is a single-module Kotlin project using Jetpack Compose.

| Dependency | Purpose | Version source |
| --- | --- | --- |
| Android Gradle Plugin | Android build tooling | 9.5.3 |
| Kotlin Compose plugin | Kotlin and Compose compilation | 2.2.10 |
| Compose BOM | Compatible Compose library versions | 2026.02.01 |
| Material 3 | Compose UI components | Compose BOM |
| Activity Compose | Compose activity integration | 1.13.0 |
| Lifecycle Runtime KTX | Android lifecycle and coroutine integration | 2.11.1 |
| Core KTX | Android Kotlin extensions | 1.19.1 |
| CameraX Core, Camera2, Lifecycle, and View | Camera preview and image capture | 1.7.0 |
| JUnit 4 | Local unit tests | 4.13.2 |
| AndroidX Test, Espresso, and Compose UI Test | Instrumented and UI tests | Version catalog / Compose BOM |

Gemini is called through its HTTPS REST API, so there is no Gemini SDK dependency. Dependency aliases and versions are defined in `gradle/libs.versions.toml`; CameraX dependencies are currently declared directly in `app/build.gradle.kts`.

## Requirements

- Android Studio compatible with Android Gradle Plugin 9.5.3
- Android Studio's bundled JDK (Java 17 or newer); app source compatibility is Java 11
- Android SDK 37 installed
- Android emulator or physical Android device running Android 7.0 (API 24) or newer
- Internet access for Gemini features
- A Gemini Developer API key for AI search and camera identification
- A camera or configured emulator webcam for photo identification

The three built-in guides and their quizzes work without a Gemini key or network connection.

## Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/rishipatel05/How-Does-That-Work-.git
   ```

2. Open the project folder in Android Studio.
3. Allow Gradle sync to finish and install Android SDK 37 if prompted.
4. Select an emulator or connect a physical Android device.
5. Run the `app` configuration.

The manifest requests `INTERNET` and `CAMERA`. Camera permission is requested at runtime only when the camera flow is opened. A camera is optional so the rest of the app can run on devices without one.

## Configure Gemini

### Recommended for this prototype: API Key tab

1. Create a Gemini Developer API key in Google AI Studio.
2. Run the app and open the **API Key** tab in the bottom navigation.
3. Paste the key and select **Save and test key**.
4. Wait for the connection confirmation.
5. Return Home and use open-ended search or Camera.

The key is stored locally in the app's private SharedPreferences. This is convenient for a classroom prototype, but it is not appropriate protection for a production secret. A key shipped in a client app can be extracted. A production version should use a protected backend or Firebase AI Logic with App Check and key restrictions.

### Development fallback: local.properties

Add the following entry to the project-level `local.properties` file and rebuild:

```properties
GEMINI_API_KEY=your_key_here
```

The build also accepts a `GEMINI_API_KEY` environment variable. An API key saved through the in-app tab takes precedence over the build-time fallback.

Do not commit an actual API key.

## How to use the app

### Built-in guides

1. Choose Cooling Fan, Desktop PC, or Smart TV from Home.
2. Tap a visible part to read its name, role, and description.
3. Select the removal action and continue until all parts are removed.
4. Reassemble the object, return Home, or take its quiz.
5. Open the **Quizzes** tab to view locally saved built-in quiz scores.

### Gemini search

1. Enter a physical object in the Home search field.
2. Select a matching built-in suggestion, or choose the Gemini generation action.
3. Wait while Gemini generates the guide.
4. Tap each labeled part in the exploded schematic and remove it.
5. Complete the generated quiz. The quiz contains one question for every generated part.

### Camera identification

1. Open **Camera** from Home and grant camera permission.
2. Center one object in the frame and take a picture.
3. Wait for Gemini to identify the object and generate its guide.
4. Confirm the identified object, or enter the correct object name and regenerate.
5. Explore the generated parts and complete the generated quiz.

For an emulator, Device Manager can map an AVD camera to an available host webcam such as `webcam0`. The default Virtual Scene produces the emulator's simulated room. A physical phone generally gives the most representative camera behavior.

## Project structure

- `MainActivity.kt`: top-level Compose state and screen routing
- `PrototypeScreens.kt`: Home, search, and shared prototype screens
- `FanDisassembly.kt`, `PcDisassembly.kt`, `TvDisassembly.kt`: built-in disassembly flows
- `FanQuiz.kt`, `PcQuiz.kt`, `TvQuiz.kt`: built-in quizzes
- `QuizHistory.kt`: bottom navigation and stored score history
- `AiCameraScreen.kt`: CameraX preview, capture, identification, and correction flow
- `ApiKeyScreen.kt`: local Gemini key entry and validation
- `GeminiGuideClient.kt`: Gemini REST requests, response parsing, validation, and fallback quiz generation
- `GeneratedGuideScreens.kt`: generated schematic, disassembly, search loading, and quiz UI
- `PrototypeStyle.kt` and `ui/theme/`: shared colors and Compose theme

## Build and test

From Android Studio, use **Build > Make Project** and run the tests from the test gutter or Gradle tool window.

Equivalent Gradle tasks are:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Instrumented tests require an emulator or connected device:

```bash
./gradlew :app:connectedDebugAndroidTest
```

## Prototype limitations

- Generated diagrams are labeled 2D schematics, not photorealistic or mechanically verified internal drawings.
- Gemini responses depend on the selected model, API availability, key quota, and network connection.
- Generated quiz history is not currently persisted; built-in quiz scores are stored locally.
- Reassembly restores all components rather than animating an ordered assembly process.
- Navigation is managed by top-level Compose state rather than Jetpack Navigation.

[Original Figma Prototype](https://www.figma.com/proto/VXYpPTGRYZp02VFCeiOyR5/Prototype-A---MidFy?node-id=0-1&t=13J4ZDA5GFuEDiF0-1)

## Team

- Aneesh Denduluri
- Dakshi Kaushik
- Rishi Patel
- Soffie Paul
