package com.xiaojiaoyin.timecalc.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.Period
import java.time.temporal.ChronoUnit

/** 日期推算结果 */
data class DateResult(
    val date: LocalDate,
    val weekday: String,
    val quarter: Int
)

/** 时间推算结果：dayOffset 为跨天偏移，0=当天，正数=后 N 天，负数=前 N 天 */
data class TimeResult(
    val time: LocalTime,
    val dayOffset: Long
)

/** 日期差值结果 */
data class DateDiff(
    val years: Long,
    val months: Long,
    val days: Long,
    val totalDays: Long,
    val weeks: Long,
    val weekRemainderDays: Long
)

/** 时间差值结果 */
data class TimeDiff(
    val days: Long,
    val hours: Long,
    val minutes: Long
) {
    override fun toString(): String {
        if (days == 0L) {
            if (hours == 0L) return "${minutes} 分钟"
            return "${hours} 小时 ${minutes} 分钟"
        }
        return "${days} 天 ${hours} 小时 ${minutes} 分钟"
    }
}

object DateCalc {

    /** 日期推算：forward=true 为 X 天后，false 为 X 天前 */
    fun shiftDate(base: LocalDate, days: Long, forward: Boolean): LocalDate =
        if (forward) base.plusDays(days) else base.minusDays(days)

    /** 星期中文表述，周一为一周第一天（DayOfWeek.MONDAY=1 ... SUNDAY=7） */
    fun weekdayCn(date: LocalDate): String = when (date.dayOfWeek.value) {
        1 -> "星期一"
        2 -> "星期二"
        3 -> "星期三"
        4 -> "星期四"
        5 -> "星期五"
        6 -> "星期六"
        else -> "星期日"
    }

    /** 季度：1~3 月=第 1 季度 ... 10~12 月=第 4 季度 */
    fun quarterOf(date: LocalDate): Int = (date.monthValue - 1) / 3 + 1

    /**
     * 日期推算。
     * @param inclusive 含本数：基准日算第 1 天，则 3 天后的偏移为 2 天；不含本数偏移即 days。
     */
    fun calcDate(base: LocalDate, days: Long, forward: Boolean, inclusive: Boolean = false): DateResult {
        val offset = if (inclusive) (if (days > 0) days - 1 else 0) else days
        val d = shiftDate(base, offset, forward)
        return DateResult(d, weekdayCn(d), quarterOf(d))
    }

    /**
     * 工作日推算：跳过周末与法定放假日，调休补班日算工作日。
     * @param inclusive 含本数：基准日本身是工作日时算第 1 个工作日；基准日不是工作日则等价于不含本数。
     */
    fun shiftWorkdays(
        base: LocalDate,
        days: Long,
        forward: Boolean,
        inclusive: Boolean,
        calendar: HolidayCalendar
    ): LocalDate {
        if (days <= 0) return base
        var remaining = days
        var cur = base
        if (inclusive && calendar.isWorkday(cur)) {
            remaining -= 1
            if (remaining == 0L) return cur
        }
        val step = if (forward) 1L else -1L
        while (remaining > 0) {
            cur = cur.plusDays(step)
            if (calendar.isWorkday(cur)) remaining -= 1
        }
        return cur
    }

    /**
     * 时间推算：24 小时制，支持跨天。
     * @param amount 偏移量
     * @param unitMinutes 单位换算成分钟（小时=60，分钟=1）
     */
    fun shiftTime(base: LocalTime, amount: Long, unitMinutes: Long, forward: Boolean): TimeResult {
        require(unitMinutes > 0) { "单位分钟数必须为正" }
        val baseMinute = base.hour * 60L + base.minute
        val delta = amount * unitMinutes * if (forward) 1L else -1L
        val total = baseMinute + delta
        val dayOffset = Math.floorDiv(total, 1440L)
        val minuteOfDay = Math.floorMod(total, 1440L)
        return TimeResult(
            time = LocalTime.of((minuteOfDay / 60).toInt(), (minuteOfDay % 60).toInt()),
            dayOffset = dayOffset
        )
    }

    /**
     * 日期差值：end - start。要求 start <= end，否则返回结果各字段为负。
     */
    fun diffDates(start: LocalDate, end: LocalDate): DateDiff {
        val p = Period.between(start, end)
        val totalDays = ChronoUnit.DAYS.between(start, end)
        return DateDiff(
            years = p.years.toLong(),
            months = p.months.toLong(),
            days = p.days.toLong(),
            totalDays = totalDays,
            weeks = Math.floorDiv(totalDays, 7L),
            weekRemainderDays = Math.floorMod(totalDays, 7L)
        )
    }

    /**
     * 时间差值：end - start（分钟级）。end 早于 start 时视为次日（跨午夜自动 +1 天）。
     */
    fun diffTime(start: LocalTime, end: LocalTime): TimeDiff {
        val s = start.hour * 60L + start.minute
        val e = end.hour * 60L + end.minute
        val total = if (e >= s) e - s else e + 1440L - s
        return TimeDiff(
            days = total / 1440L,
            hours = (total % 1440L) / 60L,
            minutes = total % 60L
        )
    }
}
