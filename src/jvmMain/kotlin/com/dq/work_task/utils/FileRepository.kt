package com.dq.work_task.utils

import com.dq.work_task.data.FeatureRecord
import com.dq.work_task.data.FeatureStatus
import com.dq.work_task.data.Project
import com.dq.work_task.data.Version
import java.io.File


class FileRepository(private val basePath: String = "project_data") {

    init {
        File(basePath).mkdirs() // 确保根目录存在
    }

    // 保存项目：创建项目文件夹并写入元数据
    fun saveProject(project: Project) {
        val projectDir = File("$basePath/${project.id}")
        projectDir.mkdirs() // 创建项目目录

        // 1. 保存项目元数据
        val metaFile = File(projectDir, "project.meta")
        metaFile.writeText("${project.id}|${project.name}")

        // 保存版本列表元数据
        val versionIds = project.versions.joinToString("|") { it.id }
        File(projectDir, "versions.meta").writeText(versionIds)

        // 遍历保存每个版本（现在只创建版本目录和元数据）
        project.versions.forEach { version ->
            setupVersionDirectory(version, projectDir)
        }
    }


    // 加载所有项目数据
    fun loadAllProjects(): List<Project> {
        val projects = mutableListOf<Project>()
        val baseDir = File(basePath)

        if (!baseDir.exists() || !baseDir.isDirectory) return projects

        // 遍历项目根目录下的每个子目录（每个子目录代表一个项目）
        baseDir.listFiles()?.forEach { projectDir ->
            if (projectDir.isDirectory) {
                val project = loadProject(projectDir)
                project?.let { projects.add(it) }
            }
        }

        return projects
    }

    // 加载单个项目数据
    private fun loadProject(projectDir: File): Project? {
        // 1. 读取项目元数据
        val metaFile = File(projectDir, "project.meta")
        if (!metaFile.exists()) return null

        val metaParts = metaFile.readText().split("|")
        if (metaParts.size < 2) return null

        val project = Project(metaParts[0], metaParts[1])

        // 2. 读取版本列表元数据，获取该项目有哪些版本
        val versionsMetaFile = File(projectDir, "versions.meta")
        if (!versionsMetaFile.exists()) return project

        val versionIds = versionsMetaFile.readText().split("|").filter { it.isNotBlank() }

        // 3. 遍历并加载每个版本
        versionIds.forEach { versionId ->
            val versionDir = File(projectDir, "versions/$versionId")
            if (versionDir.exists()) {
                loadVersion(versionDir)?.let { version ->
                    project.versions.add(version)
                }
            }
        }

        return project
    }

    // 加载单个版本数据
    private fun loadVersion(versionDir: File): Version? {
        // 1. 读取版本元数据
        val versionMetaFile = File(versionDir, "version.meta")
        if (!versionMetaFile.exists()) return null

        val metaParts = versionMetaFile.readText().split("|")
        if (metaParts.size < 3) return null

        val version = Version(metaParts[0], metaParts[1], metaParts[2])

        val featuresDir = File(versionDir, "features")
        if (featuresDir.exists() && featuresDir.isDirectory) {
            featuresDir.listFiles { file -> file.extension == "feature" }?.forEach { featureFile ->
                // 从每个文件中解析出FeatureRecord对象
                val featureRecord = parseFeatureFile(featureFile, version.id)
                featureRecord?.let {
                    // 直接添加到可观察列表中，UI将自动响应
                    version.records.add(it)
                }
            }
        }
        return version
    }

    // 删除项目（包括其所有版本和数据）
    fun deleteProject(projectId: String): Boolean {
        val projectDir = File("$basePath/$projectId")
        return if (projectDir.exists()) {
            projectDir.deleteRecursively() // 递归删除整个项目文件夹
            true
        } else {
            false
        }
    }

    // 删除特定版本（删除版本文件夹）
    fun deleteVersion(projectId: String, versionId: String): Boolean {
        val versionDir = File("$basePath/$projectId/versions/$versionId")
        return if (versionDir.exists()) {
            versionDir.deleteRecursively()

            // 更新版本的元数据文件，从列表中移除该版本ID
            val projectDir = File("$basePath/$projectId")
            val versionsMetaFile = File(projectDir, "versions.meta")
            if (versionsMetaFile.exists()) {
                val currentIds = versionsMetaFile.readText().split("|").filter { it.isNotBlank() && it != versionId }
                versionsMetaFile.writeText(currentIds.joinToString("|"))
            }
            true
        } else {
            false
        }
    }


