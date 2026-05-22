# multidb &mdash; Spring Boot Multi-Database CRUD + Integration Layer

A **production-ready Spring Boot 3.5 / Java 21** service that operates against
**two independent MySQL databases** from a single process and exposes a clean
**integration layer** which stitches cross-DB aggregates in the service tier
(because joins are impossible across separate datasources).

| DB           | Schema (default) | Tables                       | Module package                            |
|--------------|------------------|------------------------------|-------------------------------------------|
| Profile DB   | `profile_db`     | `users`, `roles`             | `harshal.temkar.multidb.profile`          |
| Document DB  | `document_db`    | `documents`, `user_document` | `harshal.temkar.multidb.document` + `harshal.temkar.multidb.integration` |

Each DB has its own `HikariDataSource`, `EntityManagerFactory` and
`PlatformTransactionManager`. The **integration** module persists `(userId,
documentId)` on the document DB and stitches in the `User` from the profile
DB at read time &mdash; the canonical multi-DB use-case.

---

## 1. Project tree

```
src/main/java/harshal/temkar/multidb
├── MultidbApplication.java                # @SpringBootApplication entry point
├── common
│   ├── constants/AppConstants.java        # URL paths, bean names, error templates
│   ├── dto/ApiResponse.java               # Generic envelope (record)
│   ├── enums/{RoleType,DocumentType}.java
│   └── exception/{GlobalExceptionHandler,ResourceNotFoundException}.java
├── config
│   ├── HikariDataSourceFactory.java       # Central Hikari builder (pool + MySQL flags)
│   ├── ProfileDataSourceConfig.java       # Primary DS / EMF / TX
│   ├── DocumentDataSourceConfig.java      # Secondary DS / EMF / TX (scans integration too)
│   └── properties/{ProfileDbProperties,DocumentDbProperties}.java
├── profile                                # users + roles (profile_db)
│   ├── entity/  repository/  dto/  mapper/  service/  controller/
├── document                               # documents (document_db)
│   ├── entity/  repository/  dto/  mapper/  service/  controller/
└── integration                            # user_document mapping (document_db)
    ├── entity/UserDocumentEntity.java
    ├── repository/UserDocumentRepository.java
    ├── dto/{UserDocumentRequest,UserDocumentResponse}.java
    ├── service/UserDocumentService.java   # stitches User + Document in Java
    └── controller/UserDocumentController.java
```

---

## 2. Tech stack

- **Spring Boot 3.5.14** (web, data-jpa, validation, actuator)
- **HikariCP** (explicit factory: pool sizing, leak detection, MySQL perf flags)
- **Micrometer + Prometheus registry** for metrics
- **MapStruct 1.6.3** for entity ⇄ DTO mapping, **Lombok** for boilerplate
- **MySQL 8** in prod, **H2** in tests
- **Java 21** &mdash; records, pattern matching, `var`
- **JUnit 5 + Mockito + MockMvc + AssertJ**, **JaCoCo 0.8.13**

---

## 3. Architecture overview

```
                ┌──────────────────────────────────────────────┐
                │                 multidb API                  │
   /profile ──► │  ProfileService ─┐                           │
   /documents ──►  DocumentService ┼─► profile_db  (Hikari)    │
   /integration ► UserDocumentSvc ─┘   document_db (Hikari)    │
                │     │                                        │
                │     ├── saves only userId + documentId        │
                │     └── stitches User + Document in Java     │
                └──────────────────────────────────────────────┘
```

Beans, persistence units, packages and TX managers are namespaced via
constants in `common/constants/AppConstants.java`. Services pin themselves to
the correct TX manager:

```java
@Transactional(transactionManager = AppConstants.PROFILE_TX)   // profile DB
@Transactional(transactionManager = AppConstants.DOCUMENT_TX)  // document DB + integration
```

so they never accidentally cross DB boundaries inside a single transaction.

`DocumentDataSourceConfig` scans **both** `document.*` and `integration.*`
packages because `user_document` lives on the document DB.

---

## 4. Configuration &mdash; everything is overridable

