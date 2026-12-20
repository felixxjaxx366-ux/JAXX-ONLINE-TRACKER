package com.jaxx.onlinetracker.data.local

import androidx.room.TypeConverter
import com.jaxx.onlinetracker.data.model.ContactStatus
import com.jaxx.onlinetracker.data.model.EventSource

class Converters {

    @TypeConverter
    fun fromContactStatus(status: ContactStatus): String = status.name

    @TypeConverter
    fun toContactStatus(value: String): ContactStatus =
        runCatching { ContactStatus.valueOf(value) }.getOrDefault(ContactStatus.UNKNOWN)

    @TypeConverter
    fun fromEventSource(source: EventSource): String = source.name

    @TypeConverter
    fun toEventSource(value: String): EventSource =
        runCatching { EventSource.valueOf(value) }.getOrDefault(EventSource.MANUAL_ENTRY)
}
