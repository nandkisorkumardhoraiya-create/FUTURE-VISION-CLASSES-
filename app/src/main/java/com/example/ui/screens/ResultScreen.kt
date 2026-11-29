package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Question
import com.example.data.QuestionBank
import com.example.ui.ReviewFilter
import com.example.ui.TestResult
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.PoppinsFontFamily
import java.util.Locale

@Composable
fun ResultScreen(
  result: TestResult,
  questions: List<Question>,
  reviewFilter: ReviewFilter,
  onFilterChange: (ReviewFilter) -> Unit,
  onStartNewTest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onStartNewTest() }

  val semantic = LocalSemanticColors.current

  val filteredQuestions =
    when (reviewFilter) {
      ReviewFilter.ALL -> questions
      ReviewFilter.CORRECT ->
        questions.filter { result.selectedAnswers[it.number] == it.correctIndex }
      ReviewFilter.WRONG ->
        questions.filter { result.selectedAnswers[it.number] != it.correctIndex }
    }

  Box(
    modifier = modifier.fillMaxSize().navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Instant Result Summary Card
      item(key = "result_card") {
        ResultSummaryCard(result = result)
      }

      // Section Header + Filter Chips
      item(key = "review_header") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "विस्तृत उत्तर समीक्षा (Answer Review)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ReviewFilter.entries.forEach { filter ->
              val label =
                when (filter) {
                  ReviewFilter.ALL -> "सभी (${result.totalQuestions})"
                  ReviewFilter.CORRECT -> "सही (${result.correctAnswers})"
                  ReviewFilter.WRONG -> "गलत (${result.wrongAnswers})"
                }
              FilterChip(
                selected = reviewFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text(label) },
                modifier = Modifier.testTag("review_filter_${filter.name.lowercase()}"),
              )
            }
          }
        }
      }

      if (filteredQuestions.isEmpty()) {
        item(key = "empty_filter") {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text =
                if (reviewFilter == ReviewFilter.WRONG) "शानदार! आपका एक भी उत्तर गलत नहीं है।"
                else "इस श्रेणी में कोई प्रश्न नहीं है।",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(20.dp),
            )
          }
        }
      } else {
        items(items = filteredQuestions, key = { it.number }) { question ->
          val selectedIndex = result.selectedAnswers[question.number]
          ReviewQuestionCard(
            question = question,
            selectedIndex = selectedIndex,
          )
        }
      }

      item(key = "bottom_action") {
        Button(
          onClick = onStartNewTest,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .padding(top = 6.dp, bottom = 18.dp)
              .height(54.dp)
              .testTag("retake_new_test_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Replay,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "नया टेस्ट / मुख्य पृष्ठ पर लौटें",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun ResultSummaryCard(result: TestResult) {
  val semantic = LocalSemanticColors.current
  val statusBg = if (result.passed) semantic.correctContainer else semantic.wrongContainer
  val statusFg = if (result.passed) semantic.correctText else semantic.wrongText
  val statusLabel = if (result.passed) "उत्तीर्ण (PASS)" else "अनुत्तीर्ण (FAIL)"

  val animatedSweep by
    animateFloatAsState(
      targetValue = (result.percentage.coerceIn(0f, 100f) / 100f) * 360f,
      animationSpec = tween(durationMillis = 700),
      label = "score_ring",
    )

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, statusFg.copy(alpha = 0.45f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier.fillMaxWidth().testTag("instant_result_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Surface(
            color = statusBg,
            shape = RoundedCornerShape(50),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector =
                  if (result.passed) Icons.Rounded.EmojiEvents else Icons.Rounded.Cancel,
                contentDescription = statusLabel,
                tint = statusFg,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelLarge,
                color = statusFg,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = result.studentName,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "कक्षा / रोल नं.: ${result.classRollNo}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        // Animated Score Ring
        Box(
          modifier = Modifier.size(92.dp),
          contentAlignment = Alignment.Center,
        ) {
          val trackColor = MaterialTheme.colorScheme.surfaceVariant
          Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
              color = statusFg,
              startAngle = -90f,
              sweepAngle = animatedSweep,
              useCenter = false,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = String.format(Locale.ENGLISH, "%.1f%%", result.percentage),
              fontFamily = PoppinsFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
              color = statusFg,
            )
            Text(
              text = "${result.correctAnswers}/${result.totalQuestions}",
              fontFamily = PoppinsFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // 4 Metric Boxes: Total, Correct, Wrong, Percentage
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ResultStatTile(
          label = "कुल प्रश्न",
          value = "${result.totalQuestions}",
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          valueColor = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        ResultStatTile(
          label = "सही उत्तर",
          value = "${result.correctAnswers}",
          containerColor = semantic.correctContainer,
          valueColor = semantic.correctText,
          modifier = Modifier.weight(1f),
        )
        ResultStatTile(
          label = "गलत उत्तर",
          value = "${result.wrongAnswers}",
          containerColor = semantic.wrongContainer,
          valueColor = semantic.wrongText,
          modifier = Modifier.weight(1f),
        )
        ResultStatTile(
          label = "प्रतिशत",
          value = String.format(Locale.ENGLISH, "%.0f%%", result.percentage),
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          valueColor = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ResultStatTile(
  label: String,
  value: String,
  containerColor: Color,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = value,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = valueColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = valueColor.copy(alpha = 0.9f),
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun ReviewQuestionCard(
  question: Question,
  selectedIndex: Int?,
) {
  val semantic = LocalSemanticColors.current
  val isCorrect = selectedIndex == question.correctIndex
  val isUnattempted = selectedIndex == null
  val headerStatusColor = if (isCorrect) semantic.correctText else semantic.wrongText
  val headerStatusBg = if (isCorrect) semantic.correctContainer else semantic.wrongContainer

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, headerStatusColor.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "प्रश्न ${question.number}",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )

        Surface(
          color = headerStatusBg,
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
              contentDescription = null,
              tint = headerStatusColor,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text =
                when {
                  isCorrect -> "सही उत्तर"
                  isUnattempted -> "अनुत्तरित"
                  else -> "गलत उत्तर"
                },
              style = MaterialTheme.typography.labelSmall,
              color = headerStatusColor,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Text(
        text = question.text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold,
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        question.options.forEachIndexed { idx, optText ->
          val prefix = QuestionBank.optionPrefixes.getOrElse(idx) { "${idx + 1}" }
          val isOptionCorrect = idx == question.correctIndex
          val isOptionSelected = idx == selectedIndex

          val bg =
            when {
              isOptionCorrect -> semantic.correctContainer
              isOptionSelected && !isOptionCorrect -> semantic.wrongContainer
              else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
          val border =
            when {
              isOptionCorrect -> semantic.correctText
              isOptionSelected && !isOptionCorrect -> semantic.wrongText
              else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
          val textColor =
            when {
              isOptionCorrect -> semantic.correctText
              isOptionSelected && !isOptionCorrect -> semantic.wrongText
              else -> MaterialTheme.colorScheme.onSurface
            }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = bg,
            border = BorderStroke(if (isOptionCorrect || isOptionSelected) 1.3.dp else 0.8.dp, border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "($prefix) $optText",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                fontWeight =
                  if (isOptionCorrect || isOptionSelected) FontWeight.SemiBold
                  else FontWeight.Normal,
                modifier = Modifier.weight(1f),
              )

              if (isOptionCorrect) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (isOptionSelected) "आपका सही उत्तर" else "सही उत्तर",
                  style = MaterialTheme.typography.labelSmall,
                  color = semantic.correctText,
                  fontWeight = FontWeight.Bold,
                )
              } else if (isOptionSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "आपका चयन",
                  style = MaterialTheme.typography.labelSmall,
                  color = semantic.wrongText,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }
}
