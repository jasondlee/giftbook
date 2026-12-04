package com.steeplesoft.giftbook

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.createGiftIdeaForRecipient
import com.steeplesoft.giftbook.test.createOccasion
import com.steeplesoft.giftbook.test.createOccasionRecipient
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.enterTargetCount
import com.steeplesoft.giftbook.test.enterTargetCost
import com.steeplesoft.giftbook.test.recreateActivity
import com.steeplesoft.giftbook.test.relaunchActivity
import com.steeplesoft.giftbook.test.tapCancelDelete
import com.steeplesoft.giftbook.test.tapDelete
import com.steeplesoft.giftbook.test.tapEdit
import com.steeplesoft.giftbook.test.tapSave
import com.steeplesoft.giftbook.test.confirmDelete
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OccasionRecipientInteractionTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun addingRecipientToOccasionShowsAssociation() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"

        openAssociation(occasion, recipient, "2", "50")

        giftBook.compose.onNodeWithText(occasion).assertIsDisplayed()
        giftBook.compose.onNodeWithText(recipient).assertIsDisplayed()
        giftBook.compose.onNodeWithText("Target Gift Count: 2").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Target Gift Cost: $50").assertIsDisplayed()
    }

    @Test
    fun editingOccasionRecipientUpdatesTargets() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"

        openAssociation(occasion, recipient, "2", "50")
        giftBook.compose.tapEdit()
        giftBook.compose.enterTargetCount("3")
        giftBook.compose.enterTargetCost("75")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText(occasion).assertIsDisplayed()
        giftBook.compose.onNodeWithText(recipient).assertIsDisplayed()
        giftBook.compose.onNodeWithText("Target Gift Count: 3").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Target Gift Cost: $75").assertIsDisplayed()
    }

    @Test
    fun cancelingAssociationDeletePreservesAssociation() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"

        openAssociation(occasion, recipient, "2", "50")
        giftBook.compose.tapDelete()
        giftBook.compose.tapCancelDelete()

        giftBook.compose.onNodeWithText(occasion).assertIsDisplayed()
        giftBook.compose.onNodeWithText(recipient).assertIsDisplayed()
        giftBook.compose.onNodeWithText("Target Gift Count: 2").assertIsDisplayed()
        giftBook.compose.onNodeWithText("Target Gift Cost: $50").assertIsDisplayed()
    }

    @Test
    fun confirmingAssociationDeletePreservesIndependentRecords() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"
        val idea = "Cookbook"

        giftBook.compose.createRecipient(recipient)
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(idea, "Signed copy", "25")
        giftBook.compose.createOccasion(occasion, "Birthday")
        giftBook.compose.onNodeWithText(occasion).performClick()
        giftBook.compose.createOccasionRecipient(recipient, "2", "50")
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.confirmDelete()

        giftBook.compose.onNodeWithText(recipient).assertDoesNotExist()
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.onNodeWithText(idea).assertIsDisplayed()
        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(occasion).assertIsDisplayed()
    }

    @Test
    fun associationPersistsAcrossRelaunch() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"

        openAssociation(occasion, recipient, "2", "50")
        val relaunchedActivity = giftBook.compose.relaunchActivity()
        try {
            giftBook.compose.onNodeWithContentDescription("Home").assertIsDisplayed()
            giftBook.compose.onNodeWithText(recipient).performClick()
            giftBook.compose.onNodeWithText(recipient).assertIsDisplayed()
            giftBook.compose.onNodeWithText("Target Gift Count: 2").assertIsDisplayed()
            giftBook.compose.onNodeWithText("Target Gift Cost: $50").assertIsDisplayed()
        } finally {
            relaunchedActivity.close()
        }
    }

    @Test
    fun deletingRecipientCascadesIdeasAndAssociations() {
        val occasion = "Jordan Birthday"
        val recipient = "Jordan Recipient"
        val idea = "Cookbook"

        giftBook.compose.createRecipient(recipient)
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.createGiftIdeaForRecipient(idea, "Signed copy", "25")
        giftBook.compose.createOccasion(occasion, "Birthday")
        giftBook.compose.onNodeWithText(occasion).performClick()
        giftBook.compose.createOccasionRecipient(recipient, "2", "50")
        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
        giftBook.compose.tapDelete()
        giftBook.compose.confirmDelete()
        giftBook.compose.recreateActivity()

        giftBook.compose.onNodeWithContentDescription("Recipients").performClick()
        giftBook.compose.onNodeWithText(recipient).assertDoesNotExist()
        giftBook.compose.onNodeWithContentDescription("Occasions").performClick()
        giftBook.compose.onNodeWithText(occasion).performClick()
        giftBook.compose.onNodeWithText(recipient).assertDoesNotExist()
        assertTrue(giftBook.databaseQuery { giftIdeaDao().getAll().isEmpty() })
        assertTrue(giftBook.databaseQuery { occasionDao().getAll().single().let { recipientDao().getRecipientsForOccasion(it.id).isEmpty() } })
    }

    private fun openAssociation(occasion: String, recipient: String, count: String, cost: String) {
        giftBook.compose.createRecipient(recipient)
        giftBook.compose.createOccasion(occasion, "Birthday")
        giftBook.compose.onNodeWithText(occasion).performClick()
        giftBook.compose.createOccasionRecipient(recipient, count, cost)
        giftBook.compose.onNodeWithContentDescription("Home").performClick()
        giftBook.compose.onNodeWithText(recipient).performClick()
    }
}
