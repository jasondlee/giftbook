package com.steeplesoft.giftbook

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.enterRecipientName
import com.steeplesoft.giftbook.test.recreateActivity
import com.steeplesoft.giftbook.test.tapCancel
import com.steeplesoft.giftbook.test.tapCancelDelete
import com.steeplesoft.giftbook.test.tapDelete
import com.steeplesoft.giftbook.test.tapEdit
import com.steeplesoft.giftbook.test.tapAdd
import com.steeplesoft.giftbook.test.tapSave
import com.steeplesoft.giftbook.test.confirmDelete
import org.junit.Rule
import org.junit.Test

class RecipientLifecycleTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun creatingRecipientShowsItInList() {
        val name = "Alex Recipient"

        giftBook.compose.createRecipient(name)

        giftBook.compose.onNodeWithText(name).assertIsDisplayed()
    }

    @Test
    fun editingRecipientUpdatesDetail() {
        val originalName = "Alex Original"
        val updatedName = "Alex Updated"

        giftBook.compose.createRecipient(originalName)
        giftBook.compose.onNodeWithText(originalName).performClick()
        giftBook.compose.tapEdit()
        giftBook.compose.enterRecipientName(updatedName)
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText(updatedName).assertIsDisplayed()
        giftBook.compose.onNodeWithTag("edit-action").assertIsDisplayed()
    }

    @Test
    fun cancelingRecipientEditLeavesOriginalValue() {
        val originalName = "Alex Original"
        val changedName = "Alex Changed"

        giftBook.compose.createRecipient(originalName)
        giftBook.compose.onNodeWithText(originalName).performClick()
        giftBook.compose.tapEdit()
        giftBook.compose.enterRecipientName(changedName)
        giftBook.compose.tapCancel()

        giftBook.compose.onNodeWithText(originalName).assertIsDisplayed()
        giftBook.compose.onNodeWithText(changedName).assertIsNotDisplayed()
    }

    @Test
    fun blankRecipientNameShowsValidation() {
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.enterRecipientName("")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText("This field should not be empty").assertIsDisplayed()
    }

    @Test
    fun cancelingRecipientDeleteLeavesRecipientVisible() {
        val name = "Alex Recipient"

        giftBook.compose.createRecipient(name)
        giftBook.compose.onNodeWithText(name).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.tapCancelDelete()

        giftBook.compose.onNodeWithText(name).assertIsDisplayed()
    }

    @Test
    fun confirmingRecipientDeleteRemovesIt() {
        val name = "Alex Recipient"

        giftBook.compose.createRecipient(name)
        giftBook.compose.onNodeWithText(name).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.confirmDelete()

        giftBook.compose.onNodeWithText(name).assertDoesNotExist()
        giftBook.compose.onNodeWithText("No recipients").assertIsDisplayed()
    }

    @Test
    fun savedRecipientSurvivesActivityRecreation() {
        val name = "Alex Recipient"

        giftBook.compose.createRecipient(name)
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(name).assertIsDisplayed()
    }
}
