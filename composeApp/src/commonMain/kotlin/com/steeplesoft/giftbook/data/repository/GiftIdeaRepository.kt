package com.steeplesoft.giftbook.data.repository

import com.steeplesoft.giftbook.model.GiftIdea

/** Provides the gift idea operations used by GiftBook features without exposing Room. */
interface GiftIdeaRepository {
    /** Returns every saved gift idea. */
    suspend fun getAll(): List<GiftIdea>

    /** Persists a new gift idea and returns its generated database identifier. */
    suspend fun insert(idea: GiftIdea): Long

    /** Persists edits to an existing gift idea. */
    suspend fun update(idea: GiftIdea)

    /** Removes a saved gift idea. */
    suspend fun delete(idea: GiftIdea)

    /** Returns gift ideas that have not been assigned to an occasion for the recipient. */
    suspend fun getCurrentForRecipient(recipientId: Long): List<GiftIdea>

    /** Returns gift ideas already assigned to an occasion for the recipient. */
    suspend fun getUsedForRecipient(recipientId: Long): List<GiftIdea>

    /** Returns the recipient's current ideas and ideas assigned to the requested occasion. */
    suspend fun getForRecipientAndOccasion(recipientId: Long, occasionId: Long): List<GiftIdea>
}
