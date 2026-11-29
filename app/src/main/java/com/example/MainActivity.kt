package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.SubmissionRepository
import com.example.ui.AppScreen
import com.example.ui.TestViewModel
import com.example.ui.components.AdminLoginDialog
import com.example.ui.components.CoachingHeader
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.TestScreen
import com.example.ui.theme.FutureVisionTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getInstance(applicationContext)
    val repository = SubmissionRepository(database.submissionDao())

    setContent {
      FutureVisionTheme {
        val viewModel: TestViewModel = viewModel(factory = TestViewModel.factory(repository))
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        Column(
          modifier =
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        ) {
          CoachingHeader(
            isAdminMode = uiState.currentScreen == AppScreen.AdminDashboard,
            onAdminClick = viewModel::openAdminLogin,
          )

          AnimatedContent(
            targetState = uiState.currentScreen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition",
            modifier = Modifier.fillMaxSize(),
          ) { screen ->
            when (screen) {
              AppScreen.Registration -> {
                RegistrationScreen(
                  studentName = uiState.studentName,
                  classRollNo = uiState.classRollNo,
                  nameError = uiState.nameError,
                  rollError = uiState.rollError,
                  onStudentNameChange = viewModel::onStudentNameChange,
                  onClassRollNoChange = viewModel::onClassRollNoChange,
                  onStartTest = viewModel::startTest,
                )
              }

              AppScreen.Test -> {
                TestScreen(
                  studentName = uiState.studentName,
                  classRollNo = uiState.classRollNo,
                  questions = uiState.questions,
                  selectedAnswers = uiState.selectedAnswers,
                  highlightUnanswered = uiState.highlightUnanswered,
                  showIncompleteSubmitDialog = uiState.showIncompleteSubmitDialog,
                  scrollToQuestionIndex = uiState.scrollToQuestionIndex,
                  onSelectAnswer = viewModel::selectAnswer,
                  onSubmitClicked = viewModel::onSubmitTestClicked,
                  onDismissIncompleteDialog = viewModel::dismissIncompleteDialog,
                  onJumpToFirstUnanswered = viewModel::jumpToFirstUnanswered,
                  onConfirmSubmitAnyway = viewModel::confirmSubmitAnyway,
                  onScrolledToQuestion = viewModel::onScrolledToQuestion,
                  onBackToRegistration = { viewModel.backToRegistration(clearInputs = false) },
                )
              }

              AppScreen.Result -> {
                val result = uiState.testResult
                if (result != null) {
                  ResultScreen(
                    result = result,
                    questions = uiState.questions,
                    reviewFilter = uiState.reviewFilter,
                    onFilterChange = viewModel::setReviewFilter,
                    onStartNewTest = { viewModel.backToRegistration(clearInputs = true) },
                  )
                }
              }

              AppScreen.AdminDashboard -> {
                AdminDashboardScreen(
                  stats = uiState.adminStats,
                  submissions = uiState.filteredSubmissions,
                  totalRecordCount = uiState.allSubmissions.size,
                  searchQuery = uiState.adminSearchQuery,
                  sortOption = uiState.adminSortOption,
                  showClearDialog = uiState.showClearRecordsDialog,
                  onSearchChange = viewModel::onAdminSearchChange,
                  onSortChange = viewModel::onAdminSortChange,
                  onRequestClearAll = viewModel::requestClearAllRecords,
                  onDismissClearAll = viewModel::dismissClearAllRecords,
                  onConfirmClearAll = viewModel::confirmClearAllRecords,
                  onLogout = viewModel::logoutAdmin,
                )
              }
            }
          }
        }

        if (uiState.showAdminLoginDialog) {
          AdminLoginDialog(
            username = uiState.adminUsername,
            password = uiState.adminPassword,
            errorMessage = uiState.adminLoginError,
            onUsernameChange = viewModel::onAdminUsernameChange,
            onPasswordChange = viewModel::onAdminPasswordChange,
            onDismiss = viewModel::dismissAdminLogin,
            onSubmit = viewModel::submitAdminLogin,
          )
        }
      }
    }
  }
}
