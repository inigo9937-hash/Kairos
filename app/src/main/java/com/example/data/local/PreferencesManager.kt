package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AccessibilitySettings
import com.example.domain.model.AppLang
import com.example.domain.model.TextSizeLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.dataStore by preferencesDataStore(name = "kairos_prefs")

class PreferencesManager(private val context: Context) {

  private object Keys {
    val LANG = stringPreferencesKey("kairos_lang")
    val TEXT_SIZE = stringPreferencesKey("a11y_text_size")
    val HIGH_CONTRAST = booleanPreferencesKey("a11y_high_contrast")
    val DYSLEXIA_MODE = booleanPreferencesKey("a11y_dyslexia")
    val REDUCE_MOTION = booleanPreferencesKey("a11y_reduce_motion")
  }

  private fun defaultDeviceLang(): AppLang {
    val sys = Locale.getDefault().language.lowercase()
    return when {
      sys.startsWith("eu") -> AppLang.EU
      sys.startsWith("en") -> AppLang.EN
      else -> AppLang.ES
    }
  }

  val languageFlow: Flow<AppLang> = context.dataStore.data.map { prefs ->
    val code = prefs[Keys.LANG]
    if (code != null) AppLang.fromCode(code) else defaultDeviceLang()
  }

  val accessibilityFlow: Flow<AccessibilitySettings> = context.dataStore.data.map { prefs ->
    AccessibilitySettings(
      textSize = TextSizeLevel.fromCode(prefs[Keys.TEXT_SIZE] ?: TextSizeLevel.NORMAL.code),
      highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
      dyslexiaMode = prefs[Keys.DYSLEXIA_MODE] ?: false,
      reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
    )
  }

  suspend fun setLanguage(lang: AppLang) {
    context.dataStore.edit { it[Keys.LANG] = lang.code }
  }

  suspend fun updateAccessibility(settings: AccessibilitySettings) {
    context.dataStore.edit { prefs ->
      prefs[Keys.TEXT_SIZE] = settings.textSize.code
      prefs[Keys.HIGH_CONTRAST] = settings.highContrast
      prefs[Keys.DYSLEXIA_MODE] = settings.dyslexiaMode
      prefs[Keys.REDUCE_MOTION] = settings.reduceMotion
    }
  }
}
