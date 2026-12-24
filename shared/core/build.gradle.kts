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
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xreturn-value-checker=full",
            "-Xexpect-actual-classes",
            "-Xcontext-sensitive-resolution",
            "-Xcompanion-blocks-and-extensions",
            "-Xfull-value-classes"
        )
        optIn.addAll(
            "ExperimentalStdlibApi"
        )
    }

    jvm()

    android {
        namespace = "com.shub39.grit.shared.core"
        compileSdk {
            version = release(libs.versions.targetSdk.get().toInt()) { minorApiLevel = 2 }
        }
        minSdk = libs.versions.minSdk.get().toInt()

        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.coroutines)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
