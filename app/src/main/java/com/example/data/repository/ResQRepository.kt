package com.example.data.repository

import com.example.data.local.ContactRequestDao
import com.example.data.local.ContactRequestEntity
import com.example.data.local.CritiqueNoteDao
import com.example.data.local.CritiqueNoteEntity
import com.example.data.local.PaperBookmarkDao
import com.example.data.local.PaperBookmarkEntity
import kotlinx.coroutines.flow.Flow

class ResQRepository(
    private val bookmarkDao: PaperBookmarkDao,
    private val critiqueNoteDao: CritiqueNoteDao,
    private val contactRequestDao: ContactRequestDao
) {
    val bookmarkedSectionIds: Flow<List<String>> = bookmarkDao.observeBookmarkedIds()
    val critiqueNotes: Flow<List<CritiqueNoteEntity>> = critiqueNoteDao.observeAllNotes()
    val contactRequests: Flow<List<ContactRequestEntity>> = contactRequestDao.observeAllRequests()

    suspend fun toggleBookmark(sectionId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            bookmarkDao.deleteBookmark(sectionId)
        } else {
            bookmarkDao.insertBookmark(PaperBookmarkEntity(sectionId = sectionId))
        }
    }

    suspend fun addCritiqueNote(
        questionId: String,
        tag: String,
        text: String,
        authorLabel: String
    ): Long {
        return critiqueNoteDao.insertNote(
            CritiqueNoteEntity(
                questionId = questionId,
                tag = tag,
                text = text.trim(),
                authorLabel = authorLabel.trim().ifBlank { "Local Reviewer" }
            )
        )
    }

    suspend fun setCritiqueNoteReviewed(id: Long, reviewed: Boolean) {
        critiqueNoteDao.setReviewed(id, reviewed)
    }

    suspend fun deleteCritiqueNote(id: Long) {
        critiqueNoteDao.deleteNote(id)
    }

    suspend fun addContactRequest(
        name: String,
        email: String,
        affiliation: String,
        interest: String,
        message: String
    ): Long {
        return contactRequestDao.insertRequest(
            ContactRequestEntity(
                name = name.trim(),
                email = email.trim(),
                affiliation = affiliation.trim(),
                interest = interest,
                message = message.trim()
            )
        )
    }

    suspend fun deleteContactRequest(id: Long) {
        contactRequestDao.deleteRequest(id)
    }
}
