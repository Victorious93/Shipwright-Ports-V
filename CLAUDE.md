# CLAUDE.md — Shipwright-Ports-V

Shipwright-Ports-V is the Victorious fork of [linkzenic/Shipwright-Ports](https://github.com/linkzenic/Shipwright-Ports): Linkzenic's Android, iOS and tvOS ports of Harbour Masters' Ship of Harkinian (a PC port of Ocarina of Time). Victorious work so far is on **Android** only.

It belongs to the **Victorious Arcade**, the gaming group (with Dolphin-V, Shipwright-Ports-V, Vita3K-Android-V, VictorLink64, victorops-zombies, BOZ, VictorBreach and VictorQuest), which is separate from the Victorious Fleet: do not add fleet integration (DroidCommand bridges, fleet signing key, fleet index) here.

## What the fork changes

Fixes from PRs #1 to #3:

- First-run setup: faster asset copy with progress, no hang on "Preparing Data Folder", cancel and edge cases in the ROM picker, and a data-loss fix (`Android/app/src/main/java/com/dishii/soh/MainActivity.java`, `AssetCopyUtil.java`, `soh/soh/Extractor/Extract.cpp`, `soh/soh/OTRGlobals.cpp`).
- CI hardening in `.github/workflows/android-test-apk.yml`, `android-release.yml` and `clang-format.yml`.
- clang-format-14 applied to files that had drifted.

## Rules for this fork

- No ROMs or extracted game assets ever go in the repo, an artifact or a release. Users supply their own legally obtained ROM.
- Keep changes to the shared C++ (`soh/`, `libultraship/`, `ZAPDTR/`) as small as possible so upstream syncs stay clean. Android-only fixes belong in `Android/`.
- Run `./run-clang-format.sh` before committing C++; the `clang-format` workflow checks it with clang-format 14.
- Installing over an existing install must keep the user's saves. Do not change the package name or the user-data folder.

## Build and test

`Android Test APK` (`.github/workflows/android-test-apk.yml`) is the main check. It builds `soh.o2r` on Linux first, then the APK:

```sh
cmake -S . -B build-linux -G Ninja -DCMAKE_BUILD_TYPE=Release
cmake --build build-linux --target GenerateSohOtr --parallel
cd Android && ./gradlew assembleDebug
```

CI builds a signed test APK when the signing secrets are set and a debug APK when they are not, and uploads it as `soh-test-apk`. There are no unit tests; a change is proven only by installing the APK and running first-time setup with a real ROM.

## Where it stands

Android setup fixes merged 2026-12-04, CI green. Not tested here: iOS and tvOS builds, and any device run.

*Victorious Framework*
