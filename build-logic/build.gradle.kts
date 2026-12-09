plugins {
    `kotlin-dsl`
}
dependencies {
    implementation("org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:${property("kotlin.version")}")
    implementation("org.jetbrains.kotlinx.kover:org.jetbrains.kotlinx.kover.gradle.plugin:${property("kover.version")}")
    implementation("com.vanniktech.maven.publish:com.vanniktech.maven.publish.gradle.plugin:${property("mavenPublish.version")}")
}

repositories {
    gradlePluginPortal() // so that external plugins can be resolved in dependencies section
    mavenCentral()
}

configurations.configureEach {
    resolutionStrategy.eachDependency {
        // Kover's IntelliJ coverage reporter drags FreeMarker 2.3.32 onto the build classpath.
        if (requested.group == "org.freemarker" && requested.name == "freemarker") {
            useVersion("2.3.35")
            because("CVE-2026-84939")
        }
        if (requested.group == "commons-codec" && requested.name == "commons-codec") {
            useVersion("1.23.0")
            because("commons-codec CVE mitigation")
        }
    }
}
