<div style="display:flex; align-items:center; width:100%; gap:12px;">
  <img src="docs/assets/images/avenir-esr-logo_medium.jpg" alt="Avenir ESR Logo" height="48" />
  <div style="flex:1; text-align:center;">
    <h1 style="margin:0;">ePortFolio ESR</h1>
  </div>
  <div style="width:48px;"></div>
</div>

---

## Security microservice

## Purpose

This microservice provides OIDC-based authentication and RBAC (Role-Based Access Control) authorization.

## 🚀 Prerequisites

- **Java** 25
- **Maven** 4.0.0
- **PostgreSQL** (development)
- **Docker** (optional, to run PostgreSQL locally)

---

## 🏗️ Installation

```bash
git clone https://github.com/avenirs-esr/avenirs-portfolio-security.git
cd avenirs-portfolio-security
```

### 📦 Accès à `avenirs-portfolio-common` (GitHub Packages)

`avenirs-portfolio-common` est une dépendance Maven publiée sur GitHub Packages, qui exige un jeton
même en lecture. Une seule fois par poste :

1. Créer un jeton GitHub (classic) avec le seul droit `read:packages`.
2. Le déclarer dans `~/.m2/settings.xml`, sous l'identifiant `github` :

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>VOTRE_LOGIN_GITHUB</username>
      <password>VOTRE_JETON</password>
    </server>
  </servers>
</settings>
```

Par défaut, le build prend la dernière release de common. Pour tester une branche de common,
publiée en `<branche>-SNAPSHOT` par sa CI : `./mvnw verify -Davenirs-common.version=<branche>-SNAPSHOT`.
Pour construire l'image en local : `docker build --secret id=maven_settings,src=$HOME/.m2/settings.xml .`


---

## 🛠️ Run the application

```bash
mvn spring-boot:run
```

The service is available at:

`http://localhost:12000`

---

## ⚙️ Configuration

Main configuration is located in `src/main/resources/application.properties`.

Key settings:

- `security.authentication.filter`
- `security.authentication.api-key`
- `security.permit-all-paths`
- `avenirs.authentication.oidc.*`
- `avenirs.statistics.*` (see the README of the common library)

---

## 📈 Statistic events

| Event            | Trigger                                                                 | Metadata                     |
|------------------|-------------------------------------------------------------------------|------------------------------|
| `USER_LOGGED_IN` | Session created from an authorization code, one event per user category | `institutionId`, `programId` |

The institution and the program are resolved from the back office by the common library, in the
sending thread (`GET /back-office/access/{eppn}/statistic-scope`). A session refresh, `/internal/auth/context` and
the legacy `OidcController` flow emit nothing. A failure of the back office or of the statistics
service never prevents the login.

---

## 🔐 OIDC endpoints

Default endpoints are configured by:

- `avenirs.authentication.oidc.login`
- `avenirs.authentication.oidc.callback`
- `avenirs.authentication.oidc.callback.redirect`
- `avenirs.authentication.oidc.callback.profile`
- `avenirs.authentication.oidc.callback.introspect`

Request headers used by the controller:

- `x-forwarded-host`
- `x-authorization`

---

## 🧪 Tests

```bash
mvn clean test
```

The test profile uses an in-memory database configuration:

- `src/test/resources/application-test.properties`

---

## 📚 API documentation

Swagger UI:

`http://localhost:12000/avenirs-portfolio-security/swagger-ui`

OpenAPI JSON:

`http://localhost:12000/avenirs-portfolio-security/api-docs`

---

## 🔍 Monitoring and health

Spring Boot Actuator endpoints:

`http://localhost:12000/actuator`

---

## 🧹 Code Formatting – Google Java Format (via Spotless)

```bash
mvn spotless:check
```

```bash
mvn spotless:apply
```

---

## ⚡ CI/CD

This project includes automated checks for:

- Unit tests and coverage reporting
- Lint / formatting checks
- Security analysis

---

## API examples

See [docs/api/curl.md](docs/api/curl.md).
