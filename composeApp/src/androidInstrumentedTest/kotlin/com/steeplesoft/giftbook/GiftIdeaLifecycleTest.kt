package com.steeplesoft.giftbook

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.assertGiftIdeaFormValues
import com.steeplesoft.giftbook.test.confirmDelete
import com.steeplesoft.giftbook.test.createGiftIdeaForRecipient
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.enterGiftIdeaEstimatedCost
import com.steeplesoft.giftbook.test.enterGiftIdeaNotes
import com.steeplesoft.giftbook.test.enterGiftIdeaTitle
import com.steeplesoft.giftbook.test.tapAdd
import com.steeplesoft.giftbook.test.tapCancel
import com.steeplesoft.giftbook.test.tapCancelDelete
import com.steeplesoft.giftbook.test.tapDelete
import com.steeplesoft.giftbook.test.tapSave
import org.junit.Rule
import org.junit.Test

class GiftIdeaLifecycleTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun creatingGiftIdeaShowsItForRecipient() {
        val recipient = "Jordan Recipient"
        val title = "Cookbook"
        val notes = "Signed copy"

        openRecipient(recipient)
        giftBook.compose.createGiftIdeaForRecipient(title, notes, "25")

        giftBook.compose.onNodeWithText(title).assertIsDisplayed()
        giftBook.compose.onNodeWithText(notes).assertIsDisplayed()
    }

    @Test
    fun editingGiftIdeaUpdatesTitleNotesAndEstimatedCost() {
        val originalTitle = "Cookbook"
        val updatedTitle = "Baking book"
        val updatedNotes = "Hardcover edition"

        openRecipient("Jordan Recipient")
        giftBook.compose.createGiftIdeaForRecipient(originalTitle, "Original notes", "25")
        giftBook.compose.onNodeWithText(originalTitle).performClick()
        giftBook.compose.enterGiftIdeaTitle(updatedTitle)
        giftBook.compose.enterGiftIdeaNotes(updatedNotes)
        giftBook.compose.enterGiftIdeaEstimatedCost("40")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText(updatedTitle).assertIsDisplayed()
        giftBook.compose.onNodeWithText(updatedNotes).assertIsDisplayed()
        giftBook.compose.onNodeWithText(updatedTitle).performClick()
        giftBook.compose.assertGiftIdeaFormValues(updatedTitle, updatedNotes, "40")
    }

    @Test
    fun cancelingGiftIdeaEditLeavesOriginalValues() {
        val title = "Cookbook"
        val notes = "Signed copy"

        openRecipient("Jordan Recipient")
        giftBook.compose.createGiftIdeaForRecipient(title, notes, "25")
        giftBook.compose.onNodeWithText(title).performClick()
        giftBook.compose.enterGiftIdeaTitle("Changed title")
        giftBook.compose.enterGiftIdeaNotes("Changed notes")
        giftBook.compose.enterGiftIdeaEstimatedCost("40")
        giftBook.compose.tapCancel()

        giftBook.compose.onNodeWithText(title).assertIsDisplayed()
        giftBook.compose.onNodeWithText(notes).assertIsDisplayed()
        giftBook.compose.onNodeWithText(title).performClick()
        giftBook.compose.assertGiftIdeaFormValues(title, notes, "25")
    }

    @Test
    fun blankGiftIdeaTitleShowsValidation() {
        openRecipient("Jordan Recipient")

        giftBook.compose.tapAdd()
        giftBook.compose.enterGiftIdeaTitle("")
        giftBook.compose.enterGiftIdeaEstimatedCost("0")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText("This field should not be empty").assertIsDisplayed()
    }

    @Test
    fun cancelingGiftIdeaDeleteLeavesIdeaVisible() {
        val title = "Cookbook"

        openRecipient("Jordan Recipient")
        giftBook.compose.createGiftIdeaForRecipient(title, "Signed copy", "25")
        giftBook.compose.onNodeWithContentDescription("Delete gift idea", useUnmergedTree = true).performClick()
        giftBook.compose.tapCancelDelete()

        giftBook.compose.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun confirmingGiftIdeaDeleteRemovesIt() {
        val title = "Cookbook"

        openRecipient("Jordan Recipient")
        giftBook.compose.createGiftIdeaForRecipient(title, "Signed copy", "25")
        giftBook.compose.onNodeWithContentDescription("Delete gift idea", useUnmergedTree = true).performClick()
        giftBook.compose.confirmDelete()

        giftBook.compose.onNodeWithText(title).assertDoesNotExist()
    }

    private fun openRecipient(name: String) {
        giftBook.compose.createRecipient(name)
        giftBook.compose.onNodeWithText(name).performClick()
    }
}
