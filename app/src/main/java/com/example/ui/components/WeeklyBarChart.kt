package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.IndigoPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun WeeklyBarChart(
    weeklyData: List<Pair<String, Double>>, // Pair(DayLabel, Amount)
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val maxVal = weeklyData.maxOfOrNull { it.second } ?: 1.0
    val scaleMax = if (maxVal == 0.0) 1.0 else maxVal

    val animatedHeightProgress = remember { Animatable(0f) }

    LaunchedEffect(weeklyData) {
        animatedHeightProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Weekly Spending Trend",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyData.forEach { data ->
                val dayLabel = data.first
                val amount = data.second
                val fraction = (amount / scaleMax).toFloat()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // Small value label on hover or just smaller text
                    if (amount > 0.0) {
                        Text(
                            text = String.format("%s%.0f", currencySymbol, amount),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = "",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Bar Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .weight(1f)
                    ) {
                        val barHeight = size.height * fraction * animatedHeightProgress.value
                        val barWidth = size.width
                        val topLeftY = size.height - barHeight

                        drawRoundRect(
                            color = if (amount > 0.0) IndigoPrimary else Color.LightGray.copy(alpha = 0.2f),
                            topLeft = Offset(0f, topLeftY),
                            size = Size(barWidth, if (amount > 0.0) barHeight else 10f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Day Label
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// Helper to prepare last 7 days data
fun getWeeklySpendingData(transactions: List<com.example.data.TransactionEntity>): List<Pair<String, Double>> {
    val cal = Calendar.getInstance()
    val sdf = SimpleDateFormat("EEE", Locale.getDefault())
    val result = mutableListOf<Pair<String, Double>>()

    // Generate last 7 days
    val days = (0..6).map { offset ->
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, -offset)
        c
    }.reversed()

    for (day in days) {
        val label = sdf.format(day.time)
        val startOfDay = day.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfDay = startOfDay + 24 * 60 * 60 * 1000L

        val totalForDay = transactions.filter {
            it.type == "EXPENSE" && it.dateMillis in startOfDay until endOfDay
        }.sumOf { it.amount }

        result.add(Pair(label, totalForDay))
    }

    return result
}
