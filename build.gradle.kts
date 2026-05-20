// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // 프로젝트 수준에는 뒤에 apply false를 붙여줍니다
    alias(libs.plugins.google.services) apply false
}