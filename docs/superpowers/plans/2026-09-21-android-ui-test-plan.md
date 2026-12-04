# Android UI Test Plan Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build an Android-only Compose instrumentation suite that exercises the production UI and real Room database for recipients, occasions/events, gift ideas, and their relationships.

**Architecture:** Add an Android instrumentation source set with a small test harness that resets the real Room database and disables demo data before each test. Add only the production semantics and startup hooks needed for deterministic UI automation, then organize tests by user-facing lifecycle and relationship behavior.

**Tech Stack:** Kotlin Multiplatform, Android instrumentation tests, Compose UI test semantics, AndroidX Test, Room KMP with `BundledSQLiteDriver`, Koin, Kotlin test assertions, and the checked-in Gradle wrapper.

**Spec:** `docs/superpowers/specs/2026-09-21-android-ui-test-plan-design.md`

## Global Constraints

- Android only for this first suite; iOS parity is deferred.
- Tests use the real Android application UI, production navigation, production Koin wiring, and the real Room database.
- Every test starts from an empty database with demo data disabled.
- Setup records are created through the UI by default; direct DAO access supplements visible UI assertions.
- Tests must not depend on list position, pixel coordinates, sleeps, screenshots, demo data, or test execution order.
- Do not enable demo data in release or iOS user databases.
- Follow the repository's four-space Kotlin style and keep shared logic in the existing source sets unless it is Android-test-specific.

## Review Focus

- Demo data seeding during `Application.onCreate`: the first screen must be empty in tests; pin this in the startup harness task.
- Room foreign-key cleanup: deleting a recipient must remove ideas and associations, while deleting an occasion must null idea assignments; pin this in the relationship task.
- Composite-key duplicate association: a repeated add must not create a second relationship or crash the test; pin this in the boundary task.
- Gift progress reset: unmarking a given idea must clear both `occasionId` and `actualCost`; pin this in the gift-progress task.
- Icon-only and asynchronous controls: edit/delete/confirm/save and loading completion must have stable semantics and deterministic assertions; pin this in the semantics and lifecycle tasks.

### Task 1: Add the Android instrumentation test foundation

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `composeApp/build.gradle.kts`
- Create: `composeApp/src/androidInstrumentedTest/AndroidManifest.xml`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/GiftBookAndroidTestRule.kt`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/TestData.kt`

**Interfaces:**
- Produces `GiftBookAndroidTestRule`, a JUnit rule that resets the target database, disables demo data, launches `MainActivity`, and exposes the Compose test rule.
- Produces `TestData.value(prefix: String, id: String): String` for readable unique values.

- [ ] **Step 1: Add Android test dependencies and runner configuration**

Add catalog aliases for AndroidX test runner/rules/JUnit artifacts if they are not already available. Keep the existing Compose test aliases and add them to the Android instrumentation source set. Configure the Android test runner in `composeApp/build.gradle.kts` with `androidx.test.runner.AndroidJUnitRunner`.

```kotlin
androidInstrumentedTest.dependencies {
    implementation(libs.androidx.compose.ui.test.junit4.android)
    implementation(libs.androidx.test.core.ktx)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.rules)
    implementation(libs.androidx.test.ext.junit)
}
```

- [ ] **Step 2: Add a minimal rule that owns test startup**

Create a rule using `createAndroidComposeRule<MainActivity>()`. Its setup must set the test startup preference, reset the database, and launch `MainActivity`; teardown closes the test database. Adapt the exact lifecycle to the chosen Compose rule API so the activity is launched exactly once.

```kotlin
class GiftBookAndroidTestRule : TestWatcher() {
    val compose = createAndroidComposeRule<MainActivity>()
}
```

- [ ] **Step 3: Add deterministic test data helpers**

Create readable unique values without hiding navigation or assertions:

```kotlin
object TestData {
    fun value(prefix: String, id: String) = "$prefix-$id"
}
```

- [ ] **Step 4: Run instrumentation compilation**

Run: `./gradlew :composeApp:compileDebugAndroidTestKotlin`

Expected: the Android instrumentation source set compiles.

- [ ] **Step 5: Commit the foundation**

```bash
git add gradle/libs.versions.toml composeApp/build.gradle.kts composeApp/src/androidInstrumentedTest
git commit -m "test: add Android UI test foundation"
```

### Task 2: Make startup and Room state deterministic for tests

