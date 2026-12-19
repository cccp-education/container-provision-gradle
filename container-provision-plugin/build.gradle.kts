plugins {
    id("education.cccp.build.gradle-plugin") version "0.0.32"
    id("education.cccp.build.publishing") version "0.0.32"
    id("education.cccp.build.lint") version "0.0.32"
    id("com.gradle.plugin-publish") version "2.2.1"
}

group = "education.cccp"
// MEM-CAT-ROLLOUT — self version derived from the published workspace catalog.
// A release may still pass -Pversion explicitly (JitPack tag-derived build).
version = providers.gradleProperty("version").orElse(ws.versions.container.provision.plugin).get()

// GBL-014 — the Central BOM is a real platform; the JitPack BOM POM loses
// `dependencyManagement` (not a valid platform) so the platform coordinate is
// channel-projected (same pattern as bakery-gradle).
val centralChannel = providers.gradleProperty("channel").getOrElse("central") == "central"

dependencies {
    // Issue #5 — build-time only: publishing the platform pushed its
    // kotlin-stdlib 2.5.0 constraint onto the consumer's buildscript classpath.
    if (centralChannel) {
        compileOnly(platform("education.cccp:workspace-bom:0.0.251"))
        testImplementation(platform("education.cccp:workspace-bom:0.0.251"))
    } else {
        compileOnly(platform("com.github.cccp-education.workspace-bom:workspace-bom:0.0.251"))
        testImplementation(platform("com.github.cccp-education.workspace-bom:workspace-bom:0.0.251"))
    }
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
