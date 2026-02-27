package com.dq.work_task.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

data class Version(
    val id: String,
    var name: String,
    val projectId: String,
    val records: SnapshotStateList<FeatureRecord> = mutableStateListOf()
){
    override fun toString(): String {
        return "Version(id='$id', name='$name', projectId='$projectId', records=${records.map { it.toString() }})"
    }
}