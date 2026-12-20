// Flatlet build definition (Gradle Kotlin DSL).
// Stack: Kotlin/JVM on Java 21, Spring Boot 3.5.0-M3 (a milestone build — hence the
// Spring milestone repository below), WebFlux + reactive MongoDB, Reactor types
// (Flux) exposed directly by the controllers. See README.md for details.
plugins {
	kotlin("jvm") version "1.9.25"
	kotlin("plugin.spring") version "1.9.25"
	id("org.springframework.boot") version "3.5.0-M3"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.iglooist"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
	maven { url = uri("https://repo.spring.io/milestone") }
}

dependencies {

	// spring
	implementation("org.springframework.boot:spring-boot-starter-webflux")
	implementation("org.springframework.boot:spring-boot-starter-actuator")

	// kotlin
	implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

	//mongo reactive
	implementation("org.springframework.boot:spring-boot-starter-data-mongodb-reactive")
	implementation("org.mongodb:mongodb-driver-kotlin-coroutine:5.3.0")
	implementation("org.mongodb:bson-kotlin:5.3.0")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")

	// jackson
	// NOTE: kotlin-reflect and jackson-module-kotlin are each declared twice in this
	// file (also in the blocks above). Gradle de-duplicates identical dependencies,
	// so this is harmless but redundant — safe to remove one copy of each.
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

	// logging
	implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")

	//test
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("io.projectreactor:reactor-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
