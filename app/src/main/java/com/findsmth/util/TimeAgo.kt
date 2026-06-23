package com.findsmth.util

import android.content.Context
import com.findsmth.R
import kotlin.math.abs

fun formatTimeAgo(context: Context, timestamp: Long): String {
    val minutes = abs(System.currentTimeMillis() - timestamp) / 60_000
    return when {
        minutes < 60 -> context.getString(R.string.time_ago_minutes, minutes.coerceAtLeast(1))
        minutes < 60 * 24 -> context.getString(R.string.time_ago_hours, minutes / 60)
        else -> context.getString(R.string.time_ago_days, minutes / (60 * 24))
    }
}
