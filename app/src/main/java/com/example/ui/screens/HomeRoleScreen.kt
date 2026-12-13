package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AppLang

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeRoleScreen(
  lang: AppLang,
  onSelectStudent: () -> Unit,
  onSelectTeacher: () -> Unit,
  onSelectFamily: () -> Unit,
  onQuickDemoStudentStudy: () -> Unit,
  onQuickDemoStudentCalibration: () -> Unit,
  onQuickDemoTeacher: () -> Unit,
  onQuickDemoFamily: () -> Unit,
  onOpenPrivacy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 700.dp
    Column(
      modifier = Modifier
        .widthIn(max = 860.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Card
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column {
          Image(
            painter = painterResource(id = R.drawable.img_kairos_hero),
            contentDescription = s.appTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(if (isWide) 210.dp else 164.dp),
          )
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = s.appTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = s.subtitleHero,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Role Selection Cards
      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          RoleCard(
            title = s.roleStudent,
            description = s.roleStudentDesc,
            icon = Icons.Rounded.School,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            tag = "role_student_card",
            onClick = onSelectStudent,
            modifier = Modifier.weight(1f),
          )
          RoleCard(
            title = s.roleTeacher,
            description = s.roleTeacherDesc,
            icon = Icons.Rounded.SpaceDashboard,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            tag = "role_teacher_card",
            onClick = onSelectTeacher,
            modifier = Modifier.weight(1f),
          )
          RoleCard(
            title = s.roleFamily,
            description = s.roleFamilyDesc,
            icon = Icons.Rounded.FamilyRestroom,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            tag = "role_family_card",
            onClick = onSelectFamily,
            modifier = Modifier.weight(1f),
          )
        }
      } else {
        RoleCard(
          title = s.roleStudent,
          description = s.roleStudentDesc,
          icon = Icons.Rounded.School,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          tag = "role_student_card",
          onClick = onSelectStudent,
        )
        RoleCard(
          title = s.roleTeacher,
          description = s.roleTeacherDesc,
          icon = Icons.Rounded.SpaceDashboard,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          tag = "role_teacher_card",
          onClick = onSelectTeacher,
        )
        RoleCard(
          title = s.roleFamily,
          description = s.roleFamilyDesc,
          icon = Icons.Rounded.FamilyRestroom,
          containerColor = MaterialTheme.colorScheme.tertiaryContainer,
          contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          tag = "role_family_card",
          onClick = onSelectFamily,
        )
      }

      // Quick Demo Access
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Column {
              Text(
                text = s.quickDemoTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = s.quickDemoHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AssistChip(
              onClick = onQuickDemoStudentStudy,
              label = { Text(s.quickDemoStudent) },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("demo_student_a07"),
            )
            AssistChip(
              onClick = onQuickDemoStudentCalibration,
              label = { Text(s.quickDemoUncalibrated) },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("demo_student_a01"),
            )
            AssistChip(
              onClick = onQuickDemoTeacher,
              label = { Text(s.quickDemoTeacher) },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("demo_teacher_button"),
            )
            AssistChip(
              onClick = onQuickDemoFamily,
              label = { Text(s.quickDemoFamily) },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("demo_family_button"),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        TextButton(
          onClick = onOpenPrivacy,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("home_privacy_button"),
        ) {
          Icon(Icons.Rounded.PrivacyTip, contentDescription = null)
          Text("  ${s.privacyButton}")
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun RoleCard(
  title: String,
  description: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  tag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = containerColor,
      contentColor = contentColor,
    ),
    modifier = modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.large)
      .clickable(onClick = onClick)
      .defaultMinSize(minHeight = 84.dp)
      .testTag(tag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        modifier = Modifier.size(52.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.padding(12.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = contentColor.copy(alpha = 0.85f),
        )
      }
    }
  }
}
