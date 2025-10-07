plugins {
    kotlin("jvm")
    application
}

kotlin {
    compilerOptions {
        extraWarnings = true
        allWarningsAsErrors = true
    }
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-cli:0.3.6")
    implementation("com.github.kotlinx.ast:grammar-kotlin-parser-antlr-kotlin:v0.1.0")
}

sourceSets.main {
    java.srcDirs("src")
}

application {
    mainClass.set("MainKt")
}
