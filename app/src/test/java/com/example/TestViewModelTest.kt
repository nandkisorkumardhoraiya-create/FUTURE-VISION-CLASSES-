package com.example

import com.example.data.QuestionBank
import com.example.data.SubmissionDao
import com.example.data.SubmissionEntity
import com.example.data.SubmissionRepository
import com.example.ui.AppScreen
import com.example.ui.TestViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TestViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  private class FakeSubmissionDao : SubmissionDao {
    private val items = MutableStateFlow<List<SubmissionEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllSubmissions(): Flow<List<SubmissionEntity>> = items

    override suspend fun insertSubmission(submission: SubmissionEntity) {
      val withId = submission.copy(id = nextId++)
      items.value = listOf(withId) + items.value
    }

    override suspend fun clearAllSubmissions() {
      items.value = emptyList()
    }
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun questionBank_has30ValidQuestions() {
    val questions = QuestionBank.questions
    assertEquals(30, questions.size)
    questions.forEachIndexed { idx, q ->
      assertEquals(idx + 1, q.number)
      assertEquals(4, q.options.size)
      assertTrue(q.correctIndex in 0..3)
      assertTrue(q.text.isNotBlank())
    }
  }

  @Test
  fun registrationValidation_requiresNameAndRoll() = runTest {
    val vm = TestViewModel(SubmissionRepository(FakeSubmissionDao()))
    vm.startTest()
    assertEquals(AppScreen.Registration, vm.uiState.value.currentScreen)
    assertNotNull(vm.uiState.value.nameError)
    assertNotNull(vm.uiState.value.rollError)

    vm.onStudentNameChange("राहुल शर्मा")
    vm.onClassRollNoChange("Roll-12")
    vm.startTest()
    assertEquals(AppScreen.Test, vm.uiState.value.currentScreen)
    assertNull(vm.uiState.value.nameError)
    assertNull(vm.uiState.value.rollError)
  }

  @Test
  fun fullTestSubmission_calculatesScoreAndSavesSubmission() = runTest {
    val vm = TestViewModel(SubmissionRepository(FakeSubmissionDao()))
    vm.onStudentNameChange("प्रिया वर्मा")
    vm.onClassRollNoChange("12th-A")
    vm.startTest()

    // Answer first 26 correctly, last 4 wrongly
    QuestionBank.questions.forEachIndexed { index, q ->
      val chosen = if (index < 26) q.correctIndex else (q.correctIndex + 1) % 4
      vm.selectAnswer(q.number, chosen)
    }

    vm.onSubmitTestClicked()
    advanceUntilIdle()

    assertEquals(AppScreen.Result, vm.uiState.value.currentScreen)
    val result = vm.uiState.value.testResult!!
    assertEquals(26, result.correctAnswers)
    assertEquals(4, result.wrongAnswers)
    assertEquals(30, result.totalQuestions)
    assertTrue(result.passed)

    assertEquals(1, vm.uiState.value.allSubmissions.size)
    assertEquals(26, vm.uiState.value.adminStats.highestScore)
  }

  @Test
  fun adminLogin_validatesExactCredentialsAndClearRecords() = runTest {
    val vm = TestViewModel(SubmissionRepository(FakeSubmissionDao()))
    vm.openAdminLogin()
    vm.onAdminUsernameChange("admin")
    vm.onAdminPasswordChange("wrong")
    vm.submitAdminLogin()
    assertNotNull(vm.uiState.value.adminLoginError)
    assertEquals(AppScreen.Registration, vm.uiState.value.currentScreen)

    vm.onAdminPasswordChange("priti22")
    vm.submitAdminLogin()
    assertNull(vm.uiState.value.adminLoginError)
    assertEquals(AppScreen.AdminDashboard, vm.uiState.value.currentScreen)
    assertFalse(vm.uiState.value.showAdminLoginDialog)

    vm.logoutAdmin()
    assertEquals(AppScreen.Registration, vm.uiState.value.currentScreen)
  }
}
