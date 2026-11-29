package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SubmissionEntity
import com.example.ui.AdminDashboardStats
import com.example.ui.AdminSortOption
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.PoppinsFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
  stats: AdminDashboardStats,
  submissions: List<SubmissionEntity>,
  totalRecordCount: Int,
  searchQuery: String,
  sortOption: AdminSortOption,
  showClearDialog: Boolean,
  onSearchChange: (String) -> Unit,
  onSortChange: (AdminSortOption) -> Unit,
  onRequestClearAll: () -> Unit,
  onDismissClearAll: () -> Unit,
  onConfirmClearAll: () -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onLogout() }

  val semantic = LocalSemanticColors.current
  val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH) }

  Box(
    modifier = modifier.fillMaxSize().navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Admin Bar
      item(key = "admin_top_bar") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "एडमिन डैशबोर्ड (Admin Panel)",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "सभी छात्रों के टेस्ट रिकॉर्ड एवं स्कोर विश्लेषण",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("admin_logout_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Logout / Back to Test", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      // Summary KPI Cards
      item(key = "kpi_row") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminKpiCard(
            icon = Icons.Rounded.Groups,
            label = "कुल छात्रों की संख्या",
            value = "${stats.totalStudents}",
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
          AdminKpiCard(
            icon = Icons.Rounded.Analytics,
            label = "औसत अंक (Avg)",
            value =
              if (stats.totalStudents == 0) "0/30"
              else String.format(Locale.ENGLISH, "%.1f/30", stats.averageScore),
            accentColor = semantic.accentGold,
            modifier = Modifier.weight(1f),
          )
          AdminKpiCard(
            icon = Icons.Rounded.EmojiEvents,
            label = "उच्चतम अंक (Best)",
            value = "${stats.highestScore}/30",
            accentColor = semantic.correctText,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Search & Sort Controls + Clear All Button
      item(key = "controls") {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = onSearchChange,
              placeholder = { Text("छात्र का नाम या रोल नंबर खोजें...") },
              singleLine = true,
              leadingIcon = {
                Icon(imageVector = Icons.Outlined.Search, contentDescription = "Search")
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onSearchChange("") }) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                  }
                }
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().testTag("admin_search_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AdminSortOption.entries.forEach { option ->
                FilterChip(
                  selected = sortOption == option,
                  onClick = { onSortChange(option) },
                  label = { Text(option.label) },
                  modifier = Modifier.testTag("sort_${option.name.lowercase()}"),
                )
              }
            }

            if (totalRecordCount > 0) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
              ) {
                OutlinedButton(
                  onClick = onRequestClearAll,
                  shape = RoundedCornerShape(10.dp),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      contentColor = MaterialTheme.colorScheme.error
                    ),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                  modifier = Modifier.testTag("clear_records_button"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Clear All Records", fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }
      }

      // Submissions Table Header + Rows
      if (submissions.isEmpty()) {
        item(key = "empty_submissions") {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Inbox,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text =
                  if (totalRecordCount == 0) "अभी तक किसी छात्र ने टेस्ट सबमिट नहीं किया है।"
                  else "खोज से मेल खाने वाला कोई रिकॉर्ड नहीं मिला।",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (totalRecordCount == 0) "छात्रों द्वारा टेस्ट पूरा करने पर सभी परिणाम यहाँ दिखेंगे।"
                  else "कृपया कोई अन्य नाम या रोल नंबर आज़माएँ।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        item(key = "table_header") {
          Surface(
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "छात्र / कक्षा",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1.4f),
              )
              Text(
                text = "अंक",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(0.6f),
              )
              Text(
                text = "प्रतिशत",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(0.75f),
              )
            }
          }
        }

        items(items = submissions, key = { it.id }) { item ->
          SubmissionRowCard(
            submission = item,
            formattedDate = dateFormatter.format(Date(item.submittedAtMillis)),
          )
        }
      }

      item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = onDismissClearAll,
      icon = {
        Icon(
          imageVector = Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(34.dp),
        )
      },
      title = {
        Text(
          text = "सभी रिकॉर्ड मिटाएं?",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text = "क्या आप वाकई सभी छात्रों के सहेजे गए टेस्ट रिकॉर्ड स्थायी रूप से हटाना चाहते हैं?",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = onConfirmClearAll,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("confirm_clear_records_button"),
        ) {
          Text("हाँ, सभी हटाएं")
        }
      },
      dismissButton = {
        TextButton(onClick = onDismissClearAll) { Text("रद्द करें") }
      },
    )
  }
}

@Composable
private fun AdminKpiCard(
  icon: ImageVector,
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = value,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SubmissionRowCard(
  submission: SubmissionEntity,
  formattedDate: String,
) {
  val semantic = LocalSemanticColors.current
  val statusBg = if (submission.passed) semantic.correctContainer else semantic.wrongContainer
  val statusFg = if (submission.passed) semantic.correctText else semantic.wrongText

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1.4f)) {
          Text(
            text = submission.studentName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = submission.classRollNo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Text(
          text = "${submission.score}/${submission.totalQuestions}",
          fontFamily = PoppinsFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(0.6f),
        )

        Box(modifier = Modifier.weight(0.75f)) {
          Surface(
            color = statusBg,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = String.format(Locale.ENGLISH, "%.1f%%", submission.percentage),
              fontFamily = PoppinsFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = statusFg,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
      Spacer(modifier = Modifier.height(5.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "दिनांक एवं समय: $formattedDate",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = if (submission.passed) "उत्तीर्ण" else "अनुत्तीर्ण",
          style = MaterialTheme.typography.labelSmall,
          color = statusFg,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