**Files:**
- Modify: `composeApp/src/androidMain/kotlin/com/steeplesoft/giftbook/database/DemoDataConfig.android.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/Constants.kt` or the existing Android configuration location
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/TestDatabase.kt`
- Modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/GiftBookAndroidTestRule.kt`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/AppNavigationTest.kt`

**Interfaces:**
- Produces a documented test-only preference key for disabling demo data.
- Produces `TestDatabase.disableDemoData()`, `clearAllTables()`, and `close()`.
- Consumes the production database filename and Room schema without changing release behavior.

- [ ] **Step 1: Write the failing empty-start test**

Create `freshLaunchShowsEmptyRecipientAndOccasionLists`. Launch through the rule, navigate to Recipients and Occasions, and assert that no demo record is visible.

```kotlin
@get:Rule
val giftBook = GiftBookAndroidTestRule()

@Test
fun freshLaunchShowsEmptyRecipientAndOccasionLists() {
    giftBook.compose.onNodeWithText("Recipients").assertExists()
}
```

Use the current navigation labels and empty-state semantics after inspecting the bottom bar; assert the empty state rather than only screen existence.

- [ ] **Step 2: Run the test and verify the failure is meaningful**

Run: `./gradlew :composeApp:connectedDebugAndroidTest --tests '*AppNavigationTest.freshLaunchShowsEmptyRecipientAndOccasionLists'`

Expected: initially fail if demo data appears or a required semantic is absent. Do not weaken the assertion to accommodate seeded data.

- [ ] **Step 3: Add startup override and database reset**

Have `loadDemoDataOnStartup` return false when the test preference is set, while retaining the Android-debug-only default outside tests. Build `TestDatabase` against the same Room file with `BundledSQLiteDriver`, call `clearAllTables()` before launch, and close it after use. Set the preference before the target application is created; if automatic activity launch prevents this, disable auto-launch and launch explicitly after setup.

```kotlin
private const val DISABLE_DEMO_DATA = "giftbook.test.disableDemoData"

actual val loadDemoDataOnStartup: Boolean
    get() = !AppContext.get()
        .getSharedPreferences("giftbook", MODE_PRIVATE)
        .getBoolean(DISABLE_DEMO_DATA, false) && isDebuggable
```

Use the repository's actual `AppContext` API and keep the preference inaccessible to release UI.

- [ ] **Step 4: Run the empty-state test**

Run the focused connected test again. Expected: PASS with no demo rows, and a second run produces the same empty state.

- [ ] **Step 5: Commit deterministic startup**

```bash
git add composeApp/src/androidMain composeApp/src/commonMain composeApp/src/androidInstrumentedTest
git commit -m "test: isolate Android UI database state"
```

### Task 3: Add stable semantics and reusable UI actions

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/ActionButton.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/SaveCancelButtons.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/AddEditHeader.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/DeleteConfirmationDialog.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/GiftCostDialog.kt`
- Modify: relevant list/detail/form content files under `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/UiActions.kt`

**Interfaces:**
- Produces stable semantics for add, edit, delete, save, cancel, confirm, cost dialog, switch, and Done actions.
- Produces helpers such as `tapSave()`, `tapCancel()`, `confirmDelete()`, and `assertTextVisible()` that locate semantics rather than coordinates.

- [ ] **Step 1: Add semantics to shared controls**

Give repeated actions stable content descriptions or `testTag`s. Prefer meaningful content descriptions for icon buttons and visible text for labeled buttons. Add tags only where visible text is ambiguous or repeated.

- [ ] **Step 2: Add field semantics**

Ensure recipient, occasion, idea, target-count, target-cost, and actual-cost fields have stable labels and validation text is exposed as an assertable node.

- [ ] **Step 3: Write a focused semantics test**

Add `primaryScreensExposeStableActions` to `AppNavigationTest`, asserting navigation labels, the add action, and save/cancel semantics on one add screen.

- [ ] **Step 4: Run the focused test**

Run: `./gradlew :composeApp:connectedDebugAndroidTest --tests '*AppNavigationTest.primaryScreensExposeStableActions'`

Expected: PASS without coordinate clicks or sleeps.

- [ ] **Step 5: Commit semantics**

```bash
git add composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui composeApp/src/androidInstrumentedTest
git commit -m "test: add stable Compose UI semantics"
```

### Task 4: Implement recipient and occasion lifecycle tests

