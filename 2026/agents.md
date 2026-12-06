# Notes for all projects in this dir

- Keep each Advent of Code day's solution in its own sibling project directory under this parent; keep shared tooling in `util/`.
- Scaffold a day as a standalone Gradle Java application using Java 25, following the commands in `README.md`. Name it `dayNN/`, `aoc2026-dayNN`, and use package `nl.casv.aoc2026.dayNN`.
- Keep each day's Gradle wrapper and build independent; use `./gradlew :app:run` and `./gradlew :app:test` from that day's directory.
- Use Gradle-generated Unix and Windows launchers for every Java application project, including daily projects and `util/`. For a day, set `applicationName` to `aoc2026-dayNN` and build its distribution with `./gradlew :app:installDist`; retain the `bin/` and `lib/` layout. Unix launchers should work on macOS and Linux.
- For VS Code help, recommend the Extension Pack for Java and opening the day directory that contains `settings.gradle.kts`. Use a multi-root workspace to work on several days at once.
- Use reverse-DNS Java packages under `nl.casv.aoc2026.*`; avoid generic package names such as `util`.
- Keep Gradle project names under `aoc2026-*`.
- Keep `session.txt` private; never print or commit its contents. Day projects can read inputs through the shared utility in `util/`.
- Prefer omitting braces for single-statement control blocks, for example `if (condition) return;`. Use braces only when a block has multiple statements.
- Avoid excessive input validation when errors are allowed to propagate uncaught; only add checks when they really enable useful handling or much clearer errors.
- Make no mistakes.