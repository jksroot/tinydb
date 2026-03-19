# TinyDB Java

A lightweight document-oriented database ported from Python TinyDB to Java 21.

## Project Structure

- `src/main/java/com/tinydb/` - Core source code (Query, Table, TinyDB, Storage, etc.)
- `src/test/java/com/tinydb/` - JUnit 5 unit tests

## Running Tests with Maven

```bash
mvn test
```

## Running Tests with Java Directly (Per-Class)

### Compile main sources

```bash
mvn -q dependency:build-classpath -DoutputFile=cp.txt
javac --release 21 -d target/classes @<(find src/main/java -name "*.java")
```

### Compile test sources

```bash
javac --release 21 -cp "target/classes:$(cat cp.txt)" -d target/test-classes @<(find src/test/java -name "*.java")
```

### Run individual test classes

```bash
java -cp "target/classes:target/test-classes:$(cat cp.txt)" org.junit.platform.console.ConsoleLauncher --select-class com.tinydb.QueryTest
java -cp "target/classes:target/test-classes:$(cat cp.txt)" org.junit.platform.console.ConsoleLauncher --select-class com.tinydb.TableTest
java -cp "target/classes:target/test-classes:$(cat cp.txt)" org.junit.platform.console.ConsoleLauncher --select-class com.tinydb.TinyDBTest
java -cp "target/classes:target/test-classes:$(cat cp.txt)" org.junit.platform.console.ConsoleLauncher --select-class com.tinydb.OperationsTest
java -cp "target/classes:target/test-classes:$(cat cp.txt)" org.junit.platform.console.ConsoleLauncher --select-class com.tinydb.MiddlewareTest
java -cp "target/classes:target/test-classes:$(cat cp.txt)" org.junit.platform.console.ConsoleLauncher --select-class com.tinydb.TinyDBMypyPluginTest
```

## Running with Docker

Build the Docker image:

```bash
docker build -t tinydb-java .
```

Run the tests inside Docker:

```bash
docker run --rm tinydb-java
```

## Components

- **Query**: Query builder with operators (`eq`, `ne`, `lt`, `gt`, `exists`, `matches`, `search`, `any`, `all`, `oneOf`, `fragment`, `noop`) and logical combinators (`and`, `or`, `not`).
- **Table**: CRUD operations on documents with query caching via LRU cache.
- **TinyDB**: Database class managing multiple tables and storage.
- **Storage**: `MemoryStorage` (in-memory) and `JSONStorage` (file-based with Jackson).

## License

Same as original TinyDB.
