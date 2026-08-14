# Port Scout

A read-only Java 21 CLI for finding processes listening on local TCP ports.

Port Scout uses `netstat` on Windows, `ss` on Linux, and `lsof` on macOS, then enriches each result with command and user information available through Java's `ProcessHandle` API.

## Build

```bash
./gradlew build
```

## Usage

```bash
java -jar build/libs/port-scout.jar
java -jar build/libs/port-scout.jar --port 8080
java -jar build/libs/port-scout.jar --json --port 5432
```

Options:

```text
--port N  Show only listeners on port N
--json    Produce JSON output
--help    Show help
```

Some operating systems restrict process details owned by other users. Port Scout still reports the listening address, port, and PID whenever the native tool exposes them.

## Safety

Port Scout never stops or modifies processes. It only reads operating-system and JVM process metadata.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).
