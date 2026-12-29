package com.ayproject.xiaorobotphone.agent

import android.content.Context
import android.util.Log
import com.ayproject.xiaorobotphone.robot.RobotCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "XiaoLLM"
private const val PREFS_NAME = "xiao_robot_llm_config"
private const val KEY_MODE = "mode"
private const val KEY_BASE_URL = "base_url"
private const val KEY_MODEL = "model"
private const val KEY_API_KEY = "api_key"
private const val KEY_VOICE_MODE = "voice_mode"
private const val KEY_TTS_SPEAKER = "tts_speaker"
private const val KEY_OPENAI_VOICE_KEY = "openai_voice_key"
private const val KEY_OPENAI_TTS_VOICE = "openai_tts_voice"
private const val KEY_OPENAI_STT_MODEL = "openai_stt_model"
private const val KEY_ELEVENLABS_KEY = "elevenlabs_api_key"
private const val KEY_ELEVENLABS_VOICE_ID = "elevenlabs_voice_id"
private const val KEY_LANGUAGE = "app_language"
private const val KEY_WAKE_WORD = "wake_word_enabled"
private const val KEY_STANDBY_WAKE = "standby_wake_enabled"
private const val KEY_WEB_SEARCH = "web_search_enabled"
private const val KEY_DRIVE_GEAR = "drive_speed_gear"
private const val KEY_JARVIS_MIGRATED = "jarvis_voice_migrated_v1"
private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

private val sharedHttpClient = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .build()

fun loadLlmConfig(context: Context): LlmConfig {
    val d = LlmConfig()
    val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val modeRaw = sp.getString(KEY_MODE, d.mode.wire) ?: d.mode.wire
    val voiceRaw = sp.getString(KEY_VOICE_MODE, d.voiceMode.wire) ?: d.voiceMode.wire
    val langRaw = sp.getString(KEY_LANGUAGE, d.language.wire) ?: d.language.wire
    var speaker = sp.getString(KEY_TTS_SPEAKER, d.ttsSpeaker)?.trim()?.ifEmpty { d.ttsSpeaker } ?: d.ttsSpeaker
    // One-time upgrade from legacy female VV default to Jarvis-style calm butler male voice.
    if (!sp.getBoolean(KEY_JARVIS_MIGRATED, false)) {
        if (speaker == "zh_female_vv_uranus_bigtts") {
            speaker = d.ttsSpeaker
        }
        sp.edit().putBoolean(KEY_JARVIS_MIGRATED, true).putString(KEY_TTS_SPEAKER, speaker).apply()
    }
    return LlmConfig(
        mode = if (modeRaw == PlannerMode.LLM.wire) PlannerMode.LLM else PlannerMode.LOCAL,
        baseUrl = sp.getString(KEY_BASE_URL, d.baseUrl)?.trim()?.ifEmpty { d.baseUrl } ?: d.baseUrl,
        model = sp.getString(KEY_MODEL, d.model)?.trim()?.ifEmpty { d.model } ?: d.model,
        apiKey = sp.getString(KEY_API_KEY, "")?.trim() ?: "",
        timeoutMs = d.timeoutMs,
        voiceMode = VoiceMode.fromWire(voiceRaw),
        ttsSpeaker = speaker,
        openaiVoiceApiKey = sp.getString(KEY_OPENAI_VOICE_KEY, "")?.trim() ?: "",
        openaiTtsVoice = sp.getString(KEY_OPENAI_TTS_VOICE, d.openaiTtsVoice)?.trim()?.ifEmpty { d.openaiTtsVoice } ?: d.openaiTtsVoice,
        openaiSttModel = sp.getString(KEY_OPENAI_STT_MODEL, d.openaiSttModel)?.trim()?.ifEmpty { d.openaiSttModel } ?: d.openaiSttModel,
        elevenLabsApiKey = sp.getString(KEY_ELEVENLABS_KEY, "")?.trim() ?: "",
        elevenLabsVoiceId = sp.getString(KEY_ELEVENLABS_VOICE_ID, d.elevenLabsVoiceId)?.trim()?.ifEmpty { d.elevenLabsVoiceId } ?: d.elevenLabsVoiceId,
        language = AppLanguage.fromWire(langRaw),
        wakeWordEnabled = sp.getBoolean(KEY_WAKE_WORD, false),
        standbyWakeEnabled = sp.getBoolean(KEY_STANDBY_WAKE, false),
        webSearchEnabled = sp.getBoolean(KEY_WEB_SEARCH, false),
        driveSpeedGear = sp.getInt(KEY_DRIVE_GEAR, DriveSpeedGear.NORMAL.index).coerceIn(0, 2)
    )
}

