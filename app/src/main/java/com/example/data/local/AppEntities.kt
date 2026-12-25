package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "paper_bookmarks")
data class PaperBookmarkEntity(
    @PrimaryKey val sectionId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "critique_notes")
data class CritiqueNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val tag: String,
    val text: String,
    val authorLabel: String,
    val isReviewed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contact_requests")
data class ContactRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val affiliation: String,
    val interest: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)
