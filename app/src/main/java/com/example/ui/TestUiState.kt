package com.example.ui

import com.example.data.Question
import com.example.data.QuestionBank
import com.example.data.SubmissionEntity

sealed interface AppScreen {
  data object Registration : AppScreen

  data object Test : AppScreen

  data object Result : AppScreen

  data object AdminDashboard : AppScreen
}

enum class ReviewFilter(val label: String) {
  ALL("सभी (30)"),
  CORRECT("सही"),
  WRONG("गलत"),
}

enum class AdminSortOption(val label: String) {
  NEWEST("नवीनतम"),
  HIGHEST_SCORE("उच्चतम अंक"),
  LOWEST_SCORE("न्यूनतम अंक"),
  NAME_ASC("नाम (A-Z)"),
}

data class TestResult(
  val studentName: String,
  val classRollNo: String,
  val totalQuestions: Int,
  val correctAnswers: Int,
  val wrongAnswers: Int,
  val unattemptedCount: Int,
  val percentage: Float,
  val passed: Boolean,
  val selectedAnswers: Map<Int, Int>,
  val submittedAtMillis: Long,
)

data class AdminDashboardStats(
  val totalStudents: Int = 0,
  val averageScore: Float = 0f,
  val highestScore: Int = 0,
)

data class TestUiState(
  val currentScreen: AppScreen = AppScreen.Registration,
  val screenBeforeAdmin: AppScreen = AppScreen.Registration,
  val studentName: String = "",
  val classRollNo: String = "",
  val nameError: String? = null,
  val rollError: String? = null,
  val questions: List<Question> = QuestionBank.questions,
  val selectedAnswers: Map<Int, Int> = emptyMap(),
  val highlightUnanswered: Boolean = false,
  val showIncompleteSubmitDialog: Boolean = false,
  val scrollToQuestionIndex: Int? = null,
  val testResult: TestResult? = null,
  val reviewFilter: ReviewFilter = ReviewFilter.ALL,
  val showAdminLoginDialog: Boolean = false,
  val adminUsername: String = "",
  val adminPassword: String = "",
  val adminLoginError: String? = null,
  val adminSearchQuery: String = "",
  val adminSortOption: AdminSortOption = AdminSortOption.NEWEST,
  val showClearRecordsDialog: Boolean = false,
  val allSubmissions: List<SubmissionEntity> = emptyList(),
  val filteredSubmissions: List<SubmissionEntity> = emptyList(),
  val adminStats: AdminDashboardStats = AdminDashboardStats(),
)
