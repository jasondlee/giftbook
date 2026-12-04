package com.steeplesoft.giftbook.test

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.steeplesoft.giftbook.MainActivity
import com.steeplesoft.giftbook.database.AppDatabase
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runners.model.Statement

class GiftBookAndroidTestRule : TestWatcher() {
    val compose = createAndroidComposeRule<MainActivity>()
    private val database = TestDatabase()

    override fun apply(base: Statement, description: Description): Statement =
        super.apply(compose.apply(base, description), description)

    override fun starting(description: Description) {
        database.disableDemoData()
        database.clearAllTables()
    }

    override fun finished(description: Description) {
        try {
            database.close()
        } finally {
            database.clearDemoDataOverride()
        }
    }

    fun <T> databaseQuery(block: suspend AppDatabase.() -> T): T = database.query(block)
}
