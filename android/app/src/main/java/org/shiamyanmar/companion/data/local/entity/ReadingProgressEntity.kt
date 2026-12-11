package org.shiamyanmar.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey
    val moduleKey: String, // "QURAN" or "MAFATIH"
    val referenceId: String,
    val referenceLabel: String,
    val updatedAtEpochMs: Long
)
