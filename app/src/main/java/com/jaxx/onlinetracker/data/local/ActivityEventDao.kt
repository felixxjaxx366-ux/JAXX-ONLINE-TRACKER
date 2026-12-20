package com.jaxx.onlinetracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jaxx.onlinetracker.data.model.ActivityEventEntity
import com.jaxx.onlinetracker.data.model.ActivityEventWithContact
import com.jaxx.onlinetracker.data.model.DailyEventCount
import com.jaxx.onlinetracker.data.model.HourlyEventCount
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityEventDao {

    @Query(
        """
        SELECT e.*, c.display_name AS contact_name, c.phone_number AS contact_phone
        FROM activity_events e
        INNER JOIN contacts c ON c.id = e.contact_id
        ORDER BY e.occurred_at DESC
        """
    )
    fun observeAllWithContact(): Flow<List<ActivityEventWithContact>>

    @Query(
        """
        SELECT e.*, c.display_name AS contact_name, c.phone_number AS contact_phone
        FROM activity_events e
        INNER JOIN contacts c ON c.id = e.contact_id
        ORDER BY e.occurred_at DESC
        LIMIT :limit
        """
    )
    fun observeRecentWithContact(limit: Int): Flow<List<ActivityEventWithContact>>

    @Query(
        """
        SELECT e.*, c.display_name AS contact_name, c.phone_number AS contact_phone
        FROM activity_events e
        INNER JOIN contacts c ON c.id = e.contact_id
        WHERE e.contact_id = :contactId
        ORDER BY e.occurred_at DESC
        """
    )
    fun observeByContact(contactId: Long): Flow<List<ActivityEventWithContact>>

    @Query("SELECT COUNT(*) FROM activity_events")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM activity_events WHERE occurred_at >= :startMillis AND occurred_at < :endMillis")
    fun observeCountInRange(startMillis: Long, endMillis: Long): Flow<Int>

    @Query(
        """
        SELECT strftime('%Y-%m-%d', occurred_at / 1000, 'unixepoch', 'localtime') AS day_key,
               COUNT(*) AS event_count
        FROM activity_events
        WHERE occurred_at >= :sinceMillis
        GROUP BY day_key
        ORDER BY day_key ASC
        """
    )
    fun observeDailyCounts(sinceMillis: Long): Flow<List<DailyEventCount>>

    @Query(
        """
        SELECT CAST(strftime('%H', occurred_at / 1000, 'unixepoch', 'localtime') AS INTEGER) AS hour_of_day,
               COUNT(*) AS event_count
        FROM activity_events
        WHERE occurred_at >= :sinceMillis
        GROUP BY hour_of_day
        ORDER BY hour_of_day ASC
        """
    )
    fun observeHourlyCounts(sinceMillis: Long): Flow<List<HourlyEventCount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: ActivityEventEntity): Long

    @Query("DELETE FROM activity_events WHERE id = :eventId")
    suspend fun deleteById(eventId: Long)

    @Query("DELETE FROM activity_events")
    suspend fun deleteAll()
}
