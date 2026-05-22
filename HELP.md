# Getting Started

> Looking for the full project overview? See [README.md](./README.md). This file is a quick
> operator's cheat sheet &mdash; how to run, configure pools, observe and troubleshoot.

---

## 1. Prerequisites

- **JDK 21** (records, pattern matching used throughout)
- **Maven Wrapper** (bundled — use `mvnw.cmd` / `./mvnw`)
- **MySQL 8** for prod-like runs (optional in dev — the JDBC URLs default to
  `createDatabaseIfNotExist=true`)
- Tests use **H2 in-memory** — no DB install needed for `mvnw verify`

---

## 2. One-minute quickstart

```bat
:: clone & build
cd multidb
mvnw.cmd clean verify

:: option A — boot against a local docker mysql
docker run -d --name multidb-mysql -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8
mvnw.cmd spring-boot:run

:: option B — package fat jar and run
mvnw.cmd -DskipTests package
java -jar target\multidb-1.0.0.jar
```

Default endpoints:
- API base: <http://localhost:8080/api/v1>
- Health:    <http://localhost:8080/actuator/health>
- Metrics:   <http://localhost:8080/actuator/prometheus>

---

## 3. Profiles

| Profile | Activation                              | DDL        | SQL log | Pool defaults |
|---------|------------------------------------------|------------|---------|----------------|
| `dev`   | default (`SPRING_PROFILES_ACTIVE=dev`)   | `update`   | `true`  | 10 max / 2 idle |
| `prod`  | `SPRING_PROFILES_ACTIVE=prod`            | `validate` | `false` | 30 max / 10 idle |

In `prod`, schemas must already exist — pair with **Flyway** or **Liquibase** for
migrations.

---

## 4. Environment variables (most useful)

### Datasources

```bat
set PROFILE_DB_URL=jdbc:mysql://prod-db:3306/profile_db
set PROFILE_DB_USER=svc_multidb
set PROFILE_DB_PASS=********

set DOCUMENT_DB_URL=jdbc:mysql://prod-db:3306/document_db
set DOCUMENT_DB_USER=svc_multidb
set DOCUMENT_DB_PASS=********
```

### Hikari per pool (replace `PROFILE_` with `DOCUMENT_` for the other pool)

```bat
set PROFILE_POOL_MAX=30
set PROFILE_POOL_MIN_IDLE=10
set PROFILE_POOL_CONN_TIMEOUT=10000
set PROFILE_POOL_IDLE_TIMEOUT=300000
set PROFILE_POOL_MAX_LIFETIME=1500000
set PROFILE_POOL_KEEPALIVE=120000
set PROFILE_POOL_LEAK=30000
```

### Actuator / logging

```bat
set ACTUATOR_EXPOSE=health,info,prometheus
set ACTUATOR_HEALTH_DETAILS=never
set APP_LOG_LEVEL=INFO
set HIKARI_LOG_LEVEL=INFO
```

See `README.md` §4 for the complete env-var matrix.

---

## 5. Connection pool sizing cheat sheet

Hikari's [pool sizing wiki](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing)
is the source of truth. As a quick heuristic:

```
connections = ((core_count × 2) + effective_spindle_count)
```

For a typical 4-vCPU prod pod against a managed MySQL (SSD):

- `maximum-pool-size` &asymp; 10–30 per replica
- `minimum-idle` &asymp; `maximum-pool-size / 3`
- `connection-timeout-ms` &le; 10 000 (fail fast)
- `max-lifetime-ms` < server `wait_timeout` (default 28 800 000) by a wide margin
- `keepalive-time-ms` = 120 000 in prod (avoid stale connections behind L4 LBs)
- `leak-detection-threshold-ms` = 30 000 (only enable when triaging leaks)

Two pools are independent — don't oversubscribe the DB. If the same MySQL
instance hosts both schemas, the sum of `maximum-pool-size` across both pools
must stay well below `max_connections`.

---

## 6. Observability quick reference

| Endpoint                               | Use case                                        |
|----------------------------------------|-------------------------------------------------|
| `/actuator/health`                     | Both `dataSource` indicators must be `UP`       |
| `/actuator/health/liveness`            | k8s liveness probe                              |
| `/actuator/health/readiness`           | k8s readiness probe                             |
| `/actuator/metrics/hikaricp.connections.active` | Borrowed connections right now         |
| `/actuator/prometheus`                 | Scrape target for Prometheus / Grafana          |

Useful Prometheus queries:

```promql
# Saturation per pool
hikaricp_connections_active{application="multidb"} 
  / hikaricp_connections_max{application="multidb"}

# Pending borrowers — should be ~0
hikaricp_connections_pending{application="multidb"}

# Connection acquire latency p95
histogram_quantile(0.95,
  sum by (le, pool) (rate(hikaricp_connections_acquire_seconds_bucket[5m])))
```

---

## 7. Troubleshooting

| Symptom                                                          | Likely cause / fix                                                                 |
|------------------------------------------------------------------|------------------------------------------------------------------------------------|
| `Failed to obtain JDBC Connection` at startup                    | DB down or wrong creds → check `*_DB_URL`, `*_DB_USER`, `*_DB_PASS`                |
| `HikariPool-1 - Connection is not available, request timed out`  | Pool too small / queries too slow → raise `*_POOL_MAX` or fix slow SQL             |
| `Apparent connection leak detected`                              | Service forgot to close a manually-managed connection → check stack trace logged   |
| 404 on cross-DB read (`integration/user-docs/by-user/{id}`)      | `userId` does not exist in `profile_db.users` (we validate before saving)          |
| `Could not commit JPA transaction` on integration write          | Wrong TX manager — integration code must use `AppConstants.DOCUMENT_TX`            |
| `MySQLNonTransientConnectionException: Communications link failure` after idle | Set `PROFILE_POOL_KEEPALIVE=120000` and reduce `MAX_LIFETIME` below server `wait_timeout` |
| Schema drift in prod                                             | `ddl-auto=validate` will refuse to start — apply Flyway/Liquibase migration         |

Enable Hikari debug logs when diagnosing pool issues:

```bat
set HIKARI_LOG_LEVEL=DEBUG
```

---

## 8. Useful Maven commands

```bat
mvnw.cmd test                                 :: full unit suite (H2)
mvnw.cmd verify                               :: tests + JaCoCo report
mvnw.cmd -DskipTests package                  :: build the runnable jar
mvnw.cmd spring-boot:run                      :: dev run
mvnw.cmd spring-boot:build-image              :: OCI image via Buildpacks
```

JaCoCo HTML report: `target/site/jacoco/index.html`.

---

## 9. Reference documentation

- [Spring Boot 3.5.14 reference](https://docs.spring.io/spring-boot/3.5.14/reference/)
- [Spring Data JPA](https://docs.spring.io/spring-boot/3.5.14/reference/data/sql.html#data.sql.jpa-and-spring-data)
- [Spring Web MVC](https://docs.spring.io/spring-boot/3.5.14/reference/web/servlet.html)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/3.5.14/reference/actuator/index.html)
- [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/3.5.14/maven-plugin)
- [HikariCP](https://github.com/brettwooldridge/HikariCP)
- [HikariCP pool sizing](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing)
- [Micrometer + Prometheus](https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html)
- [MapStruct](https://mapstruct.org/documentation/stable/reference/html/)
- [MySQL Connector/J properties](https://dev.mysql.com/doc/connector-j/8.0/en/connector-j-reference-configuration-properties.html)

### Guides

- [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
- [Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa/)
- [Accessing data with MySQL](https://spring.io/guides/gs/accessing-data-mysql/)

---

## 10. Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

