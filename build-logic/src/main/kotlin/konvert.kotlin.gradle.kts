import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") // version defined in build-logic/build.gradle.kts -> dependencies
    id("org.jetbrains.kotlinx.kover")
}

dependencies {
    implementation(kotlinStdlib)
}

configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.javassist" && requested.name == "javassist") {
            useVersion("3.30.2-GA")
            because("CVE-2023-33942, CVE-2021-4235")
        }
        // auto-service-ksp 1.2.0 (its latest) drags Guava 33.2.1 onto the KSP processor classpath.
        if (requested.group == "com.google.guava" && requested.name == "guava") {
            useVersion("33.8.0-jre")
            because("CVE-2026-102554")
        }
    }
}

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kover {
    if (System.getenv("CI") == null) {
        disable()
    }
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions.jvmTarget = JvmTarget.JVM_17
    compilerOptions.javaParameters = true
}


tasks.test {
    // increase memory for KSP2
    maxHeapSize = "2048m"
}
