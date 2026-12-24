# VN-17 Postman Collection & Local Environment Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Deliver a complete, locally verified Postman v2.1 Collection (`postman/Let'sVote.postman_collection.json`) and Local Environment (`postman/Let'sVote.local.postman_environment.json`) covering all 49 Java Backend MVP v1 route mappings for all 7 CT Team members.

**Architecture:** Hand-craft the Postman Collection directly from the 7 Spring Boot controllers and DTOs into 6 logical folders (`01. Health`, `02. Auth`, `03. Organization`, `04. Campaign, Category & Entry`, `05. Public & Voting`, `06. Admin`), with collection-level Bearer auth (`{{token}}`), `noauth` on public endpoints, 1-click role logins backed by `DemoDataSeeder`, and post-response scripts that auto-save tokens and chain resource IDs. Validate structurally via a script and verify live end-to-end against local Docker Compose (PostgreSQL + Mailpit) and Spring Boot (`local` profile).

**Tech Stack:** Postman Collection Schema v2.1.0, Postman Environment JSON, Spring Boot 3.5 (`http://localhost:8080`), Docker Compose (PostgreSQL 16 + Mailpit), Python 3 / Newman (for structural & live verification).

**Spec:** [docs/superpowers/specs/2026-12-16-vn17-postman-collection-design.md](file:///home/tranquan/Project/votenow/docs/superpowers/specs/2026-12-16-vn17-postman-collection-design.md)

## Global Constraints

- Output files MUST be saved at `postman/Let'sVote.postman_collection.json` and `postman/Let'sVote.local.postman_environment.json`.
- All 49 route mappings across the 7 backend controllers MUST be covered; no OpenAPI/Swagger sync or backend source changes in this task.
- `token` and all runtime IDs in `Let'sVote.local.postman_environment.json` MUST be empty strings (`""`) in Git — zero real JWTs or secrets committed (Constitution Principle IV).
- Work happens on branch `sprint-1-VN-17-postman-collection` targeting `sprint-1` with `[VN-17]` commit prefix.
- Local execution against `http://localhost:8080` MUST be verified before committing and opening the PR.

## Review Focus

- **Repeated runs colliding on unique slugs/names (`409 Conflict`):** Create requests (`Create Organization`, `Create Campaign`, `Create Category`, `Create Entry`, `Register`) use Postman's `{{$timestamp}}` dynamic variable in names/slugs/emails so teammates can hit Send repeatedly without `409`.
- **Role-token mismatch (`403 Forbidden`):** Protected endpoints require specific roles (`Owner`, `Organizer`, `Voter`, `Admin`); the `02. Auth` folder includes 4 1-click `Login - <Role>` requests that each overwrite `{{token}}` and `{{user_id}}` cleanly.
- **Voter identity spoofing guard (`403 IDENTITY_MISMATCH`):** `POST /api/v1/votes` rejects mismatched `userId`; the Postman body sends only `{"entryId": "{{public_entry_id}}"}`.
- **Accidental secret/token commit:** `Let'sVote.local.postman_environment.json` is verified after testing to guarantee `token` remains `""` in Git.
- **Unauthenticated endpoints sending stale tokens:** `Health`, `Register`, `Verify Email`, `Resend Verification`, `Login`, and `Public Campaigns` explicitly set `"auth": {"type": "noauth"}` so an expired `{{token}}` never breaks public calls.

---

### Task 1: Create Local Postman Environment (`postman/Let'sVote.local.postman_environment.json`)

**Files:**
- Create: `postman/Let'sVote.local.postman_environment.json`

**Interfaces:**
- Produces environment variables consumed by all requests in Task 2:
  - `base_url` = `"http://localhost:8080"`
  - `token` = `""` (type `"secret"`)
  - `user_id`, `org_id`, `campaign_id`, `category_id`, `entry_id`, `public_campaign_id`, `public_entry_id`, `member_user_id`, `target_user_id`, `verification_token` = `""` (type `"default"`)

- [ ] **Step 1: Create `postman/Let'sVote.local.postman_environment.json`**

Write a valid Postman Environment export JSON named `"Let'sVote Local"` (`_postman_variable_scope: "environment"`) containing the 12 variables listed in Interfaces, with `base_url` set to `"http://localhost:8080"` and all other values set to `""`.

- [ ] **Step 2: Validate environment JSON structure and secret hygiene**

Run:
```bash
python3 -c '
import json
env = json.load(open("postman/Let'\''sVote.local.postman_environment.json"))
assert env["name"] == "Let'\''sVote Local"
assert env["_postman_variable_scope"] == "environment"
vals = {v["key"]: v["value"] for v in env["values"] if v.get("enabled")}
assert vals["base_url"] == "http://localhost:8080"
assert vals["token"] == "", "token must be empty in git"
for k in ["user_id","org_id","campaign_id","category_id","entry_id","public_campaign_id","public_entry_id","member_user_id","target_user_id","verification_token"]:
    assert vals[k] == "", f"{k} must be empty"
print("ENV OK:", len(vals), "variables")
'
```
Expected: `ENV OK: 12 variables` with exit code `0`.

---

### Task 2: Create Full Postman Collection (`postman/Let'sVote.postman_collection.json`)

**Files:**
- Create: `postman/Let'sVote.postman_collection.json`

**Interfaces:**
- Consumes: All 12 environment variable names from Task 1 (`{{base_url}}`, `{{token}}`, `{{user_id}}`, `{{org_id}}`, `{{campaign_id}}`, `{{category_id}}`, `{{entry_id}}`, `{{public_campaign_id}}`, `{{public_entry_id}}`, `{{member_user_id}}`, `{{target_user_id}}`, `{{verification_token}}`).
- Produces: Valid Postman Collection v2.1.0 JSON covering all 49 route mappings (52 requests total including 3 extra 1-click role login helpers) across 6 folders:
  1. `01. Health` (2): `GET /api/health`, `GET /api/v1/health` (`noauth`)
  2. `02. Auth` (12): `POST /api/v1/auth/login` x4 (`Owner`, `Admin`, `Organizer`, `Voter` — `noauth`, post-response script saves `accessToken` -> `token` and `user.id` -> `user_id`), `POST /register` (`noauth`, `{{$timestamp}}` email), `POST /verify-email` (`noauth`), `GET /verify-email?token={{verification_token}}` (`noauth`), `POST /resend-verification` (`noauth`), `GET /me`, `PATCH /me`, `POST /change-password`, `POST /logout`
  3. `03. Organization` (9): `GET /api/v1/organizations` (saves first org `id` -> `org_id`), `POST /api/v1/organizations` (`{{$timestamp}}` name, saves `id` -> `org_id`), `GET /{orgId}`, `PATCH /{orgId}`, `GET /{orgId}/members` (saves non-owner member `userId` -> `member_user_id` if present), `POST /{orgId}/members`, `PATCH /{orgId}/members/{userId}`, `DELETE /{orgId}/members/{userId}`, `GET /{orgId}/stats`
  4. `04. Campaign, Category & Entry` (17 across 3 subfolders):
     - `Campaigns` (7): `GET` (saves first `id` -> `campaign_id`), `POST` (`{{$timestamp}}` slug, future UTC `startAt`/`endAt`, saves `id` -> `campaign_id`), `GET /{campaignId}`, `PATCH /{campaignId}`, `POST /{campaignId}/lifecycle`, `GET /{campaignId}/stats`, `GET /{campaignId}/leaderboard`
     - `Categories` (4): `GET` (saves first `id` -> `category_id`), `POST` (saves `id` -> `category_id`), `PATCH /{categoryId}`, `DELETE /{categoryId}`
     - `Entries` (6): `GET` (saves first `id` -> `entry_id`), `POST` (`{{$timestamp}}` slug, valid `https://` `mediaUrl`, saves `id` -> `entry_id`), `PATCH /{entryId}`, `POST /{entryId}/publish`, `POST /{entryId}/unpublish`, `DELETE /{entryId}`
  5. `05. Public & Voting` (7 across 2 subfolders):
     - `Public Campaigns` (5, all `noauth`): `GET /api/v1/public/campaigns` (saves first `id` -> `public_campaign_id`), `GET /{campaignId}`, `GET /{campaignId}/entries` (saves first `id` -> `public_entry_id`), `GET /{campaignId}/entries/{entryId}`, `GET /{campaignId}/leaderboard`
     - `Voting` (2): `POST /api/v1/votes` (body `{"entryId": "{{public_entry_id}}"}`), `GET /api/v1/votes/me`
  6. `06. Admin` (5): `GET /api/v1/admin/users` (saves first non-admin user `id` -> `target_user_id`), `POST /api/v1/admin/users/{userId}/status`, `GET /api/v1/admin/organizations`, `GET /api/v1/admin/campaigns`, `GET /api/v1/admin/audit-logs`

- [ ] **Step 1: Author `postman/Let'sVote.postman_collection.json`**

Generate the complete Postman v2.1.0 JSON file with:
- Collection-level `auth`: `bearer` using `{{token}}`.
- `Content-Type: application/json` header on every `POST`/`PATCH` request with a raw JSON body.
- Exact DTO field names verified against `AuthDtos`, `OrganizationDtos`, `CampaignDtos`, `VotingDtos`, and `AdminDtos`.
- Post-response `test` scripts asserting HTTP status codes and saving `token`, `user_id`, `org_id`, `campaign_id`, `category_id`, `entry_id`, `public_campaign_id`, `public_entry_id`, `member_user_id`, `target_user_id` into `pm.environment`.
- Concise request descriptions noting required role (`Public`, `Authenticated`, `Owner`, `Owner/Organizer`, `Voter`, `Admin`) and valid enum values.

- [ ] **Step 2: Run structural & route-coverage validation against all 7 Java controllers**

Run a Python verification script checking:
1. Valid JSON and Postman v2.1.0 schema URL (`https://schema.getpostman.com/json/collection/v2.1.0/collection.json`).
2. Collection-level Bearer auth uses `{{token}}`, and all public/unauthenticated endpoints explicitly specify `"noauth"`.
3. Every single `(METHOD, path)` pair across all 49 Spring controller mappings is present in the collection (normalized path variables `{id}` == `{{id}}`).
4. Zero hardcoded JWT strings (`eyJ...`) anywhere in `postman/`.
5. Every `test` script parses cleanly with `node --check` (or equivalent JS syntax check).

Expected: `49/49 controller routes matched`, `52 requests validated`, `0 secrets found`, exit code `0`.

---

### Task 3: Local Stack Startup & End-to-End API Smoke Verification

**Files:**
- Read-only verification against `postman/Let'sVote.postman_collection.json` and `postman/Let'sVote.local.postman_environment.json`

**Interfaces:**
- Consumes: Both JSON files from Tasks 1 & 2, local Docker Compose (`postgres`, `mailpit`), and Spring Boot Backend (`local` profile on `http://localhost:8080`).
- Produces: Passing live HTTP execution log across all 6 folders proving every core flow works locally.

- [ ] **Step 1: Verify local config and start Docker Compose + Java Backend**

Check `backend/src/main/resources/application-local.properties` exists (copy from `application-example.properties` if absent), ensure `docker compose up -d` is healthy, and confirm `curl -sf http://localhost:8080/api/health` returns `{"status":"UP","database":"UP",...}` (starting `mvn spring-boot:run -Dspring-boot.run.profiles=local` if not already running).

- [ ] **Step 2: Execute core API flows directly from the exported Postman JSON files**

Run the collection's actual requests against `http://localhost:8080` (via Newman if available, or a Python runner loading `Let'sVote.postman_collection.json` + `Let'sVote.local.postman_environment.json` and executing the request definitions + variable chaining in order):
1. `01. Health`: `GET /api/health` (`200`), `GET /api/v1/health` (`200`)
2. `02. Auth`: `Login - Owner` (`200`, captures `token`), `GET /api/v1/auth/me` (`200`)
3. `03. Organization`: `List My Organizations` (`200`, captures `org_id`), `Get Organization Detail` (`200`), `List Members` (`200`), `Get Organization Stats` (`200`)
4. `04. Campaign, Category & Entry`: `List Campaigns` (`200`), `Create Campaign` (`201`, captures `campaign_id`), `Update Draft Campaign` (`200`), `Create Category` (`201`, captures `category_id`), `Create Entry` (`201`, captures `entry_id`), `Publish Entry` (`200`), `Unpublish Entry` (`200`), `Delete Entry` (`204`), `Delete Category` (`204`), `Get Campaign Stats` (`200`), `Get Internal Leaderboard` (`200`)
5. `05. Public & Voting`: `List Public Campaigns` (`200`, captures `public_campaign_id`), `Get Public Campaign Detail` (`200`), `List Public Entries` (`200`, captures `public_entry_id`), `Get Public Entry Detail` (`200`), `Get Public Leaderboard` (`200`), `Login - Voter` (`200`), `My Vote History` (`200`)
6. `06. Admin`: `Login - Admin` (`200`), `List Users` (`200`), `List Organizations` (`200`), `List Campaigns` (`200`), `List Audit Logs` (`200`)

Expected: Every request succeeds with its expected `2xx` status code and valid JSON payload, and any created temporary test category/entry is cleaned up.

- [ ] **Step 3: Re-verify environment file stayed clean**

Run `git status` and re-run the Task 1 validation check to guarantee `token` is still `""` in `postman/Let'sVote.local.postman_environment.json`.

---

### Task 4: Commit `[VN-17]` & Hand Off PR / Jira Screenshot Checklist

**Files:**
- Stage & commit: `postman/Let'sVote.postman_collection.json`, `postman/Let'sVote.local.postman_environment.json` (plus `docs/superpowers/specs/` and `docs/superpowers/plans/` only if the user confirms they want them in the PR; otherwise remove/leave untracked per user preference).

- [ ] **Step 1: Review `git status` and `git diff` for Constitution Principle IV & VI compliance**

Run `git status` and confirm zero secret files (`.env`, `application-local.properties`) or real tokens are staged.

- [ ] **Step 2: Commit with `[VN-17]` prefix**

```bash
git add postman/Let'sVote.postman_collection.json postman/Let'sVote.local.postman_environment.json
git commit -m "[VN-17] feat: add Postman collection and local environment for VoteNow API"
```

- [ ] **Step 3: Hand off Jira screenshot & PR steps**

Provide the user with:
- Exact Postman Desktop import steps (`Import` → select both `postman/*.json` files → choose `Let'sVote Local` → run `Login - Owner` + Collection Runner) to capture the required Postman screenshot for Jira `VN-17`.
- Draft PR description pre-filled for `.github/PULL_REQUEST_TEMPLATE.md` targeting `sprint-1` (do not push or open PR without user confirmation).
