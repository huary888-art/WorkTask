package com.dq.work_task.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.dq.work_task.data.FeatureStatus

@Composable
fun FeatureFilterBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onStatusFilterChange: (FeatureStatus?) -> Unit,
    onTypeFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf<FeatureStatus?>(null) }
    var typeFilter by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 搜索框
        OutlinedTextField(
            value = searchText,
            onValueChange = onSearchTextChange,
            placeholder = { Text("搜索功能点...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "搜索")
            },
            modifier = Modifier.weight(2f),
            singleLine = true
        )

        // 状态筛选下拉菜单
        Box(modifier = Modifier.weight(1f)) {
            OutlinedTextField(
                value = statusFilter?.name ?: "全部状态",
                onValueChange = { },
                readOnly = true,
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "展开")
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("状态筛选") },
                singleLine = true
            )

            // 透明的点击区域触发下拉菜单
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0f)
                    .clickable { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(onClick = {
                    statusFilter = null
                    onStatusFilterChange(null)
                    expanded = false
                }) {
                    Text("全部状态")
                }
                FeatureStatus.values().forEach { status ->
                    DropdownMenuItem(onClick = {
                        statusFilter = status
                        onStatusFilterChange(status)
                        expanded = false
                    }) {
                        Text(status.name)
                    }
                }
            }
        }

        // 类型筛选输入框
        OutlinedTextField(
            value = typeFilter,
            onValueChange = {
                typeFilter = it
                onTypeFilterChange(it)
            },
            placeholder = { Text("按类型筛选...") },
            modifier = Modifier.weight(1f),
            singleLine = true
        )
    }
}