package com.dq.work_task.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dq.work_task.data.FeatureRecord
import com.dq.work_task.data.Version
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.rememberDialogState
import com.dq.work_task.data.FeatureStatus
import java.util.*


@Composable
fun CreateFeatureDialog(
    selectedVersion: Version?,  // 当前选中的版本，确保功能点有所属
    onConfirm: (FeatureRecord) -> Unit,  // 确认创建的回调
    onDismiss: () -> Unit,  // 取消/关闭回调
    modifier: Modifier = Modifier
) {
    // 临时状态，用于存储用户输入
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(FeatureStatus.NOT_STARTED) } // 默认状态为“未开始”

    // 输入有效性验证
    val isInputValid = title.isNotBlank() && type.isNotBlank()
    var showError by remember { mutableStateOf(false) } // 控制错误提示的显示

    Dialog(
        onCloseRequest = onDismiss,
        state = rememberDialogState(size = DpSize(500.dp, 500.dp)) // 合适的对话框尺寸
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            elevation = 8.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()) // 支持内容滚动
            ) {
                // 标题
                Text(
                    text = "创建新功能点",
                    style = MaterialTheme.typography.h5,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 版本信息提示（只读）
                if (selectedVersion != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = Color.LightGray.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "所属版本: ${selectedVersion.name}",
                            modifier = Modifier.padding(8.dp),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    // 未选择版本时的错误提示
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("请先在左侧选择一个版本", color = Color.Red)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // 功能点标题输入
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (showError && it.isNotBlank()) showError = false // 用户开始输入时清除错误提示
                    },
                    label = { Text("功能点标题 *") },
                    placeholder = { Text("例如：支持4G充值功能") },
                    isError = showError && title.isBlank(), // 空白标题显示错误状态
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (showError && title.isBlank()) {
                    Text(
                        text = "请输入功能点标题",
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 详细内容输入（多行文本）
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("详细描述") },
                    placeholder = { Text("详细的功能描述、实现要求或注意事项...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 类型和状态在同一行
                Row(modifier = Modifier.fillMaxWidth()) {
                    // 类型输入
                    OutlinedTextField(
                        value = type,
                        onValueChange = {
                            type = it
                            if (showError && it.isNotBlank()) showError = false
                        },
                        label = { Text("类型 *") },
                        placeholder = { Text("例如：功能、修复、优化") },
                        isError = showError && type.isBlank(),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // 状态选择下拉菜单
                    var statusExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = when (status) {
                                FeatureStatus.NOT_STARTED -> "未开始"
                                FeatureStatus.IN_PROGRESS -> "进行中"
                                FeatureStatus.COMPLETED -> "已完成"
                            },
                            onValueChange = { }, // 禁止直接输入
                            label = { Text("状态") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true, // 设置为只读，只能通过下拉菜单选择
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, null)
                            },
                            singleLine = true
                        )

                        // 覆盖一个透明的点击区域，用于触发下拉菜单
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0f)
                                .clickable { statusExpanded = true }
                        )

                        // 下拉菜单
                        DropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            // 遍历所有状态选项
                            FeatureStatus.values().forEach { statusOption ->
                                DropdownMenuItem(onClick = {
                                    status = statusOption
                                    statusExpanded = false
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

                if (showError && type.isBlank()) {
                    Text(
                        text = "请输入功能点类型",
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 操作按钮区域
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    // 取消按钮
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Gray)
                    ) {
                        Text("取消", color = Color.White)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 创建按钮
                    Button(
                        onClick = {
                            // 提交前的最终验证
                            if (title.isBlank() || type.isBlank()) {
                                showError = true
                                return@Button
                            }

                            if (selectedVersion == null) {
                                return@Button // 确保已选择版本
                            }

                            // 创建新的功能点对象
                            val newFeature = FeatureRecord(
                                id = UUID.randomUUID().toString(),
                                title = title.trim(),
                                content = content.trim(),
                                type = type.trim(),
                                status = status,
                                createTime = System.currentTimeMillis(),
                                modifyTime = System.currentTimeMillis(),
                                versionId = selectedVersion.id // 关联到当前选中的版本
                            )

                            onConfirm(newFeature) // 回调确认函数
                        },
                        enabled = selectedVersion != null // 未选择版本时禁用创建按钮
                    ) {
                        Text("创建")
                    }
                }
            }
        }
    }
}