    // 在保存版本数据时，调用上述方法保存所有功能点
    private fun setupVersionDirectory(version: Version, projectDir: File) {
        val versionsDir = File(projectDir, "versions")
        versionsDir.mkdirs()
        val versionDir = File(versionsDir, version.id)
        versionDir.mkdirs()

        // 保存版本元数据（不变）
        val versionMetaFile = File(versionDir, "version.meta")
        versionMetaFile.writeText("${version.id}|${version.name}|${version.projectId}")
    }

    /**
     * 保存单个功能点记录到独立的文件。
     * 此方法应在功能点被创建或修改时调用。
     * @param feature 功能点对象
     * @param projectId 所属项目ID
     */
    fun saveFeatureRecord(feature: FeatureRecord, projectId: String) {
        // 构建功能点文件路径
        val featureFile = File("$basePath/$projectId/versions/${feature.versionId}/features/${feature.id}.feature")
        featureFile.parentFile.mkdirs() // 确保目录存在

        // 构建文件内容
        val content = """
            id=${feature.id}
            title=${feature.title}
            content=${feature.content.replace("\n","###")}
            type=${feature.type}
            status=${feature.status}
            createTime=${feature.createTime}
            modifyTime=${feature.modifyTime}
            versionId=${feature.versionId}
        """.trimIndent()

        // 写入文件
        featureFile.writeText(content, Charsets.UTF_8)
    }

    /**
     * 解析单个功能点文件，将其转换为 FeatureRecord 对象
     * @param featureFile 功能点文件（.feature 扩展名）
     * @param versionId 该功能点所属的版本ID（用于验证）
     * @return 解析成功的 FeatureRecord 对象，解析失败时返回 null
     */
    fun parseFeatureFile(featureFile: File, versionId: String): FeatureRecord? {
        // 基础验证
        if (!featureFile.exists() || !featureFile.isFile || !featureFile.name.endsWith(".feature")) {
            println("错误：文件不存在或不是有效的功能点文件: ${featureFile.name}")
            return null
        }

        val properties = mutableMapOf<String, String>()

        try {
            // 读取文件内容
            featureFile.readLines(Charsets.UTF_8).forEach { line ->
                if (line.isNotBlank() && line.contains("=")) {
                    val parts = line.split("=", limit = 2)
                    if (parts.size == 2) {
                        val key = parts[0].trim()
                        val value = parts[1].trim()
                        properties[key] = value
                    }
                }
            }

            // 验证必需字段
            val requiredFields = listOf("id", "title", "status", "createTime", "modifyTime", "versionId")
            val missingFields = requiredFields.filter { properties[it].isNullOrBlank() }

            if (missingFields.isNotEmpty()) {
                println("错误：功能点文件缺少必需字段: ${missingFields.joinToString()}, 文件: ${featureFile.name}")
                return null
            }

            // 验证版本ID一致性
            val fileVersionId = properties["versionId"]
            if (fileVersionId != versionId) {
                println("警告：文件中的versionId($fileVersionId)与期望的versionId($versionId)不匹配，文件: ${featureFile.name}")
                // 可以选择继续处理或返回null
                // return null
            }

            // 解析枚举状态
            val status = try {
                FeatureStatus.valueOf(properties["status"]!!)
            } catch (e: IllegalArgumentException) {
                println("错误：无效的状态值 '${properties["status"]}'，文件: ${featureFile.name}")
                return null
            }

            // 解析时间戳
            val createTime = properties["createTime"]!!.toLongOrNull() ?: run {
                println("错误：无效的createTime格式，文件: ${featureFile.name}")
                return null
            }

            val modifyTime = properties["modifyTime"]!!.toLongOrNull() ?: run {
                println("错误：无效的modifyTime格式，文件: ${featureFile.name}")
                return null
            }

            // 创建并返回 FeatureRecord 对象
            return FeatureRecord(
                id = properties["id"]!!,
                title = properties["title"] ?: "",
                content = properties["content"]?.replace("###","\n") ?: "",
                type = properties["type"] ?: "",
                status = status,
                createTime = createTime,
                modifyTime = modifyTime,
                versionId = properties["versionId"]!!
            )

        } catch (e: Exception) {
            println("解析功能点文件时发生错误: ${e.message}, 文件: ${featureFile.name}")
            e.printStackTrace()
            return null
        }
    }

    /**
     * 删除单个功能点记录文件。
     * @param featureId 功能点ID
     * @param versionId 所属版本ID
     * @param projectId 所属项目ID
     */
    fun deleteFeatureRecord(featureId: String, versionId: String, projectId: String): Boolean {
        val featureFile = File("$basePath/$projectId/versions/$versionId/features/$featureId.feature")
        return if (featureFile.exists()) {
            featureFile.delete()
        } else {
            false
        }
    }


}