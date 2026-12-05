package com.steeplesoft.giftbook.data.repository

import com.steeplesoft.giftbook.database.dao.OccasionDao
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.model.OccasionProgressRow
import com.steeplesoft.giftbook.model.OccasionRecipient

/** Implements [OccasionRepository] with the application's Room [OccasionDao]. */
class RoomOccasionRepository(
    private val occasionDao: OccasionDao,
) : OccasionRepository {
    /** {@inheritDoc} */
    override suspend fun getAll(): List<Occasion> = occasionDao.getAll()

    /** {@inheritDoc} */
    override suspend fun getOccasion(occasionId: Long): Occasion = occasionDao.getOccasion(occasionId)

    /** {@inheritDoc} */
    override suspend fun getFutureOccasions(limit: String?): List<Occasion> =
        if (limit == null) occasionDao.getFutureOccasions() else occasionDao.getFutureOccasions(limit)

    /** {@inheritDoc} */
    override suspend fun getProgress(occasionId: Long): List<OccasionProgressRow> =
        occasionDao.getProgress(occasionId)

    /** {@inheritDoc} */
    override suspend fun addRecipients(vararg recips: OccasionRecipient) = occasionDao.addRecipients(*recips)

    /** {@inheritDoc} */
    override suspend fun insertOccasionRecip(occasion: OccasionRecipient) =
        occasionDao.insertOccasionRecip(occasion)

    /** {@inheritDoc} */
    override suspend fun updateOccasionRecip(occasion: OccasionRecipient) =
        occasionDao.updateOccasionRecip(occasion)

    /** {@inheritDoc} */
    override suspend fun deleteOccasionRecip(occasion: OccasionRecipient) =
        occasionDao.deleteOccasionRecip(occasion)

    /** {@inheritDoc} */
    override suspend fun insert(occasion: Occasion): Long = occasionDao.insert(occasion)

    /** {@inheritDoc} */
    override suspend fun update(occasion: Occasion) = occasionDao.update(occasion)

    /** {@inheritDoc} */
    override suspend fun delete(occasion: Occasion) = occasionDao.delete(occasion)
}
