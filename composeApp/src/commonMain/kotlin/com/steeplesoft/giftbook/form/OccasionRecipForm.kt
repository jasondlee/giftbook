package com.steeplesoft.giftbook.form

import androidx.compose.runtime.mutableStateOf
import com.steeplesoft.camper.FieldState
import com.steeplesoft.camper.Form
import com.steeplesoft.camper.Validator
import com.steeplesoft.giftbook.model.OccasionRecipient

/**
 * Holds the optional whole-number targets for a recipient associated with an occasion.
 *
 * Persisted zero values are presented as blank fields because zero is the database sentinel for
 * an omitted target.
 */
class OccasionRecipForm(val occasionRecip: OccasionRecipient?) : Form() {

    override fun self(): Form = this

    override fun getFormFields() = listOf(count, cost)

    val count: FieldState<Int?> = FieldState(
        state = mutableStateOf(occasionRecip?.targetCount?.takeIf { it > 0 }),
        validators = mutableListOf(OptionalNonNegativeIntValidator()),
    )

    val cost: FieldState<Int?> = FieldState(
        state = mutableStateOf(occasionRecip?.targetCost?.takeIf { it > 0 }),
        validators = mutableListOf(OptionalNonNegativeIntValidator()),
    )
}

/** Allows an omitted integer target while rejecting negative values. */
class OptionalNonNegativeIntValidator : Validator<Int?>(
    validate = { it == null || it >= 0 },
    errorText = "Enter zero or a positive whole number",
)
