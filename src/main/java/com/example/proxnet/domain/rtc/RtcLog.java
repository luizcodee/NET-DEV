package com.example.proxnet.domain.rtc;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rtc_logs")
public class RtcLog {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String deviceId;
	
	@Column(nullable = false)
	private LocalDateTime timestamp;
	
	@Column(nullable = false)
	private LocalDateTime receivedAt;
	
	public RtcLog() {
		this.receivedAt = LocalDateTime.now();
	}
	
	public RtcLog(String deviceId, LocalDateTime timestamp) {
		this.deviceId = deviceId;
		this.timestamp = timestamp;
		this.receivedAt = LocalDateTime.now();
	}
	
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	
	public String getDeviceId() { return deviceId; }
	public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
	
	public LocalDateTime getTimestamp() { return timestamp; }
	public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
	
	public LocalDateTime getReceivedAt() { return receivedAt; }
	public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }
}
