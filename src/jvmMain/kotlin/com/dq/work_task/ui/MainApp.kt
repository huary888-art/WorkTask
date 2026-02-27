package com.dq.work_task.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MainApp() {
    MaterialTheme {
        val viewModel = remember { MainViewModel() }
        Row(modifier = Modifier.fillMaxSize()) {
            // 左侧项目面板
            ProjectPanel(
                projects = viewModel.projects,
                selectedProject = viewModel.selectedProject,
                selectedVersion = viewModel.selectedVersion,
                expandedProjects = viewModel.expandedProjects,
                onProjectSelected = { viewModel.selectProject(it) },
                onVersionSelected = { viewModel.selectVersion(it) },
                onCreateProject = { viewModel.openCreateProjectDialog() },
                onProjectManagement = { project -> viewModel.openProjectManagementDialog(project) }, // 新增
                onManageVersion = { project ->
                    viewModel.openManageVersionDialog(project)
                },
                onExpandToggle = { project ->
                    viewModel.toggleProjectExpansion(project.id)
                },
                modifier = Modifier.width(300.dp)
            )

            // 右侧功能点面板
            FeaturePanel(
                selectedVersion = viewModel.selectedVersion,
                features = viewModel.filteredFeatures,
                searchText = viewModel.searchText,
                onSearchTextChange = { viewModel.searchText = it },
                onStatusFilterChange = { viewModel.statusFilter = it },
                onTypeFilterChange = { viewModel.typeFilter = it },
                onFeatureClick = { viewModel.openFeatureDetailDialog(it) },
                onCreateFeature = { viewModel.openCreateFeatureDialog() },
                modifier = Modifier.weight(1f)
            )
        }

        // 对话框
        if (viewModel.showCreateProjectDialog) {
            CreateProjectDialog(
                onConfirm = { name ->
                    viewModel.createProject(name)
                    viewModel.closeCreateProjectDialog()
                },
                onDismiss = {
                    viewModel.closeCreateProjectDialog()
                }
            )
        }

        if (viewModel.showFeatureDetailDialog) {
            FeatureDetailDialog(
                feature = viewModel.selectedFeature,
                onSave = { feature ->
                    viewModel.updateFeature(feature)
                    viewModel.closeFeatureDetailDialog()
                },
                onDelete = { feature ->
                    viewModel.deleteFeature(feature)
                    viewModel.closeFeatureDetailDialog()
                },
                onDismiss = { viewModel.closeFeatureDetailDialog() }
            )
        }

        if (viewModel.showManageVersionDialog) {
            ManageVersionDialog(
                project = viewModel.managingProject,
                onAddVersion = { name -> viewModel.addVersion(name) },
                onRenameVersion = { id, name -> viewModel.renameVersion(id, name) },
                onDeleteVersion = { id -> viewModel.deleteVersion(id) },
                onDismiss = { viewModel.closeManageVersionDialog() },
                onExportProject = { project ->
                    viewModel.closeManageVersionDialog()
                    viewModel.exportProjectToExcel(project)
                },
                message = viewModel.versionManagementMessage
            )
        }

        // 项目管理对话框
        if (viewModel.showProjectManagementDialog) {
            ProjectManagementDialog(
                project = viewModel.managingProject,
                onRenameProject = { projectId, newName -> viewModel.renameProject(projectId, newName) },
                onDeleteProject = { projectId -> viewModel.deleteProject(projectId) },
                onDismiss = { viewModel.closeProjectManagementDialog() },
                message = viewModel.projectManagementMessage
            )
        }

        // 创建功能点对话框
        if (viewModel.showCreateFeatureDialog) {
            CreateFeatureDialog(
                selectedVersion = viewModel.selectedVersion,
                onConfirm = { newFeature ->
                    viewModel.createFeature(newFeature)
                },
                onDismiss = { viewModel.closeCreateFeatureDialog() }
            )
        }

        // 导出消息提示 getStr()
        if (viewModel.showExportMessage) {
            AlertDialog(
                onDismissRequest = { viewModel.showExportMessage = false },
                title = { Text("导出结果") },
                text = { Text(viewModel.exportMessage ?: "") },
                confirmButton = {
                    Button(onClick = { viewModel.showExportMessage = false }) {
                        Text("确定")
                    }
                }
            )
        }
    }
}