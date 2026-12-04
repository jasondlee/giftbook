# Optional Recipient Targets Design

## Intent

Allow an occasion's gift-count and dollar targets for a recipient to be omitted while keeping the home-screen progress useful and safe for unset or zero targets.

## Goals

- Accept blank, zero, or positive whole-number targets without validation errors.
- Keep storing an omitted target as `0`, avoiding a Room schema migration.
- Show progress text to the right of each bar as `actual / target` for count and `$actual / $target` for cost.
- Show an unset target as an em dash, for example `2 / —` or `$40 / —`.
- Use zero progress when the target is absent or non-positive, avoiding division by zero, `NaN`, or infinity.
- Clamp progress to the indicator's `0f..1f` range when actual values exceed targets.

## Non-goals and Constraints

- Do not change the Room schema or existing persisted data.
- Do not add currency localization or decimal currency support; current amounts remain whole dollars.
- Keep the shared Compose implementation consistent across Android and iOS.

## Approaches

- **Selected:** Preserve `0` as the stored unset sentinel. This is compatible with existing rows and requires only focused form, progress-row, and test changes.
- **Rejected:** Make target columns nullable. This models optionality explicitly but requires a database migration and broader type changes without improving the requested behavior.

## Implementation Direction

Initialize zero-valued targets as blank form values, remove the positive-value validators, and continue converting blank values to `0` when saving. Extend the reusable progress row to format the count/cost value and calculate a guarded, clamped progress fraction. Cover blank/zero form behavior, unset targets, normal progress, and over-target progress with focused tests before changing production code.
