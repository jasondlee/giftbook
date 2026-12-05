# Koko selective migration plan

## Goal

Adopt the useful Koko Starter Kit practices in GiftBook while preserving the existing Android/iOS product shape, Room data, Decompose navigation, Koin injection, and established feature UI. Exclude billing, push, Firebase, web targets, and unrelated Koko modules.

## Baseline

- GiftBook is a Kotlin Multiplatform Compose app with Android and iOS entry points, Room, Decompose, and Koin.
- UI components currently inject Room DAOs directly. The purchase flow coordinates three DAOs.
- Android identity is `com.steeplesoft.giftbook`; Android version is currently hard-coded as `1` / `1.0`. iOS bundle ID is `com.steeplesoft.giftbook.Giftbook`, and `TEAM_ID` is empty.
- No GitHub Actions or Fastlane configuration currently exists. No `proposals/` directory or Jira ticket references were found.
- Store screenshot generation is implemented and has produced Android and iPhone-sized home captures.
- Preserve current Room schema and migrations; this migration adds no entity/schema changes.

## Execution status

- Repository boundaries, shared versioning, screenshot generation, Android debug build, PR CI, and
  manual signed Android artifact workflow are implemented.
- Android host tests pass. Instrumentation source discovery and compilation work, but the emulator
  suite currently reports 45 failures out of 47, mostly because text input actions are not found.
  Keep the test failure visible and diagnose it before treating UI coverage as usable.
- `:composeApp:allTests` currently fails during task setup with a KSP/Kotlin linkage error for
  `KotlinNativeCompile.getKonanHome()`; tests do not execute.
- Typed DataStore preferences now remember Home's selected occasion ID on Android and iOS. A host
  test confirms the value survives reopening the preferences file. The iOS compile task is still
  blocked by the same KSP/Kotlin linkage error.
- iOS TestFlight remains deferred until signing and store identities are configured.

## Phases

1. **Data boundaries**: add focused repositories around existing DAOs and move UI component persistence calls behind them. Keep multi-DAO operations transactional where the current database permits it; avoid changing schema and user-visible behavior.
2. **Preferences**: complete. A typed DataStore repository remembers Home's selected occasion ID; platform modules create one app-scoped store each, and stale IDs fall back to the first upcoming occasion.
3. **UI verification**: retain the existing instrumentation setup, add only stable seams/checks needed for screen behavior, and preserve the current store screenshot generator. Do not introduce a broad UI test framework migration.
4. **Build/versioning**: establish one Gradle version source and read it from Android packaging; keep application identifiers and signing data external to source control.
5. **CI**: add pull request checks for shared tests and Android build, with platform limitations explicit; keep release jobs separate from PR checks.
6. **Release automation**: add reproducible Android artifact/internal-track and iOS archive/TestFlight workflows only where credentials and store configuration exist. Workflows may produce artifacts; they must not publish or upload automatically without a later explicit release authorization.
7. **Documentation**: update the wiki with final adopted structure, commands, credentials setup, and phase status after implementation.

## Constraints and verification

- No Room schema change without a checked-in schema and migration.
- No secrets, signing keys, or store credentials in the repository.
- Do not run store publication as part of migration.
- Keep phases bounded to ten changed files each. Review git history/blame and project notes before editing affected files.
- Run focused Gradle compilation and the repository-required `:composeApp:allTests` before claiming completion; report unavailable platform checks explicitly.

## Decisions still needed

- Store release credentials/team setup remain external configuration. Keep automation ready for credentials but do not invent account IDs or signing identities.
