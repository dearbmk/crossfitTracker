package com.crossfit.tracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

val DEFAULT_EXERCISES = listOf(
    "Back Squat", "Front Squat", "Overhead Squat",
    "Deadlift", "Clean", "Clean & Jerk",
    "Snatch", "Press", "Push Press", "Push Jerk",
    "Bench Press", "Thruster", "Pull-up Max",
    "Fran", "Grace", "Helen", "Isabel",
    "Cindy", "Murph", "Annie"
)

@Entity(tableName = "personal_records")
data class PersonalRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseName: String = "",
    val weight: Float = 0f,
    val reps: Int = 1,
    val timeSeconds: Int? = null,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)
