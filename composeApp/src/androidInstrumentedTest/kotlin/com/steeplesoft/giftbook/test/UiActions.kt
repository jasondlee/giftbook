package com.steeplesoft.giftbook.test

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.core.app.ActivityScenario
import com.steeplesoft.giftbook.MainActivity

fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.recreateActivity() {
    activityRule.scenario.recreate()
}

fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.relaunchActivity(): ActivityScenario<MainActivity> {
    activityRule.scenario.close()
    return ActivityScenario.launch(MainActivity::class.java)
}

fun AndroidComposeTestRule<*, *>.tapAdd() {
    onNodeWithTag("add-action").performClick()
}

fun AndroidComposeTestRule<*, *>.tapEdit() {
    onNodeWithTag("edit-action").performClick()
}

fun AndroidComposeTestRule<*, *>.tapDelete() {
    onNodeWithTag("delete-action").performClick()
}

fun AndroidComposeTestRule<*, *>.tapSave() {
    onNodeWithTag("save-action").performClick()
}

fun AndroidComposeTestRule<*, *>.tapCancel() {
    onNodeWithTag("cancel-action").performClick()
}

fun AndroidComposeTestRule<*, *>.confirmDelete() {
    onNodeWithTag("confirm-delete-action").performClick()
}

fun AndroidComposeTestRule<*, *>.tapCancelDelete() {
    onNodeWithTag("cancel-delete-action").performClick()
}

fun AndroidComposeTestRule<*, *>.enterRecipientName(name: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("recipient-name-field")),
        useUnmergedTree = true,
    ).performTextReplacement(name)
}

fun AndroidComposeTestRule<*, *>.createRecipient(name: String) {
    onNodeWithContentDescription("Recipients").performClick()
    onNodeWithText("Recipients").assertIsDisplayed()
    tapAdd()
    enterRecipientName(name)
    tapSave()
    onNodeWithText("Recipients").assertIsDisplayed()
}

fun AndroidComposeTestRule<*, *>.enterOccasionName(name: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("occasion-name-field")),
        useUnmergedTree = true,
    ).performTextReplacement(name)
}

fun AndroidComposeTestRule<*, *>.selectEventType(eventType: String) {
    onAllNodes(
        hasClickAction() and hasAnyAncestor(hasTestTag("event-type-field")),
        useUnmergedTree = true,
    )[1].performClick()
    onNodeWithText(eventType).performClick()
}

fun AndroidComposeTestRule<*, *>.pickFirstDayOfCurrentMonth() {
    onNode(
        hasClickAction() and hasAnyAncestor(hasTestTag("occasion-date-field")),
        useUnmergedTree = true,
    ).performClick()
    onNodeWithText("1").performClick()
    onNodeWithText("OK").performClick()
}

fun AndroidComposeTestRule<*, *>.createOccasion(name: String, eventType: String) {
    onNodeWithContentDescription("Occasions").performClick()
    onNodeWithText("Gift Giving Occasions").assertIsDisplayed()
    tapAdd()
    enterOccasionName(name)
    selectEventType(eventType)
    tapSave()
    onNodeWithText("Gift Giving Occasions").assertIsDisplayed()
}

fun AndroidComposeTestRule<*, *>.enterGiftIdeaTitle(title: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("gift-idea-field")),
        useUnmergedTree = true,
    ).performTextReplacement(title)
}

fun AndroidComposeTestRule<*, *>.enterGiftIdeaNotes(notes: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("gift-notes-field")),
        useUnmergedTree = true,
    ).performTextReplacement(notes)
}

fun AndroidComposeTestRule<*, *>.enterGiftIdeaEstimatedCost(cost: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("target-cost-field")),
        useUnmergedTree = true,
    ).performTextReplacement(cost)
}

fun AndroidComposeTestRule<*, *>.selectOccasionRecipient(name: String) {
    onAllNodes(
        hasClickAction() and hasAnyAncestor(hasTestTag("association-recipient-field")),
        useUnmergedTree = true,
    )[1].performClick()
    onNodeWithText(name).performClick()
}

fun AndroidComposeTestRule<*, *>.enterTargetCount(count: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("target-count-field")),
        useUnmergedTree = true,
    ).performTextReplacement(count)
}

fun AndroidComposeTestRule<*, *>.enterTargetCost(cost: String) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("target-cost-field")),
        useUnmergedTree = true,
    ).performTextReplacement(cost)
}

fun AndroidComposeTestRule<*, *>.createOccasionRecipient(
    recipient: String,
    targetCount: String,
    targetCost: String,
) {
    tapAdd()
    selectOccasionRecipient(recipient)
    enterTargetCount(targetCount)
    enterTargetCost(targetCost)
    tapSave()
}

fun AndroidComposeTestRule<*, *>.enterActualCost(cost: String) {
    onNodeWithTag("gift-cost-dialog").assertIsDisplayed()
    onNodeWithTag("actual-cost-field", useUnmergedTree = true).performTextReplacement(cost)
}

fun AndroidComposeTestRule<*, *>.saveGiftCost() {
    onNodeWithTag("save-cost-action").performClick()
}

fun AndroidComposeTestRule<*, *>.cancelGiftCost() {
    onNodeWithTag("cancel-cost-action").performClick()
}

fun AndroidComposeTestRule<*, *>.tapDone() {
    onNodeWithTag("done-action").performClick()
}

fun AndroidComposeTestRule<*, *>.createGiftIdeaForRecipient(
    title: String,
    notes: String,
    estimatedCost: String,
) {
    tapAdd()
    enterGiftIdeaTitle(title)
    enterGiftIdeaNotes(notes)
    enterGiftIdeaEstimatedCost(estimatedCost)
    tapSave()
}

fun AndroidComposeTestRule<*, *>.assertGiftIdeaFormValues(
    title: String,
    notes: String,
    estimatedCost: String,
) {
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("gift-idea-field")),
        useUnmergedTree = true,
    ).assertTextEquals(title)
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("gift-notes-field")),
        useUnmergedTree = true,
    ).assertTextEquals(notes)
    onNode(
        hasSetTextAction() and hasAnyAncestor(hasTestTag("target-cost-field")),
        useUnmergedTree = true,
    ).assertTextEquals(estimatedCost)
}

fun AndroidComposeTestRule<*, *>.assertTextVisible(text: String) {
    onNodeWithText(text).assertIsDisplayed()
}
