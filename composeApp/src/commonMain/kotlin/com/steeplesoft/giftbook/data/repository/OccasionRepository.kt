package com.steeplesoft.giftbook.data.repository

import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.model.OccasionProgressRow
import com.steeplesoft.giftbook.model.OccasionRecipient

/** Exposes occasion and occasion-recipient persistence to the application layer. */
interface OccasionRepository {
    /** Returns every saved occasion. */
    suspend fun getAll(): List<Occasion>

    /** Returns the saved occasion with [occasionId]. */
    suspend fun getOccasion(occasionId: Long): Occasion

    /** Returns occasions on or after [limit], ordered by event date. */
    suspend fun getFutureOccasions(limit: String? = null): List<Occasion>

    /** Returns aggregate gift progress for [occasionId]. */
    suspend fun getProgress(occasionId: Long): List<OccasionProgressRow>

    /** Adds all supplied occasion-recipient associations. */
    suspend fun addRecipients(vararg recips: OccasionRecipient)

    /** Adds one occasion-recipient association. */
    suspend fun insertOccasionRecip(occasion: OccasionRecipient)

    /** Updates one occasion-recipient association. */
    suspend fun updateOccasionRecip(occasion: OccasionRecipient)

    /** Removes one occasion-recipient association. */
    suspend fun deleteOccasionRecip(occasion: OccasionRecipient)

    /** Stores [occasion] and returns its generated identifier. */
    suspend fun insert(occasion: Occasion): Long

    /** Updates a previously stored [occasion]. */
    suspend fun update(occasion: Occasion)

    /** Deletes [occasion]. */
    suspend fun delete(occasion: Occasion)
}
