package com.steeplesoft.giftbook.data.preferences

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Verifies that user preference values survive a DataStore instance restart. */
class UserPreferencesRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    /** Reopens the same preferences file and reads the previously selected occasion ID. */
    @Test
    fun selectedOccasionIdSurvivesDataStoreRestart() = runBlocking {
        val file = temporaryFolder.root.resolve("giftbook.preferences_pb")
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val firstRepository = UserPreferencesRepository(createDataStore(file, firstScope))
            firstRepository.setSelectedOccasionId(42L)
        } finally {
            firstScope.cancel()
        }

        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val secondRepository = UserPreferencesRepository(createDataStore(file, secondScope))

            assertEquals(42L, secondRepository.getSelectedOccasionId())
        } finally {
            secondScope.cancel()
        }
    }

    /** Creates a DataStore that uses the supplied file and lifecycle scope for this test. */
    private fun createDataStore(
        file: java.io.File,
        scope: CoroutineScope,
    ): androidx.datastore.core.DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { file },
        scope = scope,
    )
}
