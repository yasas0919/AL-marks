package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PaperEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface PaperDao {
    @Query("SELECT * FROM papers ORDER BY dateIso DESC, createdAtMillis DESC")
    fun observeAllPapers(): Flow<List<PaperEntry>>

    @Query("SELECT * FROM papers ORDER BY dateIso ASC, createdAtMillis ASC")
    suspend fun getAllPapersOnce(): List<PaperEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaper(entry: PaperEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<PaperEntry>)

    @Update
    suspend fun updatePaper(entry: PaperEntry)

    @Delete
    suspend fun deletePaper(entry: PaperEntry)

    @Query("DELETE FROM papers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM papers")
    suspend fun deleteAll()
}
