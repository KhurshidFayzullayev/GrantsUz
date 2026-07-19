package com.example.grantsuz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.grantsuz.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

data class DeadlineInfo(
    val daysLeft: Int,
    val label: String,
    val color: Color,
    val bgColor: Color,
    val isUrgent: Boolean
)

fun calculateDeadline(deadlineStr: String): DeadlineInfo {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val deadline = sdf.parse(deadlineStr) ?: return deadlineExpired()
        val now = System.currentTimeMillis()
        val diff = deadline.time - now
        val daysLeft = TimeUnit.MILLISECONDS.toDays(diff).toInt()

        when {
            daysLeft < 0  -> deadlineExpired()
            daysLeft == 0 -> DeadlineInfo(0,  "Due today!",          Red500,   Red50,   true)
            daysLeft <= 3 -> DeadlineInfo(daysLeft, "$daysLeft days left", Red500, Red50, true)
            daysLeft <= 7 -> DeadlineInfo(daysLeft, "$daysLeft days left", Gold500, Gold100, true)
            daysLeft <= 30 -> DeadlineInfo(daysLeft, "$daysLeft days left", Gold500, Gold100, false)
            else          -> DeadlineInfo(daysLeft, "$daysLeft days left", Green500, Green50, false)
        }
    } catch (e: Exception) {
        DeadlineInfo(0, deadlineStr, Slate500, Slate100, false)
    }
}

private fun deadlineExpired() =
    DeadlineInfo(-1, "Deadline passed", Slate500, Slate100, false)

@Composable
fun DeadlineCountdownBadge(
    deadlineStr: String,
    modifier: Modifier = Modifier
) {
    val info = calculateDeadline(deadlineStr)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(info.bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Outlined.Timer,
                null,
                Modifier.size(11.dp),
                tint = info.color
            )
            Text(
                text = info.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = info.color
            )
        }
    }
}

@Composable
fun DeadlineCountdownBar(
    deadlineStr: String,
    modifier: Modifier = Modifier
) {
    val info = calculateDeadline(deadlineStr)
    if (info.daysLeft < 0) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(info.bgColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Timer, null, Modifier.size(16.dp), tint = info.color)
                Text(
                    "Application Deadline",
                    style = MaterialTheme.typography.labelLarge,
                    color = info.color
                )
            }
            Text(
                info.label,
                style = MaterialTheme.typography.labelLarge,
                color = info.color
            )
        }

        if (info.daysLeft <= 30 && info.daysLeft >= 0) {
            val progress = 1f - (info.daysLeft / 30f).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = info.color,
                trackColor = info.color.copy(alpha = 0.2f)
            )
        }
    }
}