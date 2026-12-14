<<<<<<< HEAD
# Threshold-Based Alert Management System — Backend (FSD-44)

Spring Boot REST API for configuring numeric threshold rules, submitting monitored values, and automatically generating persisted alerts when thresholds are breached.

---

## Project Overview

The system enforces dynamic, database-backed threshold rules across two user roles (`ADMIN` and `OPERATOR`):

- **ADMIN** users configure numeric threshold rules (`minValue`, `maxValue`, `unit`) per metric name, update or deactivate (`active = false`) rules, and view all alerts generated across the system.
- **OPERATOR** users view configured threshold rules, submit numeric readings for monitored metrics, view their own submitted values, and view alerts generated from their own submissions.
- **Automatic Alert Generation:** On every value submission, the backend loads the active rule for that metric from MongoDB, saves the reading in `monitored_values`, and automatically inserts an `Alert` document into `alerts` whenever `value < minValue` (`BELOW_MIN`) or `value > maxValue` (`ABOVE_MAX`). Values equal to `minValue` or `maxValue` are `NORMAL`. Manual alert creation, editing, or deletion is not permitted.

---

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.5.7 (Web, Security, Data MongoDB, Validation)
- **Database:** MongoDB Atlas (`threshold_alert_db`)
- **Authentication:** Stateless JWT Bearer tokens via JJWT 0.12.6 + BCrypt password hashing
- **API Docs:** springdoc-openapi 2.8.14 (Swagger UI)
- **Build Tool:** Maven

---

## User Roles and Permissions

Each user has a single role (`ADMIN` or `OPERATOR`):

| Action | `ADMIN` | `OPERATOR` | Public |
|---|---|---|---|
| Register (`OPERATOR` default; `ADMIN` requires `adminKey`), Login, Refresh | Yes | Yes | Yes |
| Create / Update / Deactivate (`active=false`) Thresholds | Yes | No (`403`) | No (`401`) |
| List / Get Thresholds | Yes | Yes | No (`401`) |
| Submit Value & View Own Values (`/api/values/my`) | No (`403`) | Yes | No (`401`) |
| View Own Alerts (`/api/alerts/my`) | No (`403`) | Yes | No (`401`) |
| View All Alerts (`/api/alerts`) | Yes | No (`403`) | No (`401`) |

---

## API Endpoints

All successful responses follow `{ "success": true, "message": "...", "data": ..., "timestamp": "..." }`.  
All error responses follow `{ "success": false, "message": "...", "status": ..., "path": "...", "timestamp": "...", "errors": { ... } }`.

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a user (`OPERATOR` by default; `ADMIN` requires `adminKey`) |
| `POST` | `/api/auth/login` | Public | Authenticate and obtain `accessToken` and `refreshToken` |
| `POST` | `/api/auth/refresh` | Public | Exchange a valid `refreshToken` for new tokens |
| `POST` | `/api/thresholds` | `ADMIN` | Create an active threshold rule (`minValue < maxValue`, one active rule per `metricName`) |
| `PUT` | `/api/thresholds/{id}` | `ADMIN` | Update threshold limits, unit, metricName, or active flag |
| `DELETE` | `/api/thresholds/{id}` | `ADMIN` | Soft-deactivate a threshold rule (`active = false`) |
| `GET` | `/api/thresholds` | `ADMIN`, `OPERATOR` | List thresholds (optional `?active=true\|false` filter) |
| `GET` | `/api/thresholds/{id}` | `ADMIN`, `OPERATOR` | Get a single threshold rule by ID |
| `POST` | `/api/values` | `OPERATOR` | Submit a numeric value and evaluate it against the active MongoDB rule |
| `GET` | `/api/values/my` | `OPERATOR` | List values submitted by the authenticated operator |
| `GET` | `/api/alerts/my` | `OPERATOR` | List alerts generated from the authenticated operator's submissions (optional `?alertType=`) |
| `GET` | `/api/alerts` | `ADMIN` | List all system alerts (optional `?alertType=` and `?metricName=` filters) |

---

## MongoDB Collections (`threshold_alert_db`)

1. **`users`**: `_id`, `name`, `email` (unique index), `passwordHash` (BCrypt, never returned), `role` (`ADMIN` or `OPERATOR`), `createdAt`, `updatedAt`
2. **`thresholds`**: `_id`, `metricName`, `unit`, `minValue`, `maxValue`, `active`, `createdBy` (`{ userId, name }`), `createdAt`, `updatedAt`  
   - Partial unique index on `{ metricName: 1 }` where `{ active: true }`
3. **`monitored_values`**: `_id`, `metricName`, `value`, `thresholdId` (ref `thresholds._id`), `submittedBy` (`{ userId, name }`), `status` (`NORMAL` or `ALERT`), `submittedAt`  
   - Compound index on `{ "submittedBy.userId": 1, submittedAt: -1 }`
4. **`alerts`**: `_id`, `monitoredValueId` (unique ref `monitored_values._id`), `thresholdId` (ref `thresholds._id`), `metricName`, `submittedValue`, `alertType` (`BELOW_MIN` or `ABOVE_MAX`), `breachedLimit`, `thresholdSnapshot` (`{ minValue, maxValue, unit }`), `message`, `submittedBy` (`{ userId, name }`), `createdAt`  
   - Compound index on `{ "submittedBy.userId": 1, createdAt: -1 }` and unique index on `{ monitoredValueId: 1 }`

---

## Steps to Run Locally

