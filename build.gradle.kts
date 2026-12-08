plugins { java }
group = "com.cloudxmc"
version = providers.gradleProperty("pluginVersion").get()
java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }

// 仅编译引用；服务端提供 API 和 MiniMessage，成品绝不捆绑这些库。
dependencies {
    compileOnly(fileTree("lib") { include("*.jar") })
    testImplementation(fileTree("lib") { include("*.jar") })
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.add("-proc:none")
}
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("plugin.yml") { expand("version" to project.version) }
}
tasks.jar {
    archiveBaseName.set("CloudHidePlayers")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
tasks.register<JavaExec>("verificationTest") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("com.cloudxmc.hideplayers.VerificationTest")
}
tasks.test { enabled = false }
tasks.check { dependsOn("verificationTest") }
