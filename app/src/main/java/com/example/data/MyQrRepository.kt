package com.example.data

import kotlinx.coroutines.flow.Flow

class MyQrRepository(private val myQrDao: MyQrDao) {
    val allMyQr: Flow<List<MyQr>> = myQrDao.getAllMyQr()
    val folders: Flow<List<String>> = myQrDao.getFolders()

    fun searchMyQr(query: String): Flow<List<MyQr>> {
        return myQrDao.searchMyQr("%$query%")
    }

    fun getByFolder(folder: String): Flow<List<MyQr>> {
        return myQrDao.getByFolder(folder)
    }

    suspend fun insert(myQr: MyQr): Long {
        return myQrDao.insert(myQr)
    }

    suspend fun update(myQr: MyQr) {
        myQrDao.update(myQr)
    }

    suspend fun delete(myQr: MyQr) {
        myQrDao.delete(myQr)
    }

    suspend fun deleteById(id: Int) {
        myQrDao.deleteById(id)
    }
}
