package com.dq.work_task.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dq.work_task.data.Project
import com.dq.work_task.data.Version

@Composable
fun ProjectPanel(
    projects: List<Project>,
    selectedProject: Project?,
    selectedVersion: Version?,
    expandedProjects: Set<String>,
    onProjectSelected: (Project) -> Unit,
    onVersionSelected: (Version) -> Unit,
    onCreateProject: () -> Unit,
    onProjectManagement: (Project) -> Unit, // 新增：项目管理
    onManageVersion: (Project) -> Unit, // 修改：版本管理
    onExpandToggle: (Project) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier.background(Color.LightGray.copy(alpha = 0.2f))) {
        // 顶部按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onCreateProject,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新建项目")
                Text("新建项目")
            }

            Button(
                onClick = {
                    selectedProject?.let { onProjectManagement(it) }
                },
                enabled = selectedProject != null, // 只有选中项目时才启用
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "项目管理")
                Text("项目管理")
            }
        }

        // 项目列表
        LazyColumn(modifier = Modifier.weight(1f)) {
            projects.forEach { project ->
                item {
                    ProjectItem(
                        project = project,
                        isExpanded = expandedProjects.contains(project.id),
                        /*isSelected = selectedProject?.id == project.id,*/
                        selectedVersion = selectedVersion,
                        onProjectClick = {
                            onProjectSelected(project)
                        },
                        onExpandToggle = {
                            onExpandToggle(project)
                        },
                        onVersionSelected = onVersionSelected,
                        onManageVersion = { onManageVersion(project) } // 直接传递当前项目
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectItem(
    project: Project,
    isExpanded: Boolean,
    /*isSelected: Boolean,*/
    selectedVersion: Version?,
    onProjectClick: () -> Unit,
    onExpandToggle: () -> Unit,
    onVersionSelected: (Version) -> Unit,
    onManageVersion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // 项目行 - 点击选择项目
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onProjectClick() }
                .background(
                    /*if (isSelected) Color.Blue.copy(alpha = 0.1f) else*/ Color.Transparent,
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 展开/收起图标
            Icon(
                imageVector = if (isExpanded) Icons.Default.ArrowDropDown else Icons.Default.ArrowRight,
                contentDescription = if (isExpanded) "收起" else "展开",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onExpandToggle() }
            )

            // 项目信息
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = project.name,
                    fontWeight = FontWeight.Bold,
                    color = /*if (isSelected) Color.Blue else*/ Color.Black
                )
                Text(
                    text = "版本数: ${project.versions.size}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // 管理版本按钮 - 直接针对当前项目
            IconButton(
                onClick = {
                    onProjectClick()
                    onManageVersion()
                },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "管理版本",
                    tint = /*if (isSelected) Color.Blue else*/ Color.Gray
                )
            }
        }

        // 版本列表（展开时显示）
        if (isExpanded) {
            project.versions.forEach { version ->
                VersionItem(
                    version = version,
                    isSelected = selectedVersion?.id == version.id,
                    onClick = {
                        onProjectClick()
                        onVersionSelected(version)
                    },
                    modifier = Modifier.padding(start = 32.dp)
                )
            }

            // 空状态提示 - 当项目没有版本时显示
            if (project.versions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp, top = 8.dp, bottom = 8.dp)
                        .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无版本，点击管理按钮添加版本",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}