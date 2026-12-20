package com.iglooist.flatlet.infrastructure.outbound.configuration

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.reactivestreams.client.MongoClient
import com.mongodb.reactivestreams.client.MongoClients
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.SimpleReactiveMongoDatabaseFactory

/**
 * Manually builds the reactive MongoDB client/template from the
 * `spring.data.mongodb.*` properties in `application.yaml` (all sourced from
 * environment variables: `MONGO_URI`, `MONGO_DATABASE`, `MONGO_USERNAME`,
 * `MONGO_PASSWORD` — see README).
 *
 * Rather than handing Spring the configured URI verbatim, [reactiveMongoTemplateSeparateParams]
 * extracts only the host from `MONGO_URI` and reassembles an `mongodb+srv://` connection
 * string as `user:password@host/database?retryWrites=true&w=majority&appName=practitioner`
 * (the `appName` is a leftover cluster/client label). Consequences to be aware of when
 * configuring a new environment:
 * - the URI must be an Atlas-style SRV URI; any scheme, extra path or query options in
 *   `MONGO_URI` are discarded except the host segment — and if the URI itself embeds
 *   credentials (`user:pass@host`, as in a copy-pasted Atlas URI), that userinfo is
 *   retained as part of the "host", the credentials end up duplicated in the rebuilt
 *   string, and client creation fails with "invalid user information". Supply a
 *   host-only URI (`mongodb+srv://<host>/...`) until the extraction is fixed to
 *   strip userinfo (verified: the `contextLoads` test fails/passes accordingly);
 * - username/password are interpolated without URL-encoding, so credentials containing
 *   characters such as `@`, `:` or `/` must be pre-encoded in the env vars.
 *
 * Declaring this `ReactiveMongoTemplate` bean replaces the auto-configured one;
 * the DAOs inject it by type.
 */
@Configuration
class MongoConfig(
    @Value("\${spring.data.mongodb.uri}") private val mongoUri: String,
    @Value("\${spring.data.mongodb.database}") private val database: String,
    @Value("\${spring.data.mongodb.username}") private val username: String,
    @Value("\${spring.data.mongodb.password}") private val password: String,
) {

    // Example using separate host, port, db, etc.
    /**
     * Builds the [ReactiveMongoTemplate] used by all DAOs, backed by a reactive-streams
     * `MongoClient` created from the reassembled SRV connection string (see class KDoc).
     */
    @Bean
    fun reactiveMongoTemplateSeparateParams(): ReactiveMongoTemplate {

        val connectionString = ConnectionString("mongodb+srv://$username:$password@${extractMongoHost(mongoUri)}" +
                "/$database?retryWrites=true&w=majority&appName=practitioner")

        val mongoClientSettings = MongoClientSettings.builder()
            .applyConnectionString(connectionString)
            .build()

        val mongoClient: MongoClient = MongoClients.create(mongoClientSettings)
        val databaseFactory = SimpleReactiveMongoDatabaseFactory(mongoClient, database)
        return ReactiveMongoTemplate(databaseFactory)
    }

    /**
     * Extracts the host[:port] segment of a MongoDB URI: everything after `://`, up to
     * the first `/` or `?`. Assumes a well-formed URI; no validation is performed.
     * Note it does **not** strip userinfo — a `user:pass@` prefix in the URI is kept
     * as part of the returned "host" (see class KDoc for the consequence).
     */
    private fun extractMongoHost(uri: String): String {
        return uri.substringAfter("://")
            .substringBefore("/")
            .substringBefore("?")
    }
}
