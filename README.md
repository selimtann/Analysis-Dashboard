> GitHub kopyasının ortam değişkenleri ve sürüm bilgileri: [GITHUB-KURULUM.md](GITHUB-KURULUM.md).

# Analysis Dashboard

A Spring Boot application for monitoring PLC devices, production lines, barcode records, API operation results, users, roles, and security events.

The project provides:

- A Thymeleaf-based web interface
- A versioned REST API under `/api/v1`
- Spring Security authentication and authorization
- Role-based access control
- Mandatory password change on first login
- Admin user management
- Admin PLC management
- Security event logging
- Pagination and filtering support
- DTO-based API responses
- Consistent success and error response formats
- Global exception handling

The existing Thymeleaf pages and the REST API work together without exposing JPA entities directly through API responses.

---

## Technologies

- Java 17
- Spring Boot 3.5.4
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- PostgreSQL
- Jakarta Validation
- Lombok
- Maven

---

## Main Features

### Monitoring

- Dashboard statistics
- PLC list and latest PLC status
- Production line list
- Line-based barcode details
- Barcode search and filtering
- PLC status history support through `plc_log`

### Security

- Form login for the web interface
- HTTP Basic authentication for the REST API
- BCrypt password hashing
- Role-based URL authorization
- Mandatory password change after account creation or password reset
- Login success, login failure, logout, password, and user-management logs
- Access-denied page for unauthorized web requests

### Administration

- User listing
- User creation
- User update
- Password reset
- User activation and deactivation
- Protection against disabling the last active administrator
- PLC creation
- PLC update
- Security log viewing

---

## Project Architecture

The application follows a layered structure:

```text
Browser / REST Client
        ↓
Controller
        ↓
DTO
        ↓
Service
        ↓
Repository
        ↓
Entity
        ↓
PostgreSQL
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Receives web or REST requests and returns views or API responses |
| DTO | Transfers and validates request/response data |
| Service | Applies business rules and coordinates operations |
| Repository | Accesses PostgreSQL through Spring Data JPA |
| Entity | Represents database tables |
| Projection | Represents selected fields returned by custom queries |
| Security | Handles authentication, authorization, password rules, and security events |

---

## Project Structure

```text
src/main/java/com/sistek/sos/analysis_dashboard
├── controllers
│   ├── api
│   │   ├── BarcodeApiController.java
│   │   ├── DashboardApiController.java
│   │   ├── LineApiController.java
│   │   └── PlcApiController.java
│   └── web
│       ├── AccessDeniedController.java
│       ├── AccountController.java
│       ├── AdminController.java
│       ├── AdminPlcController.java
│       ├── AdminUserController.java
│       ├── IndexController.java
│       ├── LineController.java
│       ├── LoginController.java
│       ├── PlcController.java
│       └── SecurityLogController.java
├── dto
│   ├── ApiResponse.java
│   ├── BarcodeDataDto.java
│   ├── ChangeOwnPasswordDto.java
│   ├── DashboardStatsDto.java
│   ├── LineInfoDto.java
│   ├── PagedResponseDto.java
│   ├── PlcCreateDto.java
│   ├── PlcInfoDto.java
│   ├── PlcUpdateDto.java
│   ├── UserCreateDto.java
│   ├── UserPasswordResetDto.java
│   ├── UserSummaryDto.java
│   └── UserUpdateDto.java
├── entities
│   ├── AppUser.java
│   ├── BarcodeData.java
│   ├── LineInfo.java
│   ├── PlcInfo.java
│   ├── Role.java
│   ├── SecurityEventType.java
│   └── SecurityLog.java
├── exception
│   ├── GlobalExceptionHandler.java
│   ├── InvalidParameterException.java
│   └── ResourceNotFoundException.java
├── projections
│   └── PlcStatusProjection.java
├── repositories
│   ├── AppUserRepository.java
│   ├── BarcodeDataRepository.java
│   ├── LineInfoRepository.java
│   ├── PlcInfoRepository.java
│   └── SecurityLogRepository.java
├── security
│   ├── AuthenticationEventListener.java
│   ├── CustomUserDetailsService.java
│   ├── CustomUserPrincipal.java
│   ├── InitialAdminInitializer.java
│   ├── InitialNormalUserInitializer.java
│   ├── MandatoryPasswordChangeFilter.java
│   ├── SecurityConfig.java
│   └── SecurityLogoutSuccessHandler.java
├── services
│   ├── AppUserService.java
│   ├── BarcodeDataService.java
│   ├── LineInfoService.java
│   ├── PlcInfoService.java
│   └── SecurityLogService.java
└── util
    └── ApiValidation.java
