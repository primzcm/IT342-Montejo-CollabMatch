# Automated Test Evidence - CollabMatch

Test date: May 9, 2026

## Backend

Command:

```sh
cd backend && sh ./mvnw test
```

Result:

```text
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Covered tests:

- `AuthServiceTest` - registration success, duplicate email rejection, invalid password rejection.
- `ProjectServiceTest` - project creation trimming/owner flag, join request creation, duplicate join rejection.

## Web

Command:

```sh
cd web && npm test
```

Result:

```text
tests 3
pass 3
fail 0
```

Command:

```sh
cd web && npm run build
```

Result:

```text
vite v5.4.21 building for production...
44 modules transformed.
dist/index.html
dist/assets/index-*.css
dist/assets/index-*.js
built successfully
```

## Mobile

Command:

```sh
cd mobile && sh ./gradlew testDebugUnitTest
```

Result:

```text
BUILD FAILED
SDK location not found.
Define a valid SDK location with an ANDROID_HOME environment variable
or by setting sdk.dir in mobile/local.properties.
```

Evidence status: The mobile project filter unit test was added at `mobile/app/src/test/java/edu/cit/montejo/collabmatch/mobile/features/projects/data/ProjectFiltersTest.kt`, but execution is blocked in this machine because no Android SDK is configured.
