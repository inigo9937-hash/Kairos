package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.DemoSeeder
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AppLang

@Composable
fun TeacherAuthScreen(
  lang: AppLang,
  loginError: String?,
  onClearError: () -> Unit,
  onSignIn: (email: String, password: String) -> Unit,
  onRegister: (name: String, email: String, password: String) -> Unit,
  onDemoSignIn: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  var isRegister by remember { mutableStateOf(false) }
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf(DemoSeeder.DEMO_TEACHER_EMAIL) }
  var password by remember { mutableStateOf(DemoSeeder.DEMO_TEACHER_PASS) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 540.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = s.teacherLoginTitle,
        style = MaterialTheme.typography.headlineMedium,
      )

      if (isRegister) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it; onClearError() },
          label = { Text(s.teacherNameLabel) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("teacher_name_input"),
        )
      }

      OutlinedTextField(
        value = email,
        onValueChange = { email = it; onClearError() },
        label = { Text(s.teacherEmailLabel) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("teacher_email_input"),
      )

      OutlinedTextField(
        value = password,
        onValueChange = { password = it; onClearError() },
        label = { Text(s.teacherPassLabel) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("teacher_password_input"),
      )

      if (loginError != null) {
        Text(
          text = s.invalidTeacherCreds,
          color = MaterialTheme.colorScheme.error,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Button(
        onClick = {
          if (isRegister) onRegister(name, email, password) else onSignIn(email, password)
        },
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 52.dp)
          .testTag("teacher_auth_submit"),
      ) {
        Text(if (isRegister) s.createAccount else s.signIn)
      }

      OutlinedButton(
        onClick = onDemoSignIn,
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 52.dp)
          .testTag("teacher_demo_fill_button"),
      ) {
        Text(s.demoTeacherFill)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        TextButton(
          onClick = {
            isRegister = !isRegister
            onClearError()
          },
          modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        ) {
          Text(if (isRegister) s.signIn else s.createAccount)
        }
      }
    }
  }
}