```

Thymeleaf templates are located under:

```text
src/main/resources/templates
```

---

## Database Tables

| Table | Purpose |
|---|---|
| `app_user` | User accounts, roles, password hashes, account status |
| `security_log` | Authentication and administration event logs |
| `plc_info` | PLC identity, IP address, status, and last status date |
| `plc_log` | PLC status history |
| `line_info` | Production line information |
| `barcode_data` | Barcode records and API processing results |

---

## Running the Application

### 1. Configure PostgreSQL

Update the database properties in `application.properties`.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/analysis_dashboard
spring.datasource.username=postgres
spring.datasource.password=your_password
```

Do not commit real database passwords to source control.

### 2. Configure the Initial Administrator

The initial administrator is created only when the configured username does not already exist.

```properties
app.initial-admin.username=admin
app.initial-admin.password=temporary_password
app.initial-admin.full-name=System Administrator
```

The initial administrator is created with:

```text
role = ADMIN
enabled = true
mustChangePassword = true
```

The password is stored with BCrypt, and the administrator must choose a new password after the first successful login.

### 3. Start the Application

```bash
mvn spring-boot:run
```

Or run `AnalysisDashboardApplication` directly from the IDE.

Default address:

```text
http://localhost:8080
```

---

## Testing

The automated test suite runs against a real PostgreSQL database started by
Testcontainers. Docker Desktop must be running before the tests are started.

On Windows PowerShell, open a terminal in the project root and set the Docker
connection used by Testcontainers:

```powershell
cd "<project-root>"
$env:DOCKER_HOST="tcp://localhost:2375"
$env:TESTCONTAINERS_HOST_OVERRIDE="localhost"
```

Run the complete verification suite:

```powershell
.\mvnw.cmd clean verify
```

Run one test class while developing:

```powershell
.\mvnw.cmd -Dtest=ApiControllerTest test
```

Run multiple test classes from PowerShell by quoting the Maven property:

```powershell
.\mvnw.cmd "-Dtest=ApiValidationTest,GlobalExceptionHandlerTest" test
```

The test profile is configured in:

```text
src/test/resources/application-test.properties
```

Integration tests share `AbstractIntegrationTest`, which starts a
`postgres:16-alpine` container and wires the container JDBC URL into Spring.
Hibernate creates the JPA entity tables with `ddl-auto=create-drop`.

The monitoring tables used only by native queries are created by test SQL
scripts because they are not represented by JPA entities:

```text
src/test/resources/sql/create-monitoring-tables.sql
src/test/resources/sql/clean-monitoring-tables.sql
```

JaCoCo runs during `verify`; the HTML coverage report is generated at:

```text
target/site/jacoco/index.html
```

Known application defects found by the tests are documented in:

```text
DEFECTS.md
```

Notes:

- The suite does not require a manually created local PostgreSQL database.
- Docker must be available before `mvn clean verify` starts.
- Native query tests use small, deterministic datasets inserted during each
  test.
- Production code was not changed for defects found by tests; defects are
  recorded in `DEFECTS.md`.

### Test Scope Notes

- Unit tests cover DTO mapping, API validation, API exception envelopes, custom
  security principals, authentication event handlers, logout handling, and the
  mandatory password-change filter without starting Spring or Docker.
- Integration tests use Testcontainers PostgreSQL for service, repository,
  MVC, security-flow, API, and composite-key table behavior.
- The native monitoring tables `plc_log`, `line_log`, and `barcode_data` are
  created by test SQL scripts because they are queried by native SQL but are
  not represented by JPA entities.
- Thymeleaf pages are tested at the MVC contract level: returned view names,
  redirects, status codes, model attributes, form validation, and persistence
  side effects. Pixel-perfect HTML rendering and browser layout are not tested
  because the task is an automated backend test suite, not an end-to-end UI
  browser suite.
- Docker daemon availability is intentionally left as an environment
  prerequisite; tests verify application behavior after Testcontainers can
  start PostgreSQL.
- Known product defects are documented with passing characterization tests
  instead of changing production code, per the assignment rule.

---

# Spring Security

## Roles

| Role | Web Access | Admin Access | REST API |
|---|---|---|---|
| `ADMIN` | Yes | Yes | Read and state-changing operations |
| `USER` | Yes | No | No |
| `API_USER` | No | No | Read operations allowed by the API security chain |

Spring Security authorities are generated as:

