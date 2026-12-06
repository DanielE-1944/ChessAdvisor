# ChessAdvisor

An Android chess board with the Stockfish engine built in. Set up any position, tap one button, and see the strongest move on the board with an evaluation. The interface is available in English and Hebrew, and it works offline.

- Website and download page: https://chessadvisorai.com
- Latest APK: see the [Releases](../../releases/latest) page

## How it works

The app runs Stockfish as a separate process on the phone and talks to it with the UCI protocol. The [chesslib](https://github.com/bhlangonijr/chesslib) library handles the rules of chess (legal moves, check, mate, FEN).

## Build from source

Requirements: Android Studio, and a 64-bit ARM (arm64-v8a) phone to run it on.

1. Clone this repository and open it in Android Studio.
2. Download the Stockfish Android build from the [official releases](https://github.com/official-stockfish/Stockfish/releases). The file to use is `stockfish-android-arm64-universal.tar.gz`. Extract it and take the executable file.
3. Copy that file to `app/src/main/jniLibs/arm64-v8a/` and rename it to `libstockfish.so`. The file is not stored in this repository because of its size.
4. Build and run on a device. The setting `useLegacyPackaging = true` in `app/build.gradle.kts` makes Android extract the engine at install time so it can be executed.

## Licenses and credits

- **Stockfish** is licensed under the GNU General Public License v3. The release APK contains the Stockfish 19 build for Android ARM64. Its complete source code is available from the official project: https://github.com/official-stockfish/Stockfish
- **chesslib** is licensed under the Apache License 2.0: https://github.com/bhlangonijr/chesslib
- The source code of ChessAdvisor in this repository is licensed under the GNU General Public License v3 (see `LICENSE`).

This project is not affiliated with the Stockfish developers or with Google. Android is a trademark of Google LLC.
