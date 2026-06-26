package com.example.data

import kotlinx.coroutines.flow.Flow

class ScanRepository(private val scanHistoryDao: ScanHistoryDao) {
    val allHistory: Flow<List<ScanHistory>> = scanHistoryDao.getAllHistory()
    val favorites: Flow<List<ScanHistory>> = scanHistoryDao.getFavorites()

    fun searchHistory(query: String): Flow<List<ScanHistory>> {
        return scanHistoryDao.searchHistory("%$query%")
    }

    suspend fun insert(scan: ScanHistory): Long {
        return scanHistoryDao.insert(scan)
    }

    suspend fun update(scan: ScanHistory) {
        scanHistoryDao.update(scan)
    }

    suspend fun delete(scan: ScanHistory) {
        scanHistoryDao.delete(scan)
    }

    suspend fun deleteById(id: Int) {
        scanHistoryDao.deleteById(id)
    }

    suspend fun clearAll() {
        scanHistoryDao.clearAll()
    }

    suspend fun deleteMultiple(ids: List<Int>) {
        scanHistoryDao.deleteMultiple(ids)
    }
}
