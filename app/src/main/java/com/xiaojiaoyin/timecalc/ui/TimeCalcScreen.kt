package com.xiaojiaoyin.timecalc.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xiaojiaoyin.timecalc.data.HistoryStore
import com.xiaojiaoyin.timecalc.domain.CalcRecord
import com.xiaojiaoyin.timecalc.domain.DateCalc
import com.xiaojiaoyin.timecalc.domain.RECORD_TIME_FORWARD
import com.xiaojiaoyin.timecalc.domain.RECORD_TIME_REVERSE
import java.time.LocalTime

private const val PICKER_NONE = -1
private const val PICKER_BASE = 0
private const val PICKER_START = 1
private const val PICKER_END = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeCalcScreen(resetTrigger: Int = 0) {
    val context = LocalContext.current
    val historyStore = remember { HistoryStore(context) }

    var forwardMode by rememberSaveable { mutableStateOf(true) }
    var baseMinute by rememberSaveable { mutableIntStateOf(LocalTime.now().let { it.hour * 60 + it.minute }) }
    var startMinute by rememberSaveable { mutableIntStateOf(LocalTime.now().let { it.hour * 60 + it.minute }) }
    var endMinute by rememberSaveable { mutableIntStateOf(LocalTime.now().let { it.hour * 60 + it.minute }) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var unitMinutes by rememberSaveable { mutableLongStateOf(60L) }
    var forward by rememberSaveable { mutableStateOf(true) }
    var pickerTarget by rememberSaveable { mutableIntStateOf(PICKER_NONE) }
    var history by remember { mutableStateOf(historyStore.load()) }
    var lastReset by rememberSaveable { mutableIntStateOf(0) }

    val baseTime = LocalTime.of(baseMinute / 60, baseMinute % 60)
    val startTime = LocalTime.of(startMinute / 60, startMinute % 60)
    val endTime = LocalTime.of(endMinute / 60, endMinute % 60)
    val amount = amountText.toLongOrNull()
    val result = if (forwardMode && amount != null) {
        DateCalc.shiftTime(baseTime, amount, unitMinutes, forward)
    } else null
    val timeDiff = if (!forwardMode) DateCalc.diffTime(startTime, endTime) else null

    fun resetAll() {
        val now = LocalTime.now().let { it.hour * 60 + it.minute }
        baseMinute = now
        startMinute = now
        endMinute = now
        amountText = ""
        unitMinutes = 60L
        forward = true
        forwardMode = true
        pickerTarget = PICKER_NONE
    }

    fun applyRecord(rec: CalcRecord) {
        when (rec.kind) {
            RECORD_TIME_FORWARD -> {
                forwardMode = true
                baseMinute = rec.baseMinute
                amountText = rec.amount.toString()
                unitMinutes = rec.unitMinutes
                forward = rec.forward
            }
            RECORD_TIME_REVERSE -> {
                forwardMode = false
                startMinute = rec.startMinute
                endMinute = rec.endMinute
            }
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
        val a = amount ?: return@LaunchedEffect
        historyStore.add(CalcRecord.timeForward(baseTime, a, unitMinutes, forward, r))
        history = historyStore.load()
    }

    LaunchedEffect(timeDiff) {
        if (!forwardMode && endMinute != startMinute) {
            val d = timeDiff ?: return@LaunchedEffect
            historyStore.add(CalcRecord.timeReverse(startTime, endTime, d))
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
                SectionLabel("基准时间（24小时制）")
                Text(
                    text = "%02d:%02d".format(baseTime.hour, baseTime.minute),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickerTarget = PICKER_BASE }
                )
            }

            SectionCard {
                SectionLabel("推算")
                NumberInputField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "数量"
                )
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = unitMinutes == 60L,
                        onClick = { unitMinutes = 60L },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("小时") }
                    SegmentedButton(
                        selected = unitMinutes == 1L,
                        onClick = { unitMinutes = 1L },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("分钟") }
                }
                DirectionSegmented(
                    forward = forward,
                    onForwardChange = { forward = it },
                    beforeText = "之前",
                    afterText = "之后"
                )
            }

            if (result != null) {
                TimeResultCard(result = result, onSetBase = { baseMinute = result.time.hour * 60 + result.time.minute })
            } else {
                ResultPlaceholder("输入数量后显示结果")
            }
        } else {
            SectionCard {
                SectionLabel("开始时间")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pickerTarget = PICKER_START },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%02d:%02d".format(startTime.hour, startTime.minute),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "点击选择",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SectionCard {
                SectionLabel("结束时间（早于开始按次日算）")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pickerTarget = PICKER_END },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%02d:%02d".format(endTime.hour, endTime.minute),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "点击选择",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (timeDiff != null) {
                TimeReverseCard(timeDiff)
            }
        }

        HistorySection(
            history = history.filter { it.kind.startsWith("TIME_") },
            onApply = ::applyRecord,
            onClear = {
                historyStore.clear()
                history = emptyList()
            }
        )
    }

    if (pickerTarget != PICKER_NONE) {
        val initial = when (pickerTarget) {
            PICKER_BASE -> baseMinute
            PICKER_START -> startMinute
            else -> endMinute
        }
        val timeState = rememberTimePickerState(
            initialHour = initial / 60,
            initialMinute = initial % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { pickerTarget = PICKER_NONE },
            confirmButton = {
                TextButton(onClick = {
                    val minute = timeState.hour * 60 + timeState.minute
                    when (pickerTarget) {
                        PICKER_BASE -> baseMinute = minute
                        PICKER_START -> startMinute = minute
                        else -> endMinute = minute
                    }
                    pickerTarget = PICKER_NONE
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { pickerTarget = PICKER_NONE }) { Text("取消") }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}