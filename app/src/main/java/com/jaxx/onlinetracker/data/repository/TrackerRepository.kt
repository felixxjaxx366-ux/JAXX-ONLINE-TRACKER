package com.jaxx.onlinetracker.data.repository

import androidx.room.withTransaction
import com.jaxx.onlinetracker.data.local.JaxxDatabase
import com.jaxx.onlinetracker.data.model.ActivityEventEntity
import com.jaxx.onlinetracker.data.model.ActivityEventWithContact
import com.jaxx.onlinetracker.data.model.AppPreferencesEntity
import com.jaxx.onlinetracker.data.model.ContactEntity
import com.jaxx.onlinetracker.data.model.ContactStatus
import com.jaxx.onlinetracker.data.model.DailyEventCount
import com.jaxx.onlinetracker.data.model.EventSource
import com.jaxx.onlinetracker.data.model.HourlyEventCount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrackerRepository(private val database: JaxxDatabase) {

    private val contactDao = database.contactDao()
    private val eventDao = database.activityEventDao()
    private val preferencesDao = database.preferencesDao()

    val contacts: Flow<List<ContactEntity>> = contactDao.observeAllContacts()
    val trackedContacts: Flow<List<ContactEntity>> = contactDao.observeTrackedContacts()
    val totalContactsCount: Flow<Int> = contactDao.observeTotalCount()
    val trackedContactsCount: Flow<Int> = contactDao.observeTrackedCount()

    val allEvents: Flow<List<ActivityEventWithContact>> = eventDao.observeAllWithContact()
    val totalEventsCount: Flow<Int> = eventDao.observeTotalCount()

    val preferences: Flow<AppPreferencesEntity> =
        preferencesDao.observePreferences().map { it ?: AppPreferencesEntity() }

    fun observeRecentEvents(limit: Int = 5): Flow<List<ActivityEventWithContact>> =
        eventDao.observeRecentWithContact(limit)

    fun observeContactById(contactId: Long): Flow<ContactEntity?> =
        contactDao.observeContactById(contactId)

    fun observeEventsForContact(contactId: Long): Flow<List<ActivityEventWithContact>> =
        eventDao.observeByContact(contactId)

    fun observeDailyCounts(sinceMillis: Long): Flow<List<DailyEventCount>> =
        eventDao.observeDailyCounts(sinceMillis)

    fun observeHourlyCounts(sinceMillis: Long): Flow<List<HourlyEventCount>> =
        eventDao.observeHourlyCounts(sinceMillis)

    fun observeEventCountInRange(startMillis: Long, endMillis: Long): Flow<Int> =
        eventDao.observeCountInRange(startMillis, endMillis)

    suspend fun getPreferencesOnce(): AppPreferencesEntity =
        preferencesDao.getPreferencesOnce() ?: AppPreferencesEntity()

    suspend fun getTrackedContactsOnce(): List<ContactEntity> =
        contactDao.getTrackedContactsOnce()

    suspend fun addContact(
        displayName: String,
        phoneNumber: String = "",
        matchAlias: String = "",
        notes: String = ""
    ): Long {
        val cleanName = displayName.trim()
        require(cleanName.isNotEmpty()) { "O nome do contacto não pode estar vazio." }
        val cleanPhone = phoneNumber.trim()
        val existing = contactDao.findDuplicate(cleanName, cleanPhone)
        if (existing != null) return existing.id

        return contactDao.insert(
            ContactEntity(
                displayName = cleanName,
                phoneNumber = cleanPhone,
                matchAlias = matchAlias.trim(),
                notes = notes.trim(),
                currentStatus = ContactStatus.UNKNOWN
            )
        )
    }

    suspend fun importContacts(entries: List<Pair<String, String>>): Int {
        var imported = 0
        database.withTransaction {
            for ((name, phone) in entries) {
                val cleanName = name.trim()
                val cleanPhone = phone.trim()
                if (cleanName.isEmpty()) continue
                if (contactDao.findDuplicate(cleanName, cleanPhone) == null) {
                    contactDao.insert(
                        ContactEntity(
                            displayName = cleanName,
                            phoneNumber = cleanPhone,
                            currentStatus = ContactStatus.UNKNOWN
                        )
                    )
                    imported++
                }
            }
        }
        return imported
    }

    suspend fun updateContact(contact: ContactEntity) = contactDao.update(contact)

    suspend fun setContactTracking(contactId: Long, enabled: Boolean) =
        contactDao.setTrackingEnabled(contactId, enabled)

    suspend fun setContactAlerts(contactId: Long, enabled: Boolean) =
        contactDao.setAlertsEnabled(contactId, enabled)

    suspend fun deleteContact(contact: ContactEntity) = contactDao.delete(contact)

    /**
     * Regista um evento legitimamente observado e atualiza o estado do contacto numa transação Room.
     */
    suspend fun recordObservedEvent(
        contactId: Long,
        status: ContactStatus,
        source: EventSource,
        sourcePackage: String? = null,
        note: String = "",
        occurredAt: Long = System.currentTimeMillis()
    ): Long = database.withTransaction {
        val eventId = eventDao.insert(
            ActivityEventEntity(
                contactId = contactId,
                statusRecorded = status,
                source = source,
                sourcePackage = sourcePackage,
                note = note.trim(),
                occurredAt = occurredAt
            )
        )
        contactDao.updateObservedState(
            contactId = contactId,
            status = status,
            observedAt = occurredAt
        )
        eventId
    }

    suspend fun deleteEvent(eventId: Long) = eventDao.deleteById(eventId)

    suspend fun savePreferences(updated: AppPreferencesEntity) {
        preferencesDao.upsert(updated.copy(id = AppPreferencesEntity.SINGLETON_ID, updatedAt = System.currentTimeMillis()))
    }

    suspend fun ensureDefaultPreferences() {
        if (preferencesDao.getPreferencesOnce() == null) {
            preferencesDao.upsert(AppPreferencesEntity())
        }
    }

    /**
     * Apaga todos os dados locais da aplicação (contactos, eventos, histórico e preferências).
     */
    suspend fun wipeAllLocalData() {
        database.withTransaction {
            eventDao.deleteAll()
            contactDao.deleteAll()
            preferencesDao.deleteAll()
            preferencesDao.upsert(AppPreferencesEntity())
        }
    }
}
