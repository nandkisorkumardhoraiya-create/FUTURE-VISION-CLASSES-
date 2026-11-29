package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.QuestionBank
import com.example.data.SubmissionEntity
import com.example.data.SubmissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TestViewModel(private val repository: SubmissionRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(TestUiState())
  val uiState: StateFlow<TestUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      repository.submissions.collect { submissions ->
        _uiState.update { state ->
          val stats = computeStats(submissions)
          val filtered = filterAndSort(submissions, state.adminSearchQuery, state.adminSortOption)
          state.copy(
            allSubmissions = submissions,
            filteredSubmissions = filtered,
            adminStats = stats,
          )
        }
      }
    }
  }

  fun onStudentNameChange(value: String) {
    _uiState.update { it.copy(studentName = value, nameError = null) }
  }

  fun onClassRollNoChange(value: String) {
    _uiState.update { it.copy(classRollNo = value, rollError = null) }
  }

  fun startTest() {
    val current = _uiState.value
    val trimmedName = current.studentName.trim()
    val trimmedRoll = current.classRollNo.trim()

    val nameErr = if (trimmedName.isEmpty()) "कृपया छात्र का नाम दर्ज करें" else null
    val rollErr = if (trimmedRoll.isEmpty()) "कृपया कक्षा / रोल नंबर दर्ज करें" else null

    if (nameErr != null || rollErr != null) {
      _uiState.update { it.copy(nameError = nameErr, rollError = rollErr) }
      return
    }

    _uiState.update {
      it.copy(
        studentName = trimmedName,
        classRollNo = trimmedRoll,
        nameError = null,
        rollError = null,
        selectedAnswers = emptyMap(),
        highlightUnanswered = false,
        showIncompleteSubmitDialog = false,
        scrollToQuestionIndex = null,
        testResult = null,
        reviewFilter = ReviewFilter.ALL,
        currentScreen = AppScreen.Test,
      )
    }
  }

  fun selectAnswer(questionNumber: Int, optionIndex: Int) {
    _uiState.update { state ->
      val updated = state.selectedAnswers.toMutableMap()
      updated[questionNumber] = optionIndex
      state.copy(selectedAnswers = updated)
    }
  }

  fun onSubmitTestClicked() {
    val state = _uiState.value
    val total = state.questions.size
    if (state.selectedAnswers.size < total) {
      _uiState.update {
        it.copy(highlightUnanswered = true, showIncompleteSubmitDialog = true)
      }
    } else {
      finalizeAndSubmitTest()
    }
  }

  fun dismissIncompleteDialog() {
    _uiState.update { it.copy(showIncompleteSubmitDialog = false) }
  }

  fun jumpToFirstUnanswered() {
    val state = _uiState.value
    val firstUnansweredIndex =
      state.questions.indexOfFirst { !state.selectedAnswers.containsKey(it.number) }
    _uiState.update {
      it.copy(
        showIncompleteSubmitDialog = false,
        highlightUnanswered = true,
        scrollToQuestionIndex = if (firstUnansweredIndex >= 0) firstUnansweredIndex else null,
      )
    }
  }

  fun onScrolledToQuestion() {
    _uiState.update { it.copy(scrollToQuestionIndex = null) }
  }

  fun confirmSubmitAnyway() {
    _uiState.update { it.copy(showIncompleteSubmitDialog = false) }
    finalizeAndSubmitTest()
  }

  private fun finalizeAndSubmitTest() {
    val state = _uiState.value
    val questions = state.questions
    val total = questions.size
    var correct = 0
    var unattempted = 0

    for (q in questions) {
      val selected = state.selectedAnswers[q.number]
      if (selected == null) {
        unattempted++
      } else if (selected == q.correctIndex) {
        correct++
      }
    }

    val wrong = total - correct
    val percentage = (correct * 100f) / total.toFloat()
    val passed = percentage >= PASS_PERCENTAGE
    val now = System.currentTimeMillis()

    val result =
      TestResult(
        studentName = state.studentName,
        classRollNo = state.classRollNo,
        totalQuestions = total,
        correctAnswers = correct,
        wrongAnswers = wrong,
        unattemptedCount = unattempted,
        percentage = percentage,
        passed = passed,
        selectedAnswers = state.selectedAnswers,
        submittedAtMillis = now,
      )

    _uiState.update {
      it.copy(
        testResult = result,
        reviewFilter = ReviewFilter.ALL,
        highlightUnanswered = false,
        currentScreen = AppScreen.Result,
      )
    }

    viewModelScope.launch {
      repository.saveSubmission(
        SubmissionEntity(
          studentName = state.studentName,
          classRollNo = state.classRollNo,
          score = correct,
          totalQuestions = total,
          correctCount = correct,
          wrongCount = wrong,
          percentage = percentage,
          passed = passed,
          submittedAtMillis = now,
        )
      )
    }
  }

  fun setReviewFilter(filter: ReviewFilter) {
    _uiState.update { it.copy(reviewFilter = filter) }
  }

  fun backToRegistration(clearInputs: Boolean = false) {
    _uiState.update {
      it.copy(
        currentScreen = AppScreen.Registration,
        studentName = if (clearInputs) "" else it.studentName,
        classRollNo = if (clearInputs) "" else it.classRollNo,
        nameError = null,
        rollError = null,
        selectedAnswers = emptyMap(),
        highlightUnanswered = false,
        showIncompleteSubmitDialog = false,
        testResult = null,
      )
    }
  }

  // --- Admin Modal & Dashboard ---

  fun openAdminLogin() {
    _uiState.update {
      it.copy(
        showAdminLoginDialog = true,
        adminUsername = "",
        adminPassword = "",
        adminLoginError = null,
      )
    }
  }

  fun dismissAdminLogin() {
    _uiState.update {
      it.copy(showAdminLoginDialog = false, adminLoginError = null, adminPassword = "")
    }
  }

  fun onAdminUsernameChange(value: String) {
    _uiState.update { it.copy(adminUsername = value, adminLoginError = null) }
  }

  fun onAdminPasswordChange(value: String) {
    _uiState.update { it.copy(adminPassword = value, adminLoginError = null) }
  }

  fun submitAdminLogin() {
    val state = _uiState.value
    if (state.adminUsername.trim() == ADMIN_USERNAME && state.adminPassword == ADMIN_PASSWORD) {
      val previous =
        if (state.currentScreen == AppScreen.AdminDashboard) state.screenBeforeAdmin
        else state.currentScreen
      _uiState.update {
        it.copy(
          showAdminLoginDialog = false,
          adminLoginError = null,
          adminPassword = "",
          screenBeforeAdmin = previous,
          currentScreen = AppScreen.AdminDashboard,
        )
      }
    } else {
      _uiState.update {
        it.copy(adminLoginError = "गलत यूज़रनेम या पासवर्ड! कृपया सही विवरण दर्ज करें।")
      }
    }
  }

  fun onAdminSearchChange(query: String) {
    _uiState.update { state ->
      state.copy(
        adminSearchQuery = query,
        filteredSubmissions = filterAndSort(state.allSubmissions, query, state.adminSortOption),
      )
    }
  }

  fun onAdminSortChange(option: AdminSortOption) {
    _uiState.update { state ->
      state.copy(
        adminSortOption = option,
        filteredSubmissions = filterAndSort(state.allSubmissions, state.adminSearchQuery, option),
      )
    }
  }

  fun requestClearAllRecords() {
    _uiState.update { it.copy(showClearRecordsDialog = true) }
  }

  fun dismissClearAllRecords() {
    _uiState.update { it.copy(showClearRecordsDialog = false) }
  }

  fun confirmClearAllRecords() {
    _uiState.update { it.copy(showClearRecordsDialog = false) }
    viewModelScope.launch { repository.clearAll() }
  }

  fun logoutAdmin() {
    _uiState.update {
      it.copy(
        currentScreen = it.screenBeforeAdmin,
        adminSearchQuery = "",
      )
    }
  }

  private fun computeStats(list: List<SubmissionEntity>): AdminDashboardStats {
    if (list.isEmpty()) return AdminDashboardStats()
    val avg = list.map { it.score }.average().toFloat()
    val max = list.maxOf { it.score }
    return AdminDashboardStats(
      totalStudents = list.size,
      averageScore = avg,
      highestScore = max,
    )
  }

  private fun filterAndSort(
    list: List<SubmissionEntity>,
    query: String,
    sort: AdminSortOption,
  ): List<SubmissionEntity> {
    val trimmed = query.trim().lowercase()
    val filtered =
      if (trimmed.isEmpty()) list
      else
        list.filter {
          it.studentName.lowercase().contains(trimmed) ||
            it.classRollNo.lowercase().contains(trimmed)
        }

    return when (sort) {
      AdminSortOption.NEWEST -> filtered.sortedByDescending { it.submittedAtMillis }
      AdminSortOption.HIGHEST_SCORE ->
        filtered.sortedWith(
          compareByDescending<SubmissionEntity> { it.score }.thenByDescending { it.submittedAtMillis }
        )
      AdminSortOption.LOWEST_SCORE ->
        filtered.sortedWith(
          compareBy<SubmissionEntity> { it.score }.thenByDescending { it.submittedAtMillis }
        )
      AdminSortOption.NAME_ASC -> filtered.sortedBy { it.studentName.lowercase() }
    }
  }

  companion object {
    const val PASS_PERCENTAGE = 40f
    const val ADMIN_USERNAME = "admin"
    const val ADMIN_PASSWORD = "priti22"

    fun factory(repository: SubmissionRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return TestViewModel(repository) as T
        }
      }
  }
}
