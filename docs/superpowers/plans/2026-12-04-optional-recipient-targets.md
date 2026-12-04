# Optional Recipient Targets Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make recipient gift-count and whole-dollar targets optional and show safe, labeled progress values on the home screen.

**Architecture:** Preserve the existing non-null Room columns and use `0` as the unset sentinel. Keep optional-input behavior in `OccasionRecipForm`; place guarded progress calculation and value formatting beside the reusable Compose progress row so both home rows share one implementation.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Camper forms, kotlin.test, Gradle

**Spec:** `docs/superpowers/specs/2026-12-04-optional-recipient-targets-design.md`

## Global Constraints

- Do not change the Room schema or existing persisted data.
- Blank and zero targets must save successfully; blank continues to persist as `0` through the existing component mapping.
- Amounts remain non-negative whole dollars and shared code must behave the same on Android and iOS.
- Add KDoc to every new function and keep updated declarations accurately documented.
- Do not create a git commit.

## Review Focus

- A new association starts with blank target fields and remains valid.
- A stored zero target reopens as blank rather than a visible zero.
- Existing positive targets reopen unchanged.
- Zero or non-positive targets produce `0f` progress and an em-dash target.
- Actual values at or above the target never produce progress outside `0f..1f`.

---

### Task 1: Optional target form state

**Files:**
- Modify: `composeApp/src/commonTest/kotlin/com/steeplesoft/giftbook/form/ValidationTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/form/OccasionRecipForm.kt`

**Interfaces:**
- Consumes: existing `OccasionRecipient.targetCount` and `targetCost` integer columns.
- Produces: `OccasionRecipForm.count` and `.cost` as optional `FieldState<Int?>` values; positive saved values remain visible while missing/zero values are blank and valid.

- [ ] Add focused tests proving new and zero-valued targets initialize to `null`, positive targets are preserved, and forms containing `null` or `0` targets validate successfully.
- [ ] Run `./gradlew :composeApp:testDebugUnitTest --tests "com.steeplesoft.giftbook.form.ValidationTest"` and confirm the new tests fail because targets currently initialize to zero and require values greater than zero.
- [ ] Change each target's initial value to its persisted value only when positive, remove `GreaterThanZeroValidator`, and remove its now-unused import and declaration.
- [ ] Rerun the focused command and confirm `ValidationTest` passes.

### Task 2: Safe progress and visible values

**Files:**
- Create: `composeApp/src/commonTest/kotlin/com/steeplesoft/giftbook/ui/general/OccasionProgressRowTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/OccasionProgressRow.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/home/HomeContent.kt`

**Interfaces:**
- Produces: `internal fun progressFraction(actualNumber: Int, targetNumber: Int): Float` returning zero without a positive target and otherwise a value clamped to `0f..1f`.
- Produces: `internal fun progressText(actualNumber: Int, targetNumber: Int, prefix: String = ""): String` returning `actual / target`, or `actual / —` when no positive target exists.
- Updates: `OccasionProgressRow(..., valuePrefix: String = "")`; the cost row passes `"$"`, while count uses the default.

- [ ] Add focused tests for zero and negative targets, normal fractional progress, over-target clamping, count text, dollar text, and em-dash text.
- [ ] Run `./gradlew :composeApp:testDebugUnitTest --tests "com.steeplesoft.giftbook.ui.general.OccasionProgressRowTest"` and confirm compilation fails because the two helper functions do not yet exist.
- [ ] Add documented helper functions, use them in the progress indicator and right-aligned value text, and update the home cost row to pass the dollar prefix.
- [ ] Rerun the focused command and confirm `OccasionProgressRowTest` passes.

### Task 3: Full verification

**Files:** No additional changes expected.

- [ ] Run `./gradlew :composeApp:testDebugUnitTest` and confirm all Android-hosted shared unit tests pass.
- [ ] Run `./gradlew :composeApp:allTests` and report any unavailable iOS simulator tasks separately.
- [ ] Run `./gradlew :composeApp:compileDebugKotlinAndroid` to verify shared Android compilation.
- [ ] Run `./gradlew build` as the repository-wide check.
- [ ] Inspect `git diff --check`, `git diff`, and `git status --short`; confirm only the approved files changed and no Room schema files were modified.
