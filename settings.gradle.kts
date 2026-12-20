// Gradle settings: single-module project named "flatlet".
// pluginManagement adds the Spring milestone repo because the Spring Boot plugin
// version in build.gradle.kts (3.5.0-M3) is a milestone, not a stable release.
pluginManagement {
	repositories {
		maven { url = uri("https://repo.spring.io/milestone") }
		gradlePluginPortal()
	}
}
rootProject.name = "flatlet"
