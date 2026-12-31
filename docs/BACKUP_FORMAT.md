# StudyFocus Backup Format

StudyFocus backups are offline JSON documents created only when the user chooses an export destination. The app does not upload backup data to a server.

## Envelope

- `format`: always `studyfocus-backup`.
- `version`: current exports use version `2`.
- `createdAtMillis`: Unix epoch timestamp in milliseconds.
- `tasks`: complete task records.
- `sessions`: up to the 500 most recent focus-session records.
- `settings`: portable app preferences, present in version 2.

## Version 2 settings

The settings allowlist contains theme mode, default focus duration, Flip Clock format, focus-completion alert preference and background dimming value.

Device-specific notification permission/toggle state and background-image file URIs are intentionally excluded. A URI selected on one device may not be accessible on another device, and notification permissions are controlled by the destination Android installation.

## Version 1 compatibility

Version 1 backups contain tasks and focus sessions but no portable settings. The importer accepts version 1 and version 2. For version 1 focus sessions, missing start timestamps are inferred from the end timestamp and duration; status defaults to `COMPLETED`; notes default to an empty string. Restoring version 1 leaves the destination device's current settings unchanged.

## Validation and restore safety

The importer parses and validates the complete document before it changes local data. It checks the format and supported version, required arrays and fields, record limits, unique IDs, valid task priorities, timestamps, session statuses, notes length and supported settings values.

The restore preview displays the backup version and record counts. Only after explicit confirmation are the task and focus-session tables replaced in a Room transaction. If saving imported preferences fails, the previous database records are restored. Invalid or unsupported backups are rejected before the database is changed.

## Limits

- Maximum file size: 10 MiB.
- Maximum tasks: 10,000.
- Maximum focus sessions: 500.
- Maximum task title: 500 characters.
- Maximum subject: 100 characters.
- Maximum focus-session notes: 2,000 characters.
