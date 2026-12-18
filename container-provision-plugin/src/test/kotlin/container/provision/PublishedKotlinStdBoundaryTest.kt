package container.provision

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Publication guard for issue #5 (rollout): `container-provision-plugin`
 * published the workspace BOM platform (its `kotlin-stdlib 2.5.0` constraint)
 * and relied on the BOM for the Playwright version. The BOM is build-time only,
 * the stdlib is compileOnly, and every dependency is explicitly versioned.
 */
class PublishedKotlinStdBoundaryTest {
    private val build = File(System.getProperty("user.dir")).resolve("build.gradle.kts").readText()

    @Test
    fun `the workspace BOM is build-time only, never published`() {
        assertTrue(build.contains("compileOnly(platform("), "the workspace BOM must stay compileOnly (issue #5)")
        assertFalse(build.contains("implementation(platform("), "publishing the BOM leaks its kotlin-stdlib constraint")
    }

    @Test
    fun `the Kotlin stdlib is compileOnly and Playwright is pinned`() {
        assertTrue(build.contains("compileOnly(kotlin(\"stdlib\"))"), "the default Kotlin stdlib must be suppressed")
        assertFalse(
            Regex("""\b(implementation|api)\(kotlin\("stdlib""").containsMatchIn(build),
            "kotlin-stdlib must never be published",
        )
        assertTrue(build.contains("com.microsoft.playwright:playwright:1.52.0"), "Playwright must be pinned (no BOM)")
    }
}
