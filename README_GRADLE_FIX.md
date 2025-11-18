Gradle wrapper bootstrap helper

What this script does

- Ensures a system `gradle` exists (will try Homebrew or SDKMAN installation if missing).
- Generates a project Gradle wrapper pinned to Gradle 8.5 (`gradle wrapper --gradle-version 8.5 --distribution-type bin`).
- Makes `./gradlew` executable and runs a quick verification (`./gradlew --version` and `./gradlew projects`).

How to run

1. Open Terminal and cd to the project root:

```bash
cd "/Users/xujinliang/Desktop/Music AR"
```

2. Make the script executable (only needed once):

```bash
chmod +x ./scripts/bootstrap_gradle_and_wrapper.sh
```

3. Run the script:

```bash
./scripts/bootstrap_gradle_and_wrapper.sh
```

Expected output highlights

- You should see the system Gradle version (or Homebrew/SDKMAN installation steps). 
- The script will print the created `./gradlew --version` output; the JVM listed there should be Java 17 (or any Java <= 19) because `gradle.properties` currently sets `org.gradle.java.home`.
- The script will list project modules via `./gradlew projects`.

If you see errors

- "gradle: command not found" after script: install Homebrew and run `brew install gradle` manually.
- If `./gradlew --version` shows Java 21 or you see `Unsupported class file major version 65`: ensure `gradle.properties` `org.gradle.java.home` points to a JDK <= 19. You can get a JDK path using:

```bash
/usr/libexec/java_home -v 17
```

and then update `gradle.properties` accordingly.

If wrapper generation fails due to network/permission issues, paste the last 50 lines of output here and I'll guide the fix.

Next steps after successful bootstrap

- Run `./gradlew assembleDebug` (or `./gradlew :glasses:assembleDebug`) to validate a full build.
- If build still fails, paste the error output; I will continue troubleshooting (cache clean, AGP/Gradle upgrade, etc.).

Contact

Paste outputs back into this conversation and I'll keep iterating until it's fixed.
