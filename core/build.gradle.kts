import org.gradle.plugins.ide.idea.model.IdeaModel
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.dsl.kotlinExtension

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.maven.publish)
}

kotlin {
    compilerOptions {
        moduleName = "kmp.gen.core"
        jvmTarget = JvmTarget.JVM_11
        freeCompilerArgs.add("-Xjdk-release=11")
        apiVersion = KotlinVersion.KOTLIN_2_2
        languageVersion = KotlinVersion.KOTLIN_2_2
    }
    coreLibrariesVersion = "2.2.21"
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 11
}

dependencies {
    api(libs.swagger.parser)
    implementation(libs.kotlinpoet)
}

mavenPublishing {
    coordinates(
        artifactId = name
    )
}

val buildConfigDir = layout.buildDirectory.dir("generated/buildConfig")
pluginManager.withPlugin("idea") {
    extensions.configure<IdeaModel> {
        module {
            generatedSourceDirs.add(buildConfigDir.get().asFile)
        }
    }
}

val generateBuildConfig = tasks.register<GenerateBuildConfigTask>("generateBuildConfig") {
    description = "Generates the BuildConfig file. Exposes compose/companion/ktor version as String."
    outputDir = buildConfigDir
    compose = libs.versions.compose
    ktor = libs.versions.ktor
    companion = project.version.toString()
}

kotlinExtension.sourceSets {
    maybeCreate("main").kotlin {
        srcDir(generateBuildConfig)
    }
}