`src/main/resources/application.yaml` exposes every value through env-vars
and is split into two profiles: the default and `application-prod.yaml`.

### 4.1 Datasource credentials (`app.datasource.{profile|document}.*`)

| YAML key            | Env var (profile)            | Env var (document)           | Default                                  |
|---------------------|------------------------------|------------------------------|------------------------------------------|
| `jdbc-url`          | `PROFILE_DB_URL`             | `DOCUMENT_DB_URL`            | `jdbc:mysql://localhost:3306/profile_db` |
| `username`          | `PROFILE_DB_USER`            | `DOCUMENT_DB_USER`           | `root`                                   |
| `password`          | `PROFILE_DB_PASS`            | `DOCUMENT_DB_PASS`           | `root`                                   |
| `driver-class-name` | `PROFILE_DB_DRIVER`          | `DOCUMENT_DB_DRIVER`         | `com.mysql.cj.jdbc.Driver`               |
| `hibernate.ddl-auto`| `PROFILE_DDL`                | `DOCUMENT_DDL`               | `update` (dev) / `validate` (prod)       |
| `hibernate.show-sql`| `PROFILE_SHOW_SQL`           | `DOCUMENT_SHOW_SQL`          | `true` (dev) / `false` (prod)            |

### 4.2 HikariCP per datasource (`hikari.*`)

| YAML key                              | Env var (profile)            | Default (dev) | Default (prod) |
|---------------------------------------|------------------------------|---------------|----------------|
| `hikari.pool-name`                    | `PROFILE_POOL_NAME`          | `profile-hikari-pool` | same   |
| `hikari.maximum-pool-size`            | `PROFILE_POOL_MAX`           | `10`          | `30`           |
| `hikari.minimum-idle`                 | `PROFILE_POOL_MIN_IDLE`      | `2`           | `10`           |
| `hikari.connection-timeout-ms`        | `PROFILE_POOL_CONN_TIMEOUT`  | `30000`       | `10000`        |
| `hikari.idle-timeout-ms`              | `PROFILE_POOL_IDLE_TIMEOUT`  | `600000`      | `300000`       |
| `hikari.max-lifetime-ms`              | `PROFILE_POOL_MAX_LIFETIME`  | `1800000`     | `1500000`      |
| `hikari.keepalive-time-ms`            | `PROFILE_POOL_KEEPALIVE`     | `0` (off)     | `120000`       |
| `hikari.leak-detection-threshold-ms`  | `PROFILE_POOL_LEAK`          | `0` (off)     | `30000`        |
| `hikari.auto-commit`                  | `PROFILE_POOL_AUTOCOMMIT`    | `true`        | `true`         |

> The same matrix exists with `DOCUMENT_POOL_*` prefixes for the second pool.
> Pools are **named** (`profile-hikari-pool`, `document-hikari-pool`) so they
> surface distinctly in logs, JMX and Prometheus.

`HikariDataSourceFactory` additionally enables MySQL driver-side caches:
`cachePrepStmts`, `prepStmtCacheSize=250`, `useServerPrepStmts`,
`rewriteBatchedStatements`, `useLocalSessionState`, `cacheResultSetMetadata`,
`cacheServerConfiguration`, `elideSetAutoCommits`.

### 4.3 Server / runtime

| Setting                                          | Default     |
|--------------------------------------------------|-------------|
| `server.port`                                    | `8080`      |
| `server.shutdown`                                | `graceful`  |
| `spring.lifecycle.timeout-per-shutdown-phase`    | `30s`       |
| `spring.jpa.open-in-view`                        | `false`     |
| `server.compression.enabled`                     | `true`      |

---

## 5. Build & run

```bat
:: Requires JDK 21. MySQL is optional in dev because the URLs default to
:: createDatabaseIfNotExist=true; for unit tests no DB at all is needed.

cd multidb
mvnw.cmd clean verify

:: launch (dev defaults)
mvnw.cmd spring-boot:run
```

### Local with MySQL

```bat
docker run -d --name multidb-mysql ^
  -e MYSQL_ROOT_PASSWORD=root ^
  -p 3306:3306 mysql:8

mvnw.cmd spring-boot:run
```

