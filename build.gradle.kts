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
    mainClass.set("com.hitchhikerprod.ancients.AncientsApp")
    applicationDefaultJvmArgs = listOf("--enable-native-access=javafx.graphics")
}

javafx {
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
    testImplementation(libs.mockito)
    mockitoAgent(libs.mockito) { isTransitive = false }
}

// Explicitly add the Mockito java agent on the command line so it stops complaining.
// https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
abstract class MockitoAgentProvider : CommandLineArgumentProvider {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val agentJar: ConfigurableFileCollection

    override fun asArguments(): Iterable<String?> = listOf("-javaagent:${agentJar.asPath}")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<Test> {
    jvmArgumentProviders.add(
        objects.newInstance<MockitoAgentProvider>().apply {
            agentJar.from(mockitoAgent)
        }
    )
    useJUnitPlatform {
        includeEngines("junit-jupiter")
    }
}

jlink {
    imageZip.set(layout.buildDirectory.file("/distributions/app-${javafx.platform.classifier}.zip"))
    options.set(listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages"))
    launcher {
        name = "ancients"
    }
}
