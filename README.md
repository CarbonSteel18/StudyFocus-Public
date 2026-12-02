# StudyFocus

**Make every study session count.**

StudyFocus is a simple, dark-themed Android study companion that brings your tasks, deadlines and focused study sessions together in one place. Plan what needs doing, focus on the work, and keep track of the time you put in.

## Download StudyFocus

<p align="center">
  <a href="https://github.com/CarbonSteel18/StudyFocus-Public/releases/download/v1.0.5/StudyFocus-v1.0.5.apk">
    <strong>⬇️ Download StudyFocus v1.0.5 (Android APK)</strong>
  </a>
  <br />
  <sub>Or <a href="https://github.com/CarbonSteel18/StudyFocus-Public/releases/latest">view all releases</a>.</sub>
</p>

Download the APK only from this repository's official GitHub Releases page.

## Features and benefits

| Feature | How it helps |
| --- | --- |
| **Focus timer** | Choose a 15, 25, 45 or 60-minute session, then pause or reset when needed. Timer settings and the running deadline persist across app restarts. |
| **Subject-wise tracking** | Keep study tasks and focus sessions organised by subject. |
| **Tasks and deadlines** | Add tasks, set priorities and optional due dates, then mark work complete. |
| **Study statistics** | Review completed focus time and your session history to see your effort over time. |
| **Fullscreen flip clock** | Keep a clear clock view visible while you study. |
| **Backup and restore** | Export an offline JSON backup and restore it after reviewing and confirming the import. |
| **Local data storage** | Tasks and focus-session history are stored locally on your device using the Room database. |
| **Home-screen version label** | See the installed app version discreetly at the bottom of the Home screen. |
| **Dark interface** | A dark, distraction-light interface keeps the experience simple and comfortable. |

## Installation instructions

StudyFocus is distributed as an Android APK.

1. Open the [latest StudyFocus release](https://github.com/CarbonSteel18/StudyFocus-Public/releases/latest).
2. In the **Assets** section, download the file named `StudyFocus-vX.Y.Z.apk`.
3. Open the downloaded APK from your notification or Downloads folder.
4. If Android asks, allow your browser or file manager to install apps from this source. Only enable this for the source you trust, and turn it off again afterwards if you prefer.
5. Review the installation prompt and tap **Install**.
6. Once installation finishes, tap **Open**.

**Requirements:** Android 8.0 (API 26) or later.

If Android displays a Play Protect scan, review its result before proceeding. Only install releases from this official repository.

## Version history

| Version | Highlights |
| --- | --- |
| **v1.0.5** | Corrected version reporting so the exact release tag is displayed on both the Home screen and Settings screen. Updated the Android package to version name `1.0.5` (version code `6`), passed release metadata/signing-continuity verification, and made the build use the release tag as its displayed label. |
| **v1.0.4b** | Added the GitHub Releases update checker: automatic checks on app launch (at most once every 24 hours), a manual **Check for updates** action in Settings, release notes and APK/release-page links, and a backup reminder before updating. The app version was `1.0.4` (version code `5`). |
| **v1.0.4a** | An early release tag that accidentally republished the previous v1.0.3 build. The APK still reported version name `1.0.3` (version code `4`) and did **not** include the update checker. |
| **v1.0.3** | Added a subtle, dynamically read app-version label to the bottom-right of the Home screen. The label is shown only on Home, not on Tasks, Focus, Flip or Stats. |
| **v1.0.2** | Added the Room database foundation for persistent local task and focus-session storage. Added a persistent focus timer that retains its configuration and running deadline across app restarts, plus offline JSON backup export and validated backup restore. |
| **v1.0.1** | Public release featuring the focus timer, task management and study-tracking tools. |
| **v1.0.0** | First public release of the standalone StudyFocus app. |

**Version note:** `v1.0.4c` was considered for an additional fix, but it was never committed or released. We skipped that suffix and moved directly to `v1.0.5`, avoiding a version-label format that the update checker would not compare correctly.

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

The public edition stores tasks and focus-session history locally on your device. It supports offline JSON backup export and restore; it does not require a cloud account to use these features.

## About this project

- **Platform:** Android
- **Language:** Kotlin
- **Interface:** Android Views
- **Build system:** Gradle
- **Minimum Android version:** Android 8.0 (API 26)

---

**StudyFocus — a little more focus, one session at a time.**
