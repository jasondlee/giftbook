# Project Overview

## What is GiftBook?

GiftBook is a gift tracking application designed to help people remember gift ideas and manage occasions for friends and family. It solves the common problem of forgetting what gifts people want or have mentioned throughout the year, making gift-giving more thoughtful and less stressful.

## Main Goals and Objectives

- **Primary Goal**: Publish GiftBook on both Android and iOS app stores
- **User Value**: Enable users to track gift ideas, manage recipients, and organize occasions efficiently
- **Technical Goal**: Build a production-ready Kotlin Multiplatform application with native UI experiences

## Target Users

- Individuals who want to be more thoughtful gift-givers
- People managing gifts for multiple family members and friends
- Anyone who struggles to remember gift ideas mentioned throughout the year

## Key Features and Modules

### Core Features

1. **Recipients Management**
   - Track friends and family members
   - Store relevant information about each person

2. **Occasions Tracking**
   - Associate occasions (birthdays, holidays, anniversaries) with recipients
   - Track important dates and events
   - On the add occasion screen, entering or selecting Christmas or Valentine's Day fills the next occurrence date and an occasion name that includes its year

3. **Gift Ideas**
   - Capture and organize gift ideas for each recipient
   - Link ideas to specific occasions
   - Estimated cost is optional; ideas without one store zero, and stored zero costs appear blank when editing

4. **Quick Purchases**
   - Record an already-purchased gift with a recipient, occasion, name, and optional actual cost
   - The occasion selector shows all future occasions independently of recipient selection
   - Gift idea suggestions show only unpurchased ideas for the selected recipient
   - Saving creates the recipient–occasion association when it does not already exist, then stores the purchase as a GiftIdea
   - Purchases without a recorded cost have a null actual cost; their required estimated cost is stored as zero and is not displayed as an estimate

The floating action button offers Occasion, Recipient, Idea, and Purchase actions. Idea creation asks for a recipient when the current screen does not already provide one.

### Technical Architecture

- **Platform**: Kotlin Multiplatform (KMP)
- **UI Framework**: Compose Multiplatform
- **Targets**: Android and iOS
- **Database**: Room (with KMP support)
- **Dependency Injection**: Koin

### Key Modules

- `database/` - Room database, DAOs, and converters
- `model/` - Core data models (Recipient, Occasion, GiftIdea, EventType)
- `ui/` - Compose UI components and screens
- `form/` - Form handling for data entry
- `theme/` - UI theming and styling

## Project Structure

```
androidApp/
└── src/main/         - Android app manifest, entry point, and application class

composeApp/
├── src/androidMain/ - Android-specific implementations and Android resources
├── src/iosMain/     - iOS-specific implementations
└── src/commonMain/  - Shared business logic and Compose UI
    ├── kotlin/
    │   └── com/steeplesoft/giftbook/
    │       ├── database/    - Data persistence
    │       ├── model/       - Domain models
    │       ├── ui/          - UI components
    │       └── form/        - Form handling
    └── composeResources/    - Shared resources
```

`androidApp` is the Android application module and owns the application ID, manifest, launcher entry point, and app-level Android configuration. `composeApp` is the Kotlin Multiplatform library shared with iOS; its Android target uses the Android KMP library plugin and is configured inside `kotlin { android { ... } }`. Android instrumentation tests remain under `composeApp/src/androidInstrumentedTest` and are compiled by `androidApp`.

## Important Considerations

- **Cross-platform Consistency**: Maintain feature parity between Android and iOS
- **Data Persistence**: Reliable local storage using Room database
- **User Experience**: Intuitive navigation and data entry flows
- **App Store Readiness**: Code quality and polish suitable for public release

### Occasion Recipient Targets

Gift count and whole-dollar cost targets for an occasion-recipient association are optional. The Room fields remain non-null integers; `0` represents an omitted target, and negative values are invalid. Forms show stored zero targets as blank. On the home screen, progress text shows actual versus target, with an em dash for an omitted target; progress is zero for non-positive targets and clamped to `0f..1f`.

## Android UI Testing Direction

The first automated UI suite targets Android only. It uses Compose instrumentation tests against the production UI, navigation, Koin wiring, and real Room database. Each test starts from an empty database with demo data disabled; setup records are created through the UI by default, with direct DAO assertions used only to supplement persistence and relationship checks.

Planned coverage includes recipient, occasion/event, and gift-idea lifecycle operations; occasion-recipient associations; marking and resetting gift progress; deletion cascades; navigation; activity recreation; relaunch persistence; validation; and boundary behavior. Tests should use stable Compose semantics rather than coordinates, list positions, sleeps, screenshots, or demo data.

The implementation plan is `docs/superpowers/plans/2026-09-21-android-ui-test-plan.md`, and the approved design is `docs/superpowers/specs/2026-09-21-android-ui-test-plan-design.md`.

## Koko Pattern Adoption Decision

Adopt Koko patterns selectively while keeping GiftBook's `androidApp` + `composeApp` modules,
Decompose navigation, Room database, and Android/iOS targets.

Migration status:

1. Complete: repository interfaces and Room implementations cover recipients, occasions, and gift
   ideas; UI components use repositories while Room entities and schemas remain unchanged.
2. Complete: a typed DataStore preference remembers Home's last selected occasion ID on Android and
   iOS. Home restores it when the occasion is still upcoming and otherwise selects the first
   upcoming occasion. An Android host test verifies the preference survives reopening the DataStore
   file.
3. Partial: host checks and store screenshot generation are available. Android instrumentation tests
   compile and are discovered, but 45 of 47 currently fail while entering form text; diagnose the
   Compose semantics/test setup before relying on this suite. `:composeApp:allTests` also stops before
   execution on a KSP/Kotlin `KotlinNativeCompile.getKonanHome()` linkage error.
4. Configured: PR CI runs host checks, Android build, and instrumentation tests. The instrumentation
   suite is currently red as described above. A manual workflow is configured to build a signed
   release AAB and store it as a GitHub artifact; it does not publish to Google Play.
5. Deferred: iOS TestFlight automation needs an Apple team ID and signing/store credentials.

Store screenshots are generated from `@Preview` composables tagged with `@StoreScreenshot` using
`./scripts/generate_store_screenshots.sh`; the home screen has iPhone and Play phone previews. See
the README for the output path and command.

## Development Workflow

- Use the checked-in Gradle wrapper (`./gradlew`) for consistent builds.
- `./gradlew build` runs the full project build.
- `./gradlew :androidApp:assembleDebug` creates the Android debug artifact.
- `./gradlew :composeApp:allTests` runs the available multiplatform tests. A dedicated test source tree and coverage threshold are not currently established.
- `./gradlew :composeApp:compileAndroidMain` compiles the shared Android target.
- Build and run the iOS target from `iosApp/iosApp.xcodeproj` in Xcode.

Shared code belongs in `composeApp/src/commonMain`; Android- and iOS-specific implementations belong in their corresponding source sets. Room schemas are kept under `composeApp/schemas` and should remain version controlled when database changes are made.
