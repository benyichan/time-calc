package com.xiaojiaoyin.timecalc.data

import android.content.Context
import com.xiaojiaoyin.timecalc.domain.CalcRecord
import org.json.JSONArray

/** 历史记录的纯逻辑：去重（同参数移前） + 截断上限，可独立单测 */
object HistoryLogic {
    fun merge(list: List<CalcRecord>, record: CalcRecord, maxSize: Int): List<CalcRecord> {
        val result = list.filter { it.signature != record.signature }.toMutableList()
        result.add(0, record)
        return result.take(maxSize)
    }
}

/** 最近推算记录存储（SharedPreferences 持久化），最多保留 MAX_SIZE 条 */
class HistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<CalcRecord> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { CalcRecord.fromJson(arr.getJSONObject(it)) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(record: CalcRecord) {
        val merged = HistoryLogic.merge(load(), record, MAX_SIZE)
        prefs.edit().putString(KEY, save(merged)).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private fun save(list: List<CalcRecord>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        return arr.toString()
    }

    companion object {
        private const val PREFS_NAME = "timecalc"
        private const val KEY = "calc_history"
        const val MAX_SIZE = 10
    }
}