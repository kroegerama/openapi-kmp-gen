import org.gradle.plugins.ide.idea.model.IdeaModel
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSetContainer

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.maven.publish)
}

tasks.withType<JavaCompile>().configureEach {
    if ("compileJvm" in name) {
        options.release = 11
    }
}

kotlin {
    explicitApi()

    compilerOptions {
        apiVersion = KotlinVersion.KOTLIN_2_3
        languageVersion = KotlinVersion.KOTLIN_2_3

        optIn.add("kotlin.contracts.ExperimentalContracts")
        optIn.add("kotlin.io.encoding.ExperimentalEncodingApi")
        optIn.add("kotlin.time.ExperimentalTime")
        optIn.add("kotlinx.serialization.ExperimentalSerializationApi")

        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    coreLibrariesVersion = "2.3.21"

    jvm {
        compilerOptions {
            freeCompilerArgs.add("-Xjdk-release=11")
            moduleName = "kmp.gen.companion"
            jvmTarget = JvmTarget.JVM_11
        }
    }

    android {
        namespace = "com.kroegerama.openapi.kmp.gen.companion"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt())
        }
        minSdk {
            version = release(libs.versions.android.minSdk.get().toInt())
        }
        enableCoreLibraryDesugaring = true

        compilerOptions {
            moduleName = "kmp.gen.companion"
            jvmTarget = JvmTarget.JVM_11
        }

        withHostTest { }
    }

    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    mingwX64()
    linuxX64()

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.collections.immutable)
            api(libs.kotlinx.serialization.json)
            api(libs.ktor.client.core)
            api(libs.ktor.client.content.negotiation)
            api(libs.ktor.client.auth)
            api(libs.ktor.serialization.kotlinx.json)
            api(libs.arrow.core)
            api(libs.androidx.compose.runtime.annotation)
        }
        androidMain.dependencies {
            api(libs.ktor.client.okhttp)
            api(libs.kotlinx.coroutines.android)
        }
        jvmMain.dependencies {
            api(libs.ktor.client.okhttp)
        }
        appleMain.dependencies {
            api(libs.ktor.client.darwin)
        }
        linuxMain.dependencies {
            api(libs.ktor.client.curl)
        }
        mingwMain.dependencies {
            api(libs.ktor.client.winhttp)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        named("androidHostTest").dependencies {
            implementation(libs.robolectric)
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar)
}

tasks.withType<Test>().configureEach {
    if (name == "testAndroidHostTest") {
        // Robolectric's FileDescriptor interceptor reflects into jdk.internal.access on SDK 36+.
        jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
    }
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

extensions.configure<KotlinSourceSetContainer>("kotlin") {
    sourceSets.named("commonMain") {
        kotlin.srcDir(generateBuildConfig)
    }
}
