package com.tencent.matrix.plugin.tasks

import com.tencent.matrix.plugin.MatrixExtension
import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

abstract class MatrixTraceTask : DefaultTask() {

    @get:Internal
    abstract val matrixExtension: Property<MatrixExtension>

    @TaskAction
    fun execute() {
        val ext = matrixExtension.get()
        val traceConfig = ext.trace

        logger.lifecycle("Running Matrix Trace Analysis")
        logger.lifecycle("  ANR Detection: ${traceConfig.enableAnr.get()}")
        logger.lifecycle("  FPS Monitoring: ${traceConfig.enableFps.get()}")

        if (traceConfig.enableAnr.get()) {
            logger.info("Starting ANR monitor with threshold: ${traceConfig.anrThreshold.get()}ms")
            // 实现 ANR 监控逻辑
        }

        if (traceConfig.enableFps.get()) {
            logger.info("Starting FPS monitor, reports will be saved to: ${traceConfig.fpsReportDir.get()}")
            // 实现 FPS 监控逻辑
        }
    }
}