import org.gradle.external.javadoc.StandardJavadocDocletOptions

plugins {
    id("net.fabricmc.fabric-loom")
}

base {
    archivesName = property("archives_base_name") as String
    version = property("mod_version") as String
    group = property("maven_group") as String
}

repositories {
    maven {
        name = "Fabric"
        url = uri("https://maven.fabricmc.net/")
        content {
            // Fabric API 与 Fabric Loader 只从 Fabric 官方仓库下载
            includeGroup("net.fabricmc")
            includeGroup("net.fabricmc.fabric-api")
        }
    }

    maven {
        name = "meteor-maven"
        url = uri("https://maven.meteordev.org/releases")
    }
    maven {
        name = "meteor-maven-snapshots"
        url = uri("https://maven.meteordev.org/snapshots")
    }
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = uri("https://api.modrinth.com/maven")
            }
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
}

dependencies {
    // Fabric
    minecraft("com.mojang:minecraft:${property("minecraft_version") as String}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version") as String}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version") as String}")

    // Meteor（26.4 暂无公开快照，使用官方构建的 jar）
    implementation(files("libs/meteor-client-26.4-c8e92db.jar"))

    // Catppuccin (for RichTextRenderer Mixin)
    implementation("maven.modrinth:catppuccin-theme-addon:${property("catppuccin_version") as String}")
}

tasks {
    processResources {
        val propertyMap = mapOf(
            "version" to project.version,
            "mc_version" to project.property("minecraft_version"),
        )

        inputs.properties(propertyMap)

        filteringCharset = "UTF-8"

        filesMatching("fabric.mod.json") {
            expand(propertyMap)
        }
    }

    jar {
        inputs.property("archivesName", project.base.archivesName.get())

        from("LICENSE") {
            rename { "${it}_${inputs.properties["archivesName"]}" }
        }
    }

    java {
        sourceCompatibility = JavaVersion.VERSION_25
        targetCompatibility = JavaVersion.VERSION_25
        withSourcesJar()
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release = 25
        options.compilerArgs.add("-Xlint:deprecation")
        options.compilerArgs.add("-Xlint:unchecked")
    }

    // Mixin 的 @reason 属于自定义 javadoc 标签，注册后再生成文档，避免 unknown tag 报错
    withType<Javadoc> {
        (options as StandardJavadocDocletOptions).apply {
            encoding = "UTF-8"
            tags("reason:a:Mixin reason")
            // 跳过 missing 检查（大量 Mixin/实现类没有注释，避免刷屏的 no comment 警告）
            addBooleanOption("Xdoclint:all,-missing", true)
        }
    }

    // 将 javadoc 输出打包为 -javadoc.jar
    register<Jar>("javadocJar") {
        dependsOn(named("javadoc"))
        archiveClassifier.set("javadoc")
        from(named<Javadoc>("javadoc").map { it.destinationDir })
    }

    // 执行 build 时一并生成 javadoc jar 与 sources jar
    named("build") {
        dependsOn("javadocJar")
    }
}
