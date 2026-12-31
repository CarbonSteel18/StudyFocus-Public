# StudyFocus Widget Compatibility Lab

An isolated experimental area for evaluating responsive Android widget approaches without changing the production StudyFocus app.

## Goals

- Establish a repeatable compatibility test plan for Flip Clock and Sessions widgets.
- Keep manufacturer detection separate from layout decisions. The actual allocated widget size is the primary layout input.
- Evaluate Android Platform Samples (Jetpack Glance / RemoteViews), DeviceInsightPro, DeviceInfoLibrary, and NewAppWidget as references before importing any code or dependency.
- Keep device inspection local. No device telemetry or network reporting is part of this lab.

## Initial manufacturer scope

Samsung, Google, Xiaomi, Redmi, OnePlus, realme, Nothing/CMF, and vivo. Other Android devices use a generic fallback and can be added to the test matrix later.

## Distributed GitHub workflow

The `.github/workflows/widget-compatibility-lab.yml` workflow fans out one GitHub Actions job per manufacturer profile. Each job validates its profile and publishes a small JSON report; all reports are available as workflow artifacts.

**What the hosted jobs prove:** profile data is valid, every scoped manufacturer has a job, and the lab's automated checks run independently.

**What they do not prove:** physical launcher behavior, widget host sizing, OEM-specific rendering, or real timer interactions. Those require the Samsung and Nothing/CMF test phones, followed by additional devices where available.

## Device test procedure

For each available physical device, record:

1. Manufacturer, model, Android version/API level, launcher and app version.
2. Flip Clock at minimum and maximum supported sizes.
3. Sessions at minimum and maximum supported sizes.
4. Horizontal and vertical resizing, including resize during an active session.
5. Start, pause, resume and completion behavior.
6. Process restart and recovery behavior.
7. Whether layout adapts without clipping, excessive empty space, or changing the widget's visual identity.

Resizing must never reset or interrupt an active session. Record observations rather than assuming all devices from one manufacturer behave identically.

## Shortlisted repository evaluation

| Repository | Intended evaluation |
| --- | --- |
| [android/platform-samples](https://github.com/android/platform-samples/tree/main/samples/user-interface/appwidgets) | Primary reference for Glance and responsive widget patterns |
| [Koooki3/DeviceInsightPro](https://github.com/Koooki3/DeviceInsightPro) | Reference for local device/build/display information; check its minimum SDK before reuse |
| [sidAndroid01/DeviceInfoLibrary](https://github.com/sidAndroid01/DeviceInfoLibrary) | Inspect API coverage and permissions; avoid collecting unrelated identifiers |
| [ellisonchan/NewAppWidget](https://github.com/ellisonchan/NewAppWidget) | RemoteViews comparison/reference |

No shortlisted repository is copied into the production app by this lab scaffold.

## Current stage

Stage 0 — lab structure, manufacturer matrix and distributed profile validation.

Next stages:
- Stage 1: inspect the current StudyFocus widget implementation and record its baseline.
- Stage 2: build isolated Glance and RemoteViews prototypes.
- Stage 3: compare responsive layouts and device detection.
- Stage 4: run physical-device validation and publish findings.
- Stage 5: recommend whether any approach should move into production.

Production integration requires a separate reviewed change and explicit approval.
