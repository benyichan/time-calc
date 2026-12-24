package com.xiaojiaoyin.timecalc.domain

import com.nlf.calendar.Lunar
import com.nlf.calendar.Solar
import java.time.LocalDate
import java.time.ZoneId

object LunarText {

    /**
     * 农历文本，如「丙午马年 六月廿三」，当天是节气则附「· 立秋」。
     * 无法转换时返回 null（日期超出农历支持范围）。
     */
    fun of(date: LocalDate): String? = try {
        val solar = Solar.fromDate(
            java.util.Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant())
        )
        val lunar: Lunar = solar.lunar
        val gz = lunar.yearInGanZhi
        val sx = lunar.yearShengXiao
        val month = lunar.monthInChinese
        val day = lunar.dayInChinese
        val jieQi: String? = lunar.jieQi
        val base = "农历 ${gz}${sx}年 ${month}月 ${day}"
        if (jieQi.isNullOrEmpty()) base else "$base · $jieQi"
    } catch (_: Exception) {
        null
    }
}