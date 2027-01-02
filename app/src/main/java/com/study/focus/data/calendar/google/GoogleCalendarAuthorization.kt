package com.study.focus.data.calendar.google

import android.app.Activity
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task

/**
 * Starts user-initiated Google Calendar authorization.
 *
 * The caller must handle AuthorizationResult.hasResolution() by launching
 * its PendingIntent and pass the returned Intent to resultFromIntent().
 * Access tokens are returned to the caller and are never persisted here.
 */
class GoogleCalendarAuthorization(activity: Activity) {
    private val client = Identity.getAuthorizationClient(activity)

    fun authorizeReadOnly(): Task<AuthorizationResult> =
        client.authorize(
            AuthorizationRequest.builder()
                .setRequestedScopes(
                    listOf(Scope(CALENDAR_EVENTS_READONLY_SCOPE))
                )
                .build()
        )

    fun authorizeReadWriteOwned(): Task<AuthorizationResult> =
        client.authorize(
            AuthorizationRequest.builder()
                .setRequestedScopes(
                    listOf(
                        Scope(CALENDAR_EVENTS_READONLY_SCOPE),
                        Scope(CALENDAR_EVENTS_OWNED_SCOPE)
                    )
                )
                .build()
        )

    fun resultFromIntent(data: Intent?): AuthorizationResult =
        client.getAuthorizationResultFromIntent(data)

    companion object {
        const val CALENDAR_EVENTS_READONLY_SCOPE =
            "https://www.googleapis.com/auth/calendar.events.readonly"
        const val CALENDAR_EVENTS_OWNED_SCOPE =
            "https://www.googleapis.com/auth/calendar.events.owned"
    }
}
