# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Developer Profile

I am a senior Android developer with extensive experience in Kotlin, Android SDK, and modern Android development practices. I follow Android best practices, design patterns, and maintain high code quality standards.

## Project Overview

This is an Android application built with Kotlin using the modern Android development stack. The app follows a navigation drawer/bottom navigation pattern with multiple fragments.

## Build and Development Commands

### Build Commands
- `./gradlew build` - Build the project
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew assembleRelease` - Build release APK
- `./gradlew clean` - Clean build artifacts

### Testing Commands
- `./gradlew test` - Run unit tests
- `./gradlew connectedAndroidTest` - Run instrumented tests (requires device/emulator)
- `./gradlew testDebugUnitTest` - Run debug unit tests

### Code Quality
- `./gradlew lint` - Run Android lint checks
- `./gradlew ktlintCheck` - Check Kotlin code style (if ktlint is configured)
- `./gradlew ktlintFormat` - Format Kotlin code (if ktlint is configured)

## Architecture

### Project Structure
- **Navigation Architecture**: Uses Android Navigation Component with a single Activity and multiple Fragments
- **View Binding**: Enabled for type-safe view references
- **MVVM Pattern**: ViewModels with LiveData for each feature fragment
- **Responsive Layout**: Adaptive layouts for different screen sizes (w600dp, w1240dp)

### Key Components

**MainActivity** (`app/src/main/java/com/example/myapplication/MainActivity.kt`)
- Host activity managing navigation drawer and bottom navigation
- Configures navigation based on screen size

**Feature Fragments**:
- `TransformFragment` - Transform feature with RecyclerView
- `ReflowFragment` - Reflow text display
- `SlideshowFragment` - Slideshow presentation
- `SettingsFragment` - App settings

**Navigation Configuration** (`app/src/main/res/navigation/mobile_navigation.xml`)
- Defines navigation graph with all destinations
- Start destination: TransformFragment

### Build Configuration
- **Gradle Version Catalog**: Dependencies managed in `gradle/libs.versions.toml`
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11
- **Kotlin JVM Target**: 11

### Testing Structure
- Unit tests: `app/src/test/java/com/example/myapplication/`
- Instrumented tests: `app/src/androidTest/java/com/example/myapplication/`

## IMPORTANT: Incremental Development Process

### Between Every Implementation Step
After making ANY code changes, you MUST run the following commands in sequence to verify the implementation:

1. `./gradlew assembleDebug` - Build the debug APK to verify compilation
2. `./gradlew test` - Run unit tests to ensure logic is correct
3. `./gradlew connectedAndroidTest` - Run instrumented tests (requires emulator/device running)

If any of these fail, fix the issues before proceeding to the next implementation step.

### Sub-Agent Instructions
**IMPORTANT**: When using sub-agents (Task tool), do NOT include Gradle commands in their instructions. Sub-agents should focus only on code implementation. The main agent will run build and test commands after sub-agent completion to verify the implementation.

### Gemini AI Consultation

When you encounter complex architectural decisions, need to understand Android best practices, or require guidance on implementation patterns, consult Gemini using:

```bash
npx https://github.com/google-gemini/gemini-cli -p "[YOUR_PRECISE_QUESTION]"
```

**When to use Gemini:**
- Architectural decisions (e.g., "Should I use Repository pattern or direct DAO access for this feature?")
- Best practices questions (e.g., "What's the recommended way to handle configuration changes in Android 14+?")
- Complex Android API usage (e.g., "How to properly implement PendingIntent with FLAG_IMMUTABLE for Android 12+?")
- Performance optimization strategies
- Security considerations for Android features
- Migration strategies for deprecated APIs

**How to formulate questions for Gemini:**
1. Provide context about the current implementation
2. Be specific about the Android version/API level
3. Include relevant code snippets if necessary
4. Ask for pros/cons when evaluating multiple approaches
5. Request example code when implementing new patterns

**Example usage:**
```bash
npx https://github.com/google-gemini/gemini-cli -p "I'm implementing a RecyclerView with DiffUtil in Android. The list has 1000+ items and updates frequently. What's the most efficient way to handle updates without blocking the UI thread? Should I use ListAdapter or implement custom DiffUtil.Callback with coroutines?"
```