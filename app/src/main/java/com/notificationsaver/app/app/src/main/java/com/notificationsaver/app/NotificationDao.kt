package com.notificationsaver.app

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Query("SELECT * FROM notifications ORDER BY postTime DESC")
    fun getAll(): Flow<List<NotificationEntity>>

    @Query("SELECT DISTINCT packageName, appName FROM notifications ORDER BY appName ASC")
    fun getAllApps(): Flow<List<AppInfo>>

    @Query("DELETE FROM notifications")
    suspend fun deleteAll()
}

data class AppInfo(
    val packageName: String,
    val appName: String
)
