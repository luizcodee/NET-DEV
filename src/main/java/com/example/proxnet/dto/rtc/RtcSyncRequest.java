package com.example.proxnet.dto.rtc;

import java.time.LocalDateTime;

public class RtcSyncRequest {
	private String deviceId;
	private LocalDateTime timestamp;
	
	public String getDeviceId() { return deviceId; }
	public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
	
	public LocalDateTime getTimestamp() { return timestamp; }
	public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
