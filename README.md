This is a Kotlin Multiplatform project targeting Android, iOS.

* `/composeApp` is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - `commonMain` is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    `iosMain` would be the right folder for such calls.

* `/iosApp` contains iOS applications. Even if you’re sharing your UI with Compose Multiplatform, 
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.


Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…

## Store screenshots

Generate upload-ready screenshots from Compose previews marked with `@StoreScreenshot`:

```bash
./scripts/generate_store_screenshots.sh
```

PNG files are written to `distribution/store_screenshots/<locale>/<device>/`. The home screen
preview is included for the large iPhone and Google Play phone resolutions. Add more by creating
an `@Preview` composable and annotating it with `@StoreScreenshot`.

## Build and release

Android and iOS share their marketing version and build number from
`iosApp/Configuration/Config.xcconfig`. Increment both with
`./scripts/update_version.sh`, or set the marketing version with
`./scripts/update_version.sh 1.2.3`.

Pull requests run Android host tests, build the debug app, and run the Android UI suite on an API 35
emulator through `.github/workflows/ci.yml`. Run the same checks locally with
`./gradlew :composeApp:testAndroidHostTest :androidApp:assembleDebug` and
`./gradlew :androidApp:connectedDebugAndroidTest`.

The manual `.github/workflows/android-release-artifact.yml` workflow creates a signed AAB artifact.
Configure GitHub Actions secrets `GIFTBOOK_ANDROID_KEYSTORE_BASE64`,
`GIFTBOOK_ANDROID_STORE_PASSWORD`, `GIFTBOOK_ANDROID_KEY_ALIAS`, and
`GIFTBOOK_ANDROID_KEY_PASSWORD` first. It builds an artifact for review and does not upload to
Google Play. The iOS team ID is currently empty in `Config.xcconfig`; TestFlight signing and upload
need the Apple team and App Store Connect credentials before that workflow can be added.
