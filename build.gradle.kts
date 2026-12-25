// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.gms.oss.licenses) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp.gradle.plugin) apply false
    alias(libs.plugins.ktlint.plugin) apply false
}

tasks.register<Delete>("clean").configure {
    delete(rootProject.layout.buildDirectory)
}
