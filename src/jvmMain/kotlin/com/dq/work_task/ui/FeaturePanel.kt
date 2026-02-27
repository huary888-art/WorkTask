package com.dq.work_task.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dq.work_task.data.FeatureRecord
import com.dq.work_task.data.FeatureStatus
import com.dq.work_task.data.Version


@Composable
fun FeaturePanel(
    selectedVersion: Version?,
    features: List<FeatureRecord>,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onStatusFilterChange: (FeatureStatus?) -> Unit,
    onTypeFilterChange: (String) -> Unit,
    onFeatureClick: (FeatureRecord) -> Unit,
    onCreateFeature: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (selectedVersion == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("请选择项目版本", style = MaterialTheme.typography.h5)
            }
        } else {
            // 顶部筛选栏
            FeatureFilterBar(
                searchText = searchText,
                onSearchTextChange = onSearchTextChange,
                onStatusFilterChange = onStatusFilterChange,
                onTypeFilterChange = onTypeFilterChange,
                modifier = Modifier.fillMaxWidth()
            )

            // 版本信息卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                elevation = 1.dp,
                backgroundColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "版本: ${selectedVersion.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "功能点: ${features.size}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // 关键修复：使用 Box 包装 LazyColumn
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (features.isEmpty()) {
                    EmptyStateView()
                } else {
                    // 关键：使用 LazyColumn 的另一种写法
                    FeatureListContent(
                        features = features,
                        onFeatureClick = onFeatureClick
                    )
                }

                // 添加按钮
                FloatingActionButton(
                    onClick = onCreateFeature,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    backgroundColor = Color(0xFF00BCD4)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "添加功能点", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeatureListContent(
    features: List<FeatureRecord>,
    onFeatureClick: (FeatureRecord) -> Unit
) {
    // 分组功能点
    val inProgress = features.filter { it.status == FeatureStatus.IN_PROGRESS }
    val notStarted = features.filter { it.status == FeatureStatus.NOT_STARTED }
    val completed = features.filter { it.status == FeatureStatus.COMPLETED }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp) // 为FAB留出空间
    ) {
        // 进行中
        if (inProgress.isNotEmpty()) {
            item {
                StatusHeader("进行中", Color.Blue, inProgress.size)
            }
            items(inProgress) { feature ->
                println("正在渲染进行中功能点: ${feature.title}")
                FeatureItem(
                    feature = feature,
                    onFeatureClick = onFeatureClick,
                    modifier = Modifier.animateItemPlacement()
                )
            }
        }

        // 未开始
        if (notStarted.isNotEmpty()) {
            item {
                StatusHeader("未开始", Color.Gray, notStarted.size)
            }
            items(notStarted) { feature ->
                println("正在渲染未开始功能点: ${feature.title}")
                FeatureItem(
                    feature = feature,
                    onFeatureClick = onFeatureClick,
                    modifier = Modifier.animateItemPlacement()
                )
            }
        }

        // 已完成
        if (completed.isNotEmpty()) {
            item {
                StatusHeader("已完成", Color.Green, completed.size)
            }
            items(completed) { feature ->
                println("正在渲染已完成功能点: ${feature.title}")
                FeatureItem(
                    feature = feature,
                    onFeatureClick = onFeatureClick,
                    modifier = Modifier.animateItemPlacement()
                )
            }
        }
    }
}

@Composable
fun StatusHeader(title: String, color: Color, count: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$title ($count)",
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 4.dp)
        )
    }
}

@Composable
fun EmptyStateView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Inbox,
                contentDescription = "空状态",
                modifier = Modifier.size(48.dp),
                tint = Color.Gray.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "暂无功能点",
                style = MaterialTheme.typography.h6,
                color = Color.Gray
            )
            Text(
                text = "点击右下角 + 按钮添加",
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
