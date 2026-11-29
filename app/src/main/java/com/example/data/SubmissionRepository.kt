package com.example.data

import kotlinx.coroutines.flow.Flow

class SubmissionRepository(private val submissionDao: SubmissionDao) {
  val submissions: Flow<List<SubmissionEntity>> = submissionDao.observeAllSubmissions()

  suspend fun saveSubmission(submission: SubmissionEntity) {
    submissionDao.insertSubmission(submission)
  }

  suspend fun clearAll() {
    submissionDao.clearAllSubmissions()
  }
}
