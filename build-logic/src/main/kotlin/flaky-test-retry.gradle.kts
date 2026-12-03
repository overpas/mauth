import org.gradle.testretry.TestRetryTaskExtension

plugins {
    id("org.gradle.test-retry")
}

tasks.withType<Test>().configureEach {
    extensions.configure<TestRetryTaskExtension> {
        maxRetries = 2
        maxFailures = 10
    }
}
