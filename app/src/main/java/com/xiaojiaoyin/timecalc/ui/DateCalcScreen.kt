package com.xiaojiaoyin.timecalc.ui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xiaojiaoyin.timecalc.data.HistoryStore
import com.xiaojiaoyin.timecalc.data.HolidayStore
import com.xiaojiaoyin.timecalc.domain.CalcRecord
import com.xiaojiaoyin.timecalc.domain.DateCalc
import com.xiaojiaoyin.timecalc.domain.DateResult
import com.xiaojiaoyin.timecalc.domain.LunarText
import com.xiaojiaoyin.timecalc.domain.RECORD_DATE_FORWARD
import com.xiaojiaoyin.timecalc.domain.RECORD_DATE_REVERSE
import com.xiaojiaoyin.timecalc.domain.WeekCalc
import com.xiaojiaoyin.timecalc.domain.WeekScheme
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val MILLIS_PER_DAY = 86_400_000L
private const val PICKER_NONE = -1
private const val PICKER_BASE = 0
private const val PICKER_START = 1
private const val PICKER_END = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateCalcScreen(resetTrigger: Int = 0) {
    val context = LocalContext.current
    val store = remember { HolidayStore(context) }
    val historyStore = remember { HistoryStore(context) }
    val prefs = remember {
        context.getSharedPreferences("timecalc", Context.MODE_PRIVATE)
    }

    var forwardMode by rememberSaveable { mutableStateOf(true) }
    var baseDateEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var startEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var endEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var daysText by rememberSaveable { mutableStateOf("") }
    var forward by rememberSaveable { mutableStateOf(true) }
    var inclusive by rememberSaveable { mutableStateOf(false) }
    var unitWorkdays by rememberSaveable { mutableStateOf(false) }
    var pickerTarget by remember { mutableStateOf(PICKER_NONE) }
    var history by remember { mutableStateOf(historyStore.load()) }
    var lastReset by rememberSaveable { mutableIntStateOf(0) }

    var weekScheme by remember {
        mutableStateOf(
            runCatching { WeekScheme.valueOf(prefs.getString("weekScheme", WeekScheme.ISO.name)!!) }
                .getOrDefault(WeekScheme.ISO)
        )
    }

    var calendar by remember { mutableStateOf(store.loadCalendar()) }
    var refreshing by rememberSaveable { mutableStateOf(false) }
    var refreshMsg by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val baseDate = LocalDate.ofEpochDay(baseDateEpoch)
    val startDate = LocalDate.ofEpochDay(startEpoch)
    val endDate = LocalDate.ofEpochDay(endEpoch)
    val days = daysText.toLongOrNull()

    val result: DateResult? = if (forwardMode && days != null) {
        if (unitWorkdays) {
            val d = DateCalc.shiftWorkdays(baseDate, days, forward, inclusive, calendar)
            DateResult(d, DateCalc.weekdayCn(d), DateCalc.quarterOf(d))
        } else {
            DateCalc.calcDate(baseDate, days, forward, inclusive)
        }
    } else null

    val dateDiff = if (!forwardMode && !endDate.isBefore(startDate)) DateCalc.diffDates(startDate, endDate) else null

    fun resetAll() {
        baseDateEpoch = LocalDate.now().toEpochDay()
        startEpoch = LocalDate.now().toEpochDay()
        endEpoch = LocalDate.now().toEpochDay()
        daysText = ""
        forward = true
        inclusive = false
        unitWorkdays = false
        forwardMode = true
        pickerTarget = PICKER_NONE
    }

    fun applyRecord(rec: CalcRecord) {
        when (rec.kind) {
            RECORD_DATE_FORWARD -> {
                forwardMode = true
                baseDateEpoch = rec.baseDateEpoch
                daysText = rec.days.toString()
                forward = rec.forward
                inclusive = rec.inclusive
                unitWorkdays = rec.unitWorkdays
            }
            RECORD_DATE_REVERSE -> {
                forwardMode = false
                startEpoch = rec.startEpoch
                endEpoch = rec.endEpoch
            }
        }
    }

    fun toggleWeekScheme() {
        weekScheme = if (weekScheme == WeekScheme.ISO) WeekScheme.NATURAL else WeekScheme.ISO
        prefs.edit().putString("weekScheme", weekScheme.name).apply()
    }

    fun refreshHolidays() {
        if (refreshing) return
        scope.launch {
            refreshing = true
            val r = store.refresh()
            calendar = store.loadCalendar()
            val years = calendar.coveredYears()
            refreshMsg = when {
                r.updated > 0 && years != null -> "节假日已更新（${years.first}-${years.second}年）"
                else -> "暂无更新（网络不可用或已是最新）"
            }
            refreshing = false
        }
    }

    LaunchedEffect(resetTrigger) {
        if (resetTrigger > lastReset) {
            lastReset = resetTrigger
            resetAll()
        }
    }

    LaunchedEffect(result) {
        val r = result ?: return@LaunchedEffect
        val d = days ?: return@LaunchedEffect
        historyStore.add(CalcRecord.dateForward(baseDate, d, forward, inclusive, unitWorkdays, r.date))
        history = historyStore.load()
    }

    LaunchedEffect(dateDiff) {
        if (!forwardMode && endDate.isAfter(startDate)) {
            val d = dateDiff ?: return@LaunchedEffect
            historyStore.add(CalcRecord.dateReverse(startDate, endDate, d))
            history = historyStore.load()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TwoWaySegmented(
            first = forwardMode,
            onFirstChange = { forwardMode = it },
            firstText = "正推",
            secondText = "反算"
        )

        if (forwardMode) {
            SectionCard {
                SectionLabel("基准日期")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pickerTarget = PICKER_BASE },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%d年%d月%d日".format(baseDate.year, baseDate.monthValue, baseDate.dayOfMonth),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = DateCalc.weekdayCn(baseDate),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            SectionCard {
                SectionLabel("推算")
                NumberInputField(
                    value = daysText,
                    onValueChange = { daysText = it },
                    label = if (unitWorkdays) "工作日数" else "天数",
                    maxDigits = if (unitWorkdays) 4 else 7
                )
                TwoWaySegmented(
                    first = !unitWorkdays,
                    onFirstChange = { unitWorkdays = !it },
                    firstText = "自然日",
                    secondText = "工作日"
                )
                DirectionSegmented(
                    forward = forward,
                    onForwardChange = { forward = it },
                    beforeText = "之前",
                    afterText = "之后"
                )
                TwoWaySegmented(
                    first = !inclusive,
                    onFirstChange = { inclusive = !it },
                    firstText = "不含本数",
                    secondText = "含本数"
                )
                Text(
                    text = "含本数：基准日算第 1 天（如 1月1日 3天后 = 1月3日）；工作日跳过周末与法定假日，调休补班算工作日",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    val covered = calendar.coveredYears()
                    val dataText = if (covered != null) "节假日数据：${covered.first}-${covered.second}年" else "节假日数据：无"
                    val statusText = if (refreshing) "更新中…" else (refreshMsg ?: dataText)
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = ::refreshHolidays, enabled = !refreshing) {
                        Text("更新节假日数据")
                    }
                }
            }

            if (result != null) {
                val weekNumber = WeekCalc.weekOf(result.date, weekScheme)
                val lunarText = LunarText.of(result.date)
                DateResultCard(
                    result = result,
                    lunarText = lunarText,
                    weekNumber = weekNumber,
                    weekScheme = weekScheme,
                    onToggleWeekScheme = ::toggleWeekScheme,
                    onSetBase = { baseDateEpoch = result.date.toEpochDay() }
                )
            } else {
                ResultPlaceholder("输入天数后显示结果")
            }
        } else {
            SectionCard {
                SectionLabel("开始日期")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pickerTarget = PICKER_START },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%d年%d月%d日".format(startDate.year, startDate.monthValue, startDate.dayOfMonth),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = DateCalc.weekdayCn(startDate),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            SectionCard {
                SectionLabel("结束日期")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pickerTarget = PICKER_END },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%d年%d月%d日".format(endDate.year, endDate.monthValue, endDate.dayOfMonth),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = DateCalc.weekdayCn(endDate),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (endDate.isBefore(startDate)) {
                ResultPlaceholder("开始日期不能晚于结束日期")
            } else if (dateDiff != null) {
                DateReverseCard(dateDiff)
            }
        }

        HistorySection(
            history = history.filter { it.kind.startsWith("DATE_") },
            onApply = ::applyRecord,
            onClear = {
                historyStore.clear()
                history = emptyList()
            }
        )
    }

    if (pickerTarget != PICKER_NONE) {
        val initial = when (pickerTarget) {
            PICKER_BASE -> baseDateEpoch
            PICKER_START -> startEpoch
            else -> endEpoch
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { pickerTarget = PICKER_NONE },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { ms ->
                        val epoch = ms / MILLIS_PER_DAY
                        when (pickerTarget) {
                            PICKER_BASE -> baseDateEpoch = epoch
                            PICKER_START -> startEpoch = epoch
                            else -> endEpoch = epoch
                        }
                    }
                    pickerTarget = PICKER_NONE
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { pickerTarget = PICKER_NONE }) { Text("取消") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** 最近推算记录列表，点击回填参数 */
@Composable
fun HistorySection(
    history: List<CalcRecord>,
    onApply: (CalcRecord) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        SectionLabel("最近推算")
        if (history.isEmpty()) {
            Text(
                "暂无记录",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            history.forEach { rec ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onApply(rec) }
                        .padding(vertical = 6.dp)
                ) {
                    Text(rec.resultText, style = MaterialTheme.typography.titleMedium)
                    Text(
                        rec.paramsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = onClear) { Text("清空历史") }
        }
    }
}