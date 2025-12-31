// matrix-plugin/build.gradle.kts
plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
}

println("embeddedKotlinVersion=${embeddedKotlinVersion}")

repositories {
    mavenLocal()
    google()
    mavenCentral()
    gradlePluginPortal()
}

group = "com.tencent.matrix"
version = "2.1.0"

gradlePlugin {
    plugins {
        create("matrixPlugin") {
            id = "com.tencent.matrix-plugin"
            implementationClass = "com.tencent.matrix.plugin.MatrixPlugin"
            displayName = "Matrix Performance Plugin"
            description = "Android performance monitoring and optimization plugin"
        }
    }
}

dependencies {
    compileOnly(gradleApi())
    compileOnly("com.android.tools.build:gradle:8.5.0")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    jvmToolchain(11)
}