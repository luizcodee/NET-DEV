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
	
	private final RtcLogRepository rtcLogRepository;
	
	public RtcController(RtcLogRepository rtcLogRepository) {
		this.rtcLogRepository = rtcLogRepository;
	}
	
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
