package com.xiaojiaoyin.timecalc.domain

import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

/** 推算记录类型 */
const val RECORD_DATE_FORWARD = "DATE_FORWARD"
const val RECORD_DATE_REVERSE = "DATE_REVERSE"
const val RECORD_TIME_FORWARD = "TIME_FORWARD"
const val RECORD_TIME_REVERSE = "TIME_REVERSE"

/**
 * 一次推算记录。按 kind 使用对应参数字段，用于历史回填。
 * 结果与参数各自存展示文本，历史列表直接展示。
 */
data class CalcRecord(
    val kind: String,
    val resultText: String,
    val paramsText: String,
    val baseDateEpoch: Long = 0,
    val days: Long = 0,
    val forward: Boolean = true,
    val inclusive: Boolean = false,
    val unitWorkdays: Boolean = false,
    val startEpoch: Long = 0,
    val endEpoch: Long = 0,
    val baseMinute: Int = 0,
    val amount: Long = 0,
    val unitMinutes: Long = 60,
    val startMinute: Int = 0,
    val endMinute: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) {

    /** 同参数去重标识 */
    val signature: String
        get() = when (kind) {
            RECORD_DATE_FORWARD -> "$kind|$baseDateEpoch|$days|$forward|$inclusive|$unitWorkdays"
            RECORD_DATE_REVERSE -> "$kind|$startEpoch|$endEpoch"
            RECORD_TIME_FORWARD -> "$kind|$baseMinute|$amount|$unitMinutes|$forward"
            RECORD_TIME_REVERSE -> "$kind|$startMinute|$endMinute"
            else -> "$kind|$timestamp"
        }

    fun toJson(): JSONObject = JSONObject()
        .put("kind", kind)
        .put("resultText", resultText)
        .put("paramsText", paramsText)
        .put("baseDateEpoch", baseDateEpoch)
        .put("days", days)
        .put("forward", forward)
        .put("inclusive", inclusive)
        .put("unitWorkdays", unitWorkdays)
        .put("startEpoch", startEpoch)
        .put("endEpoch", endEpoch)
        .put("baseMinute", baseMinute)
        .put("amount", amount)
        .put("unitMinutes", unitMinutes)
        .put("startMinute", startMinute)
        .put("endMinute", endMinute)
        .put("timestamp", timestamp)

    companion object {
        fun fromJson(o: JSONObject): CalcRecord = CalcRecord(
            kind = o.getString("kind"),
            resultText = o.getString("resultText"),
            paramsText = o.getString("paramsText"),
            baseDateEpoch = o.optLong("baseDateEpoch"),
            days = o.optLong("days"),
            forward = o.optBoolean("forward"),
            inclusive = o.optBoolean("inclusive"),
            unitWorkdays = o.optBoolean("unitWorkdays"),
            startEpoch = o.optLong("startEpoch"),
            endEpoch = o.optLong("endEpoch"),
            baseMinute = o.optInt("baseMinute"),
            amount = o.optLong("amount"),
            unitMinutes = o.optLong("unitMinutes"),
            startMinute = o.optInt("startMinute"),
            endMinute = o.optInt("endMinute"),
            timestamp = o.optLong("timestamp")
        )

        private fun fmtDate(d: LocalDate): String = "%d年%d月%d日".format(d.year, d.monthValue, d.dayOfMonth)

        fun dateForward(
            base: LocalDate,
            days: Long,
            forward: Boolean,
            inclusive: Boolean,
            unitWorkdays: Boolean,
            result: LocalDate
        ): CalcRecord {
            val unit = if (unitWorkdays) "工作日" else "天"
            val dir = if (forward) "后" else "前"
            val inc = if (inclusive) "含本数" else "不含本数"
            return CalcRecord(
                kind = RECORD_DATE_FORWARD,
                resultText = "${fmtDate(result)} ${DateCalc.weekdayCn(result)}",
                paramsText = "${fmtDate(base)} ${days}${unit}$dir · $inc",
                baseDateEpoch = base.toEpochDay(),
                days = days,
                forward = forward,
                inclusive = inclusive,
                unitWorkdays = unitWorkdays
            )
        }

        fun dateReverse(start: LocalDate, end: LocalDate, diff: DateDiff): CalcRecord = CalcRecord(
            kind = RECORD_DATE_REVERSE,
            resultText = "${diff.years}年${diff.months}个月${diff.days}天（共${diff.totalDays}天 · ${diff.weeks}周余${diff.weekRemainderDays}天）",
            paramsText = "${fmtDate(start)} → ${fmtDate(end)}",
            startEpoch = start.toEpochDay(),
            endEpoch = end.toEpochDay()
        )

        fun timeForward(
            base: LocalTime,
            amount: Long,
            unitMinutes: Long,
            forward: Boolean,
            result: TimeResult
        ): CalcRecord {
            val unit = if (unitMinutes == 60L) "小时" else "分钟"
            val dir = if (forward) "后" else "前"
            val offset = dayOffsetCn(result.dayOffset)
            return CalcRecord(
                kind = RECORD_TIME_FORWARD,
                resultText = "%02d:%02d $offset".format(result.time.hour, result.time.minute),
                paramsText = "%02d:%02d ${amount}$unit$dir".format(base.hour, base.minute),
                baseMinute = base.hour * 60 + base.minute,
                amount = amount,
                unitMinutes = unitMinutes,
                forward = forward
            )
        }

        fun timeReverse(start: LocalTime, end: LocalTime, diff: TimeDiff): CalcRecord = CalcRecord(
            kind = RECORD_TIME_REVERSE,
            resultText = diff.toString(),
            paramsText = "%02d:%02d → %02d:%02d".format(start.hour, start.minute, end.hour, end.minute),
            startMinute = start.hour * 60 + start.minute,
            endMinute = end.hour * 60 + end.minute
        )

        private fun dayOffsetCn(offset: Long): String = when {
            offset == 0L -> "当天"
            offset > 0L -> "+${offset}天"
            else -> "${offset}天"
        }
    }
}