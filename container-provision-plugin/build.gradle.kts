import build.workspace.WorkspaceCatalogCoordinates

plugins {
    // CNV-27 — ergonomic components facade: gradle-plugin, publishing, quality,
    // lint, kover and hygiene composed from the conventions source tree.
    id("education.cccp.build.components.plugin")
    id("com.gradle.plugin-publish") version "2.2.1"
}

// CNV-HYG-3 — rollout of `education.cccp.build.hygiene` (source substitution, no
// release/bump). `container-provision-plugin/` is the Gradle build directory while
// the git repository root holds `.github/` and `CHANGELOG.md`, so both guards point
// one level up. `evals` keeps its defaults (zero fixtures -> successful no-op).
hygieneConventions {
    actionsPinned {
        enabled = true
        rootDir = rootProject.projectDir.parentFile
    }
    changelog {
        enabled = true
        file = "../CHANGELOG.md"
    }
    evals {
        enabled = true
    }
}

group = "education.cccp"
// MEM-CAT-ROLLOUT — self version derived from the published workspace catalog.
// A release may still pass -Pversion explicitly (JitPack tag-derived build).
version = providers.gradleProperty("version").orElse(ws.versions.container.provision.plugin).get()

// GBL-014 — the Central BOM is a real platform; the JitPack BOM POM loses
// `dependencyManagement` (not a valid platform) so the platform coordinate is
// channel-projected (same pattern as bakery-gradle).
// PINS-BOM-5 — channel-aware workspace-bom platform derived from the `ws` catalogue.
val workspaceBomPlatform: String =
    WorkspaceCatalogCoordinates.workspaceBomNotation(
        providers.gradleProperty("channel").getOrElse("central"),
        ws.versions.workspace.bom
            .get(),
    )

dependencies {
    // Issue #5 — build-time only: publishing the platform pushed its
    // kotlin-stdlib 2.5.0 constraint onto the consumer's buildscript classpath.
    compileOnly(platform(workspaceBomPlatform))
    testImplementation(platform(workspaceBomPlatform))
    // Issue #5 — the BOM is build-time only, so the dependency is pinned explicitly.
    implementation("com.microsoft.playwright:playwright:1.52.0")
    // Issue #5 — suppress the Kotlin plugin's default `kotlin-stdlib` publishing.
    compileOnly(kotlin("stdlib"))
}

gradlePlugin {
    plugins {
        create("containerProvision") {
            id = "education.cccp.container-provision"
            implementationClass = "container.provision.ContainerProvisionPlugin"
            displayName = "Container Provision Plugin"
            description = "Provisions Colab Ollama runtimes for cross-borough LLM tasks via Playwright"
            tags.set(listOf("llm", "ollama", "provisioning", "playwright", "colab"))
        }
    }
    website.set("https://github.com/cccp-education/container-provision-gradle")
    vcsUrl.set("https://github.com/cccp-education/container-provision-gradle.git")
}

publishingConventions {
    pomName = "Container Provision Plugin"
    pomDescription = "Provisions Colab Ollama runtimes for cross-borough LLM tasks via Playwright"
    developerEmail = "cccp.education@gmail.com"
}
