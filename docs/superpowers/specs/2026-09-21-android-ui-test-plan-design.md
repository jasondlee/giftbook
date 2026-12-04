# Android UI Test Plan Design

## Status

Approved design for the first automated UI test suite. The initial target is Android only; iOS parity is deferred.

## Goal and scope

GiftBook needs reliable automated coverage for the maintenance and interaction of its three core concepts:

- events/occasions (the app's current domain name is `Occasion`),
- recipients, and
- gift ideas.

The suite must cover creation, viewing, editing, deletion, cancellation, persistence, and cross-entity interactions. It should exercise the real Android application UI and the real Room database, starting each test from an empty database.

The suite is not intended to validate iOS behavior, pixel-perfect appearance, or database implementation details that are not observable through the product workflows.

## Testing approach

Use Android instrumentation tests with Compose UI semantics against the production `MainActivity`, navigation, Koin wiring, and Room implementation.

The recommended approach is real Room plus test-only reset and inspection support:

1. Clear/reset the database before every test.
2. Disable demo-data loading for tests.
3. Create setup records through the UI by default.
4. Use direct DAO assertions only as a supplement for precise persistence checks or narrowly focused relationship cases.
5. Relaunch or recreate the activity when persistence or lifecycle behavior is part of the scenario.

This keeps the suite close to user behavior while avoiding the repetition and cost of rebuilding every scenario entirely through the UI.

## Test isolation and harness requirements

The test harness must provide:

- deterministic app startup with demo data disabled;
- a test-only database reset mechanism that removes all rows in dependency-safe order;
- access to the test database or DAOs for supplemental persistence assertions;
- clean isolation between tests, with no reliance on test execution order;
- reusable helpers for repetitive setup such as `createRecipient()`, `createOccasion()`, `attachRecipientToOccasion()`, and `createGiftIdea()` after the underlying flows are individually covered.

Tests should use unique, readable values such as `Recipient-A`, `Occasion-A`, and `Idea-A`. They must not depend on list position, pixel coordinates, sleeps, screenshots, or demo data.

The UI needs stable semantics for actions that are currently icon-only or otherwise difficult to identify reliably. In particular, edit, delete, save, cancel, add, confirmation, switches, and completion actions should expose stable text, content descriptions, or test tags. Improving these semantics is part of the testability work, not a reason to weaken the tests.

## Functional test matrix

### Recipient lifecycle

- Empty recipient list is displayed.
- Valid recipient can be created and appears in the list.
- Recipient detail screen opens with the correct record.
- Recipient name can be edited and the list/detail state updates.
- Canceling an edit persists no changes.
- Blank and whitespace-only required input is rejected with visible validation feedback.
- Delete confirmation can be canceled without removing the recipient.
- Confirmed deletion removes the recipient from the list and prevents reopening it.
- Creation and editing survive relaunch; confirmed deletion remains deleted after relaunch.

### Event/occasion lifecycle

- Empty occasion list is displayed.
- Occasion can be created with name, date, and supported event type values.
- List displays the correct name, date, event-type label, and image/content description.
- Occasion detail displays the correct name, date, and event type.
- Name, date, and event type can each be edited.
- Canceling an edit persists no changes.
- Invalid or blank required input is rejected with visible validation feedback.
- Delete confirmation can be canceled without removing the occasion.
- Confirmed deletion removes the occasion.
- Occasion creation and editing survive relaunch; confirmed deletion remains deleted after relaunch.

### Gift idea lifecycle

- A gift idea can be added from a recipient detail screen.
- Title, notes, and estimated cost can be saved.
- The idea appears under the correct recipient.
- Each editable field can be changed and the updated value is displayed.
- Canceling an edit persists no changes.
- Delete confirmation can be canceled without removing the idea.
- Confirmed deletion removes the idea from the recipient view.
- The idea remains associated with the correct recipient after relaunch.

## Relationship and interaction matrix

### Event and recipient

- Create an event and recipient independently.
- Add the recipient to the event.
- Verify the recipient appears on the event detail screen.
- Open the event-recipient detail screen and verify event name, recipient name, target gift count, and target gift cost.
- Edit association fields and verify the updated values.
- Cancel association edits and verify no change.
- Cancel removal of the association and verify it remains.
- Confirm removal of the association and verify the event and recipient still exist independently.
- Relaunch and verify the association state.

### Recipient, idea, and event

- Create a recipient, event, and idea.
- Verify the idea is visible from the recipient detail screen.
- Verify the recipient's idea is available from the event-recipient detail screen.
- Mark the idea as given for the event, enter an actual cost, and verify the displayed state and cost.
- Cancel the actual-cost dialog and verify the idea remains not given.
- Reset/unmark the idea and verify both `occasionId` and `actualCost` are cleared, returning it to the current-idea state.
- Verify marking an idea given for one event does not mark it given for another event.
- Complete the event-recipient flow and verify the relevant home/event progress reflects the change.

### Deletion independence

- Removing an event-recipient association does not delete the recipient or its ideas.
- Deleting an idea removes it from recipient and event-recipient views.
- Deleting a recipient removes its ideas and event associations through the defined Room cascades; the recipient and dependent rows are absent after relaunch.
- Deleting an event removes its event associations and leaves its ideas available to the recipient with no event assignment, matching the Room `CASCADE` and `SET_NULL` rules.
- Reopening affected screens shows no stale rows.

## Navigation, lifecycle, and resilience matrix

- Bottom navigation reaches Home, Events/Occasions, and Recipients.
- Contextual floating action buttons open the correct add screen.
- Selecting an event, recipient, association, or idea opens the correct record.
- Save returns to the expected parent screen.
- Cancel returns to the expected parent screen without persistence.
- The event-recipient Done action returns to the expected home/event context.
- Back navigation does not duplicate records or lose saved changes.
- Activity recreation at key points preserves valid saved state and does not crash.
- Relaunch with multiple records shows the correct records and relationships.
- Missing or deleted records do not crash the app or display unrelated data.
- Repeated taps on Save, Delete, Add, and Done do not create duplicate records.
- Confirmation dialogs support the expected cancel and back/outside-dismiss behavior.

Boundary cases should include long names, notes, and titles; zero and decimal costs; invalid cost/date input where applicable; duplicate names (which are allowed because names are not unique); and repeated association attempts (which must leave one association and must not crash, because the association key is composite and unique).

## Proposed test organization

Organize tests by user-facing behavior:

- `AppNavigationTest`
- `RecipientLifecycleTest`
- `OccasionLifecycleTest`
- `GiftIdeaLifecycleTest`
- `OccasionRecipientInteractionTest`
- `GiftProgressInteractionTest`
- `PersistenceAndRecreationTest`
- `ValidationAndBoundaryTest`

Use descriptive names such as:

- `creatingRecipientPersistsAcrossRelaunch`
- `editingOccasionUpdatesDetailAndList`
- `removingRecipientFromOccasionPreservesRecipient`
- `markingGiftGivenStoresActualCost`
- `cancelingDeleteLeavesIdeaVisible`
- `repeatedSaveDoesNotCreateDuplicateIdea`

Each test follows Arrange → Act → Assert. Shared helpers hide repetitive mechanics only; they must not hide the behavior under test.

## Priority and release gate

The first release-blocking suite should cover, in order:

1. Creating and persisting each entity.
2. Creating and persisting event-recipient relationships.
3. Editing and deleting each entity and relationship.
4. Marking and resetting gift progress.
5. Navigation and activity recreation.
6. Validation and boundary behavior.

The suite is acceptable when all primary create, read, edit, delete, and cancel flows are covered; cross-entity workflows are covered; persistence is verified after recreation or relaunch; tests use an empty real Room database; and failures identify the entity and workflow clearly.

## Testability backlog

Before or alongside the first tests, address only the production changes needed for reliable automation:

- add stable semantics to important controls;
- make database reset/startup configuration deterministic for tests;
- expose a test-safe path to the Room database/DAOs;
- clarify any ambiguous deletion, cascading, duplicate, or gift-reset behavior revealed while writing the tests.

These changes should not alter release behavior or enable demo data in release or iOS databases.
