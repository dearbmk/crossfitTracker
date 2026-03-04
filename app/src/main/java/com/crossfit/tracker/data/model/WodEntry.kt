package com.crossfit.tracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WodType(val displayName: String) {
    FOR_TIME("For Time"),
    AMRAP("AMRAP"),
    EMOM("EMOM"),
    TABATA("Tabata"),
    CUSTOM("Custom")
}

@Entity(tableName = "wod_entries")
data class WodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val wodType: String = WodType.FOR_TIME.name,
    val wodName: String = "",
    val description: String = "",
    val timeSeconds: Int? = null,
    val rounds: Int? = null,
    val reps: Int? = null,
    val notes: String = "",
    val completed: Boolean = true,
    val isRx: Boolean = true,
    val tags: String = ""
)