```text
ADMIN    → ROLE_ADMIN
USER     → ROLE_USER
API_USER → ROLE_API_USER
```

---

## Security Filter Chains

The project uses two `SecurityFilterChain` definitions.

### REST API Security

Applies to:

```text
/api/v1/**
```

Properties:

- HTTP Basic authentication
- Stateless session management
- CSRF disabled for the API chain
- `ADMIN` and `API_USER` can access permitted GET endpoints
- State-changing operations are restricted to `ADMIN`

### Web Security

| URL | Access |
|---|---|
| `/login`, `/error`, static resources | Public |
| `/admin/**` | `ADMIN` |
| `/`, `/plcs/**`, `/lines/**`, `/account/**` | `ADMIN`, `USER` |
| `/api/**` through the web chain | Denied |

Unauthorized web access is redirected to:

```text
/access-denied
```

---

## Login Flow

```text
GET /
↓
SecurityConfig checks authentication
↓
Unauthenticated user is redirected to /login
↓
LoginController returns login.html
↓
User submits POST /login
↓
Spring Security intercepts the request
↓
CustomUserDetailsService
↓
AppUserRepository.findByUsername()
↓
AppUser
↓
CustomUserPrincipal
↓
BCrypt password verification
↓
enabled check
↓
role check
↓
mustChangePassword check
↓
Authorized page
```

Important distinction:

```text
GET /login  → LoginController
POST /login → Spring Security
```

---

## First-Login Password Change

A user created by an administrator receives a temporary password and is saved with:

```text
mustChangePassword = true
```

Flow:

```text
Successful login
↓
SecurityConfig detects mustChangePassword = true
↓
/account/change-password?required
↓
MandatoryPasswordChangeFilter blocks other protected pages
↓
AccountController receives the password-change form
↓
AppUserService validates and hashes the new password
↓
mustChangePassword = false
↓
Current session is closed
↓
/login?passwordChanged
↓
User signs in with the new password
```

The same rule is applied after an administrator resets a user's password.

---

## API-Only Users

```text
API_USER submits valid web login credentials
↓
Authentication succeeds
↓
SecurityConfig detects ROLE_API_USER
↓
Web session is terminated
↓
User is redirected to /login?apiOnly
```

This is not an access-denied flow. The account is intended only for REST API access.

---

## Password Security

```text
Raw password
↓
BCrypt PasswordEncoder
↓
Password hash
↓
app_user table
```

Passwords are never stored as plain text or returned through view DTOs.

---

## Security Event Logging

Examples:

- `LOGIN_SUCCESS`
- `LOGIN_FAILURE`
- `LOGOUT`
- `USER_CREATED`
- `USER_UPDATED`
- `USER_STATUS_CHANGED`
- `PASSWORD_CHANGED`
- `PASSWORD_RESET_BY_ADMIN`

Login event flow:

```text
Spring Security authentication event
↓
AuthenticationEventListener
↓
SecurityLogService
↓
SecurityLogRepository
↓
security_log
```

Logout flow:

```text
POST /logout
↓
Spring Security closes the session
↓
SecurityLogoutSuccessHandler
↓
SecurityLogService
↓
LOGOUT record
↓
/login?logout
```

---

# User Administration

Base path:

```text
/admin/users
```

Only `ADMIN` can use these pages.

## Supported Operations

| Operation | Description |
|---|---|
| List users | Displays safe user information without password hashes |
| Create user | Creates an account with a temporary BCrypt password |
| Update user | Updates username, full name, role, and enabled status |
| Reset password | Assigns a temporary password and forces password change |
| Toggle status | Activates or deactivates an account |

Protection rules:

- An administrator cannot deactivate their own account.
- The last active administrator cannot be deactivated.
- Username duplication is rejected.
- Password hashes are not exposed through user DTOs.

```text
Admin form
↓
AdminUserController
↓
User DTO
↓
AppUserService
↓
AppUserRepository
↓
app_user
↓
SecurityLogService
↓
security_log
```

---

# PLC Management

## PLC Entity

`PlcInfo` maps to the `plc_info` table.

| Field | Description |
|---|---|
| `plcId` | Unique PLC identifier |
| `plcIp` | PLC IP address |
| `status` | Current PLC status |
| `lastStatusDate` | Last status update date |

Supported status values:

```text
ACTIVE
PASSIVE
NOCOMM
```

---

## Admin PLC Web Routes

Base path:

```text
/admin/plcs
```

