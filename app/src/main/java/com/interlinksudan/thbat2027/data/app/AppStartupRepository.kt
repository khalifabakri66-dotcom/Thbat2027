package com.interlinksudan.thbat2027.data.app

import android.content.Context

class AppStartupRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)

    fun isLocationProcessed(): Boolean = preferences.getBoolean(KEY_LOCATION_PROCESSED, false)
    fun markLocationProcessed() { preferences.edit().putBoolean(KEY_LOCATION_PROCESSED, true).apply() }
    fun hasLocationPrompted(): Boolean = preferences.getBoolean(KEY_LOCATION_PROMPTED, false)
    fun markLocationPrompted() { preferences.edit().putBoolean(KEY_LOCATION_PROMPTED, true).apply() }
    fun hasNotificationPrompted(): Boolean = preferences.getBoolean(KEY_NOTIFICATION_PROMPTED, false)
    fun markNotificationPrompted() { preferences.edit().putBoolean(KEY_NOTIFICATION_PROMPTED, true).apply() }

    private companion object {
        const val KEY_LOCATION_PROCESSED = "first_run_location_processed"
        const val KEY_LOCATION_PROMPTED = "first_run_location_prompted"
        const val KEY_NOTIFICATION_PROMPTED = "first_run_notifications_prompted"
    }
}
