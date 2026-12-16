# VoteNow (Let'sVote) — Online Voting & Contest Platform

**Create. Compete. Vote.**

Unified monorepo for **CT TEAM (7 members)** containing the React Frontend (`frontend/`), Java Spring Boot Backend (`backend/`), PostgreSQL + Mailpit Docker Compose stack (`docker-compose.yml`), sample configuration templates, and seeded demo data.

---

## 1. Repository Structure

```text
votenow/
├── backend/                     # Java 21 + Spring Boot 3.5 Modular Monolith REST API
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/votenow/    # auth, organization, campaign, voting, admin, health, seed
│       └── resources/
│           ├── application.properties
│           ├── application-example.properties
│           └── db/migration/V1__init_schema.sql
├── frontend/                    # React 19 + Vite 6 + TypeScript Web Client
│   ├── .env.example
│   ├── package.json
│   └── src/
├── docker-compose.yml           # PostgreSQL 16 + Mailpit local email catcher
├── .env.example                 # Root environment template
├── docs/                        # SRS (IEEE 830), Sprint plans, evaluation rubric
├── specs/                       # Spec Kit artifacts (spec, plan, data-model, contracts, tasks)
└── PRODUCT-REQUIREMENTS.md
```

---

## 2. Prerequisites

Install the following tools before running locally:

| Tool | Minimum Version | Check Command |
|---|---|---|
| **Java JDK** | 21+ (full JDK with `javac`, LTS 21 or 25) | `java -version` and `javac -version` |
| **Apache Maven** | 3.9+ | `mvn -version` |
| **Node.js & npm** | Node 20+ LTS | `node -v` and `npm -v` |
| **Docker & Docker Compose** | Docker Desktop (macOS/Windows) or Engine (Linux) with Compose v2 | `docker compose version` |
| **Git** | 2.30+ | `git --version` |

---

## 3. Step-by-Step Local Setup (< 10 Minutes)

### Step 1: Clone & switch to your Sprint branch
```bash
git clone https://github.com/TranHuuQuyet/votenow.git
cd votenow
git checkout sprint-1
git pull origin sprint-1
```

### Step 2: Copy sample configuration files
> Local secret/config files are gitignored and MUST NEVER be committed.

**macOS / Linux:**
```bash
cp .env.example .env
cp backend/src/main/resources/application-example.properties backend/src/main/resources/application-local.properties
cp frontend/.env.example frontend/.env
```

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
Copy-Item backend/src/main/resources/application-example.properties backend/src/main/resources/application-local.properties
Copy-Item frontend/.env.example frontend/.env
```

### Step 3: Start PostgreSQL & Mailpit via Docker Compose
> **macOS / Windows:** Open **Docker Desktop** and wait until it shows *Running* (on Windows, ensure WSL 2 is enabled).  
> **Linux:** Ensure the Docker daemon is running (if you get a socket permission error, see [Troubleshooting](#7-troubleshooting)).

```bash
docker compose up -d
```
Verify both containers are running:
```bash
docker compose ps
```
- **PostgreSQL 16:** `localhost:5432` (database `votenow`, user `votenow`)
- **Mailpit SMTP:** `localhost:1025` | **Mailpit Web Inbox:** http://localhost:8025

### Step 4: Start the Java Backend
On first launch, Flyway automatically runs `V1__init_schema.sql` and `DemoDataSeeder` idempotently inserts the 4 demo accounts and sample contests.

**macOS / Linux:**
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
# or: SPRING_PROFILES_ACTIVE=local mvn spring-boot:run
```

**Windows (PowerShell):**
```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
# or:
# $env:SPRING_PROFILES_ACTIVE="local"
# mvn spring-boot:run
```

Verify the backend and database are healthy:

**macOS / Linux:**
```bash
curl http://localhost:8080/api/health
```

**Windows (PowerShell):**
```powershell
curl.exe http://localhost:8080/api/health
# or: Invoke-RestMethod http://localhost:8080/api/health
```
Expected response (`200 OK`):
```json
{
  "status": "UP",
  "database": "UP",
  "timestampUtc": "2026-12-15T..."
}
```

### Step 5: Start the React Frontend
Open a **second terminal** from the repository root:
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173** in your browser. You should see the **Healthy (UP)** badge and the seeded **"CT Innovation Awards 2026"** campaign.

---

## 4. Key Local URLs

| Service | URL | Purpose |
|---|---|---|
| **React Frontend** | http://localhost:5173 | Main VoteNow web application |
| **Java Backend API** | http://localhost:8080 | REST API base URL (`base_url` in Postman) |
| **Health Check** | http://localhost:8080/api/health | Live Backend + PostgreSQL status |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | Interactive API explorer |
| **OpenAPI JSON** | http://localhost:8080/v3/api-docs | Import straight into Postman (`VN-17`) |
| **Mailpit Web UI** | http://localhost:8025 | Inspect local email verification links |

---

## 5. Seeded Local Demo Accounts (Development Only)

> **Warning:** These credentials are for **local development & testing only** and must never be used in production.

The Login page (`/login`) also provides **one-click quick-fill buttons** for all four roles:

