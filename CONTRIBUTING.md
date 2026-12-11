# Contributing to Contact Sweep

Thank you for helping make **Contact Sweep** safer, faster, and easier to use!

## Local-Only Principle
Contact Sweep is strictly offline by design:
- Never add `android.permission.INTERNET` or any analytics/telemetry SDK.
- Keep all contact scanning, filtering, `.vcf` export, and deletion 100% on-device.

## Development Setup
1. Install **Android Studio** (or JDK 17+ and Android SDK matching `compileSdk` in `app/build.gradle.kts`).
2. Open the project root in Android Studio and let Gradle sync.
3. Run unit tests before opening a pull request:
   ```bash
   ./gradlew testDebugUnitTest
   ```

## Pull Request Guidelines
- Keep pure-Kotlin logic (classification, vCard formatting, filtering) decoupled from `ContentResolver` so it stays unit-testable on the JVM.
- Add or update unit tests in `app/src/test/` for any behavioral changes.
- Keep PRs focused and describe how you tested on a device or emulator.
