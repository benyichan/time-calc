package com.xiaojiaoyin.timecalc

import com.xiaojiaoyin.timecalc.domain.DateCalc
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class DateCalcTest {

    // ---------- 星期（周一为一周第一天） ----------

    @Test
    fun `2026-08-21是星期五`() {
        assertEquals("星期五", DateCalc.weekdayCn(LocalDate.of(2026, 8, 21)))
    }

    @Test
    fun `2026-08-17是星期一`() {
        assertEquals("星期一", DateCalc.weekdayCn(LocalDate.of(2026, 8, 17)))
    }

    @Test
    fun `2026-08-23是星期日`() {
        assertEquals("星期日", DateCalc.weekdayCn(LocalDate.of(2026, 8, 23)))
    }

    // ---------- 季度（1~3月=Q1） ----------

    @Test
    fun `季度边界`() {
        assertEquals(1, DateCalc.quarterOf(LocalDate.of(2026, 1, 1)))
        assertEquals(1, DateCalc.quarterOf(LocalDate.of(2026, 3, 31)))
        assertEquals(2, DateCalc.quarterOf(LocalDate.of(2026, 4, 1)))
        assertEquals(3, DateCalc.quarterOf(LocalDate.of(2026, 9, 30)))
        assertEquals(4, DateCalc.quarterOf(LocalDate.of(2026, 12, 31)))
    }

    // ---------- 日期推算 ----------

    @Test
    fun `月末进位`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 31), 1, true)
        assertEquals(LocalDate.of(2026, 2, 1), r.date)
    }

    @Test
    fun `平年2月28加一天到3月1`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 2, 28), 1, true)
        assertEquals(LocalDate.of(2026, 3, 1), r.date)
    }

    @Test
    fun `闰年2月28加一天到2月29`() {
        val r = DateCalc.calcDate(LocalDate.of(2024, 2, 28), 1, true)
        assertEquals(LocalDate.of(2024, 2, 29), r.date)
    }

    @Test
    fun `跨年`() {
        val r = DateCalc.calcDate(LocalDate.of(2025, 12, 31), 1, true)
        assertEquals(LocalDate.of(2026, 1, 1), r.date)
        assertEquals("星期四", r.weekday)
        assertEquals(1, r.quarter)
    }

    @Test
    fun `往前推跨月`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 3, 1), 1, false)
        assertEquals(LocalDate.of(2026, 2, 28), r.date)
    }

    @Test
    fun `零天偏移不变`() {
        val base = LocalDate.of(2026, 8, 21)
        val after = DateCalc.calcDate(base, 0, true)
        val before = DateCalc.calcDate(base, 0, false)
        assertEquals(base, after.date)
        assertEquals(base, before.date)
    }

    // ---------- 含本数 ----------

    @Test
    fun `不含本数1月1日3天后是1月4日`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 1), 3, true, inclusive = false)
        assertEquals(LocalDate.of(2026, 1, 4), r.date)
    }

    @Test
    fun `含本数1月1日3天后是1月3日`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 1), 3, true, inclusive = true)
        assertEquals(LocalDate.of(2026, 1, 3), r.date)
    }

    @Test
    fun `含本数往前1月5日3天前是1月3日`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 5), 3, false, inclusive = true)
        assertEquals(LocalDate.of(2026, 1, 3), r.date)
    }

    @Test
    fun `不含本数往前1月5日3天前是1月2日`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 5), 3, false, inclusive = false)
        assertEquals(LocalDate.of(2026, 1, 2), r.date)
    }

    @Test
    fun `含本数1天是当天`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 1), 1, true, inclusive = true)
        assertEquals(LocalDate.of(2026, 1, 1), r.date)
    }

    @Test
    fun `含本数0天不越界`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 1, 1), 0, true, inclusive = true)
        assertEquals(LocalDate.of(2026, 1, 1), r.date)
    }

    @Test
    fun `大跨度推算`() {
        val r = DateCalc.calcDate(LocalDate.of(2026, 8, 21), 10000, true)
        assertEquals(LocalDate.of(2054, 1, 6), r.date)
    }

    // ---------- 时间推算（24小时制） ----------

    @Test
    fun `同日内加分钟`() {
        val r = DateCalc.shiftTime(LocalTime.of(9, 30), 90, 1, true)
        assertEquals(LocalTime.of(11, 0), r.time)
        assertEquals(0L, r.dayOffset)
    }

    @Test
    fun `跨午夜进位到次日`() {
        val r = DateCalc.shiftTime(LocalTime.of(23, 30), 40, 1, true)
        assertEquals(LocalTime.of(0, 10), r.time)
        assertEquals(1L, r.dayOffset)
    }

    @Test
    fun `往前推跨午夜退到前一日`() {
        val r = DateCalc.shiftTime(LocalTime.of(0, 10), 40, 1, false)
        assertEquals(LocalTime.of(23, 30), r.time)
        assertEquals(-1L, r.dayOffset)
    }

    @Test
    fun `加小时跨天`() {
        val r = DateCalc.shiftTime(LocalTime.of(12, 0), 13, 60, true)
        assertEquals(LocalTime.of(1, 0), r.time)
        assertEquals(1L, r.dayOffset)
    }

    @Test
    fun `减小时跨天`() {
        val r = DateCalc.shiftTime(LocalTime.of(12, 0), 13, 60, false)
        assertEquals(LocalTime.of(23, 0), r.time)
        assertEquals(-1L, r.dayOffset)
    }

    @Test
    fun `整点边界2400归零`() {
        val r = DateCalc.shiftTime(LocalTime.of(22, 0), 120, 1, true)
        assertEquals(LocalTime.of(0, 0), r.time)
        assertEquals(1L, r.dayOffset)
    }

    @Test
    fun `多天跨越`() {
        val r = DateCalc.shiftTime(LocalTime.of(10, 0), 3000, 1, true)
        assertEquals(LocalTime.of(12, 0), r.time)
        assertEquals(2L, r.dayOffset)
    }

    @Test
    fun `负方向多天跨越`() {
        val r = DateCalc.shiftTime(LocalTime.of(10, 0), 3000, 1, false)
        assertEquals(LocalTime.of(8, 0), r.time)
        assertEquals(-2L, r.dayOffset)
    }

    @Test
    fun `零偏移不变`() {
        val r = DateCalc.shiftTime(LocalTime.of(8, 15), 0, 60, true)
        assertEquals(LocalTime.of(8, 15), r.time)
        assertEquals(0L, r.dayOffset)
    }
}
