import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun apiBaseUrl(url: String) = url.trim().trimEnd('/') + "/"

val debugApiBaseUrl = apiBaseUrl(localProperties.getProperty("paypulse.apiBaseUrl", "http://10.0.2.2:8080"))

val releaseApiBaseUrl = apiBaseUrl(
    localProperties.getProperty("paypulse.releaseApiBaseUrl")
        ?: providers.gradleProperty("paypulse.releaseApiBaseUrl").getOrElse("https://api.paypulse.invalid")
)

val releaseStoreFile: String? = localProperties.getProperty("paypulse.release.storeFile")

val debugCleartextHosts = listOf("10.0.2.2", "localhost", "127.0.0.1") +
    listOfNotNull(URI(debugApiBaseUrl).takeIf { it.scheme == "http" }?.host)

abstract class DebugNetworkSecurityConfigTask : DefaultTask() {
    @get:Input
    abstract val cleartextHosts: ListProperty<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val file = outputDirectory.file("xml/network_security_config.xml").get().asFile
        file.parentFile.mkdirs()
        file.writeText(buildString {
            appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
            appendLine("<network-security-config>")
            appendLine("""    <base-config cleartextTrafficPermitted="false" />""")
            appendLine("""    <domain-config cleartextTrafficPermitted="true">""")
            cleartextHosts.get().distinct().forEach {
                appendLine("""        <domain includeSubdomains="false">$it</domain>""")
            }
            appendLine("    </domain-config>")
            appendLine("</network-security-config>")
        })
    }
}

android {
    namespace = "com.example.paypulse"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.paypulse"
        minSdk = 26
        targetSdk = 37
        versionCode = 4
        versionName = "0.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile)
                storePassword = localProperties.getProperty("paypulse.release.storePassword")
                keyAlias = localProperties.getProperty("paypulse.release.keyAlias")
                keyPassword = localProperties.getProperty("paypulse.release.keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", "\"$debugApiBaseUrl\"")
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiBaseUrl\"")
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents {
    onVariants(selector().withBuildType("debug")) { variant ->
        val taskName = "generate${variant.name.replaceFirstChar { it.uppercase() }}NetworkSecurityConfig"
        val generateConfig = tasks.register<DebugNetworkSecurityConfigTask>(taskName) {
            cleartextHosts.set(debugCleartextHosts)
        }
        variant.sources.res?.addGeneratedSourceDirectory(
            generateConfig,
            DebugNetworkSecurityConfigTask::outputDirectory
        )
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":report-fake"))
    runtimeOnly(project(":report-pdf"))
    runtimeOnly(project(":report-csv"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}