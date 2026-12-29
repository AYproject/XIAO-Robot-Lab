package com.ayproject.xiaorobotphone.agent

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.AssetManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log

enum class WakeBackend(val label: String) {
    SHERPA_ONNX("Sherpa-ONNX KWS"),
    SYSTEM_STT("SpeechRecognizer")
}

/**
 * Pluggable 24/7 standby wake-word engine (Issue #1):
 * 1. If the optional official `com.k2fsa.sherpa.onnx.KeywordSpotter` AAR and model assets
 *    (`assets/kws/{encoder.int8.onnx, decoder.int8.onnx, joiner.int8.onnx, tokens.txt, keywords.txt}`)
 *    are bundled by the builder, runs true offline zero-network Zipformer KWS via reflection.
 * 2. Otherwise falls back cleanly to a low-overhead continuous `LocalSttHelper` standby loop
 *    so standby wake-word ("Spark" / "火种" / "スパーク" / "스파크") works out of the box with zero APK bloat.
 *
 * See docs/WAKE_WORD_KWS.md for adding Sherpa-ONNX Zipformer KWS assets.
 */
class OfflineWakeWordEngine(private val context: Context) {
    private val tag = "XiaoWakeEngine"
    private val sttFallback = LocalSttHelper(context)

    @Volatile private var running = false
    @Volatile private var currentBackend: WakeBackend = WakeBackend.SYSTEM_STT
    @Volatile private var sherpaFailed = false
    private var kwsThread: Thread? = null
    private var kwsRecord: AudioRecord? = null
    private var kwsSpotter: Any? = null
    private var lastTriggerAtMs = 0L

    private val requiredAssets = listOf(
        "kws/encoder.int8.onnx",
        "kws/decoder.int8.onnx",
        "kws/joiner.int8.onnx",
        "kws/tokens.txt",
        "kws/keywords.txt"
    )

    fun isSherpaAvailable(): Boolean {
        return try {
            Class.forName("com.k2fsa.sherpa.onnx.KeywordSpotter")
            val present = context.assets.list("kws")?.toSet().orEmpty()
            requiredAssets.all { path -> present.contains(path.substringAfter('/')) }
        } catch (_: Throwable) {
            false
        }
    }

    fun activeBackend(): WakeBackend =
        if (running) currentBackend
        else if (!sherpaFailed && isSherpaAvailable()) WakeBackend.SHERPA_ONNX
        else WakeBackend.SYSTEM_STT

    fun isRunning(): Boolean = running

    fun start(lang: AppLanguage, onWake: (keyword: String, remainder: String, backend: WakeBackend) -> Unit): Boolean {
        if (running) return true
        if (isSherpaAvailable()) {
            if (startSherpaLoop(onWake)) {
                sherpaFailed = false
                currentBackend = WakeBackend.SHERPA_ONNX
                running = true
                Log.i(tag, "started Sherpa-ONNX KWS")
                return true
            }
            sherpaFailed = true
        }
        val ok = sttFallback.start(lang, object : LiveVoiceCallbacks {
            override fun onPartialText(text: String) = maybeTrigger(text, WakeBackend.SYSTEM_STT, onWake)
            override fun onUtteranceReady(text: String) = maybeTrigger(text, WakeBackend.SYSTEM_STT, onWake)
            override fun onBargeIn() {}
            override fun onSpeakingChange(speaking: Boolean) {}
            override fun onStatus(text: String) {}
            override fun onError(message: String) {
                Log.d(tag, "standby STT error")
            }
        })
        if (ok) {
            currentBackend = WakeBackend.SYSTEM_STT
            Log.i(tag, "started standby SpeechRecognizer wake-word (${lang.wire})")
        }
        running = ok
        return ok
    }

    private fun maybeTrigger(
        text: String,
        backend: WakeBackend,
        onWake: (keyword: String, remainder: String, backend: WakeBackend) -> Unit
    ) {
        if (!running) return
        val hit = matchWakeWord(text)
        if (!hit.matched) return
        val now = System.currentTimeMillis()
        if (now - lastTriggerAtMs < 2500L) return
        lastTriggerAtMs = now
        onWake(text.trim(), hit.remainder, backend)
    }

