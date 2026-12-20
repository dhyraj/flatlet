package com.iglooist.flatlet

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

/**
 * Application entry point.
 *
 * `@SpringBootApplication` enables auto-configuration and component scanning of this
 * package subtree; `@ComponentScan("com.iglooist")` additionally widens scanning to the
 * whole `com.iglooist` namespace (controllers, helpers/services etc. live under
 * sub-packages of `com.iglooist.flatlet`).
 */
@SpringBootApplication
@ComponentScan("com.iglooist")
class FlatletApplication

/** Process entry point — delegates to Spring Boot's [runApplication]. */
fun main(args: Array<String>) {
    runApplication<FlatletApplication>(*args)
}
