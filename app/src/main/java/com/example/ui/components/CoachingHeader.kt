package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PoppinsFontFamily

@Composable
fun CoachingHeader(
  isAdminMode: Boolean,
  onAdminClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = Color.Transparent,
    shadowElevation = 6.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            brush = Brush.horizontalGradient(colors = listOf(NavyDeep, NavySurface, NavyDeep))
          )
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 14.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(42.dp)
                .clip(CircleShape)
                .background(semantic.accentGold.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = "Future Vision Classes emblem",
              tint = semantic.accentGold,
              modifier = Modifier.size(24.dp),
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "FUTURE VISION CLASSES",
              fontFamily = PoppinsFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
              letterSpacing = 0.8.sp,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "ऑनलाइन ऑब्जेक्टिव टेस्ट - कंकाल एवं मांसपेशी तंत्र",
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFFD6E4F0),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (!isAdminMode) {
          Spacer(modifier = Modifier.width(8.dp))
          OutlinedButton(
            onClick = onAdminClick,
            modifier = Modifier.testTag("admin_panel_button"),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
              brush = SolidColor(Color.White.copy(alpha = 0.35f))
            ),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White.copy(alpha = 0.1f),
                contentColor = Color.White,
              ),
          ) {
            Icon(
              imageVector = Icons.Outlined.AdminPanelSettings,
              contentDescription = "Admin Panel",
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "Admin Panel",
              fontFamily = PoppinsFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }
}
