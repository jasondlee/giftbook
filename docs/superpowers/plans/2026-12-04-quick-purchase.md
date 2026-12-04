# Quick Purchase and Add Menu Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a quick purchase flow and replace context-specific FAB actions with an add menu.

**Architecture:** Keep GiftIdea as the purchase record. Add a Decompose component and shared Compose form that load recipients and linked occasions through existing DAOs, and save a GiftIdea with occasionId and optional actualCost. Add a recipient picker route for the Idea menu action when no recipient is already in context.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Decompose, Room, Koin.

**Spec:** `docs/superpowers/specs/2026-12-04-quick-purchase-design.md`

## Global Constraints

- No database schema change or new purchase entity.
- Show all future occasions; add the selected recipient–occasion association on save if needed.
- Actual purchase cost is optional; store `null` when omitted.
- Use the lifecycle-owned coroutine scope and IO dispatcher for database work.
- Limit this implementation to the relevant navigation, FAB, and form files (no more than 10 files in the phase).

## Review Focus

- Changing recipients preserves the independently selected occasion.
- A purchase for a recipient not yet linked to the selected occasion creates that association on save.
- With no occasions in the database, the occasion dropdown remains visible, explains the empty state, and saving is unavailable.
- Blank cost saves as `actualCost = null`; non-negative integer cost saves as entered; invalid cost blocks saving.
- Empty or whitespace-only gift names cannot be saved.
- The Idea menu action from a screen without recipient context requires recipient selection; detail screens with a recipient continue directly to the existing editor.

---

### Task 1: Add-menu actions and idea recipient selection

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/general/ActionButton.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/NavigationConfig.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/root/RootComponent.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/root/RootContent.kt`
- Create: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/idea/SelectIdeaRecipientComponent.kt`
- Create: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/idea/SelectIdeaRecipientContent.kt`

**Interfaces:**
- `ActionButton(onAddOccasion, onAddRecipient, onAddIdea, onAddPurchase)` presents four menu entries from the existing FAB.
- Add serializable `NavigationConfig.SelectIdeaRecipient` and `NavigationConfig.AddPurchase` destinations.
- `SelectIdeaRecipientComponent` loads `RecipientDao.getAll()`, exposes recipients, opens `AddEditIdea` for a selected recipient, and can cancel/pop.

- [x] Add the two navigation destinations and child component mappings.
- [x] Add the recipient picker UI with an empty state and selectable recipients; selecting one opens the existing `AddEditIdea` route.
- [x] Replace per-screen FAB handlers in `RootContent` with one menu. Occasion and recipient entries route to existing creation destinations; Idea opens the current recipient's idea form on detail screens or the picker otherwise; Purchase routes to `AddPurchase`.
- [x] Render the recipient picker child in `RootContent` and keep the FAB hidden on form/picker destinations.
- [x] Review screen routing and confirm all six screens that currently show a FAB retain an add menu.

### Task 2: Quick purchase form and persistence

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/NavigationConfig.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/root/RootComponent.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/root/RootContent.kt`
- Create: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/purchase/AddPurchaseComponent.kt`
- Create: `composeApp/src/commonMain/kotlin/com/steeplesoft/giftbook/ui/purchase/AddPurchaseContent.kt`

**Interfaces:**
- `AddPurchaseComponent` owns recipient/occasion selections, loads recipients, loads linked occasions when recipient changes, validates and saves, then pops.
- The form exposes recipient selection, linked occasion selection, gift name, optional actual cost, and Save/Cancel actions.

- [x] Load all recipients and future occasions independently using `RecipientDao.getAll()` and `OccasionDao.getFutureOccasions()`.
- [x] Keep the occasion dropdown visible before recipient selection and preserve its selection when the recipient changes.
- [x] Ensure the selected recipient–occasion association exists when saving, creating it with zero targets if needed.
- [x] Validate trimmed non-empty gift title and optional non-negative integer actual cost. Create a `GiftIdea` with `estimatedCost = 0`, `occasionId` set, and `actualCost` null or parsed value; insert on `Dispatchers.IO` and pop on success.
- [x] Build the shared Compose form with stable test tags and Save/Cancel actions.
- [x] Wire `AddPurchase` into `RootComponent` and `RootContent`.
- [x] Review that purchase save creates an already-given GiftIdea and does not invoke the normal cost dialog.

### Task 3: Verification and final review

**Files:**
- No additional files expected.

- [x] Run `./gradlew :composeApp:compileAndroidMain` and fix compilation errors. (`compileDebugKotlinAndroid` is not a configured task in this project.)
- [x] Review the final diff for scope, stale selection state, and unchanged database schema.
- [x] Report verification results; automated tests were not added or run.
