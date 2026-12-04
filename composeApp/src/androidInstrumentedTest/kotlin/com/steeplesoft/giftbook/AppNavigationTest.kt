package com.steeplesoft.giftbook

import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.tapAdd
import com.steeplesoft.giftbook.test.tapCancel
import com.steeplesoft.giftbook.test.createOccasion
import com.steeplesoft.giftbook.test.createOccasionRecipient
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.tapDone
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun freshLaunchShowsEmptyRecipientAndOccasionLists() {
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText("No recipients").assertExists()

        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText("No occasions").assertExists()
    }

    @Test
    fun primaryScreensExposeStableActions() {
        giftBook.compose.onNodeWithContentDescription("Home").assertExists()
        giftBook.compose.onNodeWithContentDescription("Occasions").assertExists()
        giftBook.compose.onNodeWithContentDescription("Recipients").assertExists()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.onNodeWithTag("save-action").assertExists()
        giftBook.compose.onNodeWithTag("cancel-action").assertExists()
    }

    @Test
    fun bottomNavigationReachesPrimaryScreens() {
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithContentDescription("Home").assertExists()
        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText("Gift Giving Occasions").assertExists()
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText("Recipients").assertExists()
    }

    @Test
    fun contextualAddActionsOpenCorrectForms() {
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.onNodeWithText("Add New Recipient").assertExists()
        giftBook.compose.tapCancel()

        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.onNodeWithText("Add New Occasion").assertExists()
    }

    @Test
    fun cancelReturnsWithoutPersistence() {
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.onNodeWithText("Add New Recipient").assertExists()
        giftBook.compose.tapCancel()
        giftBook.compose.onNodeWithText("No recipients").assertExists()
    }

    @Test
    fun saveReturnsToExpectedParent() {
        giftBook.compose.createRecipient("Saved Recipient")

        giftBook.compose.onNodeWithText("Saved Recipient").assertExists()
    }

    @Test
    fun doneReturnsToHomeContext() {
        giftBook.compose.createRecipient("Home Recipient")
        giftBook.compose.createOccasion("Home Occasion", "Birthday")
        giftBook.compose.onNodeWithText("Home Occasion").performClick()
        giftBook.compose.createOccasionRecipient("Home Recipient", "1", "10")
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText("Home Recipient").performClick()
        giftBook.compose.tapDone()

        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText("Home Occasion").assertExists()
    }

    @Test
    fun backDoesNotDuplicateRecords() {
        giftBook.compose.createRecipient("Back Recipient")
        giftBook.compose.onNodeWithContentDescription("Back").performClick()
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()

        giftBook.compose.onNodeWithText("Back Recipient").assertExists()
        giftBook.compose.onAllNodesWithText("Back Recipient").assertCountEquals(1)
    }
}