**Files:**
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/RecipientLifecycleTest.kt`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/OccasionLifecycleTest.kt`
- Modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/UiActions.kt`

**Interfaces:**
- Consumes the rule and stable semantics from Tasks 1–3.
- Produces UI-covered `createRecipient()` and `createOccasion()` helpers for later relationship tests.

- [ ] **Step 1: Write recipient lifecycle tests**

Add `creatingRecipientShowsItInList`, `editingRecipientUpdatesDetail`, `cancelingRecipientEditLeavesOriginalValue`, `blankRecipientNameShowsValidation`, `cancelingRecipientDeleteLeavesRecipientVisible`, and `confirmingRecipientDeleteRemovesIt`. Use field labels, visible results, relaunch, and DAO assertions only where the test name requires persistence.

- [ ] **Step 2: Run recipient tests**

Run: `./gradlew :composeApp:connectedDebugAndroidTest --tests '*RecipientLifecycleTest'`

Expected: PASS with no demo data or order-dependent setup.

- [ ] **Step 3: Write occasion lifecycle tests**

Add `creatingOccasionShowsNameDateAndType`, `editingOccasionUpdatesAllFields`, `cancelingOccasionEditLeavesOriginalValues`, `blankOccasionNameShowsValidation`, `cancelingOccasionDeleteLeavesOccasionVisible`, and `confirmingOccasionDeleteRemovesIt`. Exercise at least two event types and assert labels/content descriptions, not only images.

- [ ] **Step 4: Run occasion tests**

Run: `./gradlew :composeApp:connectedDebugAndroidTest --tests '*OccasionLifecycleTest'`

Expected: PASS on the configured Android emulator/device.

- [ ] **Step 5: Commit lifecycle coverage**

```bash
git add composeApp/src/androidInstrumentedTest
git commit -m "test: cover recipient and occasion lifecycles"
```

### Task 5: Implement gift-idea lifecycle and persistence tests

**Files:**
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/GiftIdeaLifecycleTest.kt`
- Create or modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/PersistenceAndRecreationTest.kt`
- Modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/UiActions.kt`

**Interfaces:**
- Consumes recipient creation/navigation helpers from Task 4.
- Produces `createGiftIdeaForRecipient()` for relationship tests.

- [ ] **Step 1: Write gift idea lifecycle tests**

Add `creatingGiftIdeaShowsItForRecipient`, `editingGiftIdeaUpdatesTitleNotesAndEstimatedCost`, `cancelingGiftIdeaEditLeavesOriginalValues`, `blankGiftIdeaTitleShowsValidation`, `cancelingGiftIdeaDeleteLeavesIdeaVisible`, and `confirmingGiftIdeaDeleteRemovesIt`.

- [ ] **Step 2: Add persistence tests**

Add `creatingEachEntityPersistsAcrossActivityRecreation` and `relaunchingShowsMultipleIndependentRecords`. Recreate or relaunch after saving, then assert exact names and relationships in the UI. Use the Room handle only to distinguish a UI refresh defect from a persistence defect.

- [ ] **Step 3: Run the focused suite**

Run: `./gradlew :composeApp:connectedDebugAndroidTest --tests '*GiftIdeaLifecycleTest' --tests '*PersistenceAndRecreationTest'`

Expected: PASS with the database empty at the beginning of every test.

- [ ] **Step 4: Commit idea and persistence coverage**

```bash
git add composeApp/src/androidInstrumentedTest
git commit -m "test: cover gift idea lifecycle and persistence"
```

### Task 6: Implement event-recipient and gift-progress interaction tests

