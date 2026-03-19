# Project: Lobster Game
# Android App - Flappy Bird style with a lobster in the sea

**Build System:** Gradle
**Language:** Java
**API Level:** minSdk 21, targetSdk 34

## Project Structure

```
Projects/lobster-game/
├── settings.gradle
├── app/
│   ├── build.gradle
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/example/lobstergame/
│           │   ├── MainActivity.java
│           │   └── GameView.java
│           └── res/
│               ├── layout/
│               │   └── main.xml
│               └── values/
│                   └── strings.xml
```

## Features

- **Lobster Character:** Red lobster with tail, antennae, eyes, and claws
- **Game Mechanics:** Gravity-based movement with tap-to-swim controls
- **Obstacles:** Green seaweed barriers with gaps to navigate
- **Scoring:** Points for passing obstacles
- **Game States:** Ready, Playing, Game Over
- **Visuals:** Ocean gradient background with animated bubbles

## How to Build & Run

### Requirements:
- Android Studio (or Android SDK command line tools)
- Gradle
- Java 8 or higher

### Build from Command Line:

```bash
cd Projects/lobster-game

# Build debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug

# Run
./gradlew run
```

### Build in Android Studio:

1. Open Android Studio
2. Select "Open an existing project"
3. Navigate to `Projects/lobster-game`
4. Wait for Gradle sync to complete
5. Click "Run" or press Shift+F10

## Controls

- **Tap anywhere** on screen to make the lobster swim upward
- Avoid hitting the green seaweed obstacles
- Don't hit the top or bottom of the screen

## Game Features

- Infinite scrolling gameplay
- Progressive difficulty (score increases over time)
- Game over screen with restart capability
- High score tracking (currently just displays current score)

## Customization Ideas

- Add different obstacle types (rocks, coral)
- Add power-ups (shells that boost speed)
- Add sound effects and background music
- Add multiple difficulty levels
- Add a score system with high score persistence using SharedPreferences
