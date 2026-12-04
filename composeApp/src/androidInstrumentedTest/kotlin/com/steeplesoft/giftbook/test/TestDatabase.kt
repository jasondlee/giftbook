package com.steeplesoft.giftbook.test

import android.content.Context.MODE_PRIVATE
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.platform.app.InstrumentationRegistry
import com.steeplesoft.giftbook.database.AppDatabase
import com.steeplesoft.giftbook.database.MIGRATION_1_2
import com.steeplesoft.giftbook.database.demoDataPreferencesName
import com.steeplesoft.giftbook.database.dbFileName
import com.steeplesoft.giftbook.database.disableDemoDataPreferenceKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class TestDatabase {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: AppDatabase

    fun disableDemoData() {
        context.getSharedPreferences(demoDataPreferencesName, MODE_PRIVATE)
            .edit()
            .putBoolean(disableDemoDataPreferenceKey, true)
            .commit()
    }

    fun clearAllTables() {
        database = Room.databaseBuilder<AppDatabase>(
            context,
            context.getDatabasePath(dbFileName).absolutePath,
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .addMigrations(MIGRATION_1_2)
            .build()

        runBlocking { database.clearAllTables() }
    }

    fun close() {
        if (::database.isInitialized) {
            database.close()
        }
    }

    fun <T> query(block: suspend AppDatabase.() -> T): T = runBlocking {
        database.block()
    }

    fun clearDemoDataOverride() {
        context.getSharedPreferences(demoDataPreferencesName, MODE_PRIVATE)
            .edit()
            .remove(disableDemoDataPreferenceKey)
            .commit()
    }
}
