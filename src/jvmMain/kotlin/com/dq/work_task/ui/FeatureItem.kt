package com.dq.work_task.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dq.work_task.data.FeatureRecord
import com.dq.work_task.data.FeatureStatus

@Composable
fun FeatureItem(
    feature: FeatureRecord,
    onFeatureClick: (FeatureRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    // 添加调试日志
    println("FeatureItem 被渲染: ${feature.title} - ${feature.status}")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onFeatureClick(feature) },
        elevation = 2.dp,
        backgroundColor = when (feature.status) {
            FeatureStatus.COMPLETED -> Color(0xFFE8F5E9) // 绿色背景
            FeatureStatus.IN_PROGRESS -> Color(0xFFE3F2FD) // 蓝色背景
            FeatureStatus.NOT_STARTED -> Color(0xFFF5F5F5) // 灰色背景
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 标题行
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feature.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // 状态标签
                Box(
                    modifier = Modifier
                        .background(
                            when (feature.status) {
                                FeatureStatus.COMPLETED -> Color(0xFF4CAF50)
                                FeatureStatus.IN_PROGRESS -> Color(0xFF2196F3)
                                FeatureStatus.NOT_STARTED -> Color(0xFF9E9E9E)
                            },
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (feature.status) {
                            FeatureStatus.COMPLETED -> "已完成"
                            FeatureStatus.IN_PROGRESS -> "进行中"
                            FeatureStatus.NOT_STARTED -> "未开始"
                        },
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }

            // 内容预览
            if (feature.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = feature.content,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 底部信息
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "类型: ${feature.type}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = "更新: ${formatTime(feature.modifyTime)}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
