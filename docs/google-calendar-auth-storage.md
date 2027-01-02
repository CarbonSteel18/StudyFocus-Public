# Google Calendar authorization and local storage

## Authorization foundation

StudyFocus starts Google authorization only when the user explicitly chooses to connect a calendar. The authorization coordinator exposes separate read-only and read/write-owned scope requests. The initial safe default is read-only; request the write scope only when the user enables creation or editing of StudyFocus-planned events.

The coordinator does not persist access tokens. The calling UI is responsible for handling the authorization result and any resolution PendingIntent, keeping the token in memory for the active operation, and asking Google for authorization again when access expires or is revoked.

Before enabling the UI flow, configure an Android OAuth client in Google Cloud for application ID `com.study.focus` and the SHA-1 fingerprints of the actual signing certificates used for debug and release builds. Do not add a client secret or access token to the repository.

## Local storage

Room schema version 4 adds three separate records:

- `planned_study_sessions`: StudyFocus-owned planned sessions and optional explicit Google event links.
- `google_calendar_events`: imported Google events, stored separately and treated as read-only.
- `google_calendar_sync_state`: incremental sync token and last successful sync metadata.

The migration creates these tables without modifying existing tasks or completed focus-session history. Deleting a local planned session does not delete its Google event.

## Sync invariants for the next stage

- Only a planned session with an explicit Google event ID link can be updated remotely.
- Imported Google events are never edited or deleted by StudyFocus.
- Never persist access tokens, refresh tokens, or authorization payloads in Room, preferences, or backups.
- Save a new sync token only after every page in a sync has been processed successfully.
- On HTTP 410, mark full sync required and rebuild imported events for that calendar.
- Keep completed focus-session history local and independent from planned calendar events.
