# CollabMatch Mobile

Kotlin Android app for Android Studio, built around the CollabMatch mockup and the current backend API in this repository.

## What is included

- Jetpack Compose UI for `Home`, `Search`, `Community`, and `Profile`
- Featured project cards and mobile-friendly sections based on the provided SDD-style mockup
- Backend auth integration for:
  - `POST /api/v1/auth/register`
  - `POST /api/v1/auth/login`
  - `POST /api/v1/auth/logout`
  - `GET /api/v1/user/me`
- Local session persistence with `SharedPreferences`

## Open In Android Studio

1. Open the `android-app` folder as a project in Android Studio.
2. Let Gradle sync the project.
3. Run the Spring backend from the `backend` folder.
4. Start an Android emulator and run the app module.

## Backend URL

The app is configured for the Android emulator:

`http://10.0.2.2:8080/`

If you test on a physical device, update `API_BASE_URL` in `app/build.gradle.kts` to your computer's local network IP.

## Current Scope

- Auth is fully connected to the backend.
- Project browsing content is seeded locally because the backend currently exposes auth endpoints only.
- `Create`, `Join`, and community actions are prepared in the UI and can be connected to future endpoints later.

