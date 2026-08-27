package com.xiaojiaoyin.timecalc.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields

/** 周号：year 为周所属年份，week 为第几周 */
data class WeekNumber(val year: Int, val week: Long) {
    override fun toString(): String = "${year}年第${week}周"
}

enum class WeekScheme { ISO, NATURAL }

object WeekCalc {

    /**
     * ISO 8601 周：周一到周日为一周，含周四的周归属该年（WeekFields.ISO）。
     * 如 2026-01-01（周四）为 2026 年第 1 周。
     */
    fun weekOf(date: LocalDate, scheme: WeekScheme): WeekNumber = when (scheme) {
        WeekScheme.ISO -> {
            val w = date.get(WeekFields.ISO.weekOfWeekBasedYear())
            val y = date.get(WeekFields.ISO.weekBasedYear())
            WeekNumber(y, w.toLong())
        }
        WeekScheme.NATURAL -> {
            // 自然周：1 月 1 日所在周为第 1 周，周一为一周开始，归属自然年
            val jan1 = LocalDate.of(date.year, 1, 1)
            val weekStart = date.minusDays((date.dayOfWeek.value - 1).toLong())
            val jan1WeekStart = jan1.minusDays((jan1.dayOfWeek.value - 1).toLong())
            val week = ChronoUnit.DAYS.between(jan1WeekStart, weekStart) / 7 + 1
            WeekNumber(date.year, week)
        }
    }
}