package com.example.proxnet.controller;

import java.time.Instant;
import java.util.List;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.proxnet.domain.log.ProximityLog;
import com.example.proxnet.dto.ProximityDetectionRequest;
import com.example.proxnet.repository.mongo.ProximityLogRepository;

@RestController
@RequestMapping("/api/proximity")
public class ProximityController {

    private final ProximityLogRepository proximityLogRepository;

    public ProximityController(ProximityLogRepository proximityLogRepository) {
        this.proximityLogRepository = proximityLogRepository;
    }

    @PostMapping("/detect")
    public ResponseEntity<ProximityLog> detect(@Valid @RequestBody ProximityDetectionRequest request) {
        Instant ts = request.getTimestamp() != null ? request.getTimestamp() : Instant.now();
        ProximityLog log = new ProximityLog(null, request.getOriginUserId(), request.getDetectedUserId(), ts, request.getRssi());
        ProximityLog saved = proximityLogRepository.save(log);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    
    @GetMapping("/logs")
    public ResponseEntity<List<ProximityLog>> getAllLogs() {
        return ResponseEntity.ok(proximityLogRepository.findAll());
    }
}
