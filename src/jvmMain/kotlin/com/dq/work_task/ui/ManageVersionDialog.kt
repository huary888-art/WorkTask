package com.dq.work_task.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.rememberDialogState
import com.dq.work_task.data.Project
import com.dq.work_task.data.Version

// ManageVersionDialog.kt
@Composable
fun ManageVersionDialog(
    project: Project?,
    onAddVersion: (String) -> Unit,
    onRenameVersion: (String, String) -> Unit,
    onDeleteVersion: (String) -> Unit,
    onDismiss: () -> Unit,
    onExportProject: (Project) -> Unit,
    message: String?
) {
    if (project == null) return

    val newVersionName = remember { mutableStateOf("") }
    val editingVersion = remember { mutableStateOf<Version?>(null) }
    val editVersionName = remember { mutableStateOf("") }

    Dialog(
        onCloseRequest = onDismiss,
        state = rememberDialogState(size = DpSize(500.dp, 600.dp))
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            elevation = 8.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // 标题
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "管理版本 - ${project.name}",
                        style = MaterialTheme.typography.h6
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    backgroundColor = Color.LightGray.copy(alpha = 0.1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("项目概览", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("版本数量: ${project.versions.size}")
                        Text("功能点总数: ${project.versions.sumOf { it.records.size }}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    backgroundColor = Color(0xFFE8F5E9).copy(alpha = 0.3f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("数据导出", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "一键导出本项目所有版本的功能点数据到Excel文件",
                            fontSize = 14.sp, color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { onExportProject(project) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF4CAF50))
                        ) {
                            Icon(
                                Icons.Default.Download, contentDescription = "导出",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("导出项目数据到Excel")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                // 消息提示
                if (!message.isNullOrBlank()) {
                    Text(
                        text = message,
                        color = if (message.contains("成功")) Color.Green else Color.Red,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                // 添加新版本区域
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "添加新版本",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newVersionName.value,
                                onValueChange = { newVersionName.value = it },
                                label = { Text("版本名称") },
                                placeholder = { Text("例如：1.0.0, 2.1.5") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onAddVersion(newVersionName.value)
                                    newVersionName.value = ""
                                },
                                enabled = newVersionName.value.isNotBlank()
                            ) {
                                Text("添加")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 版本列表
                Text(
                    text = "现有版本 (${project.versions.size})",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (project.versions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("暂无版本，请添加新版本", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(project.versions) { version ->
                            VersionManagementItem(
                                version = version,
                                isEditing = editingVersion.value?.id == version.id,
                                editName = editVersionName.value,
                                onEditChange = { editVersionName.value = it },
                                onStartEdit = {
                                    editingVersion.value = version
                                    editVersionName.value = version.name
                                },
                                onSaveEdit = {
                                    onRenameVersion(version.id, editVersionName.value)
                                    editingVersion.value = null
                                },
                                onCancelEdit = {
                                    editingVersion.value = null
                                    editVersionName.value = ""
                                },
                                onDelete = {
                                    onDeleteVersion(version.id)
                                },
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 操作按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = onDismiss) {
                        Text("关闭")
                    }
                }
            }
        }
    }
}

// 版本管理项组件
@Composable
fun VersionManagementItem(
    version: Version,
    isEditing: Boolean,
    editName: String,
    onEditChange: (String) -> Unit,
    onStartEdit: () -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (isEditing) {
                // 编辑模式
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = onEditChange,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onSaveEdit) {
                        Icon(Icons.Default.Check, contentDescription = "保存")
                    }
                    IconButton(onClick = onCancelEdit) {
                        Icon(Icons.Default.Close, contentDescription = "取消")
                    }
                }
            } else {
                // 查看模式
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = version.name,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "功能点: ${version.records.size}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Row {
                        IconButton(onClick = onStartEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "编辑")
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}