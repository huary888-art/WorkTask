package com.dq.work_task.utils

import com.dq.work_task.data.FeatureStatus
import com.dq.work_task.data.Project
import com.dq.work_task.data.Version
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class ExcelExporter {

    fun exportProjectToExcel(project: Project, outputPath: String) {
        // 创建工作簿
        val workbook = XSSFWorkbook()

        // 1. 创建项目总览工作表
        createProjectOverviewSheet(workbook, project)

        // 2. 创建功能点总表
        createAllFeaturesSheet(workbook, project)

        // 3. 为每个版本创建独立的工作表
        project.versions.forEach { version ->
            createVersionSheet(workbook, version)
        }

        // 保存文件
        val outputFile = FileOutputStream(outputPath)
        workbook.use { it.write(outputFile) }
        outputFile.close()
    }

    private fun createProjectOverviewSheet(workbook: Workbook, project: Project) {
        val sheet = workbook.createSheet("项目总览")

        // 创建标题样式
        val titleStyle = createTitleStyle(workbook)
        val headerStyle = createHeaderStyle(workbook)
        val normalStyle = createNormalStyle(workbook)

        // 项目基本信息
        var rowNum = 0
        createTitleRow(sheet, rowNum++, "项目信息总览", titleStyle)

        val projectInfo = listOf(
            "项目名称" to project.name,
            "项目ID" to project.id,
            "版本数量" to project.versions.size.toString(),
            "功能点总数" to project.versions.sumOf { it.records.size }.toString(),
            "导出时间" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())
        )

        projectInfo.forEachIndexed { index, (label, value) ->
            val row = sheet.createRow(rowNum++)
            createLabelValueRow(row, label, value, headerStyle, normalStyle)
        }

        // 版本列表
        rowNum++
        val versionsTitleRow = sheet.createRow(rowNum++)
        versionsTitleRow.createCell(0).apply {
            setCellValue("版本列表")
            cellStyle = headerStyle
        }

        project.versions.forEachIndexed { index, version ->
            val row = sheet.createRow(rowNum++)
            row.createCell(0).apply {
                setCellValue("${index + 1}. ${version.name}")
                cellStyle = normalStyle
            }
            row.createCell(1).apply {
                setCellValue("功能点: ${version.records.size}个")
                cellStyle = normalStyle
            }
        }

        // 自动调整列宽
        sheet.autoSizeColumn(0)
        sheet.autoSizeColumn(1)
    }

    private fun createAllFeaturesSheet(workbook: Workbook, project: Project) {
        val sheet = workbook.createSheet("功能点总表")
        val headerStyle = createHeaderStyle(workbook)

        // 创建表头
        val headers = listOf("功能点标题", "内容摘要", "类型", "状态", "创建时间", "更新时间", "所属版本")
        val headerRow = sheet.createRow(0)

        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).apply {
                setCellValue(header)
                cellStyle = headerStyle
            }
        }

        // 填充数据
        var rowNum = 1
        project.versions.forEach { version ->
            version.records.forEach { feature ->
                val row = sheet.createRow(rowNum++)
                row.createCell(0).setCellValue(feature.title)
                row.createCell(1).setCellValue(feature.content.take(50) + if (feature.content.length > 50) "..." else "")
                row.createCell(2).setCellValue(feature.type)
                row.createCell(3).setCellValue(
                    when (feature.status) {
                        FeatureStatus.COMPLETED -> "已完成"
                        FeatureStatus.IN_PROGRESS -> "进行中"
                        FeatureStatus.NOT_STARTED -> "未开始"
                    }
                )
                row.createCell(4).setCellValue(formatTime(feature.createTime))
                row.createCell(5).setCellValue(formatTime(feature.modifyTime))
                row.createCell(6).setCellValue(version.name)
            }
        }

        // 自动调整列宽
        for (i in 0 until headers.size) {
            sheet.autoSizeColumn(i)
        }
    }

    private fun createVersionSheet(workbook: Workbook, version: Version) {
        // 工作表名称不能超过31个字符且不能包含特殊字符
        val sheetName = version.name
        val sheet = workbook.createSheet("版本_${sheetName}")
        val headerStyle = createHeaderStyle(workbook)

        // 创建表头
        val headers = listOf("功能点标题", "详细内容", "类型", "状态", "创建时间", "最后更新")
        val headerRow = sheet.createRow(0)

        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).apply {
                setCellValue(header)
                cellStyle = headerStyle
            }
        }

        // 填充版本特定的功能点数据
        var rowNum = 1
        version.records.forEach { feature ->
            val row = sheet.createRow(rowNum++)
            row.createCell(0).setCellValue(feature.title)
            row.createCell(1).setCellValue(feature.content)
            row.createCell(2).setCellValue(feature.type)
            row.createCell(3).setCellValue(
                when (feature.status) {
                    FeatureStatus.COMPLETED -> "已完成"
                    FeatureStatus.IN_PROGRESS -> "进行中"
                    FeatureStatus.NOT_STARTED -> "未开始"
                }
            )
            row.createCell(4).setCellValue(formatTime(feature.createTime))
            row.createCell(5).setCellValue(formatTime(feature.modifyTime))
        }

        // 自动调整列宽
        for (i in 0 until headers.size) {
            sheet.autoSizeColumn(i)
        }
    }

    // 样式创建辅助方法
    private fun createTitleStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                fontName = "微软雅黑"
                fontHeightInPoints = 16
                bold = true
            })
        }
    }

    private fun createHeaderStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                fontName = "微软雅黑"
                fontHeightInPoints = 11
                bold = true
            })
            fillForegroundColor = IndexedColors.GREY_25_PERCENT.getIndex()
            fillPattern = FillPatternType.SOLID_FOREGROUND
            borderBottom = BorderStyle.THIN
        }
    }

    private fun createNormalStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            setFont(workbook.createFont().apply {
                fontName = "微软雅黑"
                fontHeightInPoints = 11
            })
            borderBottom = BorderStyle.THIN
        }
    }

    private fun createTitleRow(sheet: Sheet, rowNum: Int, title: String, style: CellStyle) {
        val row = sheet.createRow(rowNum)
        val cell = row.createCell(0)
        cell.setCellValue(title)
        cell.cellStyle = style
    }

    private fun createLabelValueRow(row: Row, label: String, value: String,
                                    labelStyle: CellStyle, valueStyle: CellStyle) {
        row.createCell(0).apply {
            setCellValue(label)
            cellStyle = labelStyle
        }
        row.createCell(1).apply {
            setCellValue(value)
            cellStyle = valueStyle
        }
    }

    private fun formatTime(timestamp: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date(timestamp))
    }
}