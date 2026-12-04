# Modernize Android KMP Gradle Configuration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Remove the deprecated Android application configuration from `composeApp` by extracting an Android app module and migrating the shared module to the Android KMP library plugin.

**Architecture:** `androidApp` owns the Android application plugin, manifest, app ID, version, SDK settings, Android resources, managed test devices, and Android entry point. `composeApp` remains the shared Kotlin Multiplatform module and uses the AGP Android KMP library plugin with Android configuration nested in `kotlin { android {} }`.

**Tech Stack:** Kotlin Multiplatform 2.4.20, Android Gradle Plugin 9.4.1, Gradle Kotlin DSL, Compose Multiplatform.

**Spec:** User request to migrate the deprecated `android` block in `composeApp/build.gradle.kts` using the modern alternative.

## Global Constraints

- Preserve the existing Android app ID, namespace, min/target/compile SDK values, Java 11 bytecode, resource packaging, locale filter, Room schema path, launcher resources, manifest behavior, and Android instrumentation test setup.
- Keep `composeApp` as the shared Android/iOS module; keep the Android app entry point in the application module.
- Do not commit or push changes.
- Follow repository phase gating: each phase touches at most 10 files; verify Phase 1 before Phase 2.

## Review Focus

- Android app launch and application initialization remain wired through the moved `MainActivity` and `GiftbookApplication`.
- Existing Android resources, backup configuration, and manifest are included in the application artifact.
- Android and iOS shared compilation still see the same `composeApp` code and Room schema output remains in `composeApp/schemas`.
- Instrumented test dependencies, runner, and managed devices remain associated with the Android app module.
- No Android application plugin or deprecated top-level Android application configuration remains in the KMP shared module after Phase 2.

## Phase 1: Extract Android Application Module

Create and configure `androidApp`, include it in `settings.gradle.kts`, add required plugin and dependency aliases, move `MainActivity`, `GiftbookApplication`, and the app manifest, and wire the app module to the existing resources and instrumentation tests. Preserve app configuration and make `androidApp` depend on `composeApp`. Verify with `./gradlew :androidApp:compileDebugKotlin :composeApp:compileDebugKotlinAndroid`. App assembly is verified in Phase 2 after removing the duplicate application configuration from `composeApp`.

## Phase 2: Migrate Shared Module to Android KMP Library

Replace the Android application plugin on `composeApp` with `com.android.kotlin.multiplatform.library`, move Android target configuration into `kotlin.android {}`, remove app-only settings from `composeApp`, and update Android app dependencies/source-set wiring as needed. Preserve common tests by enabling Android host tests. Verify with `./gradlew :composeApp:allTests :androidApp:assembleDebug :androidApp:compileDebugAndroidTestKotlin`.
