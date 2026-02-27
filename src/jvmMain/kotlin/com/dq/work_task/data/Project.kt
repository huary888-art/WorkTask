package com.dq.work_task.data

import java.util.*

data class Project(
    val id: String,
    var name: String,
    val versions: MutableList<Version> = mutableListOf()
){
    // 添加版本
    fun addVersion(versionName: String): Version {
        val newVersion = Version(
            id = UUID.randomUUID().toString(),
            name = versionName,
            projectId = this.id
        )
        versions.add(newVersion)
        return newVersion
    }

    // 根据ID查找版本
    fun findVersionById(versionId: String): Version? {
        return versions.find { it.id == versionId }
    }

    // 删除版本
    fun deleteVersion(versionId: String): Boolean {
        return versions.removeAll { it.id == versionId }
    }

    // 检查版本名是否重复
    fun isVersionNameDuplicate(name: String, excludeVersionId: String? = null): Boolean {
        return versions.any { it.name == name && it.id != excludeVersionId }
    }

    override fun toString(): String {
        return "Project(id='$id', name='$name', versions=$versions)"
    }


}