# LEXUS Gaming AI

Android starter project for a hybrid multi-device gaming agent.

## Architecture
- Each Android device runs a local agent.
- Each device keeps its own gameplay records.
- A cloud coordinator interface is provided for future shared learning and device sync.
- Local gameplay is designed to remain possible without internet.

## Included in this starter
- Kotlin + Jetpack Compose dashboard.
- Persistent local device identifier.
- User-approved Android MediaProjection foreground service.
- Game observation and action data models.
- Safe baseline AI policy that currently returns `Wait`.
- Learning storage interface and in-memory starter.
- Cloud coordinator interface and offline implementation.
- GitHub Actions workflow that builds a debug APK on pushes to `main`.

## Not included yet
- Actual frame analysis / OpenCV integration.
- A trained game-playing model.
- Touch automation / AccessibilityService.
- Persistent Room learning database.
- A deployed Node.js coordinator and authenticated device sync.
- Game-specific adapters.

These are subsequent development milestones. The starter does not yet play third-party games.

## Termux workflow

Install tools:

```bash
pkg update && pkg upgrade -y
pkg install -y git unzip zip nano curl wget openjdk-17
termux-setup-storage
```

Extract the ZIP you downloaded into your Termux home directory. If it is in Downloads:

```bash
cd ~
unzip -o ~/storage/downloads/LEXUS-GAMING-AI-starter.zip
cd LEXUS-GAMING-AI
```

Create a GitHub repository named `LEXUS-GAMING-AI`, then connect and push:

```bash
git init
git branch -M main
git add .
git commit -m "Initial LEXUS Gaming AI Android project"
git remote add origin https://github.com/YOUR_USERNAME/LEXUS-GAMING-AI.git
git push -u origin main
```

Replace `YOUR_USERNAME` with your GitHub username. If the remote already exists, use `git remote set-url origin ...` instead of `git remote add origin ...`.

## Download the APK

After pushing, open the repository on GitHub:
1. Open **Actions**.
2. Select **LEXUS Gaming AI Android Build**.
3. Open the completed workflow run.
4. Download the `LEXUS-Gaming-AI-APK` artifact.
5. Extract the artifact ZIP to get `app-debug.apk`.

## Android build requirements
- JDK 17
- Android SDK Platform 35
- Gradle 8.13

## Screen capture test
1. Install and open the APK.
2. Press **Start capture**.
3. Approve Android's screen-capture prompt.
4. Confirm the ongoing capture notification.
5. Press **Stop** to end capture.

The first milestone only establishes a user-consented capture session. It does not yet inspect frames or control a game.

## Android safety and platform constraints
- Screen capture requires explicit user consent.
- Android may stop a projection when the user or system ends it.
- Games may prohibit automation or block capture.
- Do not bypass anti-cheat or game security protections.


## Voice assistant and phone actions
- Tap **Speak to LEXUS** and grant microphone permission to speak a command.
- Initial commands: open installed apps by name, camera, dialer, browser, and supported Android Settings panels.
- Includes a minimal Android `VoiceInteractionService` integration scaffold for optional default-assistant selection.
- Includes an optional, minimal AccessibilityService declaration; it is not enabled automatically.

### Wake-word limitation
The included speech recognition is user-started and foreground-only. The `VoiceInteractionService` scaffold does not implement a custom always-on "Hey LEXUS" detector. True hands-free hotword detection requires Android hotword enrollment and compatible device/DSP/platform support. It cannot be guaranteed on every Android phone. No hidden or continuous microphone recording is implemented.

### Phone-control boundaries
LEXUS launches apps and supported system panels. Sensitive actions such as calls, sending messages, protected settings changes, and purchases should remain user-confirmed. Accessibility must be explicitly enabled by the user and should be used only for legitimate assistive functionality.
