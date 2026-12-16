# LinkTube Android

LinkTube is a native Android application built with Kotlin and Jetpack Compose.

## Open in Android Studio

1. Install Android Studio **Meerkat 2024.3.1 Patch 1 or newer**.
2. Make sure Android SDK Platform **API 36** is installed from **Tools → SDK Manager**.
3. Clone this repository in Android Studio with **File → New → Project from Version Control**, or clone it using Git and open the repository's root folder.
4. In **Settings → Build, Execution, Deployment → Build Tools → Gradle**, set **Gradle JDK** to **JDK 17**.
5. Allow Gradle Sync to finish, then select the **app** run configuration and run it on an emulator or Android phone.

The project uses the Gradle Wrapper. Do not install a separate Gradle version just for this project.

## Build and test

Windows PowerShell:

```powershell
.\gradlew.bat clean testDebugUnitTest assembleDebug lintDebug
```

macOS / Linux:

```bash
./gradlew clean testDebugUnitTest assembleDebug lintDebug
```

The debug APK is generated at:

`app/build/outputs/apk/debug/app-debug.apk`

## Current implementation status

The current branch is an early UI prototype. The feed currently uses local demo data. Sections such as profile, subscriptions, notifications and create are presentation placeholders. The app does not yet contain the production Supabase authentication/data layer, Room clipboard history, creator/project routing, or the backend functions described in the LinkTube V4.0 blueprint.

Do not put Supabase service-role keys, provider admin credentials, signing keys, or local credentials in the Android app or Git repository. Backend secrets and privileged operations must remain server-side.

## Build configuration

- Kotlin + Jetpack Compose
- Android Gradle Plugin 8.9.2
- Gradle Wrapper 8.11.1
- JDK 17
- compileSdk / targetSdk 36
- minSdk 24

A GitHub Actions workflow builds the debug APK and runs unit tests and Android lint on pushes and pull requests.