| Role | Email | Password | Seeded Permissions |
|---|---|---|---|
| **Admin** | `admin@votenow.local` | `Admin@123456` | Platform Admin (`/admin` dashboard, users, orgs, campaigns, audit logs) |
| **Owner** | `owner@votenow.local` | `Owner@123456` | `OWNER` of **CT Tech Club** (manage org, members, campaigns, categories, entries) |
| **Organizer** | `organizer@votenow.local` | `Organizer@123456` | `ORGANIZER` of **CT Tech Club** (manage campaigns/categories/entries; member edits restricted) |
| **Voter** | `voter@votenow.local` | `Voter@123456` | Verified public voter (free to cast votes on all 3 published entries) |

### Seeded Contest Data
Demo data is automatically inserted on backend startup by `backend/src/main/java/com/votenow/seed/DemoDataSeeder.java` when `app.seed.enabled=true` in `application-local.properties`:
- **Organization:** `CT Tech Club`
- **Active Campaign (`LIVE` results):** *CT Innovation Awards 2026* (`ct-innovation-awards-2026`) — 2 categories (`Web & AI`, `Mobile & IoT`), 3 `PUBLISHED` entries, 1 `DRAFT` entry, and 1 initial vote by `organizer@votenow.local`.
- **Draft Campaign (`AFTER_END` results):** *Spring Hackathon Draft* (`spring-hackathon-draft`) — 1 `PUBLISHED` entry ready for testing Draft edits and `publish -> SCHEDULED`.

Inspect the seeded PostgreSQL tables directly via Docker:
```bash
docker compose exec postgres psql -U votenow -d votenow
```

### Testing Registration & Email Verification Locally
1. Open http://localhost:5173/register and sign up with **any arbitrary test email** (e.g. `student1@test.local`).
2. Open Mailpit at http://localhost:8025 to view the captured verification email.
3. Click the verification link (`/verify-email?token=...`) to activate the account (`PENDING_VERIFICATION -> ACTIVE`), then sign in.

---

## 6. Build Verification Commands

*(Commands are on separate lines so they work in macOS/Linux shells as well as Windows PowerShell 5.1.)*

- **Backend compile:**
  ```bash
  cd backend
  mvn compile
  ```
- **Frontend type-check & production build:**
  ```bash
  cd frontend
  npx tsc --noEmit
  npm run build
  ```

---

## 7. Troubleshooting

- **Docker socket `permission denied` on Linux (`/var/run/docker.sock`):**
  Add your user to the `docker` group and activate it in your shell (log out and back in so all new terminals inherit it), or prefix with `sudo`:
  ```bash
  sudo usermod -aG docker $USER
  newgrp docker
  docker compose up -d
  ```
- **Maven fails with `Fatal error compiling: error: release version 21 not supported`:**
  Your default `java` may point to a JRE-only install (missing `javac`) or an older JDK. Point `JAVA_HOME` to a full JDK 21+ installation:
  - **Linux:**
    ```bash
    JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 SPRING_PROFILES_ACTIVE=local mvn spring-boot:run
    # Permanent system default:
    sudo update-alternatives --set java /usr/lib/jvm/java-21-openjdk-amd64/bin/java
    ```
  - **macOS:**
    ```bash
    export JAVA_HOME=$(/usr/libexec/java_home -v 21)
    SPRING_PROFILES_ACTIVE=local mvn spring-boot:run
    ```
  - **Windows (PowerShell):**
    ```powershell
    $env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21"   # adjust to your JDK 21 folder
    $env:SPRING_PROFILES_ACTIVE="local"
    mvn spring-boot:run
    ```
- **Backend fails immediately on startup (`app.jwt.secret must be configured` or DB auth error):**
  Confirm you copied `application-example.properties` to `backend/src/main/resources/application-local.properties` and passed `-Dspring-boot.run.profiles=local`.
- **Health endpoint returns `503 DEGRADED` (`database: DOWN`):**
  Ensure Docker is running and execute `docker compose up -d`.
- **Port `5432`, `8025`, `8080`, or `5173` already in use:**
  Update the port in `.env`, `backend/src/main/resources/application-local.properties` (`server.port`), and `frontend/.env` (`VITE_API_BASE_URL`).
- **Locked out after 5 failed login attempts (`429 LOGIN_RATE_LIMITED`):**
  This is intentional per `NFR-SEC`. For exploratory local QA, you can temporarily set `app.rate-limit.enabled=false` in your local `application-local.properties` and restart the backend.
- **Reset local database completely:**
  ```bash
  docker compose down -v
  docker compose up -d
  ```

---

## 8. CT Team Git & Jira Conventions

1. Always branch from `sprint-1` (never `main`), e.g. `git checkout -b sprint-1-VN-XX-short-description`.
2. Prefix every commit with your Jira Task ID: `[VN-XX] <type>: <summary>`.
3. Open your PR targeting `sprint-1`, fill out `.github/PULL_REQUEST_TEMPLATE.md`, and attach local run screenshots/evidence to both the PR and Jira ticket before moving to **In Review**.
