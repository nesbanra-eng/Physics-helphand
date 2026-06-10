package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgress(): Flow<UserProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: UserProgressEntity)

    // Quiz records
    @Query("SELECT * FROM quiz_records ORDER BY timestamp DESC")
    fun getAllQuizRecords(): Flow<List<QuizRecordEntity>>

    @Query("SELECT * FROM quiz_records WHERE chapterId = :chapterId ORDER BY score DESC LIMIT 1")
    fun getBestQuizRecord(chapterId: String): Flow<QuizRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizRecord(record: QuizRecordEntity)

    // Lab Observations
    @Query("SELECT * FROM lab_observations WHERE experimentId = :experimentId ORDER BY timestamp ASC")
    fun getLabObservations(experimentId: String): Flow<List<LabObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabObservation(observation: LabObservationEntity)

    @Query("DELETE FROM lab_observations WHERE experimentId = :experimentId")
    suspend fun clearLabObservations(experimentId: String)
}
