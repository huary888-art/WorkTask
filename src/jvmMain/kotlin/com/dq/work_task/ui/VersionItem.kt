package com.dq.work_task.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dq.work_task.data.Version

@Composable
fun VersionItem(
    version: Version,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 版本项的布局
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 12.dp)
            .background(
                if (isSelected) Color.Blue.copy(alpha = 0.1f) else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 版本图标
        Icon(
            painter = painterResource("codio.svg"), // 需要添加相应图标资源
            contentDescription = "版本图标",
            modifier = Modifier.size(16.dp),
            tint = if (isSelected) Color.Blue else Color.Gray
        )

        Spacer(modifier = Modifier.width(8.dp))
        // 版本信息
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = version.name,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.Blue else Color.Black
            )
            Text(
                text = "功能点: ${version.records.size}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        // 选中指示器
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "已选中",
                tint = Color.Blue,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}