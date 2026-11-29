plugins {
    `java-library`
    `java-gradle-plugin`
    `maven-publish`
    kotlin("jvm") version "2.4.10"
}

group = "education.cccp"
version = "0.0.1"

// GBL-014 — the Central BOM is a real platform; the JitPack BOM POM loses
// `dependencyManagement` (not a valid platform) so the platform coordinate is
// channel-projected (same pattern as bakery-gradle).
val centralChannel = providers.gradleProperty("channel").getOrElse("jitpack") == "central"

kotlin.jvmToolchain(21)

java {
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://jitpack.io")
}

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
        }
    }
}

publishing {
    publications {
        withType<MavenPublication> {
            pom {
                name.set("Container Provision Plugin")
                description.set("Provisions Colab Ollama runtimes for cross-borough LLM tasks via Playwright")
                url.set("https://github.com/cccp-education/container-provision-gradle")
                licenses {
                    license {
                        name.set("Apache-2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        id.set("cccp-education")
                        name.set("CCCP Education")
                        email.set("cccp.education@gmail.com")
                    }
                }
                scm {
                    connection.set("https://github.com/cccp-education/container-provision-gradle.git")
                    developerConnection.set("https://github.com/cccp-education/container-provision-gradle.git")
                    url.set("https://github.com/cccp-education/container-provision-gradle")
                }
            }
        }
    }
    repositories {
        mavenCentral()
    }
}

val jitpackBuild = providers.environmentVariable("JITPACK").orNull == "true"
val isPublishing = System.getenv("CCCP_PUBLISH") == "true"
val isCi = System.getenv("CI") == "true"
if (!jitpackBuild && (isPublishing || !isCi) && !version.toString().endsWith("-SNAPSHOT")) {
    apply(plugin = "signing")
    configure<SigningExtension> {
        useGpgCmd()
        sign(publishing.publications)
    }
}
