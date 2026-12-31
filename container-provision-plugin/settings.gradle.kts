@file:Suppress("UnstableApiUsage")

import java.io.File

pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
    }
}

// CNV-HYG-3 — source substitution for the `education.cccp.build.*` conventions
// (`education.cccp.build.hygiene` is not in the published 0.0.61 artefact yet).
// CI checks out `cccp-education/conventions-gradle` under `.deps/` before any
// Gradle command; local sessions use the sibling working tree. When no source
// checkout is present the published conventions remain resolved as before.
val conventionsSourceCandidates =
    listOf(
        // CI checkout inside the sub-build (`.deps` colocated with this build).
        File(settingsDir, ".deps/conventions-gradle/conventions-plugin"),
        // CI checkout at the repository root (`.deps` next to container-provision-plugin/).
        File(settingsDir, "../.deps/conventions-gradle/conventions-plugin"),
        // Local sibling working tree (`conventions-gradle/` next to this repo).
        File(settingsDir, "../conventions-gradle/conventions-plugin"),
        // Local sibling working tree in the workspace layout (`foundry/public/`).
        File(settingsDir, "../../conventions-gradle/conventions-plugin"),
    )
val conventionsSource =
    conventionsSourceCandidates.firstOrNull { dir ->
        dir.isDirectory && dir.resolve("settings.gradle.kts").isFile && dir.resolve("build.gradle.kts").isFile
    }
if (conventionsSource != null) {
    includeBuild(conventionsSource.absolutePath)
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention").version("1.0.0")
    // CNV-20.6 / CNV-21-4 / CNV-25 — channel, repositories, workspace catalogue `ws`,
    // JitPack shim and Central Portal (nmcp) settings are supplied by the shared
    // settings plugin (data below).
    id("education.cccp.build.workspace") version "0.0.61"
}

workspaceConventions {
    catalogVersion = "0.0.279"
    jitpackCatalogVersion = "0.0.136"
    jitpackConventionsVersion = "0.0.19"
    projectName = "container-provision-plugin"
}
