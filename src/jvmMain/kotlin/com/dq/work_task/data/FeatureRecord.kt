package com.dq.work_task.data

data class FeatureRecord(
    val id: String,
    var title: String,
    var content: String,
    var type: String,
    var status: FeatureStatus,
    val createTime: Long,
    var modifyTime: Long,
    val versionId: String
){
    override fun toString(): String {
        return "FeatureRecord(id='$id', title='$title', content='$content', type='$type', status=$status, createTime=$createTime, modifyTime=$modifyTime, versionId='$versionId')"
    }
}