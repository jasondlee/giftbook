package com.steeplesoft.giftbook

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.room.RoomDatabase
import com.steeplesoft.giftbook.database.AppDatabase
import com.steeplesoft.giftbook.database.dbFileName
import com.steeplesoft.giftbook.data.preferences.userPreferencesFileName
import org.koin.dsl.module

actual val platformModule = module {
    single<DataStore<Preferences>> {
        val context = AppContext.get()
        PreferenceDataStoreFactory.create(
            produceFile = { context.filesDir.resolve(userPreferencesFileName) },
        )
    }
    single<RoomDatabase.Builder<AppDatabase>> {
        val context = AppContext.get()
        Room.databaseBuilder<AppDatabase>(
            context, context.getDatabasePath(dbFileName).absolutePath
        )
    }
}
