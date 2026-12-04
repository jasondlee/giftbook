package com.steeplesoft.giftbook

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.createGiftIdeaForRecipient
import com.steeplesoft.giftbook.test.createOccasion
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.recreateActivity
import org.junit.Rule
import org.junit.Test

class PersistenceAndRecreationTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun creatingEachEntityPersistsAcrossActivityRecreation() {
        val recipient = "Jordan Recipient"
        val idea = "Cookbook"
        val notes = "Signed copy"
        val occasion = "Jordan Birthday"

        giftBook.compose.createRecipient(recipient)
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(idea, notes, "25")
        giftBook.compose.createOccasion(occasion, "Birthday")
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.onNodeWithText(idea).assertIsDisplayed()
        giftBook.compose.onNodeWithText(notes).assertIsDisplayed()

        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(occasion).assertIsDisplayed()
    }

    @Test
    fun relaunchingShowsMultipleIndependentRecords() {
        val firstRecipient = "Jordan Recipient"
        val firstIdea = "Cookbook"
        val secondRecipient = "Taylor Recipient"
        val secondIdea = "Headphones"
        val firstOccasion = "Jordan Birthday"
        val secondOccasion = "Taylor Christmas"

        giftBook.compose.createRecipient(firstRecipient)
        giftBook.compose.onNodeWithText(firstRecipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(firstIdea, "Signed copy", "25")
        giftBook.compose.createRecipient(secondRecipient)
        giftBook.compose.onNodeWithText(secondRecipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(secondIdea, "Noise cancelling", "120")
        giftBook.compose.createOccasion(firstOccasion, "Birthday")
        giftBook.compose.createOccasion(secondOccasion, "Christmas")
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(firstRecipient).assertIsDisplayed()
        giftBook.compose.onNodeWithText(secondRecipient).assertIsDisplayed()
        giftBook.compose.onNodeWithText(firstRecipient).performClick()
        giftBook.compose.onNodeWithText(firstIdea).assertIsDisplayed()
        giftBook.compose.onNodeWithText(secondIdea).assertDoesNotExist()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(secondRecipient).performClick()
        giftBook.compose.onNodeWithText(secondIdea).assertIsDisplayed()
        giftBook.compose.onNodeWithText(firstIdea).assertDoesNotExist()

        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(firstOccasion).assertIsDisplayed()
        giftBook.compose.onNodeWithText(secondOccasion).assertIsDisplayed()
    }

    @Test
    fun recreatingWhileViewingSavedDetailPreservesIt() {
        val recipient = "Viewing Recipient"

        giftBook.compose.createRecipient(recipient)
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.onNodeWithText(recipient).assertIsDisplayed()
        giftBook.compose.onNodeWithTag("edit-action").assertIsDisplayed()
    }
}
