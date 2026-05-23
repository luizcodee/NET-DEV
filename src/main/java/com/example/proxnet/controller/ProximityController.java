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

    /**
     * Controller responsável por gerenciar logs de proximidade BLE.
     * 
     * Endpoints disponíveis:
     * - POST /api/proximity/detect - Registrar detecção de proximidade
     * - GET /api/proximity/logs - Listar todos os logs
     * 
     * Observações:
     * - Logs são salvos em MongoDB E MySQL (redundância)
     * - Usado principalmente por dispositivos ESP32
     * - RSSI: intensidade do sinal (-30 próximo, -90 distante)
     */

    private final ProximityLogRepository proximityLogRepository;
    private final ProximityLogSQLRepository proximityLogSQLRepository;

    public ProximityController(ProximityLogRepository proximityLogRepository, 
                               ProximityLogSQLRepository proximityLogSQLRepository) {
        this.proximityLogRepository = proximityLogRepository;
        this.proximityLogSQLRepository = proximityLogSQLRepository;
    }

    /**
     * Registra uma detecção de proximidade entre dois dispositivos BLE.
     * 
     * @param request Dados da detecção (originUserId, detectedUserId, rssi, timestamp)
     * @return ProximityLog criado (201 Created)
     * 
     * Observações:
     * - timestamp é opcional (usa Instant.now() se omitido)
     * - RSSI deve ser negativo (-30 a -90)
     * - Log é salvo em MongoDB e MySQL simultaneamente
     * - Usado principalmente por ESP32
     */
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
    
    /**
     * Lista todos os logs de proximidade salvos no MySQL.
     * 
     * @return Lista de ProximityLogSQL (200 OK)
     * 
     * Observações:
     * - Retorna logs do MySQL (não do MongoDB)
     * - Sem paginação (retorna todos os registros)
     * - Para grandes volumes, considere adicionar paginação
     */
    @GetMapping("/logs")
    public ResponseEntity<List<ProximityLogSQL>> getAllLogs() {
        return ResponseEntity.ok(proximityLogSQLRepository.findAll());
    }
}
