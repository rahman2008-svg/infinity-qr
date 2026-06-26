package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanHistoryDao {
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ScanHistory>>

    @Query("SELECT * FROM scan_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<ScanHistory>>

    @Query("SELECT * FROM scan_history WHERE content LIKE :query OR note LIKE :query ORDER BY timestamp DESC")
    fun searchHistory(query: String): Flow<List<ScanHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scan: ScanHistory): Long

    @Update
    suspend fun update(scan: ScanHistory)

    @Delete
    suspend fun delete(scan: ScanHistory)

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()

    @Query("DELETE FROM scan_history WHERE id IN (:ids)")
    suspend fun deleteMultiple(ids: List<Int>)
}
