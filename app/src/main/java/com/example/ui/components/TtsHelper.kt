package com.example.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.domain.model.AppLang
import java.util.Locale

class KairosTtsController(context: Context) {
  private var tts: TextToSpeech? = null
  private var ready by mutableStateOf(false)
  var isSpeaking by mutableStateOf(false)
    private set

  init {
    tts = TextToSpeech(context.applicationContext) { status ->
      ready = (status == TextToSpeech.SUCCESS)
      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          isSpeaking = true
        }

        override fun onDone(utteranceId: String?) {
          isSpeaking = false
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          isSpeaking = false
        }
      })
    }
  }

  fun speak(text: String, lang: AppLang) {
    val engine = tts ?: return
    if (!ready) return
    val locale = when (lang) {
      AppLang.ES -> Locale("es", "ES")
      AppLang.EU -> Locale("eu", "ES")
      AppLang.EN -> Locale.US
    }
    val res = engine.setLanguage(locale)
    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
      engine.setLanguage(if (lang == AppLang.EN) Locale.US else Locale("es", "ES"))
    }
    engine.setSpeechRate(0.95f)
    isSpeaking = true
    engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kairos_utt")
  }

  fun stop() {
    tts?.stop()
    isSpeaking = false
  }

  fun release() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}

@Composable
fun rememberKairosTts(): KairosTtsController {
  val context = LocalContext.current
  val controller = remember(context) { KairosTtsController(context) }
  DisposableEffect(controller) {
    onDispose { controller.release() }
  }
  return controller
}
