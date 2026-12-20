# MMO Creator: World Simulator — Unity project

Unity 6 LTS (6000.0.35f1), URP 17, Input System, Android ARM64, package id `com.mmocreator.worldsimulator`.

This repository contains the Unity migration track. The previous Kotlin prototype remains intact on the main branch and in the backup branch.

## Build prerequisites
- Unity Editor 6000.0.35f1
- Android Build Support, Android SDK/NDK and OpenJDK modules
- A valid Unity Personal/Pro license for CI, stored as GitHub Actions secrets: `UNITY_LICENSE`, `UNITY_EMAIL`, `UNITY_PASSWORD`

Run the `Unity Android APK` workflow on `unity-development`. The workflow deliberately fails if the APK is not produced.

## Runtime foundation
- Deterministic seeded terrain generation into a typed world grid
- 2.5D orthographic camera with keyboard, pointer and touch-compatible input
- Simulation clock with 1x/2x/5x/10x speed controls
- Versioned save data with structural validation and atomic replacement
- Typed content database with duplicate-ID protection

This is the first migration milestone, not the completed game. Further gameplay systems must be implemented and tested before release.
