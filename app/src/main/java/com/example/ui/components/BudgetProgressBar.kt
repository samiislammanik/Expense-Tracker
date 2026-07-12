package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.IndigoPrimary

@Composable
fun BudgetProgressBar(
    category: String,
    spent: Double,
    limit: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val progressFraction = if (limit > 0.0) (spent / limit).toFloat() else 0f
    val animatedProgress by animateFloatAsState(targetValue = progressFraction.coerceAtMost(1f))

    val progressColor = when {
        progressFraction > 1.0f -> CoralExpense
        progressFraction > 0.75f -> AmberWarning
        else -> IndigoPrimary
    }

    val remaining = limit - spent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = String.format("%s%.2f / %s%.2f", currencySymbol, spent, currencySymbol, limit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth(),
                color = progressColor,
                trackColor = Color.Transparent,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (progressFraction > 1f) {
                Text(
                    text = String.format("Exceeded by %s%.2f!", currencySymbol, spent - limit),
                    style = MaterialTheme.typography.labelSmall,
                    color = CoralExpense,
                    fontSize = 10.sp
                )
            } else {
                Text(
                    text = String.format("Remaining: %s%.2f", currencySymbol, remaining),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = String.format("%.0f%% Used", progressFraction * 100),
                style = MaterialTheme.typography.labelSmall,
                color = if (progressFraction > 1f) CoralExpense else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}
