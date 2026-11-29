package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Question
import com.example.data.QuestionBank
import com.example.ui.theme.LocalSemanticColors

@Composable
fun TestScreen(
  studentName: String,
  classRollNo: String,
  questions: List<Question>,
  selectedAnswers: Map<Int, Int>,
  highlightUnanswered: Boolean,
  showIncompleteSubmitDialog: Boolean,
  scrollToQuestionIndex: Int?,
  onSelectAnswer: (questionNumber: Int, optionIndex: Int) -> Unit,
  onSubmitClicked: () -> Unit,
  onDismissIncompleteDialog: () -> Unit,
  onJumpToFirstUnanswered: () -> Unit,
  onConfirmSubmitAnyway: () -> Unit,
  onScrolledToQuestion: () -> Unit,
  onBackToRegistration: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showExitConfirm by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()
  val semantic = LocalSemanticColors.current

  BackHandler { showExitConfirm = true }

  LaunchedEffect(scrollToQuestionIndex) {
    if (scrollToQuestionIndex != null) {
      // Index + 1 because index 0 in LazyColumn is the instruction/unanswered banner if shown, or just offset safely
      listState.animateScrollToItem(scrollToQuestionIndex)
      onScrolledToQuestion()
    }
  }

  val attemptedCount = selectedAnswers.size
  val totalCount = questions.size
  val progress = if (totalCount > 0) attemptedCount.toFloat() / totalCount.toFloat() else 0f

  Column(
    modifier = modifier.fillMaxSize().navigationBarsPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Sticky Test Status & Progress Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 3.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 760.dp)
            .align(Alignment.CenterHorizontally)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "$studentName ($classRollNo)",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }

          Surface(
            color =
              if (attemptedCount == totalCount) semantic.correctContainer
              else MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = "हल किए: $attemptedCount / $totalCount",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color =
                if (attemptedCount == totalCount) semantic.correctText
                else MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
          color =
            if (attemptedCount == totalCount) semantic.correctText
            else MaterialTheme.colorScheme.tertiary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      }
    }

    // All 30 Questions List + Submit Button at Bottom
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxWidth().weight(1f).widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      itemsIndexed(items = questions, key = { _, q -> q.number }) { index, question ->
        val selectedOption = selectedAnswers[question.number]
        val isUnansweredHighlighted = highlightUnanswered && selectedOption == null

        QuestionCard(
          question = question,
          selectedOption = selectedOption,
          isUnansweredHighlighted = isUnansweredHighlighted,
          onOptionSelected = { optIndex -> onSelectAnswer(question.number, optIndex) },
          modifier = Modifier.testTag("question_card_${question.number}"),
        )
      }

      item(key = "submit_footer") {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text =
                if (attemptedCount == totalCount) "सभी 30 प्रश्नों के उत्तर चयनित हो चुके हैं।"
                else "आपने $totalCount में से $attemptedCount प्रश्नों के उत्तर दिए हैं।",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
              onClick = onSubmitClicked,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = semantic.correctText,
                  contentColor = Color.White,
                ),
              modifier =
                Modifier.fillMaxWidth().height(54.dp).testTag("submit_test_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Send,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "टेस्ट सबमिट करें (Submit Test)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }

  // Incomplete Answers Validation Dialog
  if (showIncompleteSubmitDialog) {
    val unansweredCount = totalCount - attemptedCount
    AlertDialog(
      onDismissRequest = onDismissIncompleteDialog,
      icon = {
        Icon(
          imageVector = Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = semantic.accentGold,
          modifier = Modifier.size(34.dp),
        )
      },
      title = {
        Text(
          text = "कुछ प्रश्न अनुत्तरित हैं",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text =
            "आपने 30 में से $attemptedCount प्रश्नों के उत्तर दिए हैं। अभी $unansweredCount प्रश्न शेष हैं।\n\nक्या आप शेष प्रश्नों को देखना चाहेंगे या अभी टेस्ट सबमिट करना चाहते हैं?",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = onJumpToFirstUnanswered,
          modifier = Modifier.testTag("jump_unanswered_button"),
        ) {
          Text("शेष प्रश्न देखें")
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = onConfirmSubmitAnyway,
          modifier = Modifier.testTag("confirm_submit_anyway_button"),
        ) {
          Text("अभी सबमिट करें")
        }
      },
    )
  }

  // Back Press Confirmation
  if (showExitConfirm) {
    AlertDialog(
      onDismissRequest = { showExitConfirm = false },
      title = {
        Text(
          text = "टेस्ट से बाहर जाएं?",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text = "यदि आप वापस जाते हैं, तो वर्तमान टेस्ट के चयनित उत्तर मिट जाएंगे।",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showExitConfirm = false
            onBackToRegistration()
          }
        ) {
          Text("हाँ, बाहर जाएं")
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitConfirm = false }) { Text("टेस्ट जारी रखें") }
      },
    )
  }
}

@Composable
private fun QuestionCard(
  question: Question,
  selectedOption: Int?,
  isUnansweredHighlighted: Boolean,
  onOptionSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val borderColor =
    when {
      isUnansweredHighlighted -> semantic.wrongText
      selectedOption != null -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(if (isUnansweredHighlighted || selectedOption != null) 1.5.dp else 1.dp, borderColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = "प्रश्न ${question.number}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        if (isUnansweredHighlighted) {
          Surface(
            color = semantic.wrongContainer,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = "अनुत्तरित",
              style = MaterialTheme.typography.labelSmall,
              color = semantic.wrongText,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
        } else if (selectedOption != null) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Answered",
            tint = semantic.correctText,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Text(
        text = question.text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold,
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.options.forEachIndexed { optIndex, optionText ->
          val isSelected = selectedOption == optIndex
          val prefix = QuestionBank.optionPrefixes.getOrElse(optIndex) { "${optIndex + 1}" }
          val rowBg by
            animateColorAsState(
              targetValue =
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              label = "option_bg",
            )
          val rowBorder =
            if (isSelected) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = rowBg,
            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, rowBorder),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOptionSelected(optIndex) }
                .testTag("q_${question.number}_opt_$optIndex"),
          ) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = isSelected,
                onClick = { onOptionSelected(optIndex) },
                colors =
                  RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.tertiary,
                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
              )
              Box(
                modifier =
                  Modifier.size(26.dp)
                    .clip(CircleShape)
                    .background(
                      if (isSelected) MaterialTheme.colorScheme.tertiary
                      else MaterialTheme.colorScheme.surface
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = prefix,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (isSelected) Color.White
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = optionText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f).padding(vertical = 6.dp),
              )
            }
          }
        }
      }
    }
  }
}
