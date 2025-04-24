package com.iglooist.flatlet

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

@SpringBootApplication
@ComponentScan("com.iglooist")
class FlatletApplication

fun main(args: Array<String>) {
    runApplication<FlatletApplication>(*args)
}
