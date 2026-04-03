package com.example.proxnet.repository.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.proxnet.domain.log.ProximityLog;

@Repository
public interface ProximityLogRepository extends MongoRepository<ProximityLog, String> {
	// Repositório Mongo para documentos de logs de proximidade.
}
