package com.steeplesoft.giftbook.data.repository

import com.steeplesoft.giftbook.database.dao.GiftIdeaDao
import com.steeplesoft.giftbook.model.GiftIdea

/** Adapts the Room gift idea DAO to the feature-facing repository contract. */
class RoomGiftIdeaRepository(
    private val giftIdeaDao: GiftIdeaDao
) : GiftIdeaRepository {
    /** {@inheritDoc} */
    override suspend fun getAll(): List<GiftIdea> = giftIdeaDao.getAll()

    /** {@inheritDoc} */
    override suspend fun insert(idea: GiftIdea): Long = giftIdeaDao.insert(idea)

    /** {@inheritDoc} */
    override suspend fun update(idea: GiftIdea) = giftIdeaDao.update(idea)

    /** {@inheritDoc} */
    override suspend fun delete(idea: GiftIdea) = giftIdeaDao.delete(idea)

    /** {@inheritDoc} */
    override suspend fun getCurrentForRecipient(recipientId: Long): List<GiftIdea> =
        giftIdeaDao.getCurrentGiftIdeasForRecip(recipientId)

    /** {@inheritDoc} */
    override suspend fun getUsedForRecipient(recipientId: Long): List<GiftIdea> =
        giftIdeaDao.getUsedGiftIdeasForRecip(recipientId)

    /** {@inheritDoc} */
    override suspend fun getForRecipientAndOccasion(recipientId: Long, occasionId: Long): List<GiftIdea> =
        giftIdeaDao.lookupIdeasByRecipAndOccasion(recipientId, occasionId)
}
