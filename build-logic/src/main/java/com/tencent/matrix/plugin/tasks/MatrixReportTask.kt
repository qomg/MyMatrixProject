package com.tencent.matrix.plugin.tasks

import com.tencent.matrix.plugin.MatrixExtension
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

abstract class MatrixReportTask : DefaultTask() {

    @get:Internal
    abstract val matrixExtension: Property<MatrixExtension>

    @get:OutputDirectory
    abstract val reportDir: DirectoryProperty


    @TaskAction
    fun generateReport() {
        println("Generating Matrix Report...")
        // 这里可以添加生成报告的具体逻辑
        val extensions = matrixExtension.orNull
        val outputDir = reportDir.get().asFile
        println("Matrix Version: ${extensions?.version?.get()}")
        println("Report will be generated at: ${outputDir.absolutePath}")
        // 模拟生成报告文件
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }
        val reportFile = outputDir.resolve("matrix_report.html")
        reportFile.writeText("<html><body><h1>Matrix Report</h1></body></html>")
        println("Report generated: ${reportFile.absolutePath}")
    }

}