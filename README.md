# SmartWaste

Sistem informasi manajemen sampah: pencatatan, klasifikasi, pemantauan kapasitas
TPSU, pelacakan truk, statistik, dan notifikasi.

Implemented as a **Java 17 / Jakarta EE 10** web application (JSP + Servlets,
MVC) running on **Apache Tomcat 10**, built with the existing **NetBeans Ant**
project, and backed by **MySQL** via plain **JDBC**.

> Note: CLAUDE.md describes a Maven layout (`src/main/java`, `pom.xml`). This
> repository is the existing NetBeans **Ant** project, so the same MVC
> architecture is mapped onto `src/java` + `web/`. See "Layout mapping" below.

---

## 1. Prerequisites

- JDK 17+ (project is configured for a recent JDK; code is Java 17 compatible)
- Apache Tomcat 10.1.x (Jakarta EE 10 — uses the `jakarta.*` namespace)
- MySQL 8.x
- NetBeans (with the bundled Ant) — or Ant + a configured Tomcat server

## 2. Required JARs (no dependency manager in an Ant project)

Because this is an Ant project, runtime dependencies must be placed manually in
`web/WEB-INF/lib/`:

| Dependency | Example artifact | Why |
|---|---|---|
| MySQL JDBC driver | `mysql-connector-j-8.4.0.jar` | `com.mysql.cj.jdbc.Driver` |
| JSTL API (Jakarta) | `jakarta.servlet.jsp.jstl-api-3.0.0.jar` | `jakarta.tags.core` / `fmt` taglibs |
| JSTL impl (Jakarta) | `jakarta.servlet.jsp.jstl-3.0.1.jar` (Glassfish) | JSTL runtime used by the JSPs |

The Servlet/JSP/EL APIs themselves are provided by Tomcat 10 and must **not** be
bundled.

For unit tests, add **JUnit 5 (Jupiter)** to the project's test libraries
(in NetBeans: right-click the project → Properties → Libraries → Run Tests →
add the *JUnit 5* library).

## 3. Database setup

```bash
mysql -u root -p < db/smartwaste_schema.sql
```

This creates the `smartwaste` database and all tables (InnoDB, with foreign
keys and check constraints).

Edit credentials in `src/java/database.properties` (copied to the classpath at
build time):

```properties
db.url=jdbc:mysql://localhost:3306/smartwaste?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=YOUR_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

## 4. Default accounts (auto-seeded)

Passwords are stored as **per-user salted SHA-256 hashes**, so they cannot be
seeded via static SQL. Instead, on first startup against an empty `pengguna`
table, `config.AppConfig` creates:

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `petugas` | `petugas123` | PETUGAS |

**Change these after first login.** Seeding is best-effort and never blocks
startup if the database is unavailable.

## 5. Build & run

In NetBeans: open the project, ensure a Tomcat 10 server is registered, then
**Run** (F6). The app deploys at:

```
http://localhost:8080/Tubes/
```

`/` redirects to `/login`.

From the command line (requires Ant and a configured `j2ee.server.home`):

```bash
ant clean
ant compile
ant dist      # builds dist/Tubes.war
ant test      # runs JUnit tests (needs JUnit 5 on the test classpath)
```

Deploy `dist/Tubes.war` to Tomcat's `webapps/` if deploying manually.

## 6. Layout mapping (CLAUDE.md → this project)

| CLAUDE.md (Maven) | This project (Ant) |
|---|---|
| `src/main/java/<pkg>` | `src/java/<pkg>` |
| `src/main/resources/database.properties` | `src/java/database.properties` (classpath root) |
| `src/main/webapp/views` | `web/views` |
| `src/main/webapp/assets` | `web/assets` |
| `src/main/webapp/WEB-INF` | `web/WEB-INF` |
| `src/test/...` | `test/...` |

## 7. Architecture

Strict MVC with a layered backend:

- `model` — domain entities + behavior. OOP hierarchies:
  - `Pengguna` (abstract) → `Admin`, `Petugas`
  - `Sampah` (abstract) → `Organik`, `Anorganik`
  - `INotifikasi` interface, implemented by `TPSU`
- `dao` — JDBC persistence only (PreparedStatement, joined-table inheritance,
  transactions for multi-table writes).
- `service` — business rules & validation; owns transaction boundaries for
  loading waste onto trucks and delivering truck loads to a TPSU.
- `controller` — servlets; request routing and session management only.
- `filter` — `AuthenticationFilter` (protects all internal pages),
  `AuthorizationFilter` (TPSU/Truk management restricted to ADMIN).
- `view` (JSP) — display only, using JSTL.

### Key business rules enforced

- Waste must be Organik or Anorganik.
- Waste is loaded onto a truck; a truck cannot exceed its maximum load.
- Delivering a truck's load to a TPSU is rejected if it would exceed capacity.
- TPSU at ≥80% raises a warning; at ≥100% it is reported full.
- Only ADMIN can manage TPSU and trucks. Petugas check TPSU capacity via the
  dashboard.

## 8. Security notes

- Passwords are never stored in plain text (salted SHA-256 in `PasswordUtil`).
  For production-grade hashing, swap in bcrypt/argon2 (requires adding a JAR).
- Session-based auth; login regenerates the session (fixation defense), logout
  invalidates it.
- All queries use `PreparedStatement` (no string-concatenated SQL).
- Internal JSPs are reached only via server-side forwards, so they are not
  directly browsable.

## 9. Testing

JUnit 5 unit tests under `test/` cover model behavior (capacity thresholds,
truck overload, compost calc, polymorphism), utilities (validation, password
hashing), and service validation (including stubbed DAOs for TPSU/Truk).

## 10. Deviations from CLAUDE.md (intentional)

- **Ant instead of Maven** — kept the existing NetBeans project per request.
- **`AuthService`** added to the service layer so controllers never touch DAOs.
- **`petugas.lokasi`** is a plain column (no separate location entity was
  defined in the model).
- **Default-user seeding at startup** solves the login bootstrap problem given
  salted password hashing.