    @SuppressLint("MissingPermission")
    private fun startSherpaLoop(
        onWake: (keyword: String, remainder: String, backend: WakeBackend) -> Unit
    ): Boolean {
        return try {
            val transducerCls = Class.forName("com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig")
            val modelCfgCls = Class.forName("com.k2fsa.sherpa.onnx.OnlineModelConfig")
            val featCfgCls = Class.forName("com.k2fsa.sherpa.onnx.FeatureConfig")
            val kwsCfgCls = Class.forName("com.k2fsa.sherpa.onnx.KeywordSpotterConfig")
            val spotterCls = Class.forName("com.k2fsa.sherpa.onnx.KeywordSpotter")

            val transducer = transducerCls.getDeclaredConstructor().newInstance()
            transducerCls.getMethod("setEncoder", String::class.java).invoke(transducer, "kws/encoder.int8.onnx")
            transducerCls.getMethod("setDecoder", String::class.java).invoke(transducer, "kws/decoder.int8.onnx")
            transducerCls.getMethod("setJoiner", String::class.java).invoke(transducer, "kws/joiner.int8.onnx")

            val modelCfg = modelCfgCls.getDeclaredConstructor().newInstance()
            modelCfgCls.getMethod("setTransducer", transducerCls).invoke(modelCfg, transducer)
            modelCfgCls.getMethod("setTokens", String::class.java).invoke(modelCfg, "kws/tokens.txt")
            modelCfgCls.getMethod("setNumThreads", Int::class.javaPrimitiveType).invoke(modelCfg, 2)
            modelCfgCls.getMethod("setProvider", String::class.java).invoke(modelCfg, "cpu")

            val featCfg = featCfgCls.getDeclaredConstructor().newInstance()
            featCfgCls.getMethod("setSampleRate", Int::class.javaPrimitiveType).invoke(featCfg, 16000)
            featCfgCls.getMethod("setFeatureDim", Int::class.javaPrimitiveType).invoke(featCfg, 80)

            val kwsCfg = kwsCfgCls.getDeclaredConstructor().newInstance()
            kwsCfgCls.getMethod("setFeatConfig", featCfgCls).invoke(kwsCfg, featCfg)
            kwsCfgCls.getMethod("setModelConfig", modelCfgCls).invoke(kwsCfg, modelCfg)
            kwsCfgCls.getMethod("setKeywordsFile", String::class.java).invoke(kwsCfg, "kws/keywords.txt")

            val spotter = spotterCls
                .getConstructor(AssetManager::class.java, kwsCfgCls)
                .newInstance(context.assets, kwsCfg)
            kwsSpotter = spotter

            // Sherpa-ONNX v2.0.4+ Kotlin AAR exposes createStream(String) without a Java 0-arg overload.
            val stream = try {
                spotterCls.getMethod("createStream", String::class.java).invoke(spotter, "")
            } catch (_: NoSuchMethodException) {
                spotterCls.getMethod("createStream").invoke(spotter)
            }
            val streamCls = stream.javaClass
            val acceptWaveform = streamCls.getMethod("acceptWaveform", FloatArray::class.java, Int::class.javaPrimitiveType)
            val isReady = spotterCls.getMethod("isReady", streamCls)
            val decode = spotterCls.getMethod("decode", streamCls)
            val getResult = spotterCls.getMethod("getResult", streamCls)
            val reset = spotterCls.getMethod("reset", streamCls)

            val sampleRate = 16000
            val chunkSamples = 1600 // 100 ms
            val minBuf = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val rec = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuf * 2, chunkSamples * 4)
            )
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release()
                return false
            }
            kwsRecord = rec
            rec.startRecording()

            val t = Thread({
                val pcm = ShortArray(chunkSamples)
                val floats = FloatArray(chunkSamples)
                while (!Thread.currentThread().isInterrupted) {
                    val read = rec.read(pcm, 0, chunkSamples)
                    if (read <= 0) continue
                    for (i in 0 until read) floats[i] = pcm[i] / 32768.0f
                    val input = if (read == chunkSamples) floats else floats.copyOfRange(0, read)
                    acceptWaveform.invoke(stream, input, sampleRate)
                    while (isReady.invoke(spotter, stream) == true) {
                        decode.invoke(spotter, stream)
                    }
                    val resObj = getResult.invoke(spotter, stream)
                    val keyword = resObj?.javaClass?.getMethod("getKeyword")?.invoke(resObj)?.toString()?.trim().orEmpty()
                    if (keyword.isNotEmpty()) {
                        reset.invoke(spotter, stream)
                        val now = System.currentTimeMillis()
                        if (now - lastTriggerAtMs >= 2000L) {
                            lastTriggerAtMs = now
                            onWake(keyword, "", WakeBackend.SHERPA_ONNX)
                        }
                    }
                }
            }, "XiaoSherpaKws")
            kwsThread = t
            t.start()
            true
        } catch (e: Throwable) {
            Log.w(tag, "Sherpa-ONNX unavailable/failed, falling back: ${e.javaClass.simpleName}")
            stop()
            false
        }
    }

    fun stop() {
        running = false
        sttFallback.stop()
        kwsThread?.interrupt()
        kwsThread = null
        kwsRecord?.let {
            try { it.stop() } catch (_: Exception) {}
            try { it.release() } catch (_: Exception) {}
        }
        kwsRecord = null
        kwsSpotter?.let {
            try { it.javaClass.getMethod("release").invoke(it) } catch (_: Throwable) {}
        }
        kwsSpotter = null
    }

    fun shutdown() = stop()
}
