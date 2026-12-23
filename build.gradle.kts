import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask

plugins {
    id("java")
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.shadow)
    alias(libs.plugins.detekt)
    alias(libs.plugins.release)
    alias(libs.plugins.versions)
}

// From https://github.com/ben-manes/gradle-versions-plugin#rejectversionsif-and-componentselection
// Inverted check(to be `isStable` for clarity)
fun isStable(version: String): Boolean {
    val stableKeyword = listOf("RELEASE", "FINAL", "GA").any { version.uppercase().contains(it) }
    val regex = "^[0-9,.v-]+(-r)?$".toRegex()
    val isStable = stableKeyword || regex.matches(version)
    return isStable
}

// https://github.com/ben-manes/gradle-versions-plugin
tasks.withType<DependencyUpdatesTask>().configureEach {
    rejectVersionIf {
        // Exclude unstable dependency versions from update check(er)
        !isStable(candidate.version) && isStable(currentVersion)
    }
}

val reportMerge = tasks.register<io.gitlab.arturbosch.detekt.report.ReportMergeTask>("reportMerge") {
    output.set(layout.buildDirectory.file("reports/detekt/merge.sarif"))
}

dependencies {
    implementation(project(":bot"))
}

allprojects {
    group = "com.dongtronic.diabot"

    val libs = rootProject.libs
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "io.gitlab.arturbosch.detekt")

    dependencies {
        implementation(libs.kotlin.stdlib)
        implementation(libs.kotlin.reflect)
        implementation(libs.coroutines.core)
        implementation(libs.coroutines.reactor)

        add("detekt", libs.detekt.formatting)
        add("detekt", libs.detekt.cli)

        testImplementation(libs.junit.engine)
        testImplementation(libs.junit.params)
        testRuntimeOnly(libs.junit.platform)

        api(libs.slf4j.api)
    }

    kotlin {
        jvmToolchain(25)
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        systemProperty("junit.jupiter.testinstance.lifecycle.default", "per_class")
    }

    detekt {
        buildUponDefaultConfig = true // preconfigure defaults
        allRules = false // activate all available (even unstable) rules.
        config.setFrom("$rootDir/config/detekt/detekt.yml")
        // point to your custom config defining rules to run, overwriting default behavior
        baseline = file("config/detekt/baseline.xml")
        autoCorrect = true

        source.setFrom(
            "src/main/java",
            "src/test/java",
        )
    }

    tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
        // Detekt 1.23.8 supports JVM targets only through 22.
        jvmTarget = "22"
        reports {
            html.required.set(true)
            html.outputLocation.set(layout.buildDirectory.file("reports/detekt.html"))

            txt.required.set(true)
            txt.outputLocation.set(layout.buildDirectory.file("reports/detekt.txt"))

            sarif.required.set(true)
            sarif.outputLocation.set(layout.buildDirectory.file("reports/detekt.sarif"))

            md.required.set(false)
            xml.required.set(false)
        }

        finalizedBy(reportMerge)
    }

    reportMerge.configure {
        input.from(layout.buildDirectory.file("reports/detekt.sarif"))
    }
}

tasks.register("stage") {
    dependsOn(tasks.shadowJar)
}

tasks.shadowJar {
    exclude("logback-test.xml")
    filesMatching("META-INF/*.kotlin_module") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
    archiveBaseName.set("diabot")
    archiveClassifier.set("")
    archiveVersion.set("")
}

tasks.jar {
    manifest {
        attributes["Implementation-Title"] = "Diabot - a diabetes Discord bot"
        attributes["Implementation-Version"] = project.version
        attributes["Main-Class"] = "com.dongtronic.diabot.Main"
    }
}

release {
    tagTemplate = "v$version"
    git {
        requireBranch = "main"
        signTag = true
    }
}
