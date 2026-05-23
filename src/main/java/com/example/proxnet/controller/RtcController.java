package com.example.proxnet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.proxnet.domain.rtc.RtcLog;
import com.example.proxnet.dto.rtc.RtcSyncRequest;
import com.example.proxnet.repository.jpa.RtcLogRepository;
import java.util.List;

@RestController
@RequestMapping("/api/rtc")
public class RtcController {
	
	/**
	 * Controller responsável por sincronizar timestamps do RTC (Real-Time Clock).
	 * 
	 * Endpoints disponíveis:
	 * - POST /api/rtc/sync - Sincronizar timestamp do dispositivo
	 * 
	 * Observações:
	 * - Usado por dispositivos ESP32 com módulo RTC DS3231
	 * - Permite sincronizar relógio do dispositivo com o servidor
	 * - Logs são salvos no MySQL
	 */
	
	private final RtcLogRepository rtcLogRepository;
	
	public RtcController(RtcLogRepository rtcLogRepository) {
		this.rtcLogRepository = rtcLogRepository;
	}
	
	/**
	 * Sincroniza timestamp do RTC do dispositivo.
	 * 
	 * @param request Dados de sincronização (deviceId, timestamp)
	 * @return RtcLog criado (200 OK)
	 * 
	 * Observações:
	 * - deviceId: identificador do dispositivo (ex: "esp32_2")
	 * - timestamp: hora do RTC no formato ISO 8601
	 * - Usado para monitorar sincronização de relógios dos ESP32
	 */
	@PostMapping("/sync")
	public ResponseEntity<RtcLog> syncRtc(@RequestBody RtcSyncRequest request) {
		RtcLog log = new RtcLog(request.getDeviceId(), request.getTimestamp());
		rtcLogRepository.save(log);
		return ResponseEntity.ok(log);
	}
	
	@GetMapping("/logs")
	public ResponseEntity<List<RtcLog>> getAllLogs() {
		return ResponseEntity.ok(rtcLogRepository.findAll());
	}
}
