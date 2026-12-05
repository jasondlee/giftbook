package com.steeplesoft.giftbook.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first

/** Names the private DataStore file shared by the Android and iOS app targets. */
internal const val userPreferencesFileName = "giftbook.preferences_pb"

/** Stores small, typed user preferences that do not belong in the Room database. */
class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) {
    /** Returns the ID of the occasion most recently selected on Home, if one was saved. */
    suspend fun getSelectedOccasionId(): Long? = dataStore.data.first()[SELECTED_OCCASION_ID]

    /** Saves [occasionId] as the most recently selected Home occasion. */
    suspend fun setSelectedOccasionId(occasionId: Long) {
        dataStore.edit { preferences ->
            preferences[SELECTED_OCCASION_ID] = occasionId
        }
    }

    private companion object {
        val SELECTED_OCCASION_ID = longPreferencesKey("selected_home_occasion_id")
    }
}
