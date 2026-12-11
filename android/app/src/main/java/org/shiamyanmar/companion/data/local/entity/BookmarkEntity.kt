package org.shiamyanmar.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val moduleType: String, // "QURAN" or "MAFATIH"
    val itemId: String,
    val title: String,
    val createdAtEpochMs: Long
)
