package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val streak: Int = 0,
    val lastActiveDateString: String = "",
    val completedChapters: String = "", // Comma-separated chapter keys
    val unlockedLevels: String = "", // Comma-separated chapter levels, e.g. "coulomb_level_2,motion_level_3"
    val unlockedBadges: String = "" // Comma-separated badges, e.g. "Coulomb Conqueror,Optics Master"
)

@Entity(tableName = "quiz_records")
data class QuizRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chapterId: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lab_observations")
data class LabObservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val experimentId: String,
    val variableName: String, // e.g. "Voltage"
    val variableValue: Double,
    val observedName: String, // e.g. "Current"
    val observedValue: Double,
    val calculatedName: String, // e.g. "Resistance"
    val calculatedValue: Double,
    val timestamp: Long = System.currentTimeMillis()
)
