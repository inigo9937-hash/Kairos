package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AccessibilitySettings
import com.example.domain.model.AppLang
import com.example.domain.model.TextSizeLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilitySheet(
  lang: AppLang,
  settings: AccessibilitySettings,
  onUpdateSettings: (AccessibilitySettings) -> Unit,
  onSelectLang: (AppLang) -> Unit,
  onOpenPrivacy: () -> Unit,
  onDismiss: () -> Unit,
) {
  val s = KairosStrings.ui(lang)
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = s.accessibilityTitle,
        style = MaterialTheme.typography.headlineSmall,
      )

      Text(
        text = s.textSizeLabel,
        style = MaterialTheme.typography.titleMedium,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TextSizeLevel.entries.forEach { level ->
          val label = when (level) {
            TextSizeLevel.NORMAL -> s.textNormal
            TextSizeLevel.LARGE -> s.textLarge
            TextSizeLevel.EXTRA_LARGE -> s.textExtraLarge
          }
          FilterChip(
            selected = settings.textSize == level,
            onClick = { onUpdateSettings(settings.copy(textSize = level)) },
            label = { Text(label) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("a11y_size_${level.code}"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = s.highContrastLabel,
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = settings.highContrast,
          onCheckedChange = { onUpdateSettings(settings.copy(highContrast = it)) },
          modifier = Modifier.testTag("a11y_high_contrast"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = s.dyslexiaLabel,
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = settings.dyslexiaMode,
          onCheckedChange = { onUpdateSettings(settings.copy(dyslexiaMode = it)) },
          modifier = Modifier.testTag("a11y_dyslexia"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = s.reduceMotionLabel,
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = settings.reduceMotion,
          onCheckedChange = { onUpdateSettings(settings.copy(reduceMotion = it)) },
          modifier = Modifier.testTag("a11y_reduce_motion"),
        )
      }

      HorizontalDivider()

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            onDismiss()
            onOpenPrivacy()
          },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("a11y_privacy_button"),
        ) {
          Icon(Icons.Rounded.PrivacyTip, contentDescription = null)
          Text(
            text = "  ${s.privacyButton}",
            style = MaterialTheme.typography.labelLarge,
          )
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("a11y_close_button"),
        ) {
          Text(s.close)
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}
