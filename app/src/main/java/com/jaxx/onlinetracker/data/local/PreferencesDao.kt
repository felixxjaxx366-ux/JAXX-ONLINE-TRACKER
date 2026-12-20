package com.jaxx.onlinetracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jaxx.onlinetracker.data.model.AppPreferencesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferencesDao {

    @Query("SELECT * FROM app_preferences WHERE id = :id LIMIT 1")
    fun observePreferences(id: Int = AppPreferencesEntity.SINGLETON_ID): Flow<AppPreferencesEntity?>

    @Query("SELECT * FROM app_preferences WHERE id = :id LIMIT 1")
    suspend fun getPreferencesOnce(id: Int = AppPreferencesEntity.SINGLETON_ID): AppPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(preferences: AppPreferencesEntity)

    @Query("DELETE FROM app_preferences")
    suspend fun deleteAll()
}
