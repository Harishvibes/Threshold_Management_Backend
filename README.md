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
| `GET` | `/api/alerts` | `ADMIN` | List all system alerts (optional `?alertType=` and `?metricName=` filters) |---## MongoDB Collections (`threshold_alert_db`1. **`users`**: `_id`, `name`, `email` (unique index), `passwordHash` (BCrypt, never returned), `role` (`ADMIN` or `OPERATOR`), `createdAt`, `updatedAt`2. **`thresholds`**: `_id`, `metricName`, `unit`, `minValue`, `maxValue`, `active`, `createdBy` (`{ userId, name }`), `createdAt`, `updatedAt`     - Partial unique index on `{ metricName: 1 }` where `{ active: true }3. **`monitored_values`**: `_id`, `metricName`, `value`, `thresholdId` (ref `thresholds._id`), `submittedBy` (`{ userId, name }`), `status` (`NORMAL` or `ALERT`), `submittedAt`     - Compound index on `{ "submittedBy.userId": 1, submittedAt: -1 }`4. **`alerts`**: `_id`, `monitoredValueId` (unique ref `monitored_values._id`), `thresholdId` (ref `thresholds._id`), `metricName`, `submittedValue`, `alertType` (`BELOW_MIN` or `ABOVE_MAX`), `breachedLimit`, `thresholdSnapshot` (`{ minValue, maxValue, unit }`), `message`, `submittedBy` (`{ userId, name }`), `createdAt`     - Compound index on `{ "submittedBy.userId": 1, createdAt: -1 }` and unique index on `{ monitoredValueId: 1 }`


---

## Live Links

| Resource | URL |
|---|---|
| **Live Backend** | [https://threshold-management.onrender.com/](https://threshold-management.onrender.com/) |
| **Live Swagger UI** | [https://threshold-management.onrender.com/swagger-ui/index.html](https://threshold-management.onrender.com//swagger-ui/index.html) |
| **Local Swagger UI** (when running locally) | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
