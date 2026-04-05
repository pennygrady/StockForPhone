# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**StockServer** is an Android application (Kotlin) targeting Rokid AR glasses. It is structured for REST API communication (Retrofit/OkHttp/Gson) and Bluetooth/WiFi connectivity. The app is in early development — business logic is not yet implemented beyond boilerplate.

- **App ID**: `com.example.stockserver`
- **Min SDK**: 28 (Android 9) / **Target SDK**: 36 (Android 15)
- **Kotlin**: 2.1.0 / **Gradle**: 9.1.0

## Build Commands

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Unit tests (on host machine)
./gradlew test

# Instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Android Lint
./gradlew lint

# Install debug build on connected device
./gradlew installDebug
```

## Architecture

### Key Dependencies
- **Rokid**: `com.rokid.cxr:client-m:1.0.1` — AR glasses SDK (custom Maven repo at `https://maven.rokid.com/repository/maven-public/`)
- **Networking**: Retrofit 2.9.0 + OkHttp 4.9.3 + Gson 2.10.1 for REST API calls
- **UI**: Material 3 + AndroidX AppCompat + ConstraintLayout

### Version Management
All dependency versions are centralized in `gradle/libs.versions.toml`. Add new dependencies there first, then reference via `libs.*` catalog aliases in `app/build.gradle.kts`.

### Permissions
The app declares location, Bluetooth (admin/connect/scan), network state, WiFi, and internet permissions — consistent with Rokid device pairing and remote data fetching.

### Entry Point
`app/src/main/java/com/example/stockserver/MainActivity.kt` — currently contains only boilerplate (edge-to-edge display, window insets). Business logic for stock data display and Rokid integration is not yet implemented.

## Development Notes

- ProGuard/minification is **disabled** for release builds (`app/build.gradle.kts`).
- Java compatibility is set to **Java 11**.
- The Rokid Maven repository must remain in both `settings.gradle.kts` (plugin management) and `app/build.gradle.kts` (dependency resolution) for the Rokid dependency to resolve.

请始终使用简体中文与我对话，并在回答时保持专业、简洁。