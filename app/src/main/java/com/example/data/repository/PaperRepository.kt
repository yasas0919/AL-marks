package com.example.data.repository

import com.example.data.local.PaperDao
import com.example.data.model.PaperEntry
import kotlinx.coroutines.flow.Flow

class PaperRepository(private val paperDao: PaperDao) {
    val allPapers: Flow<List<PaperEntry>> = paperDao.observeAllPapers()

    suspend fun getAllOnce(): List<PaperEntry> = paperDao.getAllPapersOnce()

    suspend fun insert(entry: PaperEntry): Long = paperDao.insertPaper(entry)

    suspend fun insertAll(entries: List<PaperEntry>) = paperDao.insertAll(entries)

    suspend fun update(entry: PaperEntry) = paperDao.updatePaper(entry)

    suspend fun delete(entry: PaperEntry) = paperDao.deletePaper(entry)

    suspend fun deleteById(id: Long) = paperDao.deleteById(id)

    suspend fun deleteAll() = paperDao.deleteAll()
}
