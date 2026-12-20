package com.jaxx.onlinetracker.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_preferences")
data class AppPreferencesEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,

    @ColumnInfo(name = "local_notifications_enabled")
    val localNotificationsEnabled: Boolean = true,

    @ColumnInfo(name = "notification_listener_authorized")
    val notificationListenerAuthorized: Boolean = false,

    @ColumnInfo(name = "quiet_hours_enabled")
    val quietHoursEnabled: Boolean = false,

    @ColumnInfo(name = "quiet_start_hour")
    val quietStartHour: Int = 23,

    @ColumnInfo(name = "quiet_end_hour")
    val quietEndHour: Int = 7,

    @ColumnInfo(name = "authorized_packages_csv")
    val authorizedPackagesCsv: String = "com.whatsapp,com.whatsapp.w4b",

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1
    }

    fun authorizedPackagesSet(): Set<String> =
        authorizedPackagesCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
}
