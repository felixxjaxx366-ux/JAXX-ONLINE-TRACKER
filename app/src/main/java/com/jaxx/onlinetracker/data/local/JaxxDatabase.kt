package com.jaxx.onlinetracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jaxx.onlinetracker.data.model.ActivityEventEntity
import com.jaxx.onlinetracker.data.model.AppPreferencesEntity
import com.jaxx.onlinetracker.data.model.ContactEntity

@Database(
    entities = [
        ContactEntity::class,
        ActivityEventEntity::class,
        AppPreferencesEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class JaxxDatabase : RoomDatabase() {

    abstract fun contactDao(): ContactDao
    abstract fun activityEventDao(): ActivityEventDao
    abstract fun preferencesDao(): PreferencesDao

    companion object {
        private const val DATABASE_NAME = "jaxx_online_tracker.db"

        @Volatile
        private var INSTANCE: JaxxDatabase? = null

        fun getInstance(context: Context): JaxxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JaxxDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
