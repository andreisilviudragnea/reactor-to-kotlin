import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id("org.jetbrains.intellij.platform") version "2.20.1"
    kotlin("jvm") version "2.4.21"
    id("org.jlleitschuh.gradle.ktlint") version "15.0.1"
}

group = "io.dragnea"
version = "0.1"

repositories {
    mavenCentral()

    intellijPlatform {
        defaultRepositories()
    }
}

val testProjectLibraries: Configuration by configurations.creating

dependencies {
    intellijPlatform {
        intellijIdea("2025.3.6.3")
        bundledPlugins("com.intellij.java", "org.jetbrains.kotlin")
        testFramework(TestFrameworkType.Platform)
        testFramework(TestFrameworkType.Plugin.Java)
    }

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.opentest4j:opentest4j:1.3.0")

    testProjectLibraries("io.projectreactor:reactor-core:3.9.0")
    testProjectLibraries("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.11.0")
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "253"
            untilBuild = provider { null }
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }
}

kotlin {
    compilerOptions {
        apiVersion = KotlinVersion.KOTLIN_2_2
        allWarningsAsErrors = true
        optIn.add("org.jetbrains.kotlin.utils.addToStdlib.UnsafeCastFunction")
    }
}

tasks {
    runIde {
        maxHeapSize = "4G"
    }

    test {
        systemProperty("reactor2kotlin.testProjectLibraries", testProjectLibraries.asPath)
    }
}
