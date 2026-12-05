package com.steeplesoft.giftbook.data.repository

import com.steeplesoft.giftbook.database.dao.RecipientDao
import com.steeplesoft.giftbook.model.OccasionRecipient
import com.steeplesoft.giftbook.model.Recipient

/** Implements recipient persistence by delegating storage operations to Room's recipient DAO. */
class RoomRecipientRepository(
    private val recipientDao: RecipientDao
) : RecipientRepository {
    override suspend fun getAll(): List<Recipient> = recipientDao.getAll()

    override suspend fun getRecipient(id: Long): Recipient = recipientDao.getRecipient(id)

    override suspend fun getRecipientForOccasion(
        occasionId: Long,
        recipientId: Long
    ): OccasionRecipient = recipientDao.getRecipientForOccasion(occasionId, recipientId)

    override suspend fun getRecipientsForOccasion(occasionId: Long): List<OccasionRecipient> =
        recipientDao.getRecipientsForOccasion(occasionId)

    override suspend fun getRecipientListForOccasion(occasionId: Long): List<Recipient> =
        recipientDao.getRecipientListForOccasion(occasionId)

    override suspend fun insertAll(vararg recipients: Recipient) = recipientDao.insertAll(*recipients)

    override suspend fun update(recipient: Recipient) = recipientDao.update(recipient)

    override suspend fun delete(recipient: Recipient) = recipientDao.delete(recipient)
}
