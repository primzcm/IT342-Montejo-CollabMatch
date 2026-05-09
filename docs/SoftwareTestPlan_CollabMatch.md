# Software Test Plan - CollabMatch

## Project Information

- Project: CollabMatch
- Platforms: Spring Boot backend, React web frontend, Android Kotlin mobile app
- Test date: May 9, 2026
- Branch: Slicing
- Refactor objective: vertical slice architecture by feature/module

## Functional Requirements Coverage

| ID | Functional Requirement | Platform Coverage | Automated Coverage |
| --- | --- | --- | --- |
| FR-01 | User registration with email, first name, last name, and password | Backend, Web, Mobile | Backend AuthServiceTest |
| FR-02 | User login with email and password | Backend, Web, Mobile | Backend AuthServiceTest |
| FR-03 | User logout and refresh token removal | Backend, Web, Mobile | Manual regression steps |
| FR-04 | Current user profile retrieval through bearer token | Backend, Web, Mobile | Manual regression steps |
| FR-05 | Protected dashboard/profile access requires a stored token | Web, Mobile | Manual regression steps |
| FR-06 | Project listing for authenticated users | Backend, Web | Backend ProjectServiceTest |
| FR-07 | Project creation with title, description, category, and roles needed | Backend, Web | Backend ProjectServiceTest |
| FR-08 | Join request creation for non-owner project members | Backend, Web | Backend ProjectServiceTest |
| FR-09 | Duplicate join requests and own-project joins are blocked | Backend | Backend ProjectServiceTest |
| FR-10 | Web dashboard category/skill presentation and filtering helpers remain stable | Web | Node projectPresentation.test.js |
| FR-11 | Mobile project search filters by title, summary, and skills | Mobile | ProjectFiltersTest added; execution blocked by missing Android SDK |
| FR-12 | API response and validation errors are returned consistently | Backend, Web, Mobile | Manual regression steps |

## Test Cases

| Test Case | Requirement | Test Steps | Expected Result | Type |
| --- | --- | --- | --- | --- |
| TC-01 Register user | FR-01 | Submit valid registration details through API/web/mobile auth form. | User is created, access token and refresh token are returned, user profile is stored. | Automated and manual |
| TC-02 Duplicate email registration | FR-01, FR-12 | Register with an email that already exists. | API returns conflict response with "Email already exists". | Automated |
| TC-03 Login valid credentials | FR-02 | Submit a registered email/password. | Login succeeds and tokens are stored. | Manual |
| TC-04 Login invalid password | FR-02, FR-12 | Submit registered email with wrong password. | API rejects with unauthorized response. | Automated |
| TC-05 Load current user | FR-04 | Call `/api/v1/user/me` with a bearer token. | Current user profile is returned. | Manual |
| TC-06 Logout | FR-03 | Submit refresh token to `/api/v1/auth/logout`. | Refresh token is deleted and client clears session. | Manual |
| TC-07 Protected dashboard | FR-05 | Open `/dashboard` without a token. | Web redirects to login. | Manual |
| TC-08 List projects | FR-06 | Request `/api/v1/projects` as an authenticated user. | Open projects return newest first with owner metadata. | Manual |
| TC-09 Create project | FR-07 | Submit project form with leading/trailing spaces. | Project is saved with trimmed values and owner flag true. | Automated |
| TC-10 Join project | FR-08 | Submit join request as a non-owner. | Join request is saved as PENDING. | Automated |
| TC-11 Duplicate join request | FR-09 | Submit a second request for the same project/user. | API returns conflict response. | Automated |
| TC-12 Web project visual mapping | FR-10 | Run project presentation helper tests. | Known categories map to stable marks/icons. | Automated |
| TC-13 Mobile project search | FR-11 | Run project filter unit tests. | Blank query returns all; matching title, summary, or skill filters correctly. | Automated, blocked in current environment |

## Automated Test Scripts

| Platform | Command | Purpose |
| --- | --- | --- |
| Backend | `cd backend && sh ./mvnw test` | Compiles refactored backend packages and runs service unit tests. |
| Web | `cd web && npm test` | Runs Node built-in unit tests for project presentation helpers. |
| Web | `cd web && npm run build` | Builds the production React/Vite bundle after feature-folder import changes. |
| Mobile | `cd mobile && sh ./gradlew testDebugUnitTest` | Runs Android local unit tests, including project filtering. |

## Regression Procedure

1. Confirm the working branch is `Slicing`.
2. Run backend automated tests.
3. Run web automated tests and production build.
4. Run mobile unit tests if Android SDK is configured.
5. Manually test register, login, profile, logout, project list, project creation, and join request flows against a local backend.
6. Record all failures, fixes, and blocked checks in the regression report.
