# AGENTS.md

This file provides guidance for AI agents working on the StockServer Android project.

## Project Overview

**StockServer** is an Android application (Kotlin) targeting Rokid AR glasses with REST API communication and Bluetooth/WiFi connectivity.

- **App ID**: `com.example.stockserver`
- **Min SDK**: 28 (Android 9) / **Target SDK**: 36 (Android 15)
- **Kotlin**: 2.1.0 / **Gradle**: 9.1.0 / **AGP**: 9.0.0
- **Java**: 11

## Build Commands

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run all unit tests
./gradlew test

# Run a single unit test class
./gradlew test --tests "com.example.stockserver.ExampleUnitTest"

# Run a single unit test method
./gradlew test --tests "com.example.stockserver.ExampleUnitTest.addition_isCorrect"

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Run a single instrumented test
./gradlew connectedAndroidTest --tests "com.example.stockserver.ExampleInstrumentedTest.useAppContext"

# Run Android Lint analysis
./gradlew lint

# Install debug build on connected device
./gradlew installDebug

# Clean build
./gradlew clean
```

## Code Style Guidelines

### Kotlin Conventions

1. **Naming**
   - Classes/Interfaces: `PascalCase` (e.g., `StockService`, `ApiClient`)
   - Functions/Variables: `camelCase` (e.g., `getStockData()`, `stockList`)
   - Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_RETRY_COUNT`)
   - Package names: lowercase with underscores (e.g., `com.example.stockserver.network`)

2. **Imports**
   - Use explicit imports (no wildcard `.*` imports)
   - Order: standard library -> Android -> third-party -> project
   - Group by package with blank lines between groups
   ```kotlin
   import java.util.Date
   import android.content.Context
   import retrofit2.Retrofit
   import com.example.stockserver.api
   ```

3. **Formatting**
   - Indent with 4 spaces (Kotlin default)
   - Max line length: 120 characters
   - Add blank line between functions and between logical code blocks
   - Use `//` for single-line comments, `/* */` for multi-line
   - No trailing whitespace

4. **Types**
   - Use Kotlin's type inference (`val` over `var` whenever possible)
   - Specify return types explicitly for public functions
   - Use nullable types (`?`) only when necessary
   - Prefer `String` over `java.lang.String`, `Int` over `java.lang.Integer`

5. **Functions**
   - Keep functions small and focused (single responsibility)
   - Use default parameters instead of function overloading
   - Prefer expression bodies for simple returns:
     ```kotlin
     // Good
     fun isEven(n: Int) = n % 2 == 0
     
     // Avoid for complex logic
     fun calculate() { /* ... */ }
     ```

6. **Classes**
   - Use data classes for simple holder objects
   - Use sealed classes for restricted hierarchies
   - Prefer composition over inheritance
   - Use Kotlin visibility modifiers (`public`, `private`, `internal`, `protected`)

### Error Handling

1. **Exceptions**
   - Use `try-catch` for recoverable errors
   - Prefer `Result<T>` or sealed types for expected failure cases
   - Never catch `Exception` or `Throwable` without specific reason
   - Don't suppress exceptions without logging

2. **Logging**
   - Use `android.util.Log` with appropriate tag (class name)
   - Use `Log.d()` for debug, `Log.i()` for info, `Log.w()` for warnings, `Log.e()` for errors
   - Never log sensitive data (passwords, tokens, personal info)

3. **Null Safety**
   - Use `?.` and `?.let` for nullable access
   - Use `?: ` for default values
   - Use `!!` sparingly, only when you're certain the value is not null

### Android-Specific

1. **Activities/Fragments**
   - Use ViewBinding instead of `findViewById` or Kotlin synthetic properties
   - Handle lifecycle properly in `onCreate`, `onDestroy`, etc.
   - Use `lateinit` for view properties when appropriate

2. **Networking (Retrofit/OkHttp)**
   - Create service interfaces for each API endpoint
   - Use suspend functions for async operations
   - Handle errors in a consistent way across the app

3. **Resources**
   - Use resource IDs from `R` class (e.g., `R.string.app_name`)
   - Define strings, colors, and dimensions in XML resources

### Dependency Management

1. All dependency versions are centralized in `gradle/libs.versions.toml`
2. Add new dependencies to the version catalog first, then reference via `libs.*` in `build.gradle.kts`
3. Keep dependencies up to date but verify compatibility

### Testing

1. Unit tests go in `app/src/test/java/`
2. Instrumented tests go in `app/src/androidTest/java/`
3. Follow naming convention: `ClassNameTest` for test classes
4. Use descriptive test method names: `testShouldReturnCorrectValue_WhenInputIsValid()`

### ProGuard/Release

- ProGuard is disabled for release builds (`isMinifyEnabled = false`)
- If enabling minification, add rules to `app/proguard-rules.pro`

## Architecture Notes

- Entry point: `app/src/main/java/com/example/stockserver/MainActivity.kt`
- Rokid SDK dependency: `com.rokid.cxr:client-m:1.0.1`
- Maven repository: `https://maven.rokid.com/repository/maven-public/`

## Important Notes

- Always use简体中文 (Simplified Chinese) when communicating with the user in Chinese
- Be professional and concise in responses
- When making changes, verify with `./gradlew assembleDebug` before concluding