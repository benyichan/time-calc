package com.xiaojiaoyin.timecalc.domain

import java.time.LocalDate

/** 某一天在节假日安排中的类型 */
enum class DayType {
    /** 普通工作日（周一~周五，无安排） */
    WORKDAY,

    /** 普通周末（周六日，无安排） */
    WEEKEND,

    /** 法定放假日（含与周末连休的安排） */
    HOLIDAY_OFF,

    /** 调休补班日（周末上班） */
    HOLIDAY_WORK
}

data class HolidayDay(val date: LocalDate, val name: String, val isOffDay: Boolean)

/**
 * 中国法定节假日日历。数据来自国务院公告（holiday-cn 整理，含调休安排）。
 * 未命中的日期按自然周末/工作日判断；补班日（isOffDay=false）算工作日。
 */
class HolidayCalendar(private val days: Map<LocalDate, HolidayDay>) {

    fun dayType(date: LocalDate): DayType {
        val h = days[date]
        return when {
            h == null -> if (date.dayOfWeek.value <= 5) DayType.WORKDAY else DayType.WEEKEND
            h.isOffDay -> DayType.HOLIDAY_OFF
            else -> DayType.HOLIDAY_WORK
        }
    }

    fun isWorkday(date: LocalDate): Boolean = dayType(date) == DayType.WORKDAY || dayType(date) == DayType.HOLIDAY_WORK

    fun isOffDay(date: LocalDate): Boolean = !isWorkday(date)

    fun holidayOf(date: LocalDate): HolidayDay? = days[date]

    /** 已覆盖数据的最小/最大年份，用于 UI 展示数据版本 */
    fun coveredYears(): Pair<Int, Int>? {
        if (days.isEmpty()) return null
        return days.keys.minOf { it.year } to days.keys.maxOf { it.year }
    }
}