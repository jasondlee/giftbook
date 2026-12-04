# Quick Purchase and Add Menu Design

## Intent

Let someone record an inspired purchase without first creating an idea and then marking it purchased. Replace the current context-specific floating action button actions with a menu for adding an occasion, recipient, idea, or purchase.

## Goals

- Add a purchase form with recipient, occasion, gift name, and optional actual cost.
- Show all future occasions independently of recipient selection.
- Save the purchase using the current GiftIdea representation: create a GiftIdea for the recipient with the selected occasion and actual cost.
- Offer the four add actions from the floating action button on screens that currently show it.
- Route occasion, recipient, and idea actions to the existing forms and navigation.

## Non-goals and anti-goals

- No database schema change or new purchase entity.
- Do not create a new occasion or recipient as part of quick purchase.
- Do not require an estimated cost for quick purchases; the actual cost is optional.
- When saving, add the recipient–occasion association if it does not already exist.

## Constraints

- Shared Kotlin Multiplatform Compose UI and existing Decompose navigation.
- GiftIdea requires an estimated cost in the current model; implementation must choose a neutral stored value for quick purchases that do not have an estimated cost, without showing it as user-entered purchase cost.
- The normal mark-as-given flow currently asks for cost. Quick purchase must avoid that second step and persist the purchase directly.

## Approaches

1. **Dedicated quick-purchase form (selected):** collect purchase-specific fields and create an already-purchased GiftIdea. This keeps optional actual cost separate from the idea editor's required estimated cost and avoids intermediate screens.
2. **Extend the idea editor with a purchase mode:** reuse more fields, but mixes idea and purchase validation and retains fields that are irrelevant to the quick path.

The dedicated form is selected because it matches the shorter purchase-first workflow and preserves the existing idea flow unchanged.

## Interaction and implementation

- The floating action button opens a menu with Occasion, Recipient, Idea, and Purchase actions.
- Occasion and Recipient open their existing creation routes.
- Idea opens the existing recipient-scoped idea form when a recipient is in context. When no recipient is in context, the builder should provide recipient selection before opening that form.
- Purchase opens a dedicated form. Recipient and occasion are independent dropdowns; all future occasions remain available before and after recipient selection. The user enters a gift name and may enter actual cost. Saving ensures the recipient–occasion association exists, creates a GiftIdea with the recipient and occasion IDs and the optional actual cost, then returns to the prior screen.
- Use existing DAOs and keep database operations on the component's lifecycle-owned coroutine scope and IO dispatcher.
- Keep the implementation limited to the relevant navigation, root FAB, and purchase form/component files; no more than 10 files in this phase.

## Builder decisions

- For a purchase without actual cost, store `null` as actual cost. Use the existing model's minimum valid estimated cost as a neutral value if the schema requires one; do not expose that value in the form.
- If there are no occasions, show an empty-state explanation and prevent saving until an occasion exists.

## Verification

After implementation, compile the shared Android Kotlin target and run the existing focused Android verification required by repository guidance. No database migration is expected.
