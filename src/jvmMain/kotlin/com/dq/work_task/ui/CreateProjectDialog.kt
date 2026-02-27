package com.dq.work_task.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.rememberDialogState

@Composable
fun CreateProjectDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var projectName by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Dialog(
        onCloseRequest = onDismiss,
        state = rememberDialogState(size = DpSize(400.dp, 250.dp))
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            elevation = 8.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "创建新项目",
                    style = MaterialTheme.typography.h6,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 项目名称输入框
                OutlinedTextField(
                    value = projectName,
                    onValueChange = {
                        projectName = it
                        showError = false
                    },
                    label = { Text("项目名称") },
                    placeholder = { Text("请输入项目名称...") },
                    isError = showError,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (showError) {
                    Text(
                        text = "项目名称不能为空",
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 操作按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Gray)
                    ) {
                        Text("取消", color = Color.White)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (projectName.isBlank()) {
                                showError = true
                            } else {
                                onConfirm(projectName)
                            }
                        }
                    ) {
                        Text("创建")
                    }
                }
            }
        }
    }
}