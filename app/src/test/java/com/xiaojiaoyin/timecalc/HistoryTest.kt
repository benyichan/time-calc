package com.xiaojiaoyin.timecalc

import com.xiaojiaoyin.timecalc.data.HistoryLogic
import com.xiaojiaoyin.timecalc.domain.CalcRecord
import com.xiaojiaoyin.timecalc.domain.DateCalc
import com.xiaojiaoyin.timecalc.domain.RECORD_DATE_FORWARD
import com.xiaojiaoyin.timecalc.domain.RECORD_TIME_FORWARD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class HistoryTest {

    private fun rec(baseEpoch: Long, days: Long, forward: Boolean = true) = CalcRecord(
        kind = RECORD_DATE_FORWARD,
        resultText = "result",
        paramsText = "params",
        baseDateEpoch = baseEpoch,
        days = days,
        forward = forward
    )

    // ---------- HistoryLogic 去重 + 截断 ----------

    @Test
    fun `同参数去重并置顶`() {
        val a = rec(10, 3)
        val b = rec(20, 5)
        val c = rec(10, 3)
        val list = HistoryLogic.merge(listOf(a, b), c, 10)
        assertEquals(2, list.size)
        assertEquals(c, list[0])
        assertEquals(b, list[1])
    }

    @Test
    fun `不同参数追加到头部`() {
        val a = rec(10, 3)
        val b = rec(20, 5)
        val list = HistoryLogic.merge(listOf(a), b, 10)
        assertEquals(2, list.size)
        assertEquals(b, list[0])
        assertEquals(a, list[1])
    }

    @Test
    fun `超过上限截断到10条`() {
        var list = emptyList<CalcRecord>()
        for (i in 1..15) {
            list = HistoryLogic.merge(list, rec(i.toLong(), 1), 10)
        }
        assertEquals(10, list.size)
        assertEquals(15L, list.first().baseDateEpoch)
    }

    @Test
    fun `签名区分不同偏移`() {
        val a = rec(10, 3)
        val b = rec(10, 5)
        assertTrue(a.signature != b.signature)
    }

    @Test
    fun `签名区分含本数与方向`() {
        val a = rec(10, 3, forward = true)
        val b = rec(10, 3, forward = false)
        val c = CalcRecord(
            kind = RECORD_DATE_FORWARD,
            resultText = "r",
            paramsText = "p",
            baseDateEpoch = 10,
            days = 3,
            inclusive = true
        )
        assertTrue(a.signature != b.signature)
        assertTrue(a.signature != c.signature)
    }

    @Test
    fun `时间与日期记录签名不同`() {
        val date = CalcRecord(
            kind = RECORD_DATE_FORWARD,
            resultText = "r",
            paramsText = "p",
            baseDateEpoch = 10,
            days = 3
        )
        val time = CalcRecord(
            kind = RECORD_TIME_FORWARD,
            resultText = "r",
            paramsText = "p",
            baseMinute = 10,
            amount = 3,
            unitMinutes = 60
        )
        assertTrue(date.signature != time.signature)
    }

    // ---------- CalcRecord label 生成 ----------

    @Test
    fun `日期正推记录文本`() {
        val rec = CalcRecord.dateForward(
            base = LocalDate.of(2026, 1, 1),
            days = 3,
            forward = true,
            inclusive = false,
            unitWorkdays = false,
            result = LocalDate.of(2026, 1, 4)
        )
        assertEquals("2026年1月4日 星期日", rec.resultText)
        assertEquals("2026年1月1日 3天后 · 不含本数", rec.paramsText)
    }

    @Test
    fun `工作日含本数记录文本`() {
        val rec = CalcRecord.dateForward(
            base = LocalDate.of(2026, 6, 15),
            days = 2,
            forward = false,
            inclusive = true,
            unitWorkdays = true,
            result = LocalDate.of(2026, 6, 12)
        )
        assertEquals("2026年6月12日 星期五", rec.resultText)
        assertEquals("2026年6月15日 2工作日前 · 含本数", rec.paramsText)
    }

    @Test
    fun `时间正推记录文本含跨天`() {
        val result = DateCalc.shiftTime(LocalTime.of(23, 30), 40, 1, true)
        val rec = CalcRecord.timeForward(LocalTime.of(23, 30), 40, 1, true, result)
        assertEquals("00:10 +1天", rec.resultText)
        assertEquals("23:30 40分钟后", rec.paramsText)
    }

    @Test
    fun `时间反算记录文本`() {
        val diff = DateCalc.diffTime(LocalTime.of(23, 30), LocalTime.of(1, 15))
        val rec = CalcRecord.timeReverse(LocalTime.of(23, 30), LocalTime.of(1, 15), diff)
        assertEquals("1 小时 45 分钟", rec.resultText)
        assertEquals("23:30 → 01:15", rec.paramsText)
    }
}