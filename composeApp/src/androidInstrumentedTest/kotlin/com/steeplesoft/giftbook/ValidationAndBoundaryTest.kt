package com.steeplesoft.giftbook

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.steeplesoft.giftbook.test.GiftBookAndroidTestRule
import com.steeplesoft.giftbook.test.createOccasion
import com.steeplesoft.giftbook.test.createOccasionRecipient
import com.steeplesoft.giftbook.test.createRecipient
import com.steeplesoft.giftbook.test.enterGiftIdeaEstimatedCost
import com.steeplesoft.giftbook.test.enterGiftIdeaTitle
import com.steeplesoft.giftbook.test.tapAdd
import com.steeplesoft.giftbook.test.tapSave
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ValidationAndBoundaryTest {
    @get:Rule
    val giftBook = GiftBookAndroidTestRule()

    @Test
    fun longTextRemainsEditable() {
        val name = "Recipient-" + "x".repeat(120)

        giftBook.compose.createRecipient(name)
        giftBook.compose.onNodeWithText(name).performClick()
        giftBook.compose.onNodeWithContentDescription("Edit").performClick()

        val updated = name + " updated"
        giftBook.compose.onNode(
            hasSetTextAction() and hasAnyAncestor(hasTestTag("recipient-name-field")),
            useUnmergedTree = true,
        ).performTextReplacement(updated)
        giftBook.compose.tapSave()
        giftBook.compose.onNodeWithText(updated).assertIsDisplayed()
    }

    @Test
    fun zeroAndDecimalCostsFollowFormRules() {
        giftBook.compose.createRecipient("Cost Recipient")
        giftBook.compose.onNodeWithText("Cost Recipient").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.enterGiftIdeaTitle("Zero Cost Idea")
        giftBook.compose.enterGiftIdeaEstimatedCost("0")
        giftBook.compose.tapSave()
        giftBook.compose.onNodeWithText("Zero Cost Idea").assertIsDisplayed()

        giftBook.compose.tapAdd()
        giftBook.compose.enterGiftIdeaTitle("Decimal Cost Idea")
        giftBook.compose.enterGiftIdeaEstimatedCost("12.50")
        giftBook.compose.tapSave()
        giftBook.compose.onNodeWithText("Enter a non-negative whole number").assertIsDisplayed()
    }

    @Test
    fun invalidCostShowsValidation() {
        giftBook.compose.createRecipient("Validation Recipient")
        giftBook.compose.onNodeWithText("Validation Recipient").performClick()
        giftBook.compose.tapAdd()
        giftBook.compose.enterGiftIdeaTitle("Invalid Cost Idea")
        giftBook.compose.enterGiftIdeaEstimatedCost("-1")
        giftBook.compose.tapSave()

        giftBook.compose.onNodeWithText("Enter a non-negative whole number").assertIsDisplayed()
    }

    @Test
    fun duplicateNamesRemainIndependent() {
        giftBook.compose.createRecipient("Duplicate Recipient")
        giftBook.compose.createRecipient("Duplicate Recipient")

        giftBook.compose.onAllNodesWithText("Duplicate Recipient").assertCountEquals(2)
    }

    @Test
    fun repeatedAssociationAttemptLeavesOneAssociation() {
        giftBook.compose.createRecipient("Association Recipient")
        giftBook.compose.createOccasion("Association Occasion", "Birthday")
        giftBook.compose.onNodeWithText("Association Occasion").performClick()
        giftBook.compose.createOccasionRecipient("Association Recipient", "1", "10")

        giftBook.compose.tapAdd()
        giftBook.compose.tapSave()

        val occasionId = giftBook.databaseQuery { occasionDao().getAll().single().id }
        assertEquals(
            1,
            giftBook.databaseQuery { recipientDao().getRecipientsForOccasion(occasionId).size },
        )
    }
}
