---
name: build
description: Compile the whole partitioned-database-engine project with javac. Use this to verify changes when there is no test suite to run.
---

This project has no build tool (no Maven/Gradle) and no test suite — compiling cleanly is the primary way to verify a change.

Run from the repository root:

```
javac -d out src/**/*.java
```

If the shell doesn't expand `**` (e.g. plain cmd.exe), fall back to listing files explicitly or use PowerShell/Bash's glob support (both tools available in this environment support `**`).

Report any compiler errors or warnings. A clean exit with no output means the build succeeded.
