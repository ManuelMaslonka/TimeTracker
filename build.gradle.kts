import org.jetbrains.intellij.platform.gradle.tasks.BuildPluginTask
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask

plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.maslonka"
version = Regex("<version>([^<]+)</version>")
    .find(file("resources/META-INF/plugin.xml").readText())
    ?.groupValues
    ?.get(1)
    ?: error("Plugin version is missing from plugin.xml")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

sourceSets {
    main {
        java.setSrcDirs(listOf("src"))
        resources.setSrcDirs(listOf("resources"))
    }
    test {
        java.setSrcDirs(listOf("test"))
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea("2026.3.1")
        pluginVerifier("1.411")
    }
    testImplementation("junit:junit:4.13.2")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
}

tasks.test {
    useJUnit()
    enableAssertions = true
    jvmArgs(
        "-Djava.awt.headless=true",
        "--add-opens=java.desktop/javax.swing=ALL-UNNAMED",
        "--add-opens=java.desktop/javax.swing.plaf.basic=ALL-UNNAMED",
        "--enable-native-access=ALL-UNNAMED",
    )
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "263"
            untilBuild = "263.*"
        }
    }
    pluginVerification {
        ides {
            current()
        }
    }
}

tasks.named<BuildPluginTask>("buildPlugin") {
    archiveFileName = "jira-worklog-tracker.zip"
}


tasks.named<VerifyPluginTask>("verifyPlugin") {
    offline = true
}
