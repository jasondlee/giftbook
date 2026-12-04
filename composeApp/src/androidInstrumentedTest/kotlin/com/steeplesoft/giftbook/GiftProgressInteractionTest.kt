package com.steeplesoft.giftbook

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.cancelGiftCost
import com.steeplesoft.giftbook.test.confirmDelete
import com.steeplesoft.giftbook.test.createGiftIdeaForRecipient
import com.steeplesoft.giftbook.test.createOccasion
import com.steeplesoft.giftbook.test.createOccasionRecipient
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.enterActualCost
import com.steeplesoft.giftbook.test.recreateActivity
import com.steeplesoft.giftbook.test.relaunchActivity
import com.steeplesoft.giftbook.test.saveGiftCost
import com.steeplesoft.giftbook.test.tapDelete
import com.steeplesoft.giftbook.test.tapDone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GiftProgressInteractionTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun markingGiftGivenStoresActualCost() {
        val idea = "Cookbook"

        openAssociationWithIdea(idea)
        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").performClick()
        giftBook.compose.enterActualCost("30")
        giftBook.compose.saveGiftCost()

        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").assertIsOn()
        giftBook.compose.onNodeWithText("$idea - $30").assertIsDisplayed()
        giftBook.compose.tapDone()
        giftBook.compose.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.5f, 0f..1f))).assertCountEquals(1)
        giftBook.compose.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.6f, 0f..1f))).assertCountEquals(1)
    }

    @Test
    fun cancelingGiftCostDialogLeavesIdeaNotGiven() {
        val idea = "Cookbook"

        openAssociationWithIdea(idea)
        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").performClick()
        giftBook.compose.cancelGiftCost()

        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").assertIsOff()
        giftBook.compose.onNodeWithText("$idea - (up to $25)").assertIsDisplayed()
    }

    @Test
    fun resettingGiftGivenClearsAssignmentAndActualCost() {
        val idea = "Cookbook"

        openAssociationWithIdea(idea)
        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").performClick()
        giftBook.compose.enterActualCost("30")
        giftBook.compose.saveGiftCost()
        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").performClick()

        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").assertIsOff()
        giftBook.compose.onNodeWithText("$idea - (up to $25)").assertIsDisplayed()
        giftBook.compose.tapDone()
        giftBook.compose.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo(0f, 0f..1f))).assertCountEquals(2)
        val relaunchedActivity = giftBook.compose.relaunchActivity()
        try {
            giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
            giftBook.compose.onNodeWithText("Jordan Recipient").performClick()
            giftBook.compose.onNodeWithText(idea).assertIsDisplayed()
        } finally {
            relaunchedActivity.close()
        }
    }

    @Test
    fun sameIdeaStateDoesNotLeakAcrossDifferentOccasions() {
        val recipient = "Jordan Recipient"
        val idea = "Cookbook"
        val firstOccasion = "Jordan Birthday"
        val secondOccasion = "Jordan Christmas"

        giftBook.compose.createRecipient(recipient)
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(idea, "Signed copy", "25")
        giftBook.compose.createOccasion(firstOccasion, "Birthday")
        giftBook.compose.onNodeWithText(firstOccasion).performClick()
        giftBook.compose.createOccasionRecipient(recipient, "2", "50")
        giftBook.compose.createOccasion(secondOccasion, "Christmas")
        giftBook.compose.onNodeWithText(secondOccasion).performClick()
        giftBook.compose.createOccasionRecipient(recipient, "2", "50")
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").performClick()
        giftBook.compose.enterActualCost("30")
        giftBook.compose.saveGiftCost()
        giftBook.compose.tapDone()
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()

        giftBook.compose.onNodeWithText(idea).assertDoesNotExist()
    }

    @Test
    fun deletingOccasionUnassignsIdeasAndRemovesAssociations() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"
        val idea = "Cookbook"

        openAssociationWithIdea(idea, occasion, recipient)
        giftBook.compose.onNodeWithContentDescription("Mark $idea as given").performClick()
        giftBook.compose.enterActualCost("30")
        giftBook.compose.saveGiftCost()
        giftBook.compose.tapDone()
        val occasionId = giftBook.databaseQuery { occasionDao().getAll().single().id }
        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(occasion).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.confirmDelete()
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(occasion).assertDoesNotExist()
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.onNodeWithText(idea).assertIsDisplayed()
        assertEquals(null, giftBook.databaseQuery { giftIdeaDao().getAll().single().occasionId })
        assertTrue(giftBook.databaseQuery { recipientDao().getRecipientsForOccasion(occasionId).isEmpty() })
    }

    private fun openAssociationWithIdea(
        idea: String,
        occasion: String = "Jordan Birthday",
        recipient: String = "Jordan Recipient",
    ) {
        giftBook.compose.createRecipient(recipient)
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(idea, "Signed copy", "25")
        giftBook.compose.createOccasion(occasion, "Birthday")
        giftBook.compose.onNodeWithText(occasion).performClick()
        giftBook.compose.createOccasionRecipient(recipient, "2", "50")
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
    }
}
