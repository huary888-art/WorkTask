package com.dq.work_task.ui

import java.text.SimpleDateFormat
import java.util.*

// 时间格式化工具函数
fun formatTime(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        "未知时间"
    }
}