| Method | URL | Description |
|---|---|---|
| GET | `/admin/plcs` | PLC management list |
| GET | `/admin/plcs/new` | Open PLC creation form |
| POST | `/admin/plcs` | Create a PLC |
| GET | `/admin/plcs/{plcId}/edit` | Open PLC update form |
| POST | `/admin/plcs/{plcId}/edit` | Update PLC IP and status |

PLC deletion is not currently implemented in `AdminPlcController`.

---

## PLC Creation Flow

```text
GET /admin/plcs/new
↓
AdminPlcController creates an empty PlcCreateDto
↓
admin/plc-create.html
↓
Administrator enters PLC ID, IP address, and status
↓
POST /admin/plcs
↓
@Valid validates PlcCreateDto
↓
AdminPlcController.createPlc()
↓
PlcInfoService.createPlc()
↓
Input values are trimmed
↓
Status is normalized to uppercase
↓
Duplicate PLC ID is rejected
↓
PlcInfo is created
↓
lastStatusDate = LocalDateTime.now()
↓
PlcInfoRepository.save()
↓
INSERT into plc_info
↓
Redirect to /admin/plcs
```

### PLC Creation Validation

| Field | Rule |
|---|---|
| `plcId` | Required, maximum 100 characters |
| `plcIp` | Required, maximum 45 characters |
| `status` | Required, `ACTIVE`, `PASSIVE`, or `NOCOMM` |

The service assigns `lastStatusDate`; it is not entered by the user.

---

## PLC Update Flow

```text
GET /admin/plcs/{plcId}/edit
↓
PLC is loaded by ID
↓
PlcUpdateDto is populated
↓
admin/plc-edit.html
↓
POST /admin/plcs/{plcId}/edit
↓
PlcInfoService.updatePlc()
↓
IP and status are validated
↓
lastStatusDate is updated
↓
PlcInfoRepository.save()
```

The PLC ID is not changed during update.

---

## Latest PLC Status

`PlcInfoRepository.findAllWithLatestStatus()` combines `plc_info` with the newest matching row from `plc_log`.

```text
PLC record
↓
Find latest plc_log row by date and sequence
↓
Log exists?
├── Yes → Use log status and date
└── No  → Use plc_info status and lastStatusDate
```

The query returns `PlcStatusProjection`.

---

# Existing Web Pages

| Method | URL | Description | Access |
|---|---|---|---|
| GET | `/` | Dashboard home page | `ADMIN`, `USER` |
| GET | `/login` | Login page | Public |
| GET | `/account/change-password` | Password change page | `ADMIN`, `USER` |
| GET | `/plcs` | PLC list page | `ADMIN`, `USER` |
| GET | `/lines` | Production line list page | `ADMIN`, `USER` |
| GET | `/lines/{lineId}` | Barcode details for a production line | `ADMIN`, `USER` |
| GET | `/admin` | Admin dashboard | `ADMIN` |
| GET | `/admin/users` | User management | `ADMIN` |
| GET | `/admin/security-logs` | Security log list | `ADMIN` |
| GET | `/admin/plcs` | PLC management | `ADMIN` |
| GET | `/access-denied` | Unauthorized access page | Authenticated flow |

---

# REST API

Base URL:

```text
http://localhost:8080/api/v1
```

Every endpoint returns an `ApiResponse<T>` wrapper.

## Authentication

Use HTTP Basic authentication for `/api/v1/**`.

```bash
curl -u username:password http://localhost:8080/api/v1/plcs
```

## Successful Response Format

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

## Error Response Format

```json
{
  "success": false,
  "data": null,
  "error": "Error message"
}
```

---

## Pagination Rules

| Parameter | Default | Rule |
|---|---:|---|
| `page` | `0` | Must be greater than or equal to `0` |
| `size` | `20` | Must be between `1` and `100` |

```text
GET /api/v1/lines?page=0&size=20
```

```json
{
  "items": [],
  "currentPage": 0,
  "totalPages": 0,
  "totalItems": 0,
  "pageSize": 20
}
```

---

# REST Endpoints

## Dashboard

```http
GET /api/v1/dashboard/stats
```

Returns line, PLC, and barcode statistics.

## Lines

```http
GET /api/v1/lines
GET /api/v1/lines/{lineId}
GET /api/v1/lines/{lineId}/barcodes
```

Barcode query parameters:

- `page`
- `size`
- `search`
- `status`

## Barcodes

```http
GET /api/v1/barcodes
```

Query parameters:

- `page`
- `size`
- `search`
- `status`
- `lineId`

## PLCs

