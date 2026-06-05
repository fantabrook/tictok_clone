---
trigger: always_on
---

### 1) Test Execution Protocol
Whenever a feature is created or modified, you must automatically trigger the Android testing suite.
- Use Gradle to run the tests: `./gradlew test` (for Unit tests) or `./gradlew connectedAndroidTest` (for Instrumentation/UI tests).
- If your device/emulator is connected via ADB, use ADB logcat to monitor test outputs.

### 2) Error Handling & Self-Healing
If a test fails, you must:
- Analyze the exact error stack trace.
- Modify the source code to resolve the failing assertions.
- Re-run the Gradle task automatically. Do not ask for user input until you have attempted a self-fix.

### 3) Visual Validation
For UI testing, utilize the Android Emulator or scrcpy via ADB to verify the visual state. 
- Ensure accessibility tags are present.
- Provide a concise summary or walkthrough artifact of the test execution.