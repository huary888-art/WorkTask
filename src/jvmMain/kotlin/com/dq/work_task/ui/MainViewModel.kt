package com.dq.work_task.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dq.work_task.data.FeatureRecord
import com.dq.work_task.data.FeatureStatus
import com.dq.work_task.data.Project
import com.dq.work_task.data.Version
import com.dq.work_task.utils.FileRepository
import java.util.*

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposeWindow
import com.dq.work_task.utils.ExcelExporter
import java.awt.FileDialog
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel {
    private val repository = FileRepository()

    // 项目相关状态
    var projects by mutableStateOf<List<Project>>(emptyList())
        private set

    var selectedProject by mutableStateOf<Project?>(null)
        private set

    var selectedVersion by mutableStateOf<Version?>(null)
        private set

    var expandedProjects by mutableStateOf<Set<String>>(emptySet())
        private set

    // 搜索和筛选状态
    var searchText by mutableStateOf("")
    var statusFilter by mutableStateOf<FeatureStatus?>(null)
    var typeFilter by mutableStateOf("")

    // 对话框显示状态
    var showCreateProjectDialog by mutableStateOf(false)
        private set

    var showCreateFeatureDialog by mutableStateOf(false)
        private set

    var showFeatureDetailDialog by mutableStateOf(false)
        private set

    var showManageVersionDialog by mutableStateOf(false)
        private set

    // 当前选中的功能点（用于编辑）
    var selectedFeature by mutableStateOf<FeatureRecord?>(null)
        private set

    // 当前管理的项目（用于版本管理）
    var managingProject by mutableStateOf<Project?>(null)
        private set

    // 版本管理消息
    var versionManagementMessage by mutableStateOf<String?>(null)
        private set

    // 项目管理状态
    var showProjectManagementDialog by mutableStateOf(false)
        private set
    var projectManagementMessage by mutableStateOf<String?>(null)
        private set


    // 计算属性：筛选后的功能点
    val filteredFeatures: List<FeatureRecord>
        get() {
            var filtered = selectedVersion?.records ?: emptyList()

            // 应用搜索筛选
            if (searchText.isNotBlank()) {
                filtered = filtered.filter {
                    it.title.contains(searchText, true) ||
                            it.content.contains(searchText, true)
                }
            }

            // 应用状态筛选
            if (statusFilter != null) {
                filtered = filtered.filter { it.status == statusFilter }
            }

            // 应用类型筛选
            if (typeFilter.isNotBlank()) {
                filtered = filtered.filter { it.type.contains(typeFilter, true) }
            }

            // 按状态排序：进行中 -> 未开始 -> 已完成
            return filtered.sortedBy {
                when (it.status) {
                    FeatureStatus.IN_PROGRESS -> 0
                    FeatureStatus.NOT_STARTED -> 1
                    FeatureStatus.COMPLETED -> 2
                }
            }
        }

    init {
        loadProjects()
    }

    // 项目选择相关方法
    fun selectProject(project: Project) {
        selectedProject = project
        // 自动展开该项目
        if (!expandedProjects.contains(project.id)) {
            expandedProjects = expandedProjects + project.id
        }
    }

    fun toggleProjectExpansion(projectId: String) {
        expandedProjects = if (expandedProjects.contains(projectId)) {
            expandedProjects - projectId
        } else {
            expandedProjects + projectId
        }
    }

    fun selectVersion(version: Version) {
        selectedVersion = version
    }

    // 项目操作
    fun createProject(name: String) {
        if (name.isNotBlank()) {
            val project = Project(
                id = UUID.randomUUID().toString(),
                name = name
            )
            projects = projects + project
            repository.saveProject(project)
            selectProject(project)
        }
    }

    // 项目管理方法
    fun openProjectManagementDialog(project: Project? = null) {
        val targetProject = project ?: selectedProject
        if (targetProject == null) {
            projectManagementMessage = "请先选择要管理的项目"
            return
        }

        managingProject = targetProject
        showProjectManagementDialog = true
        projectManagementMessage = null
    }

    fun closeProjectManagementDialog() {
        managingProject = null
        showProjectManagementDialog = false
        projectManagementMessage = null
    }

    // 版本管理操作
    fun openManageVersionDialog(project: Project? = null) {
        val targetProject = project ?: selectedProject
        if (targetProject == null) {
            versionManagementMessage = "请先选择要管理版本的项目"
            return
        }

        managingProject = targetProject
        showManageVersionDialog = true
        versionManagementMessage = null
    }

    fun closeManageVersionDialog() {
        managingProject = null
        showManageVersionDialog = false
        versionManagementMessage = null
    }


    fun renameProject(projectId: String, newName: String) {
        val project = projects.find { it.id == projectId }
        if (project != null) {
            if (newName.isBlank()) {
                projectManagementMessage = "项目名称不能为空"
                return
            }

            if (projects.any { it.id != projectId && it.name == newName }) {
                projectManagementMessage = "项目名称已存在"
                return
            }

            // 只修改项目名称，不修改文件夹名称
            val oldName = project.name
            project.name = newName
            repository.saveProject(project)
            projectManagementMessage = "项目重命名成功"
            loadProjects()

            // 如果重命名的是当前选中的项目，更新选中状态
            if (selectedProject?.id == projectId) {
                selectedProject = project
            }
        }
    }

    fun deleteProject(projectId: String) {
        val project = projects.find { it.id == projectId }
        if (project != null) {
            // 检查项目下是否有版本
            if (project.versions.isNotEmpty()) {
                projectManagementMessage = "无法删除包含版本的项目"
                return
            }

            // 删除项目（包括文件夹）
            if (repository.deleteProject(projectId)) {
                projects = projects.filter { it.id != projectId }
                projectManagementMessage = "项目删除成功"
                loadProjects()

                // 如果删除的是当前选中的项目，清空选中状态
                if (selectedProject?.id == projectId) {
                    selectedProject = null
                    selectedVersion = null
                }

                closeProjectManagementDialog()
            } else {
                projectManagementMessage = "项目删除失败"
            }
        }
    }


    fun addVersion(versionName: String) {
        val project = managingProject ?: return

        if (versionName.isBlank()) {
            versionManagementMessage = "版本名称不能为空"
            return
        }

        if (project.isVersionNameDuplicate(versionName)) {
            versionManagementMessage = "版本名称已存在"
            return
        }
        val newVersion = project.addVersion(versionName)
        repository.saveProject(project)
        versionManagementMessage = "版本 '${versionName}' 添加成功"
        loadProjects() // 刷新数据

        // 自动选中新创建的版本
        selectedVersion = newVersion
    }

    fun renameVersion(versionId: String, newName: String) {
        val project = managingProject ?: return

        if (newName.isBlank()) {
            versionManagementMessage = "版本名称不能为空"
            return
        }

        if (project.isVersionNameDuplicate(newName, versionId)) {
            versionManagementMessage = "版本名称已存在"
            return
        }

        val version = project.findVersionById(versionId)
        version?.let {
            it.name = newName
            repository.saveProject(project)
            versionManagementMessage = "版本重命名成功"
            loadProjects()

            // 如果重命名的是当前选中的版本，更新选中状态
            if (selectedVersion?.id == versionId) {
                selectedVersion = it
            }
        }
    }

    fun deleteVersion(versionId: String) {
        val project = managingProject ?: return

        // 1. 检查版本中是否有功能点记录（业务逻辑校验）
        val version = project.findVersionById(versionId)
        if (version?.records?.isNotEmpty() == true) {
            versionManagementMessage = "无法删除包含功能点记录的版本"
            return
        }

        // 2. 从内存的Project对象中移除版本
        val isRemovedFromMemory = project.deleteVersion(versionId)

        if (isRemovedFromMemory) {
            // 3. 关键：调用Repository，从磁盘删除版本对应的文件目录
            val isRemovedFromDisk = repository.deleteVersion(project.id, versionId)

            if (isRemovedFromDisk) {
                // 更新状态和消息
                versionManagementMessage = "版本删除成功"
                loadProjects() // 刷新项目列表，确保内存状态与磁盘完全同步

                // 如果删除的是当前选中的版本，清空选中状态
                if (selectedVersion?.id == versionId) {
                    selectedVersion = null
                }
            } else {
                // 如果磁盘删除失败，这是一个严重错误，需要恢复内存状态或提示用户
                versionManagementMessage = "警告：版本数据文件删除失败，请手动检查"
                // 可以选择重新加载数据以回滚内存状态
                loadProjects()
            }
        } else {
            versionManagementMessage = "删除失败，未找到指定版本"
        }
    }

    // 对话框操作方法
    fun openCreateProjectDialog() {
        showCreateProjectDialog = true
    }

    fun closeCreateProjectDialog() {
        showCreateProjectDialog = false
    }


    fun openFeatureDetailDialog(feature: FeatureRecord) {
        selectedFeature = feature
        showFeatureDetailDialog = true
    }

    fun closeFeatureDetailDialog() {
        selectedFeature = null
        showFeatureDetailDialog = false
    }

    // 数据加载
    private fun loadProjects() {
        projects = repository.loadAllProjects()
    }


    // 更新功能点
    fun updateFeature(updatedFeature: FeatureRecord) {
        selectedVersion?.records?.find { it.id == updatedFeature.id }?.let { existingFeature ->
            // 更新内存中的属性
            existingFeature.title = updatedFeature.title
            existingFeature.content = updatedFeature.content
            existingFeature.type = updatedFeature.type
            existingFeature.status = updatedFeature.status
            existingFeature.modifyTime = System.currentTimeMillis()

            // 直接更新单个功能点文件
            selectedProject?.let { project ->
                repository.saveFeatureRecord(existingFeature, project.id)
            }
        }
    }

    // 删除功能点
    fun deleteFeature(feature: FeatureRecord) {
        // 从内存中移除
        selectedVersion?.records?.removeAll { it.id == feature.id }

        // 从磁盘删除功能点文件
        selectedProject?.let { project ->
            repository.deleteFeatureRecord(feature.id, feature.versionId, project.id)
        }
    }


    // 打开创建功能点对话框
    fun openCreateFeatureDialog() {
        if (selectedVersion == null) {
            // 可以设置一个消息状态，提示用户需要先选择版本
            return
        }
        showCreateFeatureDialog = true
    }

    // 关闭创建功能点对话框
    fun closeCreateFeatureDialog() {
        showCreateFeatureDialog = false
    }

    // 创建新功能点的主要方法
    fun createFeature(feature: FeatureRecord) {
        selectedVersion?.let { version ->
            // 由于records现在是SnapshotStateList，此add操作会自动触发UI更新
            version.records.add(feature)
            selectedProject?.let { project ->
                repository.saveFeatureRecord(feature, project.id)
            }
            // 强制刷新整个项目列表，确保所有依赖状态都更新
            loadProjects()
        }

        // 4. 关闭对话框
        closeCreateFeatureDialog()
    }

    // 辅助方法：通过版本ID查找项目ID
    private fun getProjectIdByVersion(versionId: String): String {
        // 实现逻辑：在项目列表中查找包含指定版本ID的项目
        projects.forEach { project ->
            if (project.versions.any { it.id == versionId }) {
                return project.id
            }
        }
        return ""
    }


    // 导出状态
    var exportMessage by mutableStateOf<String?>(null)
    var showExportMessage by mutableStateOf(false)

    fun exportProjectToExcel(project: Project) {
        try {
            // 生成文件名：项目名_导出时间.xlsx
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
            val fileName = "${project.name}_${timeStamp}.xlsx"
            // 选择保存路径
            showFileDialog {
                if (it != null) {
                    ExcelExporter().exportProjectToExcel(project, it)
                    exportMessage = "项目数据已成功导出到：${it}"
                    showExportMessage = true
                }
            }
        } catch (e: Exception) {
            exportMessage = "导出失败：${e.message}"
            showExportMessage = true
            e.printStackTrace()
        }
    }

    fun showFileDialog(
        onFileSelected: (String?) -> Unit
    ) {
        val fileDialog = FileDialog(ComposeWindow()).apply {
            title = "选择文件"
            mode = FileDialog.LOAD  // 设置为加载文件模式
            isVisible = true
        }

        // 获取选择的文件路径
        if (fileDialog.file != null) {
            val selectedFilePath = "${fileDialog.directory}${fileDialog.file}"
            onFileSelected(selectedFilePath)
        } else {
            onFileSelected(null)
        }
    }

}