**Files:**
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/OccasionRecipientInteractionTest.kt`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/GiftProgressInteractionTest.kt`
- Modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/test/UiActions.kt`

**Interfaces:**
- Consumes `createRecipient()`, `createOccasion()`, and `createGiftIdea()` helpers from earlier tasks.
- Produces assertions for association ownership and gift progress that deletion tests reuse.

- [ ] **Step 1: Write association tests**

Add `addingRecipientToOccasionShowsAssociation`, `editingOccasionRecipientUpdatesTargets`, `cancelingAssociationDeletePreservesAssociation`, `confirmingAssociationDeletePreservesIndependentRecords`, and `associationPersistsAcrossRelaunch`. Assert event name, recipient name, target count, and target cost on association detail.

- [ ] **Step 2: Write gift-progress tests**

Add `markingGiftGivenStoresActualCost`, `cancelingGiftCostDialogLeavesIdeaNotGiven`, `resettingGiftGivenClearsAssignmentAndActualCost`, and `sameIdeaStateDoesNotLeakAcrossDifferentOccasions`. Assert switch state, actual cost, current-idea state after reset, and home/event progress.

- [ ] **Step 3: Write cascade and independence tests**

Add `deletingRecipientCascadesIdeasAndAssociations` and `deletingOccasionUnassignsIdeasAndRemovesAssociations`. Use the UI for deletion, relaunch, then assert surviving records and absent dependents; use DAO assertions to verify `occasionId == null` after occasion deletion.

- [ ] **Step 4: Run the relationship suite**

Run: `./gradlew :composeApp:connectedDebugAndroidTest --tests '*OccasionRecipientInteractionTest' --tests '*GiftProgressInteractionTest'`

Expected: PASS with no stale rows and no cross-occasion state leakage.

- [ ] **Step 5: Commit relationship coverage**

```bash
git add composeApp/src/androidInstrumentedTest
git commit -m "test: cover occasion relationships and gift progress"
```

### Task 7: Add navigation, boundary, and resilience coverage

**Files:**
- Modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/AppNavigationTest.kt`
- Create: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/ValidationAndBoundaryTest.kt`
- Modify: `composeApp/src/androidInstrumentedTest/kotlin/com/steeplesoft/giftbook/PersistenceAndRecreationTest.kt`
- Modify: relevant production UI files only when a failing test identifies a missing state or semantic

**Interfaces:**
- Consumes all test helpers and semantics from earlier tasks.
- Produces release-blocking navigation and boundary checks.

- [ ] **Step 1: Add navigation tests**

Cover `bottomNavigationReachesPrimaryScreens`, `contextualAddActionsOpenCorrectForms`, `saveReturnsToExpectedParent`, `cancelReturnsWithoutPersistence`, `doneReturnsToHomeContext`, and `backDoesNotDuplicateRecords`.

- [ ] **Step 2: Add boundary and duplicate tests**

Cover `longTextRemainsEditable`, `zeroAndDecimalCostsFollowFormRules`, `invalidDateOrCostShowsValidation`, `duplicateNamesRemainIndependent`, and `repeatedAssociationAttemptLeavesOneAssociation`. Assert the visible validation or defined database result; never accept a crash as behavior.

- [ ] **Step 3: Add lifecycle resilience tests**

Cover activity recreation while viewing a saved detail screen, relaunch with multiple records, and reopening a deleted record. Assert no crash, no unrelated record, and correct persisted state.

- [ ] **Step 4: Run the complete Android instrumentation suite**

Run: `./gradlew :composeApp:connectedDebugAndroidTest`

Expected: all instrumentation tests pass on the configured emulator/device.

- [ ] **Step 5: Commit resilience coverage**

```bash
git add composeApp/src/androidInstrumentedTest composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui composeApp/src/androidMain
git commit -m "test: cover Android navigation and edge cases"
```

### Task 8: Verify, document, and hand off the suite

**Files:**
- Modify: `composeApp/build.gradle.kts` only if final connected-test task/report configuration needs correction
- Modify: `_context/wiki/project.md` if commands or test conventions changed during implementation
- Modify: `docs/superpowers/specs/2026-09-21-android-ui-test-plan-design.md` only if an approved behavior changes

**Interfaces:**
- Consumes the complete Android test suite.
- Produces a reproducible verification command and final test inventory.

- [ ] **Step 1: Run static and build verification**

Run:

```bash
./gradlew :composeApp:compileDebugKotlinAndroid
./gradlew :composeApp:assembleDebug
```

Expected: both commands pass without changing test-only startup behavior.

- [ ] **Step 2: Run the full Android suite twice**

Run:

```bash
./gradlew :composeApp:connectedDebugAndroidTest
./gradlew :composeApp:connectedDebugAndroidTest
```

Expected: both runs pass independently, demonstrating database isolation and no order dependence.

- [ ] **Step 3: Run repository tests**

Run: `./gradlew :composeApp:allTests`

Expected: existing multiplatform tests remain passing; document any Linux/macOS platform limitation without weakening Android instrumentation results.

- [ ] **Step 4: Review inventory against the spec**

Confirm every lifecycle, relationship, deletion, navigation, persistence, validation, and boundary item in the approved spec maps to a named test or an explicit testability prerequisite.

- [ ] **Step 5: Commit final verification/documentation**

```bash
git add composeApp/build.gradle.kts _context/wiki/project.md docs/superpowers
git commit -m "docs: finalize Android UI test plan"
```
