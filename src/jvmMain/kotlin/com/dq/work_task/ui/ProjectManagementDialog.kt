package com.dq.work_task.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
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

@Composable
fun ProjectManagementDialog(
    project: Project?,
    onRenameProject: (String, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onDismiss: () -> Unit,
    message: String?
) {
    if (project == null) return

    var newProjectName by remember { mutableStateOf(project.name) }
    var showError by remember { mutableStateOf(false) }

    Dialog(
        onCloseRequest = onDismiss,
        state = rememberDialogState(size = DpSize(500.dp, 550.dp))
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
                        text = "项目管理",
                        style = MaterialTheme.typography.h6
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 项目信息
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("项目ID: ${project.id}", fontSize = 12.sp, color = Color.Gray)
                        Text("版本数量: ${project.versions.size}", fontSize = 12.sp, color = Color.Gray)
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

                // 重命名区域
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "重命名项目",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newProjectName,
                                onValueChange = {
                                    newProjectName = it
                                    showError = false
                                },
                                label = { Text("项目名称") },
                                isError = showError && newProjectName.isBlank(),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (newProjectName.isBlank()) {
                                        showError = true
                                    } else {
                                        onRenameProject(project.id, newProjectName)
                                    }
                                },
                                enabled = newProjectName != project.name && newProjectName.isNotBlank()
                            ) {
                                Text("重命名")
                            }
                        }

                        if (showError && newProjectName.isBlank()) {
                            Text(
                                text = "项目名称不能为空",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 删除区域
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    backgroundColor = Color.Red.copy(alpha = 0.1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "删除项目",
                            fontWeight = FontWeight.Bold,
                            color = Color.Red,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = if (project.versions.isEmpty()) {
                                "此操作将永久删除项目及其所有数据。此操作不可撤销。"
                            } else {
                                "无法删除包含版本的项目。请先删除所有版本后再删除项目。"
                            },
                            fontSize = 12.sp,
                            color = if (project.versions.isEmpty()) Color.Red else Color.Magenta,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Button(
                            onClick = { onDeleteProject(project.id) },
                            enabled = project.versions.isEmpty(),
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "删除")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("删除项目")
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