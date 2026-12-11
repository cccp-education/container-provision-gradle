plugins {
    id("education.cccp.build.gradle-plugin") version "0.0.28"
    id("education.cccp.build.publishing") version "0.0.28"
    id("education.cccp.build.lint") version "0.0.28"
    id("com.gradle.plugin-publish") version "2.2.1"
}

group = "education.cccp"
version = "0.0.1"

// GBL-014 — the Central BOM is a real platform; the JitPack BOM POM loses
// `dependencyManagement` (not a valid platform) so the platform coordinate is
// channel-projected (same pattern as bakery-gradle).
val centralChannel = providers.gradleProperty("channel").getOrElse("central") == "central"

dependencies {
    if (centralChannel) {
        implementation(platform("education.cccp:workspace-bom:0.0.137"))
    } else {
        implementation(platform("com.github.cccp-education.workspace-bom:workspace-bom:0.0.136"))
    }
    implementation("com.microsoft.playwright:playwright")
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