1. **Prerequisites:** JDK 21, Maven 3.9+, and a MongoDB Atlas cluster (or local MongoDB).
2. **Configure environment variables:** Copy `.env.example` to `.env` and fill in your values (never commit `.env`):
   ```properties
   MONGODB_URI=mongodb+srv://<user>:<password>@<cluster>/threshold_alert_db?retryWrites=true&w=majority
   JWT_SECRET=<base64-encoded-32-byte-secret>
   ADMIN_EMAIL=admin@thresholdalert.local
   ADMIN_PASSWORD=<strong-password>
   ADMIN_REGISTRATION_KEY=<secret-admin-key>
   FRONTEND_URL=http://localhost:5173
   PORT=8080
   ```
3. **Build and run:**
   ```bash
   mvn clean package
   mvn spring-boot:run
   ```
4. **Open Swagger UI:** `http://localhost:8080/swagger-ui/index.html` (OpenAPI JSON at `http://localhost:8080/v3/api-docs`).

---

## Live Links

- **Live Backend URL:** `<LIVE_BACKEND_URL_PLACEHOLDER>`
- **Live Swagger UI:** `<LIVE_BACKEND_URL_PLACEHOLDER>/swagger-ui/index.html`
- **Live Frontend URL:** `<LIVE_FRONTEND_URL_PLACEHOLDER>`

---

## Swagger Test Sequence

Open `http://localhost:8080/swagger-ui/index.html` and run these calls in order:

### 1. Unauthorized check (`401`)
- Call `GET /api/thresholds` without authorizing -> **Expected:** `401 Unauthorized`

### 2. Log in as seeded ADMIN (`200`)
- `POST /api/auth/login` with your configured `ADMIN_EMAIL` / `ADMIN_PASSWORD`:
  ```json
  {
    "email": "<ADMIN_EMAIL>",
    "password": "<ADMIN_PASSWORD>"
  }
  ```
- **Expected:** `200 OK` with `data.accessToken` and `data.refreshToken`.
- Click **Authorize**, paste `data.accessToken` (without `Bearer`), and click **Authorize**.

### 3. Validation & business error on threshold creation (`400`)
- `POST /api/thresholds`:
  ```json
  {
    "metricName": "TEMPERATURE",
    "unit": "°C",
    "minValue": 80.0,
    "maxValue": 10.0
  }
  ```
- **Expected:** `400 Bad Request` (`minValue must be strictly less than maxValue`).

### 4. Create active threshold rule (`201`)
- `POST /api/thresholds`:
  ```json
  {
    "metricName": "TEMPERATURE",
    "unit": "°C",
    "minValue": 10.0,
    "maxValue": 80.0
  }
  ```
- **Expected:** `201 Created`. Copy `data.id` as `<THRESHOLD_ID>`.

### 5. Duplicate active metric rule (`409`)
- Repeat `POST /api/thresholds` for `"TEMPERATURE"` -> **Expected:** `409 Conflict`.

### 6. Update threshold rule (`200`) and unknown ID (`404`)
- `PUT /api/thresholds/<THRESHOLD_ID>`:
  ```json
  {
    "metricName": "TEMPERATURE",
    "unit": "°C",
    "minValue": 15.0,
    "maxValue": 75.0,
    "active": true
  }
  ```
- **Expected:** `200 OK`.
- `GET /api/thresholds/000000000000000000000000` -> **Expected:** `404 Not Found`.

### 7. Register OPERATOR & verify ADMIN registration key (`403` / `201`)
- `POST /api/auth/register` with `"role": "ADMIN"` and wrong `"adminKey"` -> **Expected:** `403 Forbidden`.
- `POST /api/auth/register` as OPERATOR:
  ```json
  {
    "name": "Ravi Kumar",
    "email": "ravi@alertsystem.test",
    "password": "Ravi@12345"
  }
  ```
- **Expected:** `201 Created`. Copy `data.accessToken` and `data.refreshToken`.
- Repeat with the same email -> **Expected:** `409 Conflict`.

### 8. Switch Authorize token to OPERATOR & check role boundaries (`403`)
- Click **Authorize** -> **Logout** -> paste the OPERATOR `accessToken`.
- Call `POST /api/thresholds` or `GET /api/alerts` -> **Expected:** `403 Forbidden`.
- Call `GET /api/thresholds` -> **Expected:** `200 OK`.

### 9. Submit values & verify automatic alert generation (`400` / `201` / `200`)
- `POST /api/values` for an unconfigured metric:
  ```json
  {
    "metricName": "UNKNOWN_METRIC",
    "value": 50.0
  }
  ```
- **Expected:** `400 Bad Request` (nothing saved).
- `POST /api/values` with a boundary/normal value:
  ```json
  {
    "metricName": "TEMPERATURE",
    "value": 75.0
  }
  ```
- **Expected:** `201 Created`, `data.status` = `"NORMAL"`.
- `POST /api/values` with an out-of-range value:
  ```json
  {
    "metricName": "TEMPERATURE",
    "value": 95.0
  }
  ```
- **Expected:** `201 Created`, `data.status` = `"ALERT"`.
- `GET /api/values/my` -> **Expected:** `200 OK` (returns both readings).
- `GET /api/alerts/my` -> **Expected:** `200 OK` (returns the `ABOVE_MAX` alert).

### 10. Refresh token (`200` / `401`) & Admin alert overview + soft delete (`200`)
- `POST /api/auth/refresh` with `{"refreshToken": "<OPERATOR_REFRESH_TOKEN>"}` -> **Expected:** `200 OK` (new token pair); sending an access token or invalid string returns `401 Unauthorized`.
- Re-authorize with the ADMIN `accessToken`:
  - `GET /api/alerts` -> **Expected:** `200 OK` (shows all alerts).
  - `DELETE /api/thresholds/<THRESHOLD_ID>` -> **Expected:** `200 OK` with `data.active = false`.
=======
# Threshold_Alert_Backend
>>>>>>> 6d61ac0fed7db0865d79e833b1d95bbccbda0a9e
