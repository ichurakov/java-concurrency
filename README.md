# Java Concurrency Examples

This small Java project demonstrates how to start and coordinate threads, protect shared state, and compose asynchronous tasks using the Java standard library. The console application runs five examples in sequence.

## Examples

1. **Thread and Runnable** — Start a worker thread with `start()` and wait for it with `join()`.
2. **ExecutorService and Future** — Submit two calculations to a fixed thread pool and retrieve their results with `Future.get()`.
3. **Synchronized counter** — Use `synchronized` to prevent lost updates while five threads increment a shared counter. The expected final value is 5,000.
4. **CompletableFuture** — Run a task asynchronously, transform its result, and print it when ready.
5. **Producer-consumer with BlockingQueue** — Pass items through a bounded queue and use a `STOP` marker to tell the consumer when to exit.

## Run the examples

Install JDK 21 or later and set `JAVA_HOME` to the JDK directory or add its `bin` directory to your `PATH`. Run the following command from the project root. The included Gradle Wrapper downloads Gradle on the first run if it is missing from the local cache.

**Windows (PowerShell)**

```powershell
.\gradlew.bat run
```

**macOS and Linux**

```sh
./gradlew run
```

The application prints each example's output to the console. The order of messages from concurrent threads can vary between runs.