fun saveLlmConfig(context: Context, config: LlmConfig) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_MODE, config.mode.wire)
        .putString(KEY_BASE_URL, config.baseUrl.trim())
        .putString(KEY_MODEL, config.model.trim())
        .putString(KEY_API_KEY, config.apiKey.trim())
        .putString(KEY_VOICE_MODE, config.voiceMode.wire)
        .putString(KEY_TTS_SPEAKER, config.ttsSpeaker.trim())
        .putString(KEY_OPENAI_VOICE_KEY, config.openaiVoiceApiKey.trim())
        .putString(KEY_OPENAI_TTS_VOICE, config.openaiTtsVoice.trim())
        .putString(KEY_OPENAI_STT_MODEL, config.openaiSttModel.trim())
        .putString(KEY_ELEVENLABS_KEY, config.elevenLabsApiKey.trim())
        .putString(KEY_ELEVENLABS_VOICE_ID, config.elevenLabsVoiceId.trim())
        .putString(KEY_LANGUAGE, config.language.wire)
        .putBoolean(KEY_WAKE_WORD, config.wakeWordEnabled)
        .putBoolean(KEY_STANDBY_WAKE, config.standbyWakeEnabled)
        .putBoolean(KEY_WEB_SEARCH, config.webSearchEnabled)
        .putInt(KEY_DRIVE_GEAR, config.driveSpeedGear.coerceIn(0, 2))
        .putBoolean(KEY_JARVIS_MIGRATED, true)
        .apply()
}

private fun buildCompletionsUrl(baseUrl: String): String {
    val norm = baseUrl.trim().trimEnd('/')
    return if (norm.endsWith("/chat/completions")) norm else "$norm/chat/completions"
}

suspend fun planWithOpenAiGateway(
    config: LlmConfig,
    userText: String,
    capabilities: RobotCapabilities,
    history: List<ChatTurn> = emptyList(),
    bodyState: RobotBodyState? = null,
    imageDataUrls: List<String> = emptyList()
): PlanResult = withContext(Dispatchers.IO) {
    if (config.baseUrl.trim().isEmpty() || config.model.trim().isEmpty()) {
        return@withContext PlanResult(false, "llm", error = "请先填写 LLM Base URL 和 Model")
    }
    if (config.apiKey.trim().isEmpty()) {
        return@withContext PlanResult(false, "llm", error = "请先填写本地 API Key（或切回本地规则模式）")
    }

    val messages = JSONArray()
    val isEn = config.language != AppLanguage.ZH
    messages.put(JSONObject().put("role", "system").put("content", buildPlannerSystemPrompt(bodyState, config.language)))
    val recent = history.takeLast(6)
    for (t in recent) {
        messages.put(JSONObject().put("role", t.role).put("content", t.content))
    }

    val imgs = imageDataUrls.filter { it.isNotEmpty() }
    val webSnippet = webContext(userText, isEn, enabled = config.webSearchEnabled, hasImages = imgs.isNotEmpty())
    val enrichedUserText = if (!webSnippet.isNullOrBlank()) {
        val lead = if (isEn) "[Live web reference]" else "【实时联网参考】"
        "$lead\n$webSnippet\n\n${userText.trim()}"
    } else {
        userText.trim()
    }
    if (imgs.isNotEmpty()) {
        val facing = bodyState?.imageFacing ?: CameraFacing.FRONT
        val header = formatCameraFrameHeader(facing, imgs.size, isEn)
        val userLead = if (isEn) "User says: " else "用户说："
        val parts = JSONArray()
        parts.put(JSONObject().put("type", "text").put("text", "$header\n$userLead${userText.trim()}"))
        for (url in imgs) {
            parts.put(JSONObject().put("type", "image_url").put("image_url", JSONObject().put("url", url)))
        }
        messages.put(JSONObject().put("role", "user").put("content", parts))
    } else {
        messages.put(JSONObject().put("role", "user").put("content", enrichedUserText))
    }

    val model = config.model.trim()
    val url = buildCompletionsUrl(config.baseUrl)
    val timeoutMs = if (imgs.isNotEmpty()) maxOf(config.timeoutMs, 20000).toLong() else config.timeoutMs.toLong()
    val client = sharedHttpClient.newBuilder()
        .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .build()

    val bodyObj = JSONObject().apply {
        put("model", model)
        put("temperature", 0.45)
        put("response_format", JSONObject().put("type", "json_object"))
        put("messages", messages)
    }

    Log.i(TAG, "req images=${imgs.size} imgChars=${imgs.sumOf { it.length }} turns=${recent.size}")

    fun post(payload: JSONObject): Pair<Int, String> {
        val req = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer ${config.apiKey.trim()}")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { resp ->
            return resp.code to (resp.body?.string() ?: "")
        }
    }

    try {
        var (code, rawBody) = post(bodyObj)
        if (code == 400 || code == 422) {
            Log.w(TAG, "http=$code retry w/o response_format bodyLen=${rawBody.length}")
            bodyObj.remove("response_format")
            val retry = post(bodyObj)
            code = retry.first
            rawBody = retry.second
        }
        if (code !in 200..299) {
            Log.e(TAG, "http=$code fail bodyLen=${rawBody.length}")
            return@withContext PlanResult(false, "llm", rawText = rawBody, error = "LLM HTTP $code")
        }
        val root = JSONObject(rawBody)
        val content = root.optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content", "") ?: ""
        if (content.isEmpty()) {
            val apiErr = root.optJSONObject("error")?.optString("message", "LLM 返回空内容") ?: "LLM 返回空内容"
            return@withContext PlanResult(false, "llm", rawText = rawBody, error = apiErr)
        }
        val parsed = parseModelPlanJson(content, capabilities)
        Log.i(TAG, "ok=${parsed.ok} steps=${parsed.steps.size} images=${imgs.size} contentLen=${content.length}")
        parsed
    } catch (e: Exception) {
        Log.e(TAG, "req err=${e.javaClass.simpleName}")
        PlanResult(false, "llm", error = "LLM 请求失败: ${e.message ?: e.javaClass.simpleName}")
    }
}

