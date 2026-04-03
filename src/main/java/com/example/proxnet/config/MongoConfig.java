package com.example.proxnet.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.example.proxnet.repository.mongo")
public class MongoConfig {

	// Habilita repositórios MongoDB no pacote `com.example.proxnet.repository.mongo`.
}
