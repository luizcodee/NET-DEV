package com.example.proxnet.domain.log;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "proximity_logs")
public class ProximityLogSQL {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private Long userIdOrigin;
	
	@Column(nullable = false)
	private Long userIdDetected;
	
	@Column(nullable = false)
	private Instant timestamp;
	
	@Column(nullable = false)
	private Integer rssi;
	
	public ProximityLogSQL() {}
	
	public ProximityLogSQL(Long userIdOrigin, Long userIdDetected, Instant timestamp, Integer rssi) {
		this.userIdOrigin = userIdOrigin;
		this.userIdDetected = userIdDetected;
		this.timestamp = timestamp;
		this.rssi = rssi;
	}
	
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	
	public Long getUserIdOrigin() { return userIdOrigin; }
	public void setUserIdOrigin(Long userIdOrigin) { this.userIdOrigin = userIdOrigin; }
	
	public Long getUserIdDetected() { return userIdDetected; }
	public void setUserIdDetected(Long userIdDetected) { this.userIdDetected = userIdDetected; }
	
	public Instant getTimestamp() { return timestamp; }
	public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
	
	public Integer getRssi() { return rssi; }
	public void setRssi(Integer rssi) { this.rssi = rssi; }
}
