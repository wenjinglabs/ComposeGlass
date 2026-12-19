plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.maven.publish)
}

group = "cn.songxukeji.glass"
version = "0.1.0"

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

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            api(libs.backdrop)
            api(libs.compose.ui)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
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
    coordinates("cn.songxukeji.glass", "compose-glass", "0.1.0")

    pom {
        name.set("Compose Glass")
        description.set("Sea glass material for Compose Multiplatform, built on Backdrop")
        inceptionYear.set("2026")
        url.set("https://github.com/songxukeji/ComposeGlass")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        scm {
            url.set("https://github.com/songxukeji/ComposeGlass")
            connection.set("scm:git:git://github.com/songxukeji/ComposeGlass.git")
            developerConnection.set("scm:git:ssh://git@github.com/songxukeji/ComposeGlass.git")
        }
    }
}
