package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MyQrDao {
    @Query("SELECT * FROM my_qr ORDER BY timestamp DESC")
    fun getAllMyQr(): Flow<List<MyQr>>

    @Query("SELECT * FROM my_qr WHERE title LIKE :query OR content LIKE :query ORDER BY timestamp DESC")
    fun searchMyQr(query: String): Flow<List<MyQr>>

    @Query("SELECT DISTINCT folder FROM my_qr ORDER BY folder ASC")
    fun getFolders(): Flow<List<String>>

    @Query("SELECT * FROM my_qr WHERE folder = :folder ORDER BY timestamp DESC")
    fun getByFolder(folder: String): Flow<List<MyQr>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(myQr: MyQr): Long

    @Update
    suspend fun update(myQr: MyQr)

    @Delete
    suspend fun delete(myQr: MyQr)

    @Query("DELETE FROM my_qr WHERE id = :id")
    suspend fun deleteById(id: Int)
}