suspend fun askVisionJson(
    config: LlmConfig,
    systemPrompt: String,
    userPrompt: String,
    imageDataUrl: String,
    tag: String = "vision_json"
): String? = withContext(Dispatchers.IO) {
    if (config.baseUrl.trim().isEmpty() || config.model.trim().isEmpty() ||
        config.apiKey.trim().isEmpty() || imageDataUrl.isEmpty()
    ) return@withContext null

    val messages = JSONArray().apply {
        put(JSONObject().put("role", "system").put("content", systemPrompt))
        put(
            JSONObject().put("role", "user").put(
                "content",
                JSONArray().apply {
                    put(JSONObject().put("type", "text").put("text", userPrompt))
                    put(JSONObject().put("type", "image_url").put("image_url", JSONObject().put("url", imageDataUrl)))
                }
            )
        )
    }
    val url = buildCompletionsUrl(config.baseUrl)
    val timeoutMs = maxOf(config.timeoutMs, 15000).toLong()
    val client = sharedHttpClient.newBuilder()
        .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .build()

    val bodyObj = JSONObject().apply {
        put("model", config.model.trim())
        put("temperature", 0.2)
        put("response_format", JSONObject().put("type", "json_object"))
        put("messages", messages)
    }
    Log.i(TAG, "tag=$tag req imgChars=${imageDataUrl.length}")

    fun post(payload: JSONObject): Pair<Int, String> {
        val req = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer ${config.apiKey.trim()}")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { resp ->
            return resp.code to (resp.body?.string() ?: "")
        }
    }

    try {
        var (code, rawBody) = post(bodyObj)
        if (code == 400 || code == 422) {
            bodyObj.remove("response_format")
            val retry = post(bodyObj)
            code = retry.first
            rawBody = retry.second
        }
        if (code !in 200..299) {
            Log.e(TAG, "tag=$tag http=$code bodyLen=${rawBody.length}")
            return@withContext null
        }
        val content = JSONObject(rawBody).optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content", "") ?: ""
        Log.i(TAG, "tag=$tag contentLen=${content.length}")
        content.ifEmpty { null }
    } catch (e: Exception) {
        Log.e(TAG, "tag=$tag err=${e.javaClass.simpleName}")
        null
    }
}
