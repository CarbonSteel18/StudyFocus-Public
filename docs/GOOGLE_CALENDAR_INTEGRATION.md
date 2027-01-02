# Google Calendar integration

## API foundation

StudyFocus uses the Google Calendar v3 REST API through `GoogleCalendarApi`. The API client accepts an access-token provider; it does not perform sign-in, store credentials, or refresh tokens. Those responsibilities belong to the Android authorization layer, which will be added separately.

The first implementation supports:
- Listing events with time bounds, page tokens, and incremental sync tokens.
- Creating StudyFocus planned-session events.
- Updating an existing event created and linked by StudyFocus.

There is intentionally no delete operation. Existing Google Calendar events are treated as read-only in StudyFocus. A later sync layer must only update events whose Google event IDs are explicitly linked to StudyFocus planned sessions.

## Security and lifecycle requirements

- Request Calendar access only after the user chooses to connect Google Calendar.
- Keep the app usable when authorization is denied, revoked, or unavailable.
- Keep access tokens in memory only; do not write them to preferences, backups, logs, or Room.
- Handle expired/revoked tokens in the authorization layer and retry only after reauthorization.
- Persist Google event IDs, ETags, and sync tokens in a dedicated local sync store in a later step.
- Handle pagination until all event pages are read. Persist a new sync token only after a complete successful sync.
- If Google returns HTTP 410 for an expired sync token, discard that token and perform a full sync.
- Never delete a Google event as a side effect of deleting or changing local data.

## Follow-up implementation stages

1. Android authorization with the Google Identity authorization APIs and narrow Calendar scopes.
2. Local planned-session and imported-event storage, including backup/restore compatibility.
3. Incremental sync, conflict handling, and duplicate prevention.
4. Calendar UI for imported Google events and linked StudyFocus sessions.
5. OAuth configuration and physical-device testing.
