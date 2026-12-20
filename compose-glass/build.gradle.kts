import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.maven.publish)
}

group = providers.gradleProperty("GROUP").get()
version = providers.gradleProperty("VERSION_NAME").get()

kotlin {
    android {
        namespace = "cn.songxukeji.glass"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        buildToolsVersion = "37.0.0"
        minSdk = 24
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }

    // iOS targets only on macOS (or when explicitly enabled); Kotlin/Native cross-compilation is unsupported on Windows.
    val enableIos = providers.gradleProperty("glass.ios").orNull?.toBoolean()
        ?: System.getProperty("os.name").startsWith("Mac", ignoreCase = true)
    if (enableIos) {
        iosArm64()
        iosSimulatorArm64()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            api(libs.backdrop)
            api(libs.compose.material3)
            api(libs.compose.ui)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
            implementation(libs.compose.ui.graphics)
            implementation(libs.kyant.shapes)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        getByName("desktopTest").dependencies {
            implementation(compose.desktop.currentOs)
        }
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("java.awt.headless", "true")
}

mavenPublishing {
    coordinates(artifactId = "compose-glass")
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    pom {
        name.set("Compose Glass")
        description.set("Sea glass material for Compose Multiplatform, built on Backdrop")
        inceptionYear.set("2026")
        url.set("https://github.com/wenjinglabs/ComposeGlass")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("wenjinglabs")
                name.set("wenjinglabs")
                email.set("125177842+wenjinglabs@users.noreply.github.com")
                url.set("https://github.com/wenjinglabs")
            }
        }
        scm {
            url.set("https://github.com/wenjinglabs/ComposeGlass")
            connection.set("scm:git:git://github.com/wenjinglabs/ComposeGlass.git")
            developerConnection.set("scm:git:ssh://git@github.com/wenjinglabs/ComposeGlass.git")
        }
    }
}
