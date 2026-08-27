package com.xiaojiaoyin.timecalc.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.xiaojiaoyin.timecalc.domain.DateDiff
import com.xiaojiaoyin.timecalc.domain.DateResult
import com.xiaojiaoyin.timecalc.domain.TimeDiff
import com.xiaojiaoyin.timecalc.domain.TimeResult
import com.xiaojiaoyin.timecalc.domain.WeekNumber
import com.xiaojiaoyin.timecalc.domain.WeekScheme
import com.xiaojiaoyin.timecalc.ui.theme.Gold

/** 输入卡片容器 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            content()
        }
    }
}

/** 区块标题 */
@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** 数字输入框：仅允许整数 */
@Composable
fun NumberInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    maxDigits: Int = 7
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it.isDigit() }.take(maxDigits)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth()
    )
}

/** 前 / 后方向选择 */
@Composable
fun DirectionSegmented(
    forward: Boolean,
    onForwardChange: (Boolean) -> Unit,
    beforeText: String,
    afterText: String,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = !forward,
            onClick = { onForwardChange(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
        ) { Text(beforeText) }
        SegmentedButton(
            selected = forward,
            onClick = { onForwardChange(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
        ) { Text(afterText) }
    }
}

/** 二选一切换 */
@Composable
fun TwoWaySegmented(
    first: Boolean,
    onFirstChange: (Boolean) -> Unit,
    firstText: String,
    secondText: String,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = first,
            onClick = { onFirstChange(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
        ) { Text(firstText) }
        SegmentedButton(
            selected = !first,
            onClick = { onFirstChange(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
        ) { Text(secondText) }
    }
}

/** 无输入时的占位提示 */
@Composable
fun ResultPlaceholder(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            Modifier.padding(vertical = 28.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 结果卡底部的次信息行 */
@Composable
private fun ResultSubLine(text: String, alpha: Float = 0.75f) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = alpha)
    )
}

/** 日期推算结果卡片（含周号、农历、设为基准） */
@Composable
fun DateResultCard(
    result: DateResult,
    lunarText: String?,
    weekNumber: WeekNumber,
    weekScheme: WeekScheme,
    onToggleWeekScheme: () -> Unit,
    onSetBase: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            Modifier.padding(vertical = 20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "%d年%d月%d日".format(result.date.year, result.date.monthValue, result.date.dayOfMonth),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            ResultSubLine("${result.weekday} · 第${result.quarter}季度")
            if (lunarText != null) {
                ResultSubLine(lunarText, alpha = 0.85f)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = weekNumber.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                TextButton(onClick = onToggleWeekScheme) {
                    Text(
                        text = if (weekScheme == WeekScheme.ISO) "ISO周口径" else "自然周口径",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            TextButton(onClick = onSetBase) { Text("设为基准") }
        }
    }
}

/** 时间推算结果卡片 */
@Composable
fun TimeResultCard(result: TimeResult, onSetBase: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            Modifier.padding(vertical = 20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "%02d:%02d".format(result.time.hour, result.time.minute),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = dayOffsetLabel(result.dayOffset),
                style = MaterialTheme.typography.labelLarge,
                color = if (result.dayOffset == 0L) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f) else Gold
            )
            TextButton(onClick = onSetBase) { Text("设为基准") }
        }
    }
}

/** 日期反算结果卡片 */
@Composable
fun DateReverseCard(diff: DateDiff) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            Modifier.padding(vertical = 24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = formatDateDiff(diff),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            ResultSubLine("共 ${diff.totalDays} 天 · ${diff.weeks} 周余 ${diff.weekRemainderDays} 天")
        }
    }
}

/** 时间反算结果卡片 */
@Composable
fun TimeReverseCard(diff: TimeDiff) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            Modifier.padding(vertical = 24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = diff.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            ResultSubLine("结束早于开始按次日算")
        }
    }
}

internal fun dayOffsetLabel(offset: Long): String = when {
    offset == 0L -> "当天"
    offset > 0L -> "+${offset}天"
    else -> "${offset}天"
}

internal fun formatDateDiff(diff: DateDiff): String {
    val parts = mutableListOf<String>()
    if (diff.years > 0) parts += "${diff.years}年"
    if (diff.months > 0) parts += "${diff.months}个月"
    if (diff.days > 0 || parts.isEmpty()) parts += "${diff.days}天"
    return parts.joinToString("")
}