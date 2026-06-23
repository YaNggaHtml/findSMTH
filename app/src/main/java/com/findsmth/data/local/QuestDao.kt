package com.findsmth.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query("SELECT * FROM quest_progress ORDER BY questId")
    fun observeAll(): Flow<List<QuestProgressEntity>>

    @Query("SELECT * FROM quest_progress WHERE questId = :questId LIMIT 1")
    suspend fun getById(questId: String): QuestProgressEntity?

    @Query("SELECT * FROM quest_progress WHERE status = 'ACTIVE'")
    suspend fun getActive(): List<QuestProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: QuestProgressEntity)
}
