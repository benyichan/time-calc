package com.xiaojiaoyin.timecalc.data

import android.content.Context
import com.xiaojiaoyin.timecalc.domain.HolidayCalendar
import com.xiaojiaoyin.timecalc.domain.HolidayDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/** 联网刷新结果：updated 为成功更新的年份个数 */
data class RefreshResult(val updated: Int)

/**
 * 中国法定节假日数据源。
 * 内置 assets/holidays 目录下的年度 JSON（国务院公告数据，holiday-cn 整理）；
 * 联网刷新后缓存到 filesDir/holidays/ 并覆盖内置（同一年份以后者为准）。
 */
class HolidayStore(private val context: Context) {

    fun loadCalendar(): HolidayCalendar {
        val map = mutableMapOf<LocalDate, HolidayDay>()
        try {
            context.assets.list("holidays")
                ?.filter { it.endsWith(".json") }
                ?.forEach { name ->
                    context.assets.open("holidays/$name").bufferedReader().use { r ->
                        parseInto(map, r.readText())
                    }
                }
        } catch (_: Exception) {
        }
        context.filesDir.listFiles { f -> f.name.endsWith(".json") }?.forEach { f ->
            try {
                f.inputStream().bufferedReader().use { r -> parseInto(map, r.readText()) }
            } catch (_: Exception) {
            }
        }
        return HolidayCalendar(map)
    }

    /** 拉取当前年+次年节假日 JSON，失败年份自动跳过，全部失败返回 updated=0 */
    suspend fun refresh(): RefreshResult = withContext(Dispatchers.IO) {
        val year = LocalDate.now().year
        var updated = 0
        for (y in year..year + 1) {
            val text = fetch("$BASE_URL/$y.json") ?: continue
            val valid = try {
                JSONObject(text).getInt("year")
                true
            } catch (_: Exception) {
                false
            }
            if (!valid) continue
            writeCache(y, text)
            updated++
        }
        RefreshResult(updated)
    }

    private fun parseInto(map: MutableMap<LocalDate, HolidayDay>, text: String) {
        val obj = JSONObject(text)
        val arr = obj.getJSONArray("days")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val d = LocalDate.parse(o.getString("date"))
            map[d] = HolidayDay(d, o.getString("name"), o.getBoolean("isOffDay"))
        }
    }

    private fun writeCache(year: Int, text: String) {
        val dir = context.filesDir
        dir.resolve("holidays-$year.json").writeText(text)
    }

    private fun fetch(url: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("User-Agent", "time-calc-app")
            if (conn.responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        private const val BASE_URL = "https://raw.githubusercontent.com/NateScarlet/holiday-cn/master"
    }
}