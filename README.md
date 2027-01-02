# StudyFocus

**Make every study session count.**

StudyFocus is a simple, dark-themed Android study companion that brings your tasks, deadlines and focused study sessions together in one place. Plan what needs doing, focus on the work, and keep track of the time you put in.

## Download StudyFocus

<p align="center">
  <a href="https://github.com/CarbonSteel18/StudyFocus-Public/releases/download/v1.0.8c/StudyFocus-v1.0.8c.apk">
    <strong>⬇️ Download StudyFocus v1.0.8c (Android APK)</strong>
  </a>
  <br />
  <sub>Or <a href="https://github.com/CarbonSteel18/StudyFocus-Public/releases">view all releases</a>.</sub>
</p>

The download above is the latest verified non-test release currently listed. Test builds use a separate version label and are intended for testing, not as the default download.

Download the APK only from this repository's official GitHub Releases page.

## Features and benefits

| Feature | How it helps |
| --- | --- |
| **Focus timer** | Choose a 15, 25, 45 or 60-minute session, then pause or reset when needed. Timer settings and the running deadline persist across app restarts. |
| **Subject-wise tracking** | Keep study tasks and focus sessions organised by subject. |
| **Tasks and deadlines** | Add tasks, set priorities and optional due dates, then mark work complete. |
| **Study statistics** | Review completed focus time and your session history to see your effort over time. |
| **Fullscreen flip clock** | Keep a clear clock view visible while you study, with enlarged digit tiles and a translucent treatment when a custom background is selected. |
| **Custom app background** | Choose an image stored on your device, adjust its dimming and reset it at any time. The image stays on your device. |
| **Appearance and focus settings** | Configure the app's appearance and preferred focus-session duration, and control the in-app completion alert. |
| **Subtle card styling** | Home, Tasks, Stats and Settings use lightly translucent cards with restrained borders; v1.0.6e removes the green tint from frosted surfaces. |
| **Animated launch screen** | A short dynamic launch animation gives the app a more distinctive opening.
| **Backup and restore** | Export an offline JSON backup and restore it after reviewing and confirming the import. |
| **Local data storage** | Tasks and focus-session history are stored locally on your device using the Room database. |
| **Home-screen version label** | See the installed app version discreetly at the bottom of the Home screen. |
| **Dark interface** | A dark, distraction-light interface keeps the experience simple and comfortable. |

## Installation instructions

StudyFocus is distributed as an Android APK.

1. Open the [StudyFocus releases](https://github.com/CarbonSteel18/StudyFocus-Public/releases) page.
2. For the regular installation, choose the stable release **v1.0.8c** and, in its **Assets** section, download `StudyFocus-v1.0.8c.apk`.
3. Open the downloaded APK from your notification or Downloads folder.
4. If Android asks, allow your browser or file manager to install apps from this source. Only enable this for the source you trust, and turn it off again afterwards if you prefer.
5. Review the installation prompt and tap **Install**.
6. Once installation finishes, tap **Open**.

**Requirements:** Android 8.0 (API 26) or later.

If Android displays a Play Protect scan, review its result before proceeding. Only install releases from this official repository. Builds marked with a test suffix (such as `t`) are test builds and should not be mistaken for the regular stable download.

## Version history

The complete version history is maintained separately, with expandable release notes for each version.

**[View StudyFocus version history](versions.html)**

See the [GitHub Releases page](https://github.com/CarbonSteel18/StudyFocus-Public/releases) for APK downloads and release details.

## Feedback, bugs and suggestions

Found a bug, have an idea, or want to suggest an improvement? Please [open an issue on GitHub](https://github.com/CarbonSteel18/StudyFocus-Public/issues).

For direct support or suggestions, you can also [contact the maintainer through their website](https://guns.lol/carbonsteel18).

When reporting a problem, include:
- Your Android version and device model.
- The StudyFocus app version.
- What you were trying to do.
- What happened and what you expected to happen.

Please do not include passwords, private information or sensitive personal data in a report.

## Privacy at a glance

The public edition stores tasks, focus-session history and your selected background image locally on your device. It supports offline JSON backup export and restore; it does not require a cloud account to use these features.

## About this project

- **Platform:** Android
- **Language:** Kotlin
- **Interface:** Android Views
- **Build system:** Gradle
- **Minimum Android version:** Android 8.0 (API 26)

## Building and testing

Install JDK 17 and the Android SDK, then use the Gradle wrapper from the repository root:

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The wrapper downloads the repository-pinned Gradle version automatically.

---

**StudyFocus — a little more focus, one session at a time.**
