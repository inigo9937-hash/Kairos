package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DemoSeeder
import com.example.data.local.StudentEntity
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AppLang
import com.example.domain.model.Pictogram

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentLoginScreen(
  lang: AppLang,
  studentsInClass: List<StudentEntity>,
  loginError: String?,
  onClassCodeChanged: (String) -> Unit,
  onClearError: () -> Unit,
  onSubmitLogin: (classCode: String, studentCode: String, pinCodes: List<String>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  var classCode by remember { mutableStateOf(DemoSeeder.DEMO_CLASS_CODE) }
  var studentCode by remember { mutableStateOf("A-07") }
  val selectedPin = remember { mutableStateListOf<Pictogram>() }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 620.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = s.studentLoginTitle,
        style = MaterialTheme.typography.headlineMedium,
      )

      OutlinedTextField(
        value = classCode,
        onValueChange = {
          classCode = it.uppercase()
          onClearError()
          onClassCodeChanged(classCode)
        },
        label = { Text(s.classCodeLabel) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("student_class_code_input"),
      )

      if (studentsInClass.isNotEmpty()) {
        Text(
          text = s.selectStudentPrompt,
          style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          studentsInClass.take(24).forEach { st ->
            FilterChip(
              selected = studentCode.equals(st.studentCode, ignoreCase = true),
              onClick = {
                studentCode = st.studentCode
                onClearError()
              },
              label = { Text("${st.avatar} ${st.studentCode}") },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("student_chip_${st.studentCode}"),
            )
          }
        }
      } else {
        OutlinedTextField(
          value = studentCode,
          onValueChange = {
            studentCode = it.uppercase()
            onClearError()
          },
          label = { Text(s.studentCodeLabel) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("student_code_input"),
        )
      }

      Text(
        text = s.pinPrompt,
        style = MaterialTheme.typography.titleMedium,
      )

      // 3-slot PIN indicator
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        for (slot in 0..2) {
          val pic = selectedPin.getOrNull(slot)
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .size(64.dp)
              .border(
                width = 2.dp,
                color = if (pic != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp),
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = pic?.emoji ?: "•",
                fontSize = 28.sp,
              )
            }
          }
        }
        Spacer(Modifier.weight(1f))
        OutlinedButton(
          onClick = {
            selectedPin.clear()
            onClearError()
          },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("pin_clear_button"),
        ) {
          Text(s.pinClear)
        }
      }

      // Pictogram keyboard
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Pictogram.entries.forEach { pic ->
          Box(
            modifier = Modifier
              .size(68.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(MaterialTheme.colorScheme.surface)
              .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp),
              )
              .clickable {
                if (selectedPin.size < 3) {
                  selectedPin.add(pic)
                  onClearError()
                }
              }
              .testTag("pin_pic_${pic.code}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = pic.emoji, fontSize = 30.sp)
          }
        }
      }

      if (loginError != null) {
        val msg = if (loginError == "class_not_found") s.invalidClassCode else s.invalidPin
        Text(
          text = msg,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Button(
        onClick = {
          onSubmitLogin(
            classCode,
            studentCode,
            selectedPin.map { it.code },
          )
        },
        enabled = classCode.isNotBlank() && studentCode.isNotBlank() && selectedPin.size == 3,
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 54.dp)
          .testTag("student_login_submit"),
      ) {
        Text(s.enterClassButton, style = MaterialTheme.typography.titleMedium)
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}
