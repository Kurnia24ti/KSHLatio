// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // [P13] KSP untuk Room compiler
    alias(libs.plugins.ksp) apply false
}
