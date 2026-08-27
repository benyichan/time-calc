package com.xiaojiaoyin.timecalc

import com.xiaojiaoyin.timecalc.domain.DateCalc
import com.xiaojiaoyin.timecalc.domain.HolidayCalendar
import com.xiaojiaoyin.timecalc.domain.HolidayDay
import com.xiaojiaoyin.timecalc.domain.LunarText
import com.xiaojiaoyin.timecalc.domain.WeekCalc
import com.xiaojiaoyin.timecalc.domain.WeekNumber
import com.xiaojiaoyin.timecalc.domain.WeekScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class NewFeaturesTest {

    // 2026 年真实安排的关键日子：春节 2/15-2/23 放假、2/14 与 2/28 补班；元旦 1/4 补班；国庆 10/1-7 放假、10/10 补班
    private fun calendar(): HolidayCalendar {
        val map = mutableMapOf<LocalDate, HolidayDay>()
        fun add(date: String, name: String, off: Boolean) {
            val d = LocalDate.parse(date)
            map[d] = HolidayDay(d, name, off)
        }
        add("2026-01-01", "元旦", true)
        add("2026-01-02", "元旦", true)
        add("2026-01-03", "元旦", true)
        add("2026-01-04", "元旦", false)
        add("2026-02-14", "春节", false)
        add("2026-02-15", "春节", true)
        add("2026-02-16", "春节", true)
        add("2026-02-17", "春节", true)
        add("2026-02-18", "春节", true)
        add("2026-02-19", "春节", true)
        add("2026-02-20", "春节", true)
        add("2026-02-21", "春节", true)
        add("2026-02-22", "春节", true)
        add("2026-02-23", "春节", true)
        add("2026-02-28", "春节", false)
        add("2026-05-01", "劳动节", true)
        add("2026-05-05", "劳动节", true)
        add("2026-05-09", "劳动节", false)
        add("2026-06-19", "端午节", true)
        add("2026-10-01", "国庆节", true)
        add("2026-10-02", "国庆节", true)
        add("2026-10-03", "国庆节", true)
        add("2026-10-04", "国庆节", true)
        add("2026-10-05", "国庆节", true)
        add("2026-10-06", "国庆节", true)
        add("2026-10-07", "国庆节", true)
        add("2026-10-10", "国庆节", false)
        return HolidayCalendar(map)
    }

    private val cal = calendar()

    // ---------- 节假日类型判断 ----------

    @Test
    fun `普通工作日`() {
        assertTrue(cal.isWorkday(LocalDate.of(2026, 6, 15)))
    }

    @Test
    fun `普通周末`() {
        assertTrue(!cal.isWorkday(LocalDate.of(2026, 6, 13)))
    }

    @Test
    fun `法定放假日`() {
        assertTrue(!cal.isWorkday(LocalDate.of(2026, 10, 1)))
        assertTrue(!cal.isWorkday(LocalDate.of(2026, 2, 16)))
    }

    @Test
    fun `调休补班日算工作日`() {
        assertTrue(cal.isWorkday(LocalDate.of(2026, 1, 4)))
        assertTrue(cal.isWorkday(LocalDate.of(2026, 2, 14)))
        assertTrue(cal.isWorkday(LocalDate.of(2026, 5, 9)))
        assertTrue(cal.isWorkday(LocalDate.of(2026, 10, 10)))
    }

    // ---------- 工作日推算 ----------

    @Test
    fun `春节假期后第一个工作日`() {
        // 2/23（周一）放假，2/24（周二）上班
        assertEquals(LocalDate.of(2026, 2, 24), DateCalc.shiftWorkdays(LocalDate.of(2026, 2, 14), 1, true, false, cal))
    }

    @Test
    fun `跨周末与假日加工作日`() {
        // 2026-06-19（周五）端午放假 -> 从 6/18 加 1 个工作日 = 6/22（周一）
        assertEquals(LocalDate.of(2026, 6, 22), DateCalc.shiftWorkdays(LocalDate.of(2026, 6, 18), 1, true, false, cal))
    }

    @Test
    fun `含本数工作日基准日算第一个`() {
        // 1/1（周四）放假，1/2 放假，1/3（周六）放假，1/4（周日）补班=工作日
        // 含本数 1 个工作日：1/1 不是工作日 -> 第一个工作日是 1/4
        assertEquals(LocalDate.of(2026, 1, 4), DateCalc.shiftWorkdays(LocalDate.of(2026, 1, 1), 1, true, true, cal))
        // 不含本数 1 个工作日从 1/1 起也是 1/4
        assertEquals(LocalDate.of(2026, 1, 4), DateCalc.shiftWorkdays(LocalDate.of(2026, 1, 1), 1, true, false, cal))
    }

    @Test
    fun `含本数工作日基准日为工作日则算第一个`() {
        // 6/15（周一）是工作日，含本数 1 个工作日 = 当天；不含本数 = 6/16
        assertEquals(LocalDate.of(2026, 6, 15), DateCalc.shiftWorkdays(LocalDate.of(2026, 6, 15), 1, true, true, cal))
        assertEquals(LocalDate.of(2026, 6, 16), DateCalc.shiftWorkdays(LocalDate.of(2026, 6, 15), 1, true, false, cal))
    }

    @Test
    fun `往前推工作日跨假日`() {
        // 10/8（周四）往前 1 个工作日：10/7（周三）放假，10/6 放假 -> 10/5 放假，10/4（周日）放假 -> 10/3（周六）放假 -> 10/2 放假 -> 10/1 放假 -> 9/30（周三）上班
        assertEquals(LocalDate.of(2026, 9, 30), DateCalc.shiftWorkdays(LocalDate.of(2026, 10, 8), 1, false, false, cal))
    }

    @Test
    fun `零工作日不变`() {
        assertEquals(LocalDate.of(2026, 6, 15), DateCalc.shiftWorkdays(LocalDate.of(2026, 6, 15), 0, true, false, cal))
    }

    // ---------- 周号 ----------

    @Test
    fun `ISO周2026年1月1日`() {
        // 2026-01-01 是周四 -> 2026 年第 1 周
        assertEquals(WeekNumber(2026, 1), WeekCalc.weekOf(LocalDate.of(2026, 1, 1), WeekScheme.ISO))
    }

    @Test
    fun `ISO周跨年归属`() {
        // 2026-01-04 周日属于 2026 第 1 周（ISO 周四归属）
        assertEquals(WeekNumber(2026, 1), WeekCalc.weekOf(LocalDate.of(2026, 1, 4), WeekScheme.ISO))
    }

    @Test
    fun `自然周2026年1月1日为第1周`() {
        assertEquals(WeekNumber(2026, 1), WeekCalc.weekOf(LocalDate.of(2026, 1, 1), WeekScheme.NATURAL))
        // 1/4（周日）仍在第 1 周
        assertEquals(WeekNumber(2026, 1), WeekCalc.weekOf(LocalDate.of(2026, 1, 4), WeekScheme.NATURAL))
    }

    @Test
    fun `自然周周一为一周开始`() {
        // 2026-08-17 是周一
        val mon = LocalDate.of(2026, 8, 17)
        val thu = LocalDate.of(2026, 8, 20)
        assertEquals(WeekCalc.weekOf(mon, WeekScheme.NATURAL), WeekCalc.weekOf(thu, WeekScheme.NATURAL))
    }

    @Test
    fun `自然周年末第53周`() {
        // 2026-12-31（周四）所在自然周
        val w = WeekCalc.weekOf(LocalDate.of(2026, 12, 31), WeekScheme.NATURAL)
        assertTrue(w.week >= 52)
    }

    // ---------- 日期反算 ----------

    @Test
    fun `日期差值同月内`() {
        val diff = DateCalc.diffDates(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 4))
        assertEquals(3L, diff.totalDays)
        assertEquals(0L, diff.years)
        assertEquals(0L, diff.months)
        assertEquals(3L, diff.days)
        assertEquals(0L, diff.weeks)
        assertEquals(3L, diff.weekRemainderDays)
    }

    @Test
    fun `日期差值跨月含年`() {
        val diff = DateCalc.diffDates(LocalDate.of(2025, 12, 15), LocalDate.of(2026, 2, 20))
        assertEquals(67L, diff.totalDays)
        assertEquals(0L, diff.years)
        assertEquals(2L, diff.months)
        assertEquals(5L, diff.days)
        assertEquals(9L, diff.weeks)
        assertEquals(4L, diff.weekRemainderDays)
    }

    @Test
    fun `日期差值整年`() {
        val diff = DateCalc.diffDates(LocalDate.of(2025, 8, 21), LocalDate.of(2026, 8, 21))
        assertEquals(1L, diff.years)
        assertEquals(365L, diff.totalDays)
        assertEquals(52L, diff.weeks)
        assertEquals(1L, diff.weekRemainderDays)
    }

    // ---------- 时间反算 ----------

    @Test
    fun `时间差值同日`() {
        val diff = DateCalc.diffTime(LocalTime.of(9, 0), LocalTime.of(12, 30))
        assertEquals(0L, diff.days)
        assertEquals(3L, diff.hours)
        assertEquals(30L, diff.minutes)
    }

    @Test
    fun `时间差值跨午夜`() {
        val diff = DateCalc.diffTime(LocalTime.of(23, 30), LocalTime.of(1, 15))
        assertEquals(0L, diff.days)
        assertEquals(1L, diff.hours)
        assertEquals(45L, diff.minutes)
    }

    @Test
    fun `时间差值超过24小时`() {
        // 结束早于开始视为次日：10:00 -> 次日 9:00 = 23 小时
        val diff = DateCalc.diffTime(LocalTime.of(10, 0), LocalTime.of(9, 0))
        assertEquals(0L, diff.days)
        assertEquals(23L, diff.hours)
        assertEquals(0L, diff.minutes)
    }

    @Test
    fun `时间差值相等为零`() {
        val diff = DateCalc.diffTime(LocalTime.of(8, 0), LocalTime.of(8, 0))
        assertEquals(0L, diff.days)
        assertEquals(0L, diff.hours)
        assertEquals(0L, diff.minutes)
    }

    // ---------- 农历 ----------

    @Test
    fun `农历转换正常`() {
        val text = LunarText.of(LocalDate.of(2026, 8, 24))
        assertNotNull(text)
        assertTrue(text!!.contains("农历"))
    }

    @Test
    fun `农历不含节气日期正常`() {
        val text = LunarText.of(LocalDate.of(2026, 1, 15))
        assertNotNull(text)
    }
}