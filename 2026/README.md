# Advent of Code 2026

Each day is a separate Gradle Java project in a sibling directory. Shared tools live in `util/`.

## Usage

### Get puzzle input

From the 2026 parent directory, use the shared utility launcher:

```sh
./util/dist/bin/aoc2026-util getInput <day>
```

It saves the input to `day<day>/input` and reads the session cookie from `./session.txt`. The session cookie file should contain only the session cookie value, not the `session=` part.

### Submit an answer

After checking the answer, pipe it to the shared utility from the 2026 parent directory:

```sh
./day01/dist/bin/aoc2026-dayNN dayNN/input <part> | ./util/dist/bin/aoc2026-util submit <day> <part>
```

The utility reads the answer from standard input and submits it for the specified day and part using the session cookie in `session.txt`. A submission is sent to Advent of Code, so verify the answer before running the command.

## Development

## Start a new day

Install JDK 25 (and VS Code **Extension Pack for Java**). From this 2026 parent directory, create a directory and initialize a Java application. The existing `util/gradlew` wrapper can run Gradle's initializer and ensures the generated project gets its own wrapper:

```sh
mkdir dayNN
./util/gradlew -p dayNN init --type java-application --dsl kotlin \
  --project-name aoc2026-dayNN \
  --package nl.casv.aoc2026.dayNN \
  --test-framework junit-jupiter \
  --java-version 25
```

### Work in VS Code

- Open the day directory (the one containing `settings.gradle.kts`).
- Run the program with `./dayNN/gradlew -p dayNN :app:run`.
- Run tests from the 2026 parent directory with `./dayNN/gradlew -p dayNN :app:test`.

On Windows, use `.\dayNN\gradlew.bat -p dayNN :app:run` and `.\dayNN\gradlew.bat -p dayNN :app:test`.

### Build platform launchers

The Gradle application template generates both a Unix launcher (for macOS and Linux) and a Windows `.bat` launcher. In `app/build.gradle.kts`, set `applicationName` in the existing `application` block and register an `installApp` task, following `util/app/build.gradle.kts`:

```kotlin
application {
    mainClass = "nl.casv.aoc2026.dayNN.App"
    applicationName = "aoc2026-dayNN"
}

tasks.register<Sync>("installApp") {
    dependsOn("installDist")
    from(layout.buildDirectory.dir("install/aoc2026-dayNN"))
    into(rootProject.layout.projectDirectory.dir("dist"))
}

tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir.parentFile
    args("dayNN/input", "1")
}
```
From the 2026 parent directory, build the distribution with:

```sh
./dayNN/gradlew -p dayNN :app:installApp
```

This runs Gradle's `installDist` task and copies its distribution to `dayNN/dist/`. Run the launcher from `dayNN/dist/bin/aoc2026-dayNN` on macOS/Linux, or `.\dayNN\dist\bin\aoc2026-dayNN.bat` on Windows. Required libraries are in `dayNN/dist/lib/`. These launchers require a Java 25 runtime and are not native executables.

On Windows, use `.\dayNN\gradlew.bat -p dayNN :app:installApp`.