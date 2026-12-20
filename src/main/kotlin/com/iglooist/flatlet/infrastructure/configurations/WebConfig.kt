package com.iglooist.flatlet.infrastructure.configurations

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.reactive.CorsWebFilter
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource

/**
 * Reactive (WebFlux) CORS configuration, applied to every path.
 *
 * Policy: any origin may call the API (`allowedOriginPatterns = ["*"]` — origin
 * *patterns*, combined with `allowCredentials = true`, reflect the caller's origin,
 * which is what credentialed browser requests require), all methods and headers are
 * allowed, and pre-flight results are cached by the browser for 3600 s.
 *
 * This is intentionally permissive for local/frontend development (e.g. a Vite dev
 * server on port 5173 on any host) and should be tightened to an explicit origin
 * allow-list before exposing the API beyond trusted clients.
 */
@Configuration
class WebConfig {
    /** Registers the permissive [CorsWebFilter] described above for all paths. */
    @Bean
    fun corsWebFilter(): CorsWebFilter {
        val corsConfig = CorsConfiguration().apply {
            allowedOriginPatterns = listOf("*") // Allow IPs and localhost with port 5173
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
            allowedHeaders = listOf("*")
            allowCredentials = true
            maxAge = 3600L
        }

        val source = UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", corsConfig)
        }

        return CorsWebFilter(source)
    }
}
