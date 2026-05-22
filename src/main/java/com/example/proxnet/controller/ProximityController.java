package com.example.proxnet.controller;

import java.time.Instant;
import java.util.List;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.proxnet.domain.log.ProximityLog;
import com.example.proxnet.domain.log.ProximityLogSQL;
import com.example.proxnet.dto.ProximityDetectionRequest;
import com.example.proxnet.repository.mongo.ProximityLogRepository;
import com.example.proxnet.repository.jpa.ProximityLogSQLRepository;

@RestController
@RequestMapping("/api/proximity")
public class ProximityController {

    private final ProximityLogRepository proximityLogRepository;
    private final ProximityLogSQLRepository proximityLogSQLRepository;

    public ProximityController(ProximityLogRepository proximityLogRepository, 
                               ProximityLogSQLRepository proximityLogSQLRepository) {
        this.proximityLogRepository = proximityLogRepository;
        this.proximityLogSQLRepository = proximityLogSQLRepository;
    }

    @PostMapping("/detect")
    public ResponseEntity<ProximityLog> detect(@Valid @RequestBody ProximityDetectionRequest request) {
        Instant ts = request.getTimestamp() != null ? request.getTimestamp() : Instant.now();
        
        // Salvar no MongoDB
        ProximityLog log = new ProximityLog(null, request.getOriginUserId(), request.getDetectedUserId(), ts, request.getRssi());
        ProximityLog saved = proximityLogRepository.save(log);
        
        // Salvar no MySQL
        ProximityLogSQL sqlLog = new ProximityLogSQL(request.getOriginUserId(), request.getDetectedUserId(), ts, request.getRssi());
        proximityLogSQLRepository.save(sqlLog);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    
    @GetMapping("/logs")
    public ResponseEntity<List<ProximityLogSQL>> getAllLogs() {
        return ResponseEntity.ok(proximityLogSQLRepository.findAll());
    }
}
