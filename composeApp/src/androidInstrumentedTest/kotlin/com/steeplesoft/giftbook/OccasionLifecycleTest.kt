package com.steeplesoft.giftbook

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.createOccasion
import com.steeplesoft.giftbook.test.enterOccasionName
import com.steeplesoft.giftbook.test.recreateActivity
import com.steeplesoft.giftbook.test.selectEventType
import com.steeplesoft.giftbook.test.tapAdd
import com.steeplesoft.giftbook.test.tapCancel
import com.steeplesoft.giftbook.test.tapCancelDelete
import com.steeplesoft.giftbook.test.tapDelete
import com.steeplesoft.giftbook.test.tapEdit
import com.steeplesoft.giftbook.test.tapSave
import com.steeplesoft.giftbook.test.confirmDelete
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import org.junit.Rule
import org.junit.Test

class OccasionLifecycleTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun creatingOccasionShowsNameDateAndType() {
        val name = "Alex Birthday"
        val date = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

        giftBook.compose.createOccasion(name, "Birthday")

        giftBook.compose.onNodeWithText(name).assertIsDisplayed()
        giftBook.compose.onNodeWithText(date.toString()).assertIsDisplayed()
        giftBook.compose.onNodeWithContentDescription("Birthday").assertIsDisplayed()
    }

    @Test
    fun editingOccasionUpdatesAllFields() {
        val originalName = "Alex Birthday"
        val updatedName = "Alex Christmas"
        val originalDate = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date

        giftBook.compose.createOccasion(originalName, "Birthday")
        giftBook.compose.onNodeWithText(originalName).performClick()
        giftBook.compose.tapEdit()
        giftBook.compose.enterOccasionName(updatedName)
        giftBook.compose.selectEventType("Christmas")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText("Name: $updatedName").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Date: $originalDate").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Event Type: Christmas").assertIsDisplayed()
    }

    @Test
    fun cancelingOccasionEditLeavesOriginalValues() {
        val name = "Alex Birthday"
        val date = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

        giftBook.compose.createOccasion(name, "Birthday")
        giftBook.compose.onNodeWithText(name).performClick()
        giftBook.compose.tapEdit()
        giftBook.compose.enterOccasionName("Alex Changed")
        giftBook.compose.selectEventType("Christmas")
        giftBook.compose.tapCancel()

        giftBook.compose.onNodeWithText("Name: $name").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Date: $date").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Event Type: Birthday").assertIsDisplayed()
    }

    @Test
    fun blankOccasionNameShowsValidation() {
        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.enterOccasionName("")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText("This field should not be empty").assertIsDisplayed()
    }

    @Test
    fun cancelingOccasionDeleteLeavesOccasionVisible() {
        val name = "Alex Birthday"

        giftBook.compose.createOccasion(name, "Birthday")
        giftBook.compose.onNodeWithText(name).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.tapCancelDelete()

        giftBook.compose.onNodeWithText("Name: $name").assertIsDisplayed()
    }

    @Test
    fun confirmingOccasionDeleteRemovesIt() {
        val name = "Alex Birthday"

        giftBook.compose.createOccasion(name, "Birthday")
        giftBook.compose.onNodeWithText(name).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.confirmDelete()

        giftBook.compose.onNodeWithText(name).assertDoesNotExist()
        giftBook.compose.onNodeWithText("No occasions").assertIsDisplayed()
    }

    @Test
    fun savedOccasionSurvivesActivityRecreation() {
        val name = "Alex Birthday"

        giftBook.compose.createOccasion(name, "Birthday")
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(name).assertIsDisplayed()
    }
}
