package com.jaxx.onlinetracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jaxx.onlinetracker.data.model.ContactEntity
import com.jaxx.onlinetracker.data.model.ContactStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Query("SELECT * FROM contacts ORDER BY display_name COLLATE NOCASE ASC")
    fun observeAllContacts(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE is_tracking_enabled = 1 ORDER BY display_name COLLATE NOCASE ASC")
    fun observeTrackedContacts(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE is_tracking_enabled = 1")
    suspend fun getTrackedContactsOnce(): List<ContactEntity>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    fun observeContactById(contactId: Long): Flow<ContactEntity?>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    suspend fun getContactById(contactId: Long): ContactEntity?

    @Query("SELECT COUNT(*) FROM contacts")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM contacts WHERE is_tracking_enabled = 1")
    fun observeTrackedCount(): Flow<Int>

    @Query("SELECT * FROM contacts WHERE display_name = :name AND phone_number = :phone LIMIT 1")
    suspend fun findDuplicate(name: String, phone: String): ContactEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(contact: ContactEntity): Long

    @Update
    suspend fun update(contact: ContactEntity)

    @Query("UPDATE contacts SET is_tracking_enabled = :enabled WHERE id = :contactId")
    suspend fun setTrackingEnabled(contactId: Long, enabled: Boolean)

    @Query("UPDATE contacts SET alerts_enabled = :enabled WHERE id = :contactId")
    suspend fun setAlertsEnabled(contactId: Long, enabled: Boolean)

    @Query(
        "UPDATE contacts SET current_status = :status, last_observed_at = :observedAt " +
            "WHERE id = :contactId"
    )
    suspend fun updateObservedState(contactId: Long, status: ContactStatus, observedAt: Long)

    @Delete
    suspend fun delete(contact: ContactEntity)

    @Query("DELETE FROM contacts")
    suspend fun deleteAll()
}
