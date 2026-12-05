package com.steeplesoft.giftbook.data.repository

import com.steeplesoft.giftbook.model.OccasionRecipient
import com.steeplesoft.giftbook.model.Recipient

/** Provides recipient and recipient-occasion persistence operations to application features. */
interface RecipientRepository {
    /** Returns all recipients in the order used by recipient pickers. */
    suspend fun getAll(): List<Recipient>

    /** Loads one recipient by its database identifier. */
    suspend fun getRecipient(id: Long): Recipient

    /** Returns the recipient-occasion link for the supplied identifiers. */
    suspend fun getRecipientForOccasion(occasionId: Long, recipientId: Long): OccasionRecipient

    /** Returns all recipient-occasion links for an occasion. */
    suspend fun getRecipientsForOccasion(occasionId: Long): List<OccasionRecipient>

    /** Returns the recipients linked to an occasion. */
    suspend fun getRecipientListForOccasion(occasionId: Long): List<Recipient>

    /** Inserts recipients supplied by the recipient editor. */
    suspend fun insertAll(vararg recipients: Recipient)

    /** Updates a recipient supplied by the recipient editor. */
    suspend fun update(recipient: Recipient)

    /** Deletes the supplied recipient. */
    suspend fun delete(recipient: Recipient)
}
