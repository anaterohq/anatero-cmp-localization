plugins {
    id("com.anatero.compose")
    id("com.anatero.library-publish")
}

kotlin {
    wasmJs { binaries.executable() }
    jvm { compilerOptions { freeCompilerArgs.add("-Xjdk-release=17") } }

    sourceSets {
        commonMain.dependencies {
            api(anatero.compose.ui)
        }
        jvmTest.dependencies {
            implementation(anatero.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
        wasmJsTest.dependencies {
            implementation(anatero.compose.ui.test)
        }
    }
}
