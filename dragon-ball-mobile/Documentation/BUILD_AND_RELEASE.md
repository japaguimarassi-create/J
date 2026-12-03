# Android build and release

## Toolchain
- Unity Editor: 6000.3.27f2.
- URP: 17.3.0.
- Android target: ARM64.
- Scripting backend: IL2CPP.
- Minimum Android API: 25.
- Direct QA format: APK.
- Add AAB only when store signing and release setup are ready.

## Input configuration

The build method explicitly enables the new Input System backend (Active Input Handling = Input System Package (New)). Mobile touch polling uses Enhanced Touch; it does not call the legacy UnityEngine.Input API.

## Local editor workflow
1. Open the Game folder in Unity 6000.3.27f2.
2. Allow Package Manager to resolve dependencies.
3. Use Fractured Destiny → Generate Mobile Prototype Scene.
4. Switch the active build target to Android.
5. Run the Android build method.

## GitHub Actions
Workflow: .github/workflows/dragon-ball-mobile-android.yml

Required repository secret:
- UNITY_LICENSE: a valid Unity license file in the format documented by GameCI.

The workflow validates repository structure, runs the custom Android build method and uploads the APK. It does not sign a Play Store production build.

## Signing
The first QA APK uses the Unity/Android debug signing flow. A distributable release must use a protected upload keystore. Store keystore data and passwords only in GitHub Actions Secrets. Never commit keystores or signing passwords.

Build failures must stop artifact publication. Preserve editor logs and test reports. Never replace a known-good release with a failed or partial build.