```http
GET /api/v1/plcs
GET /api/v1/plcs/{plcId}
```

List query parameters:

- `page`
- `size`

---

# Error Handling

The REST API uses `GlobalExceptionHandler`.

## Resource Not Found — HTTP 404

```json
{
  "success": false,
  "data": null,
  "error": "PLC not found with id: unknown-plc"
}
```

## Invalid Parameter — HTTP 400

```json
{
  "success": false,
  "data": null,
  "error": "Page must be greater than or equal to 0"
}
```

## Invalid Parameter Type — HTTP 400

```json
{
  "success": false,
  "data": null,
  "error": "Invalid value for parameter: page"
}
```

## Unexpected Error — HTTP 500

```json
{
  "success": false,
  "data": null,
  "error": "An unexpected error occurred"
}
```

Stack traces and internal exception details are not returned in REST responses.

---

# DTOs

JPA entities are not returned directly by the REST API.

| DTO | Fields |
|---|---|
| `LineInfoDto` | `lineId`, `lineName`, `status`, `lastStatusDate` |
| `BarcodeDataDto` | `barcode`, `lineId`, `status`, `creDate`, `lastStatusDate`, `apiResult` |
| `PlcInfoDto` | `plcId`, `plcIp`, `status`, `lastStatusDate` |
| `DashboardStatsDto` | `totalLines`, `runningLines`, `stoppedLines`, `totalPlcs`, `totalBarcodes`, `errorBarcodes`, `successBarcodes`, `pendingBarcodes` |
| `PagedResponseDto<T>` | `items`, `currentPage`, `totalPages`, `totalItems`, `pageSize` |
| `ApiResponse<T>` | `success`, `data`, `error` |

Administrative DTOs:

| DTO | Purpose |
|---|---|
| `UserCreateDto` | Create a new user |
| `UserUpdateDto` | Update user details and role |
| `UserPasswordResetDto` | Reset a user's temporary password |
| `UserSummaryDto` | Display safe user information |
| `ChangeOwnPasswordDto` | Change the authenticated user's password |
| `PlcCreateDto` | Create a PLC |
| `PlcUpdateDto` | Update PLC IP and status |

---

# Completed Endpoints

```text
WEB

GET  /
GET  /login
GET  /plcs
GET  /lines
GET  /lines/{lineId}

GET  /account/change-password
POST /account/change-password

GET  /admin
GET  /admin/users
GET  /admin/security-logs

GET  /admin/plcs
GET  /admin/plcs/new
POST /admin/plcs
GET  /admin/plcs/{plcId}/edit
POST /admin/plcs/{plcId}/edit

REST API

GET /api/v1/dashboard/stats
GET /api/v1/lines
GET /api/v1/lines/{lineId}
GET /api/v1/lines/{lineId}/barcodes
GET /api/v1/barcodes
GET /api/v1/plcs
GET /api/v1/plcs/{plcId}
```

---

# Reviewer Checklist

- [ ] Existing Thymeleaf pages still work.
- [ ] REST API responses use `ApiResponse<T>`.
- [ ] JPA entities are not exposed directly through the REST API.
- [ ] API pagination rejects invalid `page` and `size` values.
- [ ] Missing resources return structured HTTP 404 responses.
- [ ] Internal stack traces are not exposed.
- [ ] Web and REST API security use separate filter chains.
- [ ] `/admin/**` is accessible only to `ADMIN`.
- [ ] `USER` can view PLC and line pages but cannot access administration pages.
- [ ] `API_USER` cannot enter the web panel.
- [ ] Passwords are stored using BCrypt.
- [ ] New and reset accounts require a password change.
- [ ] The last active administrator cannot be deactivated.
- [ ] Authentication and administration events are stored in `security_log`.
- [ ] Duplicate PLC IDs are rejected.
- [ ] PLC status accepts only `ACTIVE`, `PASSIVE`, or `NOCOMM`.
- [ ] PLC status date is assigned by the service.
- [ ] Latest PLC status falls back to `plc_info` when no `plc_log` record exists.

---

# Notes

- Existing Thymeleaf pages continue to work alongside the REST API.
- API controllers reuse service and repository logic.
- Password hashes are never returned in user DTOs.
- `InitialAdminInitializer` creates the initial administrator only when necessary.
- `InitialNormalUserInitializer` is optional when all users are created through the admin panel.
- PLC deletion is not currently implemented in the admin web controller.
- `target/` is generated by Maven and should not be committed.
- Secrets and real passwords should not be committed to the repository.

---
