<div align="center">

# PayPulse

### 7Pay Merchant Portal: a self-service Android app for merchants

![Android](https://img.shields.io/badge/Android-Kotlin%20%C2%B7%20Compose-3DDC84?logo=android&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot%204-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white)

**FOI Varaždin** · *Analiza i razvoj programa (AIR)* · Work-based learning with **7 PAYMENTS d.o.o.**

[Try it](#try-it-in-5-minutes) · [Daily refresh](#daily-refresh-at-600-for-reviewers) · [Features](#features) · [Modular reports](#modular-feature-reports-in-pdf-and-csv) · [Architecture](#architecture) · [Run it locally](#run-it-locally) · [Documentation](#documentation) · [Team](#team)

</div>

---

## About

**PayPulse** is a merchant portal for business clients of **7Pay**, a Croatian card payment provider. A merchant uses it to:

- manage who in their company can use the portal,
- browse their structure: **merchant → outlets → POS terminals**,
- search and filter **card transactions**,
- follow turnover on a **dashboard**,
- generate **reports in PDF and CSV**.

The team works in Scrum. Planning is in **[Jira](https://sreckovici.atlassian.net/jira/software/projects/PULSE/boards/1)** and documentation in **[Confluence](https://sreckovici.atlassian.net/wiki/spaces/7PAY/overview)**.

---

## Try it in 5 minutes

The backend and the database already run on a public server, so you only need the app.

| | |
|---|---|
| Public API | <https://paypulse-api.onrender.com> |
| Swagger UI | <https://paypulse-api.onrender.com/api/docs> |
| Health check | <https://paypulse-api.onrender.com/api/health> returns `{"status":"UP"}` |

1. Download **`PayPulse-0.4.apk`** from the [latest release](https://github.com/lpolak22/PayPulse-selfservice-portal/releases/latest).
2. Install it:
   - **Android phone** (Android 8 or newer): open the file and allow installing from this source.
   - **Emulator**: drag the APK onto the running emulator in Android Studio.
3. Log in with one of the test accounts below.

> The server runs on a free plan. If it was restarted, the first request can take up to a minute. If the first login fails or takes too long, open the health check link in a browser, wait for `{"status":"UP"}`, then log in again.

> Activation and password reset e-mails are sent from a Gmail address without our own domain, so they often land in **Spam**. Check the Spam folder if an e-mail does not arrive within a minute.

The server contains only generated test data, never real 7Pay data.

### Daily refresh at 6:00 (for reviewers)

**Every morning at 6:00 (Croatian time), an automatic job (cronjob) refreshes the test data on the server.** It takes less than ten seconds, and the app keeps working during it.

| What happens at 6:00 | What it means for you |
|---|---|
| All test transactions move forward, so the newest one is "now" | The dashboard always has turnover for Today, 7 days and 30 days |
| Every [test account](#test-accounts) is restored: name, role, status and password | If someone deactivated, deleted, locked or edited an account of your set, it works again the next morning |
| All test accounts are signed out | Log in again in the morning |
| Users you created yourself, and everything else, stay as they are | Your own test users and their changes are still there the next day |

Nothing is ever deleted by this job. It does not wipe or re-create the database.

To try the API without the app, open the Swagger UI, call `POST /api/auth/login` with a test account, copy the `accessToken` from the response and paste it into **Authorize**.

### Test accounts

All active test accounts use the same password: the value of `SEED_TEST_PASSWORD` in [`backend/.env.example`](backend/.env.example).

There is no public sign-up: every account is created by the team. There are three sets of test accounts, one per reviewer, so reviewers don't get in each other's way.

Each organisation sees only its own merchants, outlets, terminals, transactions and users. For example, Zagreb Retail Group and Split Trade Solutions are two separate companies with their own data.

> **The server is shared, like a real portal.** An Admin can edit, deactivate or delete other users of their organisation, including test accounts. To try user management, **create your own user** with your real e-mail: you will get the activation e-mail and can then edit, deactivate and delete that user freely. If an account of your set stops working, write to the team or wait for the [daily refresh at 6:00](#daily-refresh-at-600-for-reviewers), which restores it.

### What to look at

1. **Početna**: turnover for Today, 7 days and 30 days, charts by day, card brand and acquirer, latest transactions.
2. **Trgovci** → a merchant → **Prodajna mjesta** → an outlet: merchant and outlet details, terminals.
3. **Terminali**: all terminals with status and type filters.
4. **Transakcije**: filters (date range, status, type, card brand, sales channel, authorisation code, RRN), sorting, transaction details with a masked card number.
5. **Izvještaji**: pick a period and a format, preview the PDF or the CSV, save it to Downloads or share it.
6. **Korisnici** (Admin only): create, edit, deactivate and delete users.

### Known limitations in v0.4

- Terminal details are planned for Sprint 5. Tapping a terminal shows a message that they come in the next version.
- The side menu items **Info**, **Podrška** and **Postavke** show "Uskoro" (coming soon).
- The app is in Croatian with a light theme only. English and the dark theme are planned (story PULSE-77).
- Tests do not run automatically on GitHub yet. The team runs them locally before opening a Pull Request.

---

## Features

| Area | What it does | Sprint |
|---|---|---|
| Authentication | Log in with e-mail and password; tokens stored encrypted on the phone | 1 |
| First login | A new user sets a password through an activation link | 1 |
| Login lockout | Shows the attempts left; locks the account for 15 minutes after 5 failed attempts | 2 |
| Password reset | Reset a forgotten password through an e-mail link | 2 |
| User management | Admins create, edit, activate, deactivate and delete users; roles Admin and User | 1 |
| Dashboard | Turnover, number of transactions, average amount, success rate, charts, latest transactions | 2 |
| Merchants | Search, status filter, merchant details with outlets and terminals | 2–3 |
| Outlets | Outlets of a merchant with search and filters, outlet details with contact and terminals | 3–4 |
| Terminals | Terminal list with status and type filters | 3 |
| Transactions | Filters by date, status, type, card brand, channel, authorisation code and RRN; transaction details; card masking | 2–3 |
| Reports | Daily, weekly and monthly reports in **PDF** and **CSV**, built by separate modules | 4 |
| 7Pay data | Import and scheduled sync of merchants, outlets, terminals and transactions from the 7Pay API | 3 |
| Audit log | Records security-relevant actions on the backend | 4 |
| Planned (Sprint 5) | Terminal details, light and dark theme switch, Croatian and English, Settings screen | 5 |

> There is no public sign-up. An Admin creates each account, and the new user sets their own password through an activation e-mail. A password needs at least 8 characters, with an uppercase letter, a lowercase letter, a digit and a special character.

---

## Modular feature: reports in PDF and CSV

Report generation is built with the **Dependency Inversion Principle**. The report screen depends only on an interface from `:core`; each format is a separate Android module that implements it.

```mermaid
flowchart LR
    APP[":app<br/>report screen, ViewModel"] --> CORE
    PDF[":report-pdf<br/>PdfReportFormat"] --> CORE
    CSV[":report-csv<br/>CsvReportFormat"] --> CORE
    FAKE[":report-fake<br/>previews only"] --> CORE
    CORE[":core<br/>ReportFormat, Report, ReportFilter"]
```

| Module | Depends on | Contains |
|---|---|---|
| `:core` | nothing | `ReportFormat` interface, report models, format discovery (`ReportFormats`) |
| `:report-pdf` | `:core` | PDF built with Android `PdfDocument`, page preview with `PdfRenderer` |
| `:report-csv` | `:core` | CSV for Excel with Croatian settings (semicolon, decimal comma, UTF-8 with BOM), table preview |
| `:report-fake` | `:core` | Sample format for Compose previews; never shown in the app |
| `:app` | `:core` | Report screen, loading report data page by page from the backend |

Each format module registers itself in `src/main/resources/META-INF/services/com.example.paypulse.core.report.ReportFormat`, and the app finds all formats with `ServiceLoader`. **A new format (for example Excel) is a new module plus one Gradle dependency; the screen code does not change.**

Details: [Modular feature in Confluence](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/34177025).

---

## Architecture

```mermaid
flowchart TD
    A["Android app<br/>Kotlin · Jetpack Compose"] -->|REST + JSON, JWT| B
    B["PayPulse backend<br/>Spring Boot"] -->|JDBC| D[("PostgreSQL")]
    B -->|server-side sync| S["7Pay Merchant API"]
```

The detailed diagram with all layers and modules is in [`docs/architecture.png`](docs/architecture.png) (source: [`docs/architecture.drawio`](docs/architecture.drawio)).

![PayPulse system architecture](docs/architecture.png)

Both parts are layered:

| Part | Layers |
|---|---|
| Backend | `controller` (REST, DTOs) → `service` (interface + implementation) → `repository` (Spring Data, JPA Specifications) → PostgreSQL |
| Android | `ui` (Compose screens) → `ViewModel` (UI state) → `domain` (models, rules) → `data` (repositories, Retrofit API) |

Ground rules:

- The app talks **only to our backend**, never to 7Pay directly.
- The 7Pay API key lives **only in backend environment variables**, never in the app or in this repository.
- Every query is limited to the organisation of the logged-in user.
- Card numbers are stored and shown **masked** only.

| Part | Technology |
|---|---|
| Android | Kotlin, Jetpack Compose, Material 3, MVVM, Retrofit, kotlinx.serialization · minSdk 26, targetSdk 37 |
| Backend | Java 21, Spring Boot 4 (Web MVC, Data JPA, Security, OAuth2 resource server), Gradle |
| Database | PostgreSQL, schema created only by Flyway migrations |
| API docs | Swagger UI at `/api/docs` |

### Repository structure

```text
PayPulse-selfservice-portal/
├── android/            Android app (open THIS folder in Android Studio)
│   ├── app/            screens, ViewModels, data layer
│   ├── core/           report interface and models
│   ├── report-pdf/     PDF report module
│   ├── report-csv/     CSV report module
│   └── report-fake/    report sample for previews
├── docs/               architecture diagram (PNG and draw.io source)
└── backend/            Spring Boot API (open THIS folder in IntelliJ IDEA)
    ├── .env.example    environment variables (copy to .env)
    ├── Dockerfile      image used by the public server
    └── src/main/
        ├── java/com/example/paypulse/
        │   ├── controller/  service/  repository/  model/  dto/  mapper/
        │   ├── security/    JWT and organisation scope
        │   ├── integration/ 7Pay client, import and sync
        │   └── seed/        test data generator
        └── resources/db/migration/   Flyway migrations
```

`android/` and `backend/` are separate Gradle projects. Open each one on its own, not the repository root.

---

## Run it locally

You need this only if you want to run the backend yourself. The full step-by-step guide for Windows is in [Confluence](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/20643846).

### Prerequisites

| Tool | Version |
|---|---|
| JDK | **21** (Eclipse Temurin or Microsoft OpenJDK) |
| PostgreSQL + pgAdmin | 17 or newer, port `5432` |
| Android Studio | latest stable, SDK **API 37** |
| Git | latest |
| Docker Desktop | optional, only for API tests |

### 1. Clone

Use a short path without spaces, č/ć/š or OneDrive, for example `C:\dev`:

```powershell
git clone https://github.com/lpolak22/PayPulse-selfservice-portal.git
cd PayPulse-selfservice-portal
```

### 2. Configure

1. In pgAdmin, create a database named `paypulse_db`.
2. In `backend/`, copy `.env.example` to `.env`.
3. In `.env`, set `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` and a `JWT_SECRET` of at least 32 characters. Keep `SEVENPAY_SYNC_ENABLED=false`.

### 3. Database and backend

From `backend/` (on macOS or Linux use `./gradlew`):

```powershell
.\gradlew.bat refreshDb
.\gradlew.bat seed
.\gradlew.bat bootRun
```

- `refreshDb` **deletes** the local schema and runs all Flyway migrations.
- `seed` creates test users in 3 organisations, and merchants, outlets, terminals and 100,000 transactions over the last 13 months for Zagreb Retail Group and Split Trade Solutions. It takes a few minutes.
- `bootRun` starts the API on port 8080.

Check: <http://localhost:8080/api/docs> shows the Swagger UI.

Seed data ends at the moment `seed` ran, so after a few days the dashboard for Today and 7 days gets empty. Instead of seeding again, run:

```powershell
.\gradlew.bat shiftSeedDates
```

It moves all seed transactions forward so the newest one is now. Transactions imported from 7Pay are not changed. Locally, e-mails are sent over SMTP with the settings from `.env`.

### 4. Android app

1. Android Studio → **Open** → the `android/` folder, and wait for Gradle sync.
2. Start an emulator and press **Run**.

The debug app uses `http://10.0.2.2:8080`, which is your computer as seen from the emulator. To use another backend, add `paypulse.apiBaseUrl=https://...` to `android/local.properties`.

### Tests

```powershell
cd backend
.\gradlew.bat unitTest
.\gradlew.bat apiTest
```

`apiTest` starts PostgreSQL in Docker. Without Docker, create a `paypulse_test` database and set `PAYPULSE_TEST_DB_URL` in `.env`.

```powershell
cd android
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

`connectedDebugAndroidTest` needs a running emulator.

### Troubleshooting

| Problem | Fix |
|---|---|
| `password authentication failed for user "postgres"` | Check `SPRING_DATASOURCE_PASSWORD` in `backend/.env`, then run `.\gradlew.bat --stop` |
| Gradle complains about the Java version | Set Gradle JVM to JDK 21 in the IDE settings |
| The dashboard is empty | Data stops at the moment `seed` ran. Run `.\gradlew.bat shiftSeedDates` |
| `UnknownHostException` when starting the backend | The PowerShell window still has old `SPRING_DATASOURCE_*` variables. Open a new window |
| The activation or reset e-mail does not arrive | Check the Spam folder and the SMTP settings in `backend/.env` |
| The seed log says "transactions already exist" | The database already has other transactions. Run `refreshDb` before `seed` |
| The app cannot reach the backend | Check that `bootRun` is running and that the emulator uses `10.0.2.2` |
| Android Studio shows no `app` run configuration | You opened the repository root. Open `android/` |

---

## Deployment

The public server runs the backend from [`backend/Dockerfile`](backend/Dockerfile) on Render, with a PostgreSQL database on Neon. Flyway runs the migrations on every start. The server sends e-mails through the Gmail API over HTTPS (`EMAIL_TRANSPORT=gmail-api`), because the free plan blocks SMTP ports; locally the default SMTP transport is used.

Secrets are set only in the hosting environment variables, never in this repository or in `.env`. The server never uses the 7Pay API key and contains only seed test data. A cronjob on [cron-job.org](https://cron-job.org) runs the [daily refresh](#daily-refresh-at-600-for-reviewers) every morning at 6:00 (Europe/Zagreb). It calls `POST /api/maintenance/seed/refresh` with the header `X-Maintenance-Token`, which must match `SEED_MAINTENANCE_TOKEN` on the server. In one transaction the endpoint moves the seed transactions forward (the same as `shiftSeedDates`) and restores the seed test accounts; users created in the app are not changed. Without the token the endpoint answers 401, and when `SEED_MAINTENANCE_TOKEN` is not set (as locally) it answers 404. A full reset with `refreshDb` and `seed` is done only by hand.

The release APK is built with `.\gradlew.bat assembleRelease` from `android/`. It uses the server address from `paypulse.releaseApiBaseUrl` in `android/gradle.properties`; the signing key is kept outside the repository.

---

## Development workflow

| Branch | Purpose |
|---|---|
| `main` | Stable version, updated at milestones through a Pull Request from `dev` |
| `dev` | Integration branch; finished work is merged here through Pull Requests |
| `PULSE-<N>-short-name` | One branch per Jira task, created from `dev` |

Every commit starts with the Jira key and an area tag, so Jira links it to the task:

```text
PULSE-62 [BE] Add outlet details endpoint
```

Tags: `[AND]` Android, `[BE]` backend, `[DB]` database, `[DOC]` documentation.

Every Pull Request goes into `dev` and needs at least one approving review. A task is done when it meets its Acceptance Criteria and the [Definition of Done](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/4653057).

This repository is public. Never commit passwords, API keys, tokens, `.env`, `local.properties` or the 7Pay API specification.

---

## Documentation

| What | Where |
|---|---|
| Sprints, backlog, tasks | [Jira](https://sreckovici.atlassian.net/jira/software/projects/PULSE/boards/1) |
| Requirements | [WBL Application definition](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/3866635), [User stories](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/17039362) |
| Screen sketches | [Screen sketches (High-fidelity)](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/17104897) |
| Architecture and diagrams | [System Requirements and Architecture](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/20774914), [Data model](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/10715153) |
| Sprint reviews, meetings, daily scrums | [Sprint catalogue](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/16252936) |
| Development environment | [Setup guide](https://sreckovici.atlassian.net/wiki/spaces/7PAY/pages/20643846) |

---

## Team

**Team Srećkovići**: Ana Bilić · Marija Bilić · Ennio David Komljenović · Jan Pobi · Lucija Polak (team lead)

**Company mentors (7Pay):** Kristijan Matanović · Goran Matanović

Problems with access or setup: write to the team or join one of our consultation slots listed in the project blueprint.

---

<div align="center">

FOI Varaždin · 2026

</div>
