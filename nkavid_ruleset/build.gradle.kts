plugins {
    kotlin("jvm")
}

repositories {
    mavenCentral()
}

kotlin {
    compilerOptions {
        extraWarnings = true
        allWarningsAsErrors = true
    }
}

dependencies {
    implementation("com.pinterest.ktlint:ktlint-cli-ruleset-core:1.4.0")
    implementation("com.pinterest.ktlint:ktlint-rule-engine-core:1.4.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.1")
    testImplementation("org.assertj:assertj-core:3.10.0")
    testImplementation("com.pinterest.ktlint:ktlint-test:1.4.0")
    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.17")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.2")
}

tasks.withType<Test> {
    // Why is this not working?
    // https://github.com/pinterest/ktlint/blob/master/ktlint-test/src/main/kotlin/com/pinterest/ktlint/test/KtLintAssertThat.kt#L40
    environment("KTLINT_UNIT_TEST_TRACE", "ON")
    environment("KTLINT_UNIT_TEST_DUMP_AST", "ON")
}

tasks.named<Test>("test") {
    useJUnitPlatform()

    testLogging {
        events("passed")
    }
}
