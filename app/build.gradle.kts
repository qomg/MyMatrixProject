import com.android.build.api.artifact.SingleArtifact

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.tencent.matrix-plugin")
    id("com.example.write-java-version")
}

matrix {
    version = "2.0.0"
    enable = true
    outputDir.set(layout.buildDirectory.file("matrix").get().asFile)

    // 嵌套扩展的正确配置方式
    trace.apply {
        enableAnr = true
        anrThreshold = 5000L
        enableFps = true
        fpsReportDir = "fps_reports"
        ignoredPackages = listOf("android.support", "androidx")
    }

    memory.apply {
        enableLeak = true
        dumpInterval = 2000
        maxHeapDumpCount = 5
        analyzeTimeout = 60000L
    }

    // 命名域对象配置
    databases {
        register("primary") {
            url = "jdbc:mysql://localhost:3306/primary"
            user = "admin"
            password = "secret"
            poolSize = 20
        }
        register("replica") {
            url = "jdbc:mysql://localhost:3306/replica"
            user = "readonly"
            password = "readonly"
            poolSize = 10
        }
    }
}

android {
    namespace = "com.example.myapplication"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    androidComponents {
        onVariants(selector().withBuildType("debug")) { variant ->
            try {
                val artifacts = variant.artifacts

                // 安全获取产物
                val apk = artifacts.get(SingleArtifact.APK).orNull
                if (apk == null) {
                    println("APK not available for ${variant.name} (might be a library)")
                }

            } catch (e: Exception) {
                println("Error processing variant ${variant.name}: ${e.message}")
            }
        }

        onVariants { variant ->
            println("Variant name: ${variant.name}")
            println("Build type: ${variant.buildType}")
            println("Flavor: ${variant.flavorName}")
            println("Min SDK: ${variant.minSdk}")
            println("Target SDK: ${variant.targetSdk}")

            // 变体属性
            println("Debuggable: ${variant.debuggable}")
            //TODO println("Test only: ${variant.testOnly}")
            println("Signing config: ${variant.signingConfig}")

            println("=== Detailed variant info: ${variant.name} ===")

            // 编译配置
            println("Min SDK: ${variant.minSdk}")
            println("Target SDK version: ${variant.targetSdk}")

            // 依赖配置
            println("Runtime configurations:")
            variant.runtimeConfiguration.incoming.dependencies.forEach { dep ->
                println("  - ${dep.group}:${dep.name}:${dep.version}")
            }

            println("Compile configurations:")
            variant.compileConfiguration.incoming.dependencies.forEach { dep ->
                println("  - ${dep.group}:${dep.name}:${dep.version}")
            }

//            // 清单占位符
//            println("Manifest placeholders:")
//            variant.manifestPlaceholders.get().forEach { (key, value) ->
//                println("  - $key: $value")
//            }

//            // 构建配置字段
//            println("Build config fields:")
//            variant.buildConfigFields?.get()?.forEach { (key, value) ->
//                println("  - $key: ${value.value} (${value.type})")
//            }


            println("=== Sources for ${variant.name} ===")

            // 遍历所有源集
            // Java 源文件
            println("Java sources:")
            variant.sources.java?.all?.get()?.forEach { println("  - $it") }
            // Kotlin 源文件
            println("Kotlin sources:")
            variant.sources.kotlin?.all?.get()?.forEach { println("  - $it") }
            // 资源
            println("Resources:")
            variant.sources.resources?.all?.get()?.forEach { println("  - $it") }
            // 清单文件
            println("Manifest: ${variant.sources.manifests.all.get().joinToString(", ")}")
            // Assets
            println("Assets dirs:")
            variant.sources.assets?.all?.get()?.forEach { println("  - $it") }
            // AIDL
            println("AIDL sources:")
            variant.sources.aidl?.all?.get()?.forEach { println("  - $it") }
            // JNI
            println("JNI libs dirs:")
            variant.sources.jniLibs?.all?.get()?.forEach { println("  - $it") }
            // 渲染脚本
            println("RenderScript sources:")
            variant.sources.renderscript?.all?.get()?.forEach { println("  - $it") }
            // 着色器
            println("Shader sources:")
            variant.sources.shaders?.all?.get()?.forEach { println("  - $it") }


            println("=== Artifacts for ${variant.name} ===")

            val artifacts = variant.artifacts
            //                // 获取已编译的类
//                val classes = artifacts.get(SingleArtifact.CLASSES)
//                println("Classes artifact: $classes")

            // 获取 APK
            val apk = artifacts.get(SingleArtifact.APK)
            println("APK artifact: $apk")

            // 获取 AAR
            val aar = artifacts.get(SingleArtifact.AAR)
            println("AAR artifact: $aar")

//                // 获取资源
//                val resources = artifacts.get(SingleArtifact.MERGED_RES)
//                println("Merged resources: $resources")

            // 获取清单
            val manifest = artifacts.get(SingleArtifact.MERGED_MANIFEST)
            println("Merged manifest: $manifest")

//                // 获取所有产物类型
//                val allArtifacts = artifacts.getBuildableArtifacts()
//                allArtifacts.forEach { artifact ->
//                    println("Available artifact: ${artifact.key}")
//                }

//            variant.artifacts?.let { artifacts ->
//                // 1. 使用产物
//                artifacts.get(SingleArtifact.CLASSES).forEach { classesDir ->
//                    // 处理已编译的类文件
//                    doSomethingWithClasses(classesDir)
//                }
//
//                // 2. 在产物上执行任务
//                artifacts.use(taskThatProducesFile)
//                    .wiredWith { it.outputFile }
//                    .toTransform(SingleArtifact.APK)
//
//                // 3. 注册自定义任务
//                artifacts.use(transformTask)
//                    .wiredWithFiles(
//                        TransformTask::inputDir,
//                        TransformTask::outputDir
//                    )
//                    .toTransform(SingleArtifact.CLASSES)
//            }

//            // 为每个变体创建代码检查任务
//            val checkTask = project.tasks.register(
//                "check${variant.name.capitalize()}Code",
//                CheckCodeTask::class.java
//            ) { task ->
//                task.variantName = variant.name
//                task.inputDirs = variant.sources?.java?.srcDirs ?: emptySet()
//                task.outputFile = project.file("${project.buildDir}/reports/code-check/${variant.name}.html")
//            }
//
//            // 在编译前运行
//            variant.artifacts?.use(checkTask)
//                ?.wiredWith(CheckCodeTask::outputFile)
//                ?.toAppendTo(SingleArtifact.ALL_CLASSES_DIRS)


//            // 为特定变体添加自定义资源目录
//            variant.sources?.resources?.let { resources ->
//                val customResDir = project.file("src/${variant.name}/customRes")
//                if (customResDir.exists()) {
//                    resources.srcDir(customResDir)
//                }
//            }
//
//            // 处理合并后的资源
//            variant.artifacts?.let { artifacts ->
//                artifacts.get(SingleArtifact.MERGED_RES).forEach { mergedResDir ->
//                    val optimizeTask = project.tasks.register(
//                        "optimize${variant.name.capitalize()}Resources",
//                        OptimizeResourcesTask::class.java
//                    ) { task ->
//                        task.inputDir = mergedResDir
//                        task.outputDir = project.file("${project.buildDir}/intermediates/optimized-res/${variant.name}")
//                    }
//
//                    // 用优化后的资源替换原始资源
//                    artifacts.use(optimizeTask)
//                        .wiredWithFiles(
//                            OptimizeResourcesTask::inputDir,
//                            OptimizeResourcesTask::outputDir
//                        )
//                        .toTransform(SingleArtifact.MERGED_RES)
//                }
//            }

//            variant.artifacts?.let { artifacts ->
//                // 处理 APK
//                artifacts.get(SingleArtifact.APK).ifPresent { apk ->
//                    val signTask = project.tasks.register(
//                        "customSign${variant.name.capitalize()}",
//                        SignApkTask::class.java
//                    ) { task ->
//                        task.inputApk = apk
//                        task.outputApk = project.file("${project.buildDir}/outputs/apk/${variant.name}/custom-signed.apk")
//                        task.keystore = project.file("keystore.jks")
//                    }
//
//                    artifacts.use(signTask)
//                        .wiredWithFiles(SignApkTask::inputApk, SignApkTask::outputApk)
//                        .toTransform(SingleArtifact.APK)
//                }
//
//                // 处理 AAR
//                artifacts.get(SingleArtifact.AAR).ifPresent { aar ->
//                    val publishTask = project.tasks.register(
//                        "publish${variant.name.capitalize()}Aar",
//                        PublishAarTask::class.java
//                    ) { task ->
//                        task.inputAar = aar
//                        task.repositoryUrl = "https://maven.company.com/repository"
//                    }
//                }
//            }

        }
    }

}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}