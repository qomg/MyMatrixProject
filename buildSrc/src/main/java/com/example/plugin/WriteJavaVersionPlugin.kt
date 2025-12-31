package com.example.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension

class WriteJavaVersionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.providers.gradleProperty("javaVersion").orNull?.let {
            throw IllegalArgumentException("The 'javaVersion' property is reserved by WriteJavaVersionPlugin. Please remove it from your gradle.properties file.")
        }
        target.tasks.register("writeJavaVersion", WriteJavaVersionTask::class.java) {
            try {
                val javaPlugin = target.extensions.getByName("java") as JavaPluginExtension
                val version = javaPlugin.toolchain.languageVersion.get().toString()
                javaVersion.set(version)
                output.set(target.layout.buildDirectory.file("writeJavaVersion/javaVersion.txt"))
            } catch (e: Exception) {
                throw IllegalStateException("Java plugin is not applied. Please apply the Java plugin before using WriteJavaVersionPlugin.", e)
            }
        }
    }
}