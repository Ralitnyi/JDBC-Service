# jdbc-service

Java service for working with a relational database via JDBC. The project uses an embedded [H2](https://www.h2database.com/) database, SQL scripts stored in the `sql/` folder, and a singleton connection manager.

## Requirements

- JDK 17 or newer
- Gradle (wrapper included: `gradlew` / `gradlew.bat`)

## Project structure

```
jdbc-service/
├── sql/                          # SQL scripts
│   ├── init_db.sql               # CREATE TABLE statements
│   ├── populate_db.sql           # Sample INSERT data
│   ├── find_max_projects_client.sql
│   ├── find_longest_project.sql
│   ├── find_max_salary_worker.sql
│   ├── find_youngest_eldest_workers.sql
│   └── print_project_prices.sql
├── src/main/java/database/
│   ├── Database.java             # Singleton JDBC connection (H2 file DB)
│   ├── DatabaseInitService.java  # Runs init_db.sql
│   ├── DatabasePopulateService.java
│   ├── DatabaseQueryService.java # SELECT queries via PreparedStatement
│   └── dto/                      # Result records for queries
├── build.gradle.kts
└── gradlew / gradlew.bat
```

## Database

- **URL:** `jdbc:h2:file:./test`
- **Files:** `test.mv.db` and related H2 files are created in the project root when the app runs.

### Schema

| Table           | Description                                      |
|-----------------|--------------------------------------------------|
| `worker`        | Employees (name, birthday, level, salary)        |
| `client`        | Clients                                          |
| `project`       | Projects linked to a client                      |
| `project_worker`| Many-to-many link between projects and workers   |

## Getting started

Run commands from the **project root** (`jdbc-service/`), so paths like `sql/init_db.sql` resolve correctly.

### 1. Build

```bash
# Windows
gradlew.bat compileJava

# Linux / macOS
./gradlew compileJava
```

### 2. Initialize schema

```bash
gradlew.bat compileJava
java -cp "build/classes/java/main;%USERPROFILE%\.gradle\caches\modules-2\files-2.1\com.h2database\h2\2.4.240\*\h2-2.4.240.jar" database.DatabaseInitService
```

On Linux/macOS, use `:` instead of `;` in the classpath and adjust the path to the H2 JAR from your Gradle cache.

Or run `database.DatabaseInitService` as the main class in your IDE.

### 3. Load sample data

Run `database.DatabasePopulateService` the same way (main class in the IDE or `java` with the same classpath).

**Order:** `DatabaseInitService` → `DatabasePopulateService` → query methods.

## Query API

`DatabaseQueryService` reads SQL from `sql/` and maps rows to DTOs. SELECT queries use `PreparedStatement`.

| Method | SQL file | Returns |
|--------|----------|---------|
| `findMaxProjectsClient()` | `find_max_projects_client.sql` | Clients with the maximum number of projects |
| `findLongestProject()` | `find_longest_project.sql` | Longest projects by duration (months) |
| `findMaxSalary()` | `find_max_salary_worker.sql` | Workers with the highest salary |
| `findYoungestEldestWorker()` | `find_youngest_eldest_workers.sql` | Youngest and eldest workers |
| `findProjectPrices()` | `print_project_prices.sql` | Project cost estimates |

Example usage in code:

```java
DatabaseQueryService queryService = new DatabaseQueryService();
queryService.findMaxProjectsClient().forEach(System.out::println);
```

## JDBC usage

| Component | JDBC API | Purpose |
|-----------|----------|---------|
| `DatabaseInitService`, `DatabasePopulateService` | `Statement` | Execute full DDL/DML scripts from files |
| `DatabaseQueryService` | `PreparedStatement` | Run parameterized SELECT queries |

## Tests

```bash
gradlew.bat test
```

## Troubleshooting

- **`The file is locked` (H2):** Another process (IDE, DBeaver, previous run) holds `test.mv.db`. Close other connections or stop the other process.
- **`Failed to read init script`:** Start the app from the project root, not from a subdirectory.
- **Tables already exist:** Delete `test.mv.db` (and `test.trace.db` if present) and run init + populate again.

## License

Educational project (GOIT).