### Production

```bat
set SPRING_PROFILES_ACTIVE=prod
set PROFILE_DB_URL=jdbc:mysql://prod-db:3306/profile_db
set PROFILE_DB_USER=svc_multidb
set PROFILE_DB_PASS=********
set DOCUMENT_DB_URL=jdbc:mysql://prod-db:3306/document_db
set DOCUMENT_DB_USER=svc_multidb
set DOCUMENT_DB_PASS=********
java -jar target/multidb-1.0.0.jar
```

In `prod`: `ddl-auto=validate`, `show-sql=false`, larger pools, tight
timeouts, leak detection at 30s, actuator surface trimmed to
`health,info,prometheus`.

---

## 6. REST API

Base path: `/api/v1`. All responses are wrapped in `ApiResponse<T>`.

### 6.1 Profile DB (`/profile`)

| Method | URL                                  | Body          |
|--------|--------------------------------------|---------------|
| POST   | `/api/v1/profile/users`              | `UserRequest` |
| GET    | `/api/v1/profile/users`              | &mdash;       |
| GET    | `/api/v1/profile/users/{id}`         | &mdash;       |
| PUT    | `/api/v1/profile/users/{id}`         | `UserRequest` |
| DELETE | `/api/v1/profile/users/{id}`         | &mdash;       |
| POST   | `/api/v1/profile/roles`              | `RoleRequest` |
| GET    | `/api/v1/profile/roles`              | &mdash;       |
| GET    | `/api/v1/profile/roles/{id}`         | &mdash;       |
| PUT    | `/api/v1/profile/roles/{id}`         | `RoleRequest` |
| DELETE | `/api/v1/profile/roles/{id}`         | &mdash;       |

### 6.2 Document DB (`/documents`)

| Method | URL                                  | Body              |
|--------|--------------------------------------|-------------------|
| POST   | `/api/v1/documents/docs`             | `DocumentRequest` |
| GET    | `/api/v1/documents/docs`             | &mdash;           |
| GET    | `/api/v1/documents/docs/{id}`        | &mdash;           |
| PUT    | `/api/v1/documents/docs/{id}`        | `DocumentRequest` |
| DELETE | `/api/v1/documents/docs/{id}`        | &mdash;           |

### 6.3 Integration (`/integration`)

| Method | URL                                                  | Description                            |
|--------|------------------------------------------------------|----------------------------------------|
| POST   | `/api/v1/integration/user-docs`                      | Link a user → document                 |
| GET    | `/api/v1/integration/user-docs`                      | List all mappings (stitched)           |
| GET    | `/api/v1/integration/user-docs/{id}`                 | Get one mapping (stitched)             |
| GET    | `/api/v1/integration/user-docs/by-user/{userId}`     | All documents of a user (stitched)     |
| DELETE | `/api/v1/integration/user-docs/{id}`                 | Remove a mapping                       |

#### Sample &mdash; `POST /api/v1/integration/user-docs`

```json
// Request
{ "userId": 7, "documentId": 11 }
```

```json
// 201 Created -- user comes from profile_db, document from document_db
{
  "success": true,
  "message": "Created",
  "data": {
    "id": 100,
    "user":     { "id": 7,  "username": "alice", "email": "alice@x.io", "fullName": "Alice", "roleId": 1 },
    "document": { "id": 11, "title": "spec", "type": "PDF", "storageUri": "s3://bkt/spec.pdf" },
    "createdAt": "2026-05-22T10:15:30Z"
  },
  "errors": [],
  "timestamp": "2026-05-22T10:15:30.123Z"
}
```

`GlobalExceptionHandler` maps `ResourceNotFoundException` → 404, validation
errors → 400, anything else → 500.

---

## 7. Integration flow (cross-DB read)

```text
GET /api/v1/integration/user-docs/by-user/7
        │
        ▼
UserDocumentService.findByUserId(7)
        │
        ├── userService.findById(7)         ← profile_db.users       (404 if missing)
        ├── repository.findByUserId(7)      ← document_db.user_document
        └── documentService.findById(docId) ← document_db.documents  (per row)
        │
        ▼  List<UserDocumentResponse(user, document, createdAt)>
```

