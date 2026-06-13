# PayFlow

A simplified payment backend REST API built with Spring Boot.

---

## How to Run

**Prerequisites:** Java 21, Gradle (wrapper included)

```bash
./gradlew bootRun
```

The server starts on `http://localhost:1003`.  
H2 console is available at `http://localhost:1003/h2-console` (JDBC URL: `jdbc:h2:mem:payflowdb`).

---

## Project Structure

```
src/main/java/com/airtribe/payflow/
├── entity/        – JPA entity classes (User, Transaction)
├── repository/    – Spring Data JPA repository interfaces
├── service/       – Business logic layer (@Service beans)
└── controller/    – REST controllers (@RestController)
```

### What each layer does

| Layer | Role |
|-------|------|
| **entity** | Plain Java classes annotated with `@Entity`. JPA maps each class to a database table automatically. |
| **repository** | Interfaces that extend `JpaRepository`. Spring Data generates the SQL at startup — no boilerplate DAO code needed. |
| **service** | Holds business rules (e.g. balance checks). Controllers call services; services call repositories. Keeps business logic out of the HTTP layer. |
| **controller** | Receives HTTP requests, delegates to the service, and returns JSON responses. No business logic lives here. |

---

## How Spring Boot's Three Features Appear in PayFlow

### 1. Embedded Server (Tomcat)
There is no separate Tomcat installation. Running `./gradlew bootRun` starts an embedded Tomcat on port 8080 directly inside the JVM. In PayFlow, this is why a single `bootRun` command is all it takes to serve `POST /users` — no WAR file, no deployment step.

### 2. Auto-Configuration
`@SpringBootApplication` triggers Spring Boot's auto-configuration. It sees `spring-boot-starter-data-jpa` and H2 on the classpath and automatically:
- creates a `DataSource` pointing to the in-memory H2 database,
- sets up Hibernate as the JPA provider,
- enables the H2 console when `spring.h2.console.enabled=true` is set.

None of this required a single XML file or `@Bean` definition in PayFlow.

### 3. Production-Ready Defaults
Spring Boot ships with Spring Boot Actuator conventions and opinionated defaults. For PayFlow the visible default is `spring.jpa.hibernate.ddl-auto=create-drop`: on startup Hibernate reads the entity classes and issues `CREATE TABLE` statements automatically, so the H2 schema is always in sync with the Java code without any migration scripts.

---

## Repository Layer — findByUpiId

### SQL JPA generates
```sql
select u.* from user u where u.upi_id = ?
```

### (a) How JPA derives it from the method name
Spring Data parses the method name `findByUpiId` by stripping the `findBy` prefix and treating the remainder (`UpiId`) as a field path on the entity. It converts the camelCase `upiId` to the snake_case column `upi_id` (following JPA naming conventions) and builds a `WHERE` clause for it.

### (b) What the `?` placeholder means
`?` is a JDBC positional parameter — a placeholder that the database driver substitutes with the actual value at query time. This prevents SQL injection because the value is never concatenated into the query string; it is always passed separately as a bound parameter.

---

## Custom Query Approaches — Comparison

| Approach | Example | Notes |
|----------|---------|-------|
| **Derived method name** | `findByUpiId(String upiId)` | Zero boilerplate; readable for simple predicates. Limited to single-field or short compound conditions. |
| **@Query (JPQL)** | `@Query("SELECT u FROM User u WHERE u.balance > :min")` | Operates on entity objects, not tables. Database-portable, more expressive for complex queries. |
| **Native SQL** | `@Query(value = "SELECT * FROM user WHERE balance > ?1", nativeQuery = true)` | Raw SQL — powerful, but ties the code to a specific database engine (e.g. H2 syntax differs from PostgreSQL). Least portable and hardest to maintain. |

Native queries are least preferred because they break database portability, bypass JPA's object-relational mapping, and can expose column names that may change during refactoring.

