plugins {
    `java-library`
}

dependencies {
    compileOnly(libs.paper.api)
    implementation(libs.hikari)
    implementation("com.clickhouse:clickhouse-jdbc:${libs.versions.clickhouse.get()}:all") {
        isTransitive = false
    }
    compileOnly(libs.duckdb)
    compileOnly(libs.sqlite)
    compileOnly(libs.log4j.core)
    compileOnly(libs.log4j.api)
    compileOnly(libs.fastasyncworldedit.core)
    compileOnly(libs.fastasyncworldedit.bukkit) {
        exclude(group = "*", module = "FastAsyncWorldEdit-Core")
    }
    compileOnly(libs.advancedchests)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.paper.api)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.processResources {
    filesMatching("coreprotect-build.properties") {
        expand(
            "version" to project.version,
            "branch" to "release"
        )
    }
    filesMatching("temsprotect.properties") {
        expand("duckdbVersion" to libs.versions.duckdb.get())
    }
}

java {
    withSourcesJar()
}
