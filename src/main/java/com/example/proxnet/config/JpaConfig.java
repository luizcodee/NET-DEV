package com.example.proxnet.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@Configuration
@EnableJpaRepositories(basePackages = "com.example.proxnet.repository.jpa")
@EntityScan(basePackages = "com.example.proxnet.domain")
public class JpaConfig {

	// Configuração mínima para ativar repositórios JPA no pacote
	// `com.example.proxnet.repository.jpa` e escanear entidades em
	// `com.example.proxnet.domain.user`.
}
