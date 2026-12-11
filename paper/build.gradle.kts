import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    java
    alias(libs.plugins.shadow)
}

dependencies {
    compileOnly(libs.paper.api)
    implementation(project(":core"))
}

tasks.processResources {
    filesMatching("paper-plugin.yml") {
        expand("version" to project.version)
    }
}

tasks.withType<ShadowJar> {
    archiveFileName.set("TemsProtect-${project.version}.jar")
    archiveClassifier.set("")
    mergeServiceFiles()

    exclude("**/*.java")
    exclude("**/*.c")
    exclude("module-info.class")
    exclude("META-INF/versions/**/module-info.class")
    exclude("META-INF/maven/**/pom.properties")
    exclude("META-INF/*.SF")
    exclude("META-INF/*.DSA")
    exclude("META-INF/*.RSA")
    exclude("org/slf4j/**")
    exclude("org/jspecify/**")

    relocate("com.zaxxer", "net.coreprotect.libs.hikari")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
