package com.jaxx.onlinetracker.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "contacts",
    indices = [
        Index(value = ["phone_number"]),
        Index(value = ["is_tracking_enabled"])
    ]
)
data class ContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "display_name")
    val displayName: String,

    @ColumnInfo(name = "phone_number")
    val phoneNumber: String = "",

    @ColumnInfo(name = "match_alias")
    val matchAlias: String = "",

    @ColumnInfo(name = "notes")
    val notes: String = "",

    @ColumnInfo(name = "is_tracking_enabled")
    val isTrackingEnabled: Boolean = true,

    @ColumnInfo(name = "alerts_enabled")
    val alertsEnabled: Boolean = true,

    @ColumnInfo(name = "current_status")
    val currentStatus: ContactStatus = ContactStatus.UNKNOWN,

    @ColumnInfo(name = "last_observed_at")
    val lastObservedAt: Long? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
