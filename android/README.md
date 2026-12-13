# Quiet Creek Tarot for Android

Standalone offline WebView package. The APK bundles `site/app` and the Quiet Creek icon. No network or storage permissions. Log export uses Android's document picker.

Build with `android/build.sh`. Requires Android platform 35, build-tools 35 and ECJ 3.39 under `QUIET_CREEK_TOOLCHAIN` (default `/workspace/android-toolchain`). Signing key and password paths are configured with `QUIET_CREEK_SIGNING_KEY` and `QUIET_CREEK_SIGNING_PASSWORD`. Keep the signing key private and retain it for future updates. Increment `versionCode` before releasing updates.

The signed artifact is published at `/downloads/quiet-creek-tarot/quiet-creek-tarot.apk`. Signing credentials are outside this repository.

Validated APK signatures, manifest, bundled assets, browser behavior and reduced motion. Physical-device installation remains untested.
