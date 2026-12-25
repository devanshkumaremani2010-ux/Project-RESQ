package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaperBookmarkDao {
    @Query("SELECT sectionId FROM paper_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: PaperBookmarkEntity)

    @Query("DELETE FROM paper_bookmarks WHERE sectionId = :sectionId")
    suspend fun deleteBookmark(sectionId: String)
}

@Dao
interface CritiqueNoteDao {
    @Query("SELECT * FROM critique_notes ORDER BY createdAt DESC")
    fun observeAllNotes(): Flow<List<CritiqueNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CritiqueNoteEntity): Long

    @Query("UPDATE critique_notes SET isReviewed = :reviewed WHERE id = :id")
    suspend fun setReviewed(id: Long, reviewed: Boolean)

    @Query("DELETE FROM critique_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)
}

@Dao
interface ContactRequestDao {
    @Query("SELECT * FROM contact_requests ORDER BY createdAt DESC")
    fun observeAllRequests(): Flow<List<ContactRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: ContactRequestEntity): Long

    @Query("DELETE FROM contact_requests WHERE id = :id")
    suspend fun deleteRequest(id: Long)
}
