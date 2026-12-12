group = "com.hitchhikerprod"
version = "1.0-SNAPSHOT"

plugins {
    java
    application
    alias(libs.plugins.modularity)
    alias(libs.plugins.javafx)
    alias(libs.plugins.jlink)
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainModule.set("com.hitchhikerprod.ancients")
    mainClass.set("com.hitchhikerprod.ancients.HelloApplication")
    applicationDefaultJvmArgs = listOf(
        "--enable-native-access=javafx.graphics", // ,javafx.media,javafx.web
    )}

javafx {
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<Test> {
    useJUnitPlatform()
}

jlink {
    imageZip.set(layout.buildDirectory.file("/distributions/app-${javafx.platform.classifier}.zip"))
    options.set(listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages"))
    launcher {
        name = "ancients"
    }
}
