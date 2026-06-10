package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class PhysicsRepository(private val userDao: UserDao) {

    val userProgress: Flow<UserProgressEntity?> = userDao.getUserProgress()
    val allQuizzes: Flow<List<QuizRecordEntity>> = userDao.getAllQuizRecords()

    fun getBestQuizRecord(chapterId: String): Flow<QuizRecordEntity?> {
        return userDao.getBestQuizRecord(chapterId)
    }

    suspend fun recordQuizScore(chapterId: String, score: Int, totalQuestions: Int) {
        val record = QuizRecordEntity(
            chapterId = chapterId,
            score = score,
            totalQuestions = totalQuestions
        )
        userDao.insertQuizRecord(record)

        // Award XP: 10 XP per correct answer!
        val correctCount = score
        val xpEarned = correctCount * 15 // 15 XP per correct answer

        // Also if perfect score, give 50 XP bonus!
        val bonusXp = if (score == totalQuestions && totalQuestions > 0) 50 else 0
        awardXpAndCheckBadges(xpEarned + bonusXp, chapterId = chapterId)
    }

    fun getLabObservations(experimentId: String): Flow<List<LabObservationEntity>> {
        return userDao.getLabObservations(experimentId)
    }

    suspend fun recordLabObservation(
        experimentId: String,
        variableName: String,
        variableValue: Double,
        observedName: String,
        observedValue: Double,
        calculatedName: String,
        calculatedValue: Double
    ) {
        val obs = LabObservationEntity(
            experimentId = experimentId,
            variableName = variableName,
            variableValue = variableValue,
            observedName = observedName,
            observedValue = observedValue,
            calculatedName = calculatedName,
            calculatedValue = calculatedValue
        )
        userDao.insertLabObservation(obs)
        // Award XP for conducting an experiment!
        awardXpAndCheckBadges(20, activityKey = "${experimentId}_experiment")
    }

    suspend fun clearLabObservations(experimentId: String) {
        userDao.clearLabObservations(experimentId)
    }

    // High level XP/Badge awards
    suspend fun awardXpAndCheckBadges(
        xpAmount: Int,
        chapterId: String? = null,
        activityKey: String? = null
    ) {
        val currentProgress = userDao.getUserProgress().firstOrNull() ?: UserProgressEntity(
            id = 1,
            xp = 0,
            streak = 1,
            lastActiveDateString = getTodayDateString()
        )

        val updatedXp = currentProgress.xp + xpAmount

        // Process Streaks
        val today = getTodayDateString()
        var updatedStreak = currentProgress.streak
        if (currentProgress.lastActiveDateString.isEmpty()) {
            updatedStreak = 1
        } else if (currentProgress.lastActiveDateString != today) {
            val yesterday = getYesterdayDateString()
            if (currentProgress.lastActiveDateString == yesterday) {
                updatedStreak += 1
            } else {
                updatedStreak = 1 // Reset streak if missed a day
            }
        }

        // Process Chapter Completion
        val completedChaptersSet = if (currentProgress.completedChapters.isNotEmpty()) {
            currentProgress.completedChapters.split(",").toMutableSet()
        } else {
            mutableSetOf()
        }
        if (chapterId != null) {
            completedChaptersSet.add(chapterId)
        }

        // Process Levels Unlocked
        val unlockedLevelsSet = if (currentProgress.unlockedLevels.isNotEmpty()) {
            currentProgress.unlockedLevels.split(",").toMutableSet()
        } else {
            mutableSetOf()
        }
        if (activityKey != null) {
            unlockedLevelsSet.add(activityKey)
        }

        // Process Badges Unlocks
        val badgesSet = if (currentProgress.unlockedBadges.isNotEmpty()) {
            currentProgress.unlockedBadges.split(",").toMutableSet()
        } else {
            mutableSetOf()
        }

        // Badge Unlocks Rules:
        if (updatedXp >= 100 && !badgesSet.contains("Energy Spark")) {
            badgesSet.add("Energy Spark") // 100+ XP
        }
        if (updatedXp >= 500 && !badgesSet.contains("Physics Prodigy")) {
            badgesSet.add("Physics Prodigy") // 500+ XP
        }
        if (updatedXp >= 1000 && !badgesSet.contains("Quantum Explorer")) {
            badgesSet.add("Quantum Explorer") // 1000+ XP
        }
        if (updatedStreak >= 3 && !badgesSet.contains("Constant Force")) {
            badgesSet.add("Constant Force") // 3 Day Streak
        }
        if (chapterId != null) {
            if (chapterId.contains("Coulomb", ignoreCase = true) || chapterId.contains("Field", ignoreCase = true)) {
                if (!badgesSet.contains("Field Wizard")) badgesSet.add("Field Wizard")
            }
            if (chapterId.contains("Motion", ignoreCase = true) || chapterId.contains("Projectile", ignoreCase = true)) {
                if (!badgesSet.contains("Kinematics King")) badgesSet.add("Kinematics King")
            }
            if (chapterId.contains("Ray", ignoreCase = true) || chapterId.contains("Optics", ignoreCase = true)) {
                if (!badgesSet.contains("Optics Pioneer")) badgesSet.add("Optics Pioneer")
            }
        }

        val finalProgress = currentProgress.copy(
            xp = updatedXp,
            streak = updatedStreak,
            lastActiveDateString = today,
            completedChapters = completedChaptersSet.joinToString(","),
            unlockedLevels = unlockedLevelsSet.joinToString(","),
            unlockedBadges = badgesSet.joinToString(",")
        )

        userDao.insertOrUpdateProgress(finalProgress)
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getYesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }
}
