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

@Configuration
class MongoConfig(
    @Value("\${spring.data.mongodb.uri}") private val mongoUri: String,
    @Value("\${spring.data.mongodb.database}") private val database: String,
    @Value("\${spring.data.mongodb.username}") private val username: String,
    @Value("\${spring.data.mongodb.password}") private val password: String,
) {

    // Example using separate host, port, db, etc.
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

    private fun extractMongoHost(uri: String): String {
        return uri.substringAfter("://")
            .substringBefore("/")
            .substringBefore("?")
    }
}