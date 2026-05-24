# jdbc-service

Java service for working with a relational database via JDBC. The project uses an embedded [H2](https://www.h2database.com/) database, [Flyway](https://flywaydb.org/) for schema and data migrations, SQL scripts in the `sql/` folder for analytical queries, and a singleton connection manager.

## Requirements

- JDK 17 or newer
- Gradle (wrapper included: `gradlew` / `gradlew.bat`)

## Project structure

```
jdbc-service/
├── sql/                                    # SELECT scripts for DatabaseQueryService
│   ├── find_max_projects_client.sql
│   ├── find_longest_project.sql
│   ├── find_max_salary_worker.sql
│   ├── find_youngest_eldest_workers.sql
│   └── print_project_prices.sql
├── src/main/resources/db/migration/        # Flyway migrations
│   ├── V1__init_db.sql                     # CREATE TABLE statements
│   └── V2__populate_db.sql                 # Sample INSERT data
├── src/main/java/database/
│   ├── Database.java                       # Singleton JDBC connection (H2 file DB)
│   ├── ClientService.java                  # CRUD for clients
│   ├── DatabaseQueryService.java           # SELECT queries via PreparedStatement
│   ├── model/Client.java                   # Client entity (id, name)
│   └── dto/                                # Result records for queries
├── build.gradle.kts
└── gradlew / gradlew.bat
```

## Database

- **URL:** `jdbc:h2:file:~/my_db` (H2 file database in the user home directory)
- **User / password:** `sa` / *(empty)*
- **Files:** `my_db.mv.db` and related H2 files are created in your home folder (e.g. `C:\Users\<you>\my_db.mv.db` on Windows) after the first migration or app run.

`Database.java` and the Flyway plugin in `build.gradle.kts` use the same URL and credentials.

### Schema

| Table           | Description                                      |
|-----------------|--------------------------------------------------|
| `worker`        | Employees (name, birthday, level, salary)        |
| `client`        | Clients                                          |
| `project`       | Projects linked to a client                      |
| `project_worker`| Many-to-many link between projects and workers   |

## Getting started

Run commands from the **project root** (`jdbc-service/`), so paths like `sql/*.sql` resolve correctly when running query services.

### 1. Build

```bash
# Windows
.\gradlew.bat compileJava

# Linux / macOS
./gradlew compileJava
```

### 2. Database setup (Flyway)

Apply all migrations (create tables and load sample data):

```bash
# Windows
.\gradlew.bat flywayMigrate

# Linux / macOS
./gradlew flywayMigrate
```

Migrations are read from `src/main/resources/db/migration/`:

| Version | File                 | Description        |
|---------|----------------------|--------------------|
| V1      | `V1__init_db.sql`    | Schema (DDL)       |
| V2      | `V2__populate_db.sql`| Sample data (DML)  |

Check migration status:

```bash
.\gradlew.bat flywayInfo
```

Re-run `flywayMigrate` only applies pending migrations; already applied versions are skipped.

### 3. Run query examples

Run `database.DatabaseQueryService` as the main class in your IDE, or from the project root after `compileJava`.

**IDE:** set the working directory to the project root (`jdbc-service`).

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
| Flyway migrations | SQL scripts | Schema and seed data |
| `ClientService` | `PreparedStatement` | CRUD on `client` |
| `DatabaseQueryService` | `PreparedStatement` | Analytical SELECT queries |

## Tests

```bash
.\gradlew.bat test
```

## Troubleshooting

- **`The file is locked` (H2):** Another process (IDE, DBeaver, previous run) holds `my_db.mv.db`. Close other connections or stop the other process.
- **`Wrong user name or password`:** Use user `sa` with an empty password (same as in `Database.java` and `build.gradle.kts`).
- **`Failed to read query`:** Start the app from the project root, not from a subdirectory.
- **Reset the database:** Stop all connections, delete `my_db.mv.db` (and `my_db.trace.db` if present) from your home directory, then run `.\gradlew.bat flywayMigrate` again.
- **View data in DBeaver:** Create an **H2** (not H2GIS) embedded connection with path to `my_db` in your home folder, user `sa`, empty password.

## License

Educational project (GOIT).
