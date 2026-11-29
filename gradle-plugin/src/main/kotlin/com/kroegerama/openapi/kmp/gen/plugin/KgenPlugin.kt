package com.kroegerama.openapi.kmp.gen.plugin

import com.android.build.api.variant.AndroidComponentsExtension
import com.kroegerama.openapi.kmp.gen.BuildConfig
import com.kroegerama.openapi.kmp.gen.Constants
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.HasConfigurableKotlinCompilerOptions
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSetContainer
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion

class KgenPlugin : Plugin<Project> {

    private fun Project.log(msg: String) {
        logger.info(msg)
    }

    override fun apply(project: Project) {
        val extension = project.extensions.create(Constants.EXTENSION_NAME, KgenExtension::class.java)
        val specTasks = mutableListOf<TaskProvider<KgenTask>>()
        var compilerOptionsConfigured = false

        val generateAll = project.tasks.register(Constants.TASK_NAME_PREPARE_ALL) { task ->
            task.group = Constants.TASK_GROUP
            task.description = Constants.TASK_DESCRIPTION
        }

        extension.specs.all spec@{ specInfo ->
            val taskName = Constants.TASK_NAME_PREPARE_PREFIX + specInfo.name
            val outputDirectory = project.layout.buildDirectory.dir(Constants.PLUGIN_BUILD_OUTPUT_PATH).map { it.dir(specInfo.name) }
            val task = project.tasks.register(taskName, KgenTask::class.java) { task ->
                task.group = Constants.TASK_GROUP
                task.description = Constants.TASK_DESCRIPTION
                task.setProperties(extension, specInfo, outputDirectory)
            }
            specTasks.add(task)
            generateAll.configure { it.dependsOn(task) }
        }

        project.tasks.withType(Jar::class.java).configureEach {
            it.dependsOn(generateAll)
        }

        project.tasks.named { it == "prepareKotlinIdeaImport" }.configureEach {
            it.dependsOn(generateAll)
        }

        fun configureCompilerOptionsOnce() {
            if (!compilerOptionsConfigured) {
                compilerOptionsConfigured = project.configureCompilerOptions()
            }
        }

        project.pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
            project.log("configure 'org.jetbrains.kotlin.jvm'")
            project.requireMinimumKotlinPluginVersion()
            configureCompilerOptionsOnce()
            project.configureKotlinSourceSetContainers(extension)
        }

        project.pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
            project.log("configure 'org.jetbrains.kotlin.multiplatform'")
            project.requireMinimumKotlinPluginVersion()
            configureCompilerOptionsOnce()
            project.configureKotlinSourceSetContainers(extension)
        }

        project.pluginManager.withPlugin("org.jetbrains.kotlin.android") {
            project.log("configure 'org.jetbrains.kotlin.android'")
            project.requireMinimumKotlinPluginVersion()
            configureCompilerOptionsOnce()
        }

        project.pluginManager.withPlugin("com.android.base") {
            project.log("configure 'com.android.base'")
            project.requireMinimumKotlinPluginVersion()
            configureCompilerOptionsOnce()
            project.configureAndroidComponents(specTasks)
        }

        project.afterEvaluate {
            val hasSerializationPlugin = project.pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.serialization")
            if (!hasSerializationPlugin) {
                throw GradleException(
                    "Kotlin Serialization plugin missing: " +
                            "'org.jetbrains.kotlin.plugin.serialization' must be added to the project '${project.name}'"
                )
            }
        }
    }

    private fun Project.configureCompilerOptions(): Boolean {
        val configurable = extensions.findByType(HasConfigurableKotlinCompilerOptions::class.java) ?: return false
        log("configure KotlinCompilerOptions ${configurable.javaClass.simpleName}")
        configurable.compilerOptions {
            optIn.add("kotlin.uuid.ExperimentalUuidApi")
            optIn.add("kotlin.time.ExperimentalTime")
            optIn.add("kotlinx.serialization.ExperimentalSerializationApi")
        }
        return true
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    private fun Project.configureKotlinSourceSetContainers(
        kgenExtension: KgenExtension
    ) {
        extensions.configure(KotlinSourceSetContainer::class.java) { container ->
            container.sourceSets.named(sourceSetNames::contains).configureEach { sourceSet ->
                log("configure KotlinSourceSetContainer '${sourceSet.name}'")

                kgenExtension.specs.all { specInfo ->
                    log("\tadd generated sources of '${specInfo.name}' to srcDir")
                    val task = tasks.named(Constants.TASK_NAME_PREPARE_PREFIX + specInfo.name, KgenTask::class.java)
                    sourceSet.generatedKotlin.srcDir(task.flatMap { it.output })
                }

                log("\tadd companion dependency version ${BuildConfig.COMPANION} to SourceSet")
                sourceSet.dependencies {
                    api("com.kroegerama.openapi-kmp-gen:companion:${BuildConfig.COMPANION}")
                }
            }
        }
    }

    private fun Project.requireMinimumKotlinPluginVersion() {
        val version = getKotlinPluginVersion()
        val parts = version.split('.').map { part -> part.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        if (!KotlinVersion(parts.getOrElse(0) { 0 }, parts.getOrElse(1) { 0 }).isAtLeast(2, 3)) {
            throw GradleException(
                "OpenAPI KMP Gen requires the Kotlin Gradle plugin 2.3.0 or newer, found $version in project '$name'. " +
                        "With AGP's built-in Kotlin, declare 'org.jetbrains.kotlin.plugin.serialization' 2.3.0 or newer " +
                        "in the same plugins {} block as the Android Gradle plugin."
            )
        }
    }

    private fun Project.configureAndroidComponents(
        specTasks: List<TaskProvider<KgenTask>>
    ) {
        extensions.configure(AndroidComponentsExtension::class.java) { extension ->
            log("configure AndroidComponentsExtension ${extension.pluginVersion}")

            extension.onVariants(extension.selector().all()) { variant ->
                if (pluginManager.hasPlugin("org.jetbrains.kotlin.multiplatform")) {
                    return@onVariants
                }
                log("\tadd generated sources to variant '${variant.name}'")
                val sources = variant.sources.kotlin!!
                specTasks.forEach { task ->
                    sources.addGeneratedSourceDirectory(task, KgenTask::output)
                }
            }
        }

        afterEvaluate {
            if (!pluginManager.hasPlugin("org.jetbrains.kotlin.multiplatform")) {
                log("add companion dependency version ${BuildConfig.COMPANION} to project '$name'")
                dependencies.add("api", "com.kroegerama.openapi-kmp-gen:companion:${BuildConfig.COMPANION}")
            }
        }
    }

    companion object {
        private val sourceSetNames = listOf("main", "commonMain")
    }
}
