package com.steeplesoft.giftbook.ui.general

import kotlin.test.Test
import kotlin.test.assertEquals

/** Covers progress calculation and display text for recipient target rows. */
class OccasionProgressRowTest {
    /** Verifies that an unset zero target never causes division by zero. */
    @Test
    fun zeroTargetProducesNoProgress() {
        assertEquals(0f, progressFraction(actualNumber = 2, targetNumber = 0))
    }

    /** Verifies that invalid negative targets are treated as unset. */
    @Test
    fun negativeTargetProducesNoProgress() {
        assertEquals(0f, progressFraction(actualNumber = 2, targetNumber = -5))
    }

    /** Verifies that progress reflects the portion of a positive target completed. */
    @Test
    fun positiveTargetProducesFractionalProgress() {
        assertEquals(0.4f, progressFraction(actualNumber = 2, targetNumber = 5))
    }

    /** Verifies that exceeding a target does not overrun the progress indicator range. */
    @Test
    fun progressIsClampedAtComplete() {
        assertEquals(1f, progressFraction(actualNumber = 7, targetNumber = 5))
    }

    /** Verifies the count value shown beside a progress indicator. */
    @Test
    fun countProgressTextShowsActualAndTarget() {
        assertEquals("2 / 5", progressText(actualNumber = 2, targetNumber = 5))
    }

    /** Verifies the whole-dollar value shown beside a progress indicator. */
    @Test
    fun costProgressTextShowsDollarPrefix() {
        assertEquals("$40 / $100", progressText(actualNumber = 40, targetNumber = 100, prefix = "$"))
    }

    /** Verifies that an omitted whole-dollar target is represented by an em dash. */
    @Test
    fun unsetCostTargetShowsEmDash() {
        assertEquals("$40 / —", progressText(actualNumber = 40, targetNumber = 0, prefix = "$"))
    }
}
