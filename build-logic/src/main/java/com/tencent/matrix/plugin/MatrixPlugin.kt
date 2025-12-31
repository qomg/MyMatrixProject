package com.tencent.matrix.plugin

import com.tencent.matrix.plugin.tasks.MatrixMemoryTask
import com.tencent.matrix.plugin.tasks.MatrixReportTask
import com.tencent.matrix.plugin.tasks.MatrixTraceTask
import org.gradle.api.Plugin
import org.gradle.api.Project

class MatrixPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val objects = project.objects

        // 创建扩展
        val extension = project.extensions.create("matrix", MatrixExtension::class.java, objects)

        // 监听扩展配置
        project.afterEvaluate {
            if (extension.enable.get()) {
                logger.lifecycle("Matrix plugin enabled for [${project.name}]")
                logger.lifecycle("  Version: ${extension.version.get()}")
                logger.lifecycle("  Output: ${extension.outputDir.get()}")

                // 打印 Trace 配置
                logger.info("  Trace Configuration:")
                logger.info("    - ANR Enabled: ${extension.trace.enableAnr.get()}")
                logger.info("    - ANR Threshold: ${extension.trace.anrThreshold.get()}ms")
                logger.info("    - FPS Enabled: ${extension.trace.enableFps.get()}")

                // 打印 Memory 配置
                logger.info("  Memory Configuration:")
                logger.info("    - Leak Detection: ${extension.memory.enableLeak.get()}")
                logger.info("    - Dump Interval: ${extension.memory.dumpInterval.get()}ms")
            }
        }

        // 自动配置
        project.afterEvaluate {
            if (extension.enable.get()) {
                println("Matrix Plugin is enabled. Version: ${extension.version.get()}")
                configureTasks(project, extension)
            } else {
                println("Matrix Plugin is disabled.")
            }
        }
    }

    private fun configureTasks(project: Project, extension: MatrixExtension) {
        // 注册 Matrix 任务
        project.tasks.register("matrixReport", MatrixReportTask::class.java) {
            group = "Matrix"
            description = "Generate Matrix performance report"

            matrixExtension.set(extension)
            reportDir.set(project.layout.buildDirectory.dir("reports/matrix"))
        }

        // 注册 Trace 任务
        project.tasks.register("matrixTrace", MatrixTraceTask::class.java) {
            group = "Matrix"
            description = "Run Matrix trace analysis"

            matrixExtension.set(extension)
        }

        // 注册 Memory 任务
        project.tasks.register("matrixMemory", MatrixMemoryTask::class.java) {
            group = "Matrix"
            description = "Run Matrix memory analysis"

            matrixExtension.set(extension)
        }
    }
}