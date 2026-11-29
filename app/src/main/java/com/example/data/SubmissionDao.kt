package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SubmissionDao {
  @Query("SELECT * FROM submissions ORDER BY submittedAtMillis DESC")
  fun observeAllSubmissions(): Flow<List<SubmissionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubmission(submission: SubmissionEntity)

  @Query("DELETE FROM submissions")
  suspend fun clearAllSubmissions()
}
