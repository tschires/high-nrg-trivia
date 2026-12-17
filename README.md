# High NRG Trivia

An Android-first, global multiplayer trivia game built with Kotlin and Jetpack Compose.

## Current build

- Global Mix and private realtime rooms with 30-second questions
- Local, Movies, Music, and General question packs
- Immediate answer feedback, score tracking, rankings, friends, invites, and profiles
- Original looping menu music with sound and haptic controls
- Google and email account sign-in
- Firebase-backed rooms, rankings, notifications, crash reporting, and performance monitoring

Facebook Login is not included. The app uses Google and email authentication so it can be tested and released without Meta business verification.

## Run

Open this folder in Android Studio and run the `app` configuration on an emulator or Android device.

## Test the latest APK

Download the APK from the [GitHub Releases page](https://github.com/tschires/high-nrg-trivia/releases), enable installation from unknown sources if Android asks, and install it on an Android phone.

The latest tester APK is [v0.11.7](https://github.com/tschires/high-nrg-trivia/releases/tag/v0.11.7). The signed Play-ready AAB is generated separately for Google Play Console.

## Release preparation

Create a signed Android App Bundle, upload it to Google Play Console internal testing, complete the Data Safety and content-rating forms, and invite testers.

## Legal

- [Privacy Policy](docs/privacy-policy.md)
- [Terms of Service](docs/terms-of-service.md)
- [Account deletion](docs/account-deletion.md)
