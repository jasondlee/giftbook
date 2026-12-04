package com.steeplesoft.giftbook.form

import com.steeplesoft.giftbook.model.OccasionRecipient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ValidationTest {
    @Test
    fun parsesNonNegativeInteger() {
        assertEquals(42, parseNonNegativeInt("42"))
        assertEquals(0, parseNonNegativeInt("0"))
    }

    @Test
    fun rejectsInvalidOrNegativeInteger() {
        assertNull(parseNonNegativeInt(""))
        assertNull(parseNonNegativeInt(" 12 "))
        assertNull(parseNonNegativeInt("-1"))
        assertNull(parseNonNegativeInt("12.50"))
    }

    /** Verifies that an association without targets presents blank target fields. */
    @Test
    fun newOccasionRecipientTargetsStartBlank() {
        val form = OccasionRecipForm(null)

        assertNull(form.count.state.value)
        assertNull(form.cost.state.value)
    }

    /** Verifies that persisted zero sentinels present as blank optional fields. */
    @Test
    fun zeroOccasionRecipientTargetsLoadAsBlank() {
        val form = OccasionRecipForm(
            OccasionRecipient(occasionId = 1, recipientId = 2, targetCount = 0, targetCost = 0),
        )

        assertNull(form.count.state.value)
        assertNull(form.cost.state.value)
    }

    /** Verifies that existing positive target values remain editable. */
    @Test
    fun positiveOccasionRecipientTargetsArePreserved() {
        val form = OccasionRecipForm(
            OccasionRecipient(occasionId = 1, recipientId = 2, targetCount = 3, targetCost = 75),
        )

        assertEquals(3, form.count.state.value)
        assertEquals(75, form.cost.state.value)
    }

    /** Verifies that blank target values do not prevent saving an association. */
    @Test
    fun blankOccasionRecipientTargetsAreValid() {
        val form = OccasionRecipForm(null)

        form.validate(markAsChanged = true)

        assertTrue(form.isValid)
    }

    /** Verifies that explicit zero target values do not prevent saving an association. */
    @Test
    fun zeroOccasionRecipientTargetsAreValid() {
        val form = OccasionRecipForm(null).apply {
            count.state.value = 0
            cost.state.value = 0
        }

        form.validate(markAsChanged = true)

        assertTrue(form.isValid)
    }

    /** Verifies that a pasted negative gift-count target cannot be saved. */
    @Test
    fun negativeOccasionRecipientCountIsInvalid() {
        val form = OccasionRecipForm(null).apply {
            count.state.value = -1
            cost.state.value = 0
        }

        form.validate(markAsChanged = true)

        assertFalse(form.isValid)
    }

    /** Verifies that a pasted negative whole-dollar target cannot be saved. */
    @Test
    fun negativeOccasionRecipientCostIsInvalid() {
        val form = OccasionRecipForm(null).apply {
            count.state.value = 0
            cost.state.value = -1
        }

        form.validate(markAsChanged = true)

        assertFalse(form.isValid)
    }
}