On **write** (`POST`) both `userId` and `documentId` are validated against
the source services first, so we never persist an orphan mapping.

---

## 8. Observability

| Endpoint                              | Purpose                                    |
|---------------------------------------|--------------------------------------------|
| `GET /actuator/health`                | Overall health (incl. both DataSources)    |
| `GET /actuator/health/liveness`       | Kubernetes liveness probe                  |
| `GET /actuator/health/readiness`      | Kubernetes readiness probe                 |
| `GET /actuator/info`                  | Build / app info                           |
| `GET /actuator/metrics`               | Micrometer metrics index                   |
| `GET /actuator/prometheus`            | Prometheus scrape endpoint                 |

HikariCP pool metrics are auto-published per named pool:

```
hikaricp_connections_active{pool="profile-hikari-pool"}
hikaricp_connections_idle{pool="document-hikari-pool"}
hikaricp_connections_pending{pool="..."}
hikaricp_connections_usage_seconds{...}
```

### Kubernetes probes example

```yaml
livenessProbe:
  httpGet:  { path: /actuator/health/liveness,  port: 8080 }
  initialDelaySeconds: 20
readinessProbe:
  httpGet:  { path: /actuator/health/readiness, port: 8080 }
  initialDelaySeconds: 10
```

---

## 9. Multi-DB wiring details

`MultidbApplication` disables Spring Boot's single-datasource auto-config:

```java
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class,
                                   HibernateJpaAutoConfiguration.class })
@EnableConfigurationProperties({ ProfileDbProperties.class,
                                 DocumentDbProperties.class })
```

| Config class                  | `@EnableJpaRepositories` scan                                        | `EntityManagerFactoryRef`                   | `TransactionManagerRef`        |
|-------------------------------|-----------------------------------------------------------------------|---------------------------------------------|--------------------------------|
| `ProfileDataSourceConfig`     | `profile.repository`                                                  | `profileEntityManagerFactory` *(primary)*   | `profileTransactionManager`    |
| `DocumentDataSourceConfig`    | `document.repository` **+** `integration.repository`                  | `documentEntityManagerFactory`              | `documentTransactionManager`   |

Both `*DataSourceConfig` beans build their datasource via
`HikariDataSourceFactory.build(...)` and declare `destroyMethod = "close"` so
the pool shuts down cleanly.

---

## 10. Quality gates

```bat
mvnw.cmd clean verify
```

- **48 tests** (service, controller, mapper, response envelope, exception
  handler, full `@SpringBootTest` boot against H2).
- **JaCoCo** report at `target/site/jacoco/index.html` &mdash; **100% line /
  branch coverage** on business code.
  Excluded: `entity/`, `dto/`, `config/`, `mapper/*MapperImpl`,
  `properties/`, `client/`, `constants/`, `MultidbApplication`.

---

## 11. Code conventions

- **No magic strings** &mdash; every path, bean name and error template lives
  in `AppConstants`.
- **Records** for all request/response DTOs (immutable + concise).
- **Enums** persisted as `STRING` (`RoleType`, `DocumentType`).
- **MapStruct** mappers with `nullValuePropertyMappingStrategy = IGNORE`
  &rarr; PUT requests behave as partial updates.
- **Global `@RestControllerAdvice`** for consistent error responses.
- Method-level Javadoc on every service / controller / mapper method.

---

## 12. Extending

- **New entity** &rarr; drop into `profile/entity` or `document/entity`,
  MapStruct picks it up automatically.
- **Third DB** &rarr; copy `DocumentDataSourceConfig`, add a new
  `*DbProperties` record, register it in `MultidbApplication`'s
  `@EnableConfigurationProperties`, and reuse `HikariDataSourceFactory`.
- **Microservices split** &rarr; move `integration` into its own deployable
  and replace local `UserService` / `DocumentService` calls with HTTP
  clients (e.g. Spring Cloud OpenFeign).
