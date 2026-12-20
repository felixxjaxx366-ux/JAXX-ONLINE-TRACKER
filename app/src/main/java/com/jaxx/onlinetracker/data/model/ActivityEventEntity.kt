package com.jaxx.onlinetracker.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_events",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["id"],
            childColumns = ["contact_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["contact_id"]),
        Index(value = ["occurred_at"]),
        Index(value = ["source"])
    ]
)
data class ActivityEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "contact_id")
    val contactId: Long,

    @ColumnInfo(name = "status_recorded")
    val statusRecorded: ContactStatus,

    @ColumnInfo(name = "source")
    val source: EventSource,

    @ColumnInfo(name = "source_package")
    val sourcePackage: String? = null,

    @ColumnInfo(name = "note")
    val note: String = "",

    @ColumnInfo(name = "occurred_at")
    val occurredAt: Long = System.currentTimeMillis()
)
