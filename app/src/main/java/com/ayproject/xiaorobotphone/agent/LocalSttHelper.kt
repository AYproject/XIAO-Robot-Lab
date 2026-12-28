package com.ayproject.xiaorobotphone.agent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import java.util.Locale

/**
 * Built-in Android SpeechRecognizer wrapper for global/offline-friendly voice input
 * when a user selects System Voice mode (no Volcengine account required).
 */
class LocalSttHelper(private val context: Context) {
    private val tag = "XiaoLocalStt"
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    @Volatile private var active = false
    @Volatile private var language = AppLanguage.ZH
    @Volatile private var callbacks: LiveVoiceCallbacks? = null

    fun isAvailable(): Boolean = try {
        SpeechRecognizer.isRecognitionAvailable(context)
    } catch (_: Exception) {
        false
    }

    fun start(english: Boolean, cb: LiveVoiceCallbacks): Boolean =
        start(if (english) AppLanguage.EN else AppLanguage.ZH, cb)

    fun start(lang: AppLanguage, cb: LiveVoiceCallbacks): Boolean {
        if (!isAvailable()) return false
        language = lang
        callbacks = cb
        active = true
        mainHandler.post {
            try {
                destroyRecognizer()
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            if (active) callbacks?.onStatus(stringsFor(language).listeningStatus)
                        }
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {}
                        override fun onError(error: Int) {
                            if (!active) return
                            Log.d(tag, "STT err=$error")
                            if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                                active = false
                                callbacks?.onError(stringsFor(language).micPermReq)
                            } else {
                                restartSoon(350)
                            }
                        }
                        override fun onResults(results: Bundle?) {
                            if (!active) return
                            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()?.trim().orEmpty()
                            if (text.isNotEmpty()) callbacks?.onUtteranceReady(text)
                            restartSoon(250)
                        }
                        override fun onPartialResults(partialResults: Bundle?) {
                            if (!active) return
                            val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()?.trim().orEmpty()
                            if (text.isNotEmpty()) callbacks?.onPartialText(text)
                        }
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }
                listenOnce()
            } catch (e: Exception) {
                active = false
                callbacks?.onError("System STT failed: ${e.message}")
            }
        }
        return true
    }

    private fun listenOnce() {
        if (!active) return
        val localeTag = Locale.forLanguageTag(language.localeTag).toLanguageTag()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            recognizer?.startListening(intent)
        } catch (_: Exception) {
            restartSoon(600)
        }
    }

    private fun restartSoon(delayMs: Long) {
        if (!active) return
        mainHandler.postDelayed({ if (active) listenOnce() }, delayMs)
    }

    private fun destroyRecognizer() {
        try { recognizer?.cancel() } catch (_: Exception) {}
        try { recognizer?.destroy() } catch (_: Exception) {}
        recognizer = null
    }

    fun stop() {
        active = false
        mainHandler.post { destroyRecognizer() }
    }
}
