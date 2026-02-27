package com.dq.work_task.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.rememberDialogState
import com.dq.work_task.data.FeatureRecord
import com.dq.work_task.data.FeatureStatus
import java.util.*

@Composable
fun FeatureDetailDialog(
    feature: FeatureRecord?,
    onSave: (FeatureRecord) -> Unit,
    onDelete: (FeatureRecord) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(feature?.title ?: "") }
    var content by remember { mutableStateOf(feature?.content ?: "") }
    var type by remember { mutableStateOf(feature?.type ?: "") }
    var status by remember { mutableStateOf(feature?.status ?: FeatureStatus.NOT_STARTED) }

    Dialog(
        onCloseRequest = onDismiss,
        state = rememberDialogState(size = DpSize(600.dp, 500.dp))
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            elevation = 10.dp,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    if (feature == null) "新建功能点" else "编辑功能点",
                    style = MaterialTheme.typography.h5
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 表单字段
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("内容") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row {
                    OutlinedTextField(
                        value = type,
                        onValueChange = { type = it },
                        label = { Text("类型") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    var expanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = when (status) {
                                FeatureStatus.NOT_STARTED -> "未开始"
                                FeatureStatus.IN_PROGRESS -> "进行中"
                                FeatureStatus.COMPLETED -> "已完成"
                            },
                            onValueChange = { },
                            label = { Text("状态") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, null)
                            },
                            singleLine = true
                        )

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0f)
                                .clickable { expanded = true }
                        )
                        // 下拉菜单
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            // 遍历所有状态选项
                            FeatureStatus.values().forEach { statusOption ->
                                DropdownMenuItem(onClick = {
                                    status = statusOption
                                    expanded = false
                                }) {
                                    Text(
                                        when (statusOption) {
                                            FeatureStatus.NOT_STARTED -> "未开始"
                                            FeatureStatus.IN_PROGRESS -> "进行中"
                                            FeatureStatus.COMPLETED -> "已完成"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 时间信息（只读）
                if (feature != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("创建时间: ${formatTime(feature.createTime)}")
                    Text("修改时间: ${formatTime(feature.modifyTime)}")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 操作按钮
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (feature != null) {
                        Button(
                            onClick = { onDelete(feature) },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red)
                        ) {
                            Text("删除", color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Button(onClick = onDismiss) {
                        Text("取消")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(onClick = {
                        val updatedFeature = feature?.copy(
                            title = title,
                            content = content,
                            type = type,
                            status = status,
                            modifyTime = System.currentTimeMillis()
                        ) ?: FeatureRecord(
                            id = UUID.randomUUID().toString(),
                            title = title,
                            content = content,
                            type = type,
                            status = status,
                            createTime = System.currentTimeMillis(),
                            modifyTime = System.currentTimeMillis(),
                            versionId = "" // 需要在调用处设置
                        )
                        onSave(updatedFeature)
                    }) {
                        Text(if (feature == null) "创建" else "保存")
                    }
                }
            }
        }
    }
}