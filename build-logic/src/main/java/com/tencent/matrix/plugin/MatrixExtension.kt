package com.tencent.matrix.plugin

import org.gradle.api.Named
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import java.io.File

abstract class MatrixExtension(
    private val objects: ObjectFactory
) {
    // 基本属性
    abstract val version: Property<String>
    abstract val enable: Property<Boolean>
    abstract val outputDir: DirectoryProperty

    // 嵌套扩展 - 正确方式
    val trace: TraceExtension
        get() = objects.newInstance(TraceExtension::class.java)

    val memory: MemoryExtension
        get() = objects.newInstance(MemoryExtension::class.java)

    // 命名域对象容器
    val databases: NamedDomainObjectContainer<DatabaseExtension>
        get() = objects.domainObjectContainer(DatabaseExtension::class.java) { name ->
            objects.newInstance(DatabaseExtension::class.java, name)
        }

    init {
        // 设置默认值
        version.convention("1.0.0")
        enable.convention(true)
        outputDir.set(File("build/matrix"))
    }
}

abstract class TraceExtension() {
    abstract val enableAnr: Property<Boolean>
    abstract val anrThreshold: Property<Long>
    abstract val enableFps: Property<Boolean>
    abstract val fpsReportDir: Property<String>
    abstract val ignoredPackages: ListProperty<String>

    init {
        enableAnr.convention(true)
        anrThreshold.convention(5000L)
        enableFps.convention(true)
        fpsReportDir.convention("fps_reports")
        ignoredPackages.convention(listOf())
    }
}

abstract class MemoryExtension() {
    abstract val enableLeak: Property<Boolean>
    abstract val dumpInterval: Property<Int>
    abstract val maxHeapDumpCount: Property<Int>
    abstract val analyzeTimeout: Property<Long>

    init {
        enableLeak.convention(true)
        dumpInterval.convention(1000)
        maxHeapDumpCount.convention(3)
        analyzeTimeout.convention(30000L)
    }
}

abstract class DatabaseExtension(
    val alias: String
) : Named {
    override fun getName(): String = alias

    abstract val url: Property<String>
    abstract val user: Property<String>
    abstract val password: Property<String>
    abstract val poolSize: Property<Int>

    init {
        url.convention("")
        user.convention("")
        password.convention("")
        poolSize.convention(10)
    }
}