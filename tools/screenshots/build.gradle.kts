/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    compilerOptions {
        optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
        optIn.add("androidx.compose.material3.ExperimentalMaterial3ExpressiveApi")
        optIn.add(
            "androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi"
        )
    }

    jvm()

    sourceSets {
        jvmMain.dependencies {
            implementation(projects.shared.core)
            implementation(projects.shared.ui)
            implementation(projects.shared.logic)

            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.windowsizeclass)
            implementation(libs.androidx.window.core)

            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

// `./gradlew :tools:screenshots:run` renders every frame into the fastlane directory.
compose.desktop {
    application {
        mainClass = "com.shub39.grit.screenshots.MainKt"

        // A capped heap keeps the renderer from growing into the machine's memory: every frame
        // allocates a 3840x2160 surface and the JVM never needs more than a few hundred MB for it.
        jvmArgs +=
            listOf(
                "-Djava.awt.headless=true",
                "-Dapple.awt.UIElement=true",
                "-Xmx1g",
                "-XX:MaxMetaspaceSize=512m",
            )
    }
}
