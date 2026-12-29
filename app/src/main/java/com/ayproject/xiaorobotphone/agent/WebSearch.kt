package com.ayproject.xiaorobotphone.agent

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "XiaoWebSearch"

private val searchClient = OkHttpClient.Builder()
    .connectTimeout(4, TimeUnit.SECONDS)
    .readTimeout(5, TimeUnit.SECONDS)
    .build()

/**
 * Detect whether a user query likely needs live web/weather/fact lookup.
 * Local robot actions, greetings, and vision queries skip search for 0 ms latency.
 */
fun isWebSearchNeeded(input: String): Boolean {
    val clean = input.trim().lowercase()
    if (clean.length < 2 || isLocalStopPhrase(clean) || isIdentityQuestion(clean)) return false
    val weatherWords = listOf("天气", "下雨", "气温", "几度", "穿什么", "带伞", "weather", "rain", "temperature", "forecast")
    if (weatherWords.any { clean.contains(it) }) return true
    val searchWords = listOf(
        "新闻", "热搜", "最新", "刚刚发生", "股价", "汇率", "比分", "谁赢了", "多少钱",
        "搜一下", "搜索", "查一下", "帮我查", "百科", "百度", "谷歌", "什么是", "是谁",
        "节假日", "放假", "日期", "农历", "几号", "星期几",
        "latest news", "search for", "look up", "who is ", "what happened", "stock price", "exchange rate"
    )
    return searchWords.any { clean.contains(it) }
}

private fun isWeatherQuery(input: String): Boolean {
    val clean = input.trim().lowercase()
    return listOf("天气", "下雨", "气温", "几度", "带伞", "weather", "rain", "temperature", "forecast").any { clean.contains(it) }
}

private fun extractWeatherCity(input: String, defaultCity: String): String {
    val cities = listOf(
        "北京" to "Beijing", "上海" to "Shanghai", "深圳" to "Shenzhen", "广州" to "Guangzhou",
        "杭州" to "Hangzhou", "成都" to "Chengdu", "武汉" to "Wuhan", "南京" to "Nanjing",
        "西安" to "Xi'an", "重庆" to "Chongqing", "苏州" to "Suzhou", "香港" to "Hong Kong",
        "台北" to "Taipei", "东京" to "Tokyo", "伦敦" to "London", "纽约" to "New York",
        "新加坡" to "Singapore", "旧金山" to "San Francisco", "beijing" to "Beijing",
        "shanghai" to "Shanghai", "shenzhen" to "Shenzhen", "tokyo" to "Tokyo",
        "london" to "London", "new york" to "New York", "singapore" to "Singapore"
    )
    val lower = input.lowercase()
    return cities.firstOrNull { lower.contains(it.first) }?.second ?: defaultCity
}

private fun fetchWeatherSummary(city: String, isEn: Boolean): String? {
    return try {
        val enc = URLEncoder.encode(city, "UTF-8")
        val req = Request.Builder()
            .url("https://wttr.in/$enc?format=j1")
            .header("User-Agent", "XIAO-Robot-Lab/1.0")
            .build()
        searchClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string() ?: return null
            val root = JSONObject(body)
            val cur = root.optJSONArray("current_condition")?.optJSONObject(0) ?: return null
            val tempC = cur.optString("temp_C", "")
            val feelsC = cur.optString("FeelsLikeC", "")
            val humidity = cur.optString("humidity", "")
            val desc = cur.optJSONArray("weatherDesc")?.optJSONObject(0)?.optString("value", "") ?: ""
            if (tempC.isEmpty()) return null
            val summary = if (isEn) {
                "Live weather in $city: $desc, ${tempC}°C (feels like ${feelsC}°C), humidity ${humidity}%."
            } else {
                "$city 实时天气：$desc，${tempC}°C（体感 ${feelsC}°C），湿度 ${humidity}%。"
            }
            Log.i(TAG, "weather ok len=${summary.length}")
            summary
        }
    } catch (e: Exception) {
        Log.w(TAG, "weather err: ${e.javaClass.simpleName}")
        null
    }
}

private fun fetchDuckDuckGoInstant(query: String): String? {
    return try {
        val enc = URLEncoder.encode(query, "UTF-8")
        val req = Request.Builder()
            .url("https://api.duckduckgo.com/?q=$enc&format=json&no_html=1&skip_disambig=1")
            .header("User-Agent", "XIAO-Robot-Lab/1.0")
            .build()
        searchClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val root = JSONObject(resp.body?.string() ?: return null)
            val abs = root.optString("AbstractText", "").trim()
            if (abs.isNotEmpty()) return abs.take(280)
            val answer = root.optString("Answer", "").trim()
            if (answer.isNotEmpty()) return answer.take(200)
            val topics = root.optJSONArray("RelatedTopics") ?: return null
            for (i in 0 until minOf(topics.length(), 3)) {
                val t = topics.optJSONObject(i)?.optString("Text", "")?.trim().orEmpty()
                if (t.isNotEmpty()) return t.take(220)
            }
            null
        }
    } catch (e: Exception) {
        Log.w(TAG, "ddg err: ${e.javaClass.simpleName}")
        null
    }
}

private fun fetchWikipediaSummary(query: String, isEn: Boolean): String? {
    val cleanTitle = query.trim()
        .replace(Regex("(?:什么是|是谁|帮我查一下?|搜一下?|搜索|查一下?|百科|[？?。！!])"), "")
        .trim()
    if (cleanTitle.isEmpty()) return null
    val host = if (isEn) "en.wikipedia.org" else "zh.wikipedia.org"
    return try {
        val enc = URLEncoder.encode(cleanTitle, "UTF-8").replace("+", "%20")
        val req = Request.Builder()
            .url("https://$host/api/rest_v1/page/summary/$enc")
            .header("User-Agent", "XIAO-Robot-Lab/1.0 (https://github.com/AYproject/XIAO-Robot-Lab)")
            .build()
        searchClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val root = JSONObject(resp.body?.string() ?: return null)
            val extract = root.optString("extract", "").trim()
            extract.takeIf { it.isNotEmpty() }?.take(280)
        }
    } catch (e: Exception) {
        Log.w(TAG, "wiki err: ${e.javaClass.simpleName}")
        null
    }
}

// Enforce opt-in before calling any provider, including for self-hosted LLMs.
internal suspend fun webContext(
    userText: String,
    isEn: Boolean,
    enabled: Boolean,
    hasImages: Boolean,
    lookup: suspend (String, Boolean) -> String? = { text, english -> quickWebLookup(text, english) }
): String? {
    if (!enabled || hasImages || !isWebSearchNeeded(userText)) return null
    return lookup(userText, isEn)
}

private suspend fun quickWebLookup(userText: String, isEn: Boolean, defaultCity: String = "Shenzhen"): String? =
    withContext(Dispatchers.IO) {
        if (isWeatherQuery(userText)) {
            val city = extractWeatherCity(userText, defaultCity)
            fetchWeatherSummary(city, isEn)?.let { return@withContext it }
        }
        val wiki = fetchWikipediaSummary(userText, isEn)
        if (!wiki.isNullOrBlank()) {
            Log.i(TAG, "wiki ok len=${wiki.length}")
            return@withContext wiki
        }
        val ddg = fetchDuckDuckGoInstant(userText)
        if (!ddg.isNullOrBlank()) {
            Log.i(TAG, "ddg ok len=${ddg.length}")
            return@withContext ddg
        }
        null
    }
