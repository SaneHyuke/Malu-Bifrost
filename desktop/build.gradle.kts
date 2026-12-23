import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

compose.desktop {
    application {
        mainClass = "com.malubifrost.app.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.Exe)
            packageName = "malu-bifrost"
            packageVersion = "2.1.0"
            vendor = "Sane Hyuke"
            description = "Malu Bifrost — Samsung firmware downloader"
            linux {
                iconFile.set(project.file("src/main/resources/icon.png"))
                debPackageVersion = "2.1.0-2"
            }
            windows {
                iconFile.set(project.file("src/main/resources/icon.ico"))
            }
            macOS {
                iconFile.set(project.file("src/main/resources/icon.icns"))
            }
        }
    }
}

dependencies {
    implementation(project(":common"))
    implementation(compose.desktop.currentOs)
    implementation(compose.components.resources)
}

val packageDebNoDeps by tasks.registering {
    group = "compose desktop"
    description = "Rebuilds the generated DEB without package dependencies"
    dependsOn(tasks.named("packageDeb"))
    val debDir = layout.buildDirectory.dir("compose/binaries/main/deb")
    val unpackDir = layout.buildDirectory.dir("tmp/deb-nodeps")
    doLast {
        val debFile = debDir.get().asFile.listFiles()?.firstOrNull { it.extension == "deb" }
            ?: error("No DEB file found in ${debDir.get().asFile}")
        val workDir = unpackDir.get().asFile
        delete(workDir)
        exec { commandLine("dpkg-deb", "-R", debFile.absolutePath, workDir.absolutePath) }

        val debianDir = File(workDir, "DEBIAN")
        val control = File(debianDir, "control")
        control.writeText(
            control.readLines()
                .filterNot { it.startsWith("Depends:") || it.startsWith("Provides:") }
                .joinToString("\n") + "\n"
        )
        val desktopFile = "/opt/malu-bifrost/lib/malu-bifrost-malu-bifrost.desktop"
        listOf("postinst", "prerm").forEach { name ->
            val script = File(debianDir, name)
            if (script.exists()) {
                script.writeText(
                    script.readText().replace(
                        "xdg-desktop-menu ${
                            if (name == "postinst") "install" else "uninstall"
                        } $desktopFile",
                        "command -v xdg-desktop-menu >/dev/null 2>&1 && " +
                            "xdg-desktop-menu ${
                                if (name == "postinst") "install" else "uninstall"
                            } $desktopFile || true"
                    )
                )
            }
        }

        val rebuilt = File(debFile.parentFile, "${debFile.nameWithoutExtension}-rebuilt.deb")
        exec {
            commandLine("dpkg-deb", "--root-owner-group", "-b", workDir.absolutePath, rebuilt.absolutePath)
        }
        delete(debFile)
        check(rebuilt.renameTo(debFile)) { "Could not replace $debFile" }
    }
}
