package com.example.proxnet.dto;

import java.time.Instant;
import jakarta.validation.constraints.NotNull;

public class ProximityDetectionRequest {

    // DTO enviado pelo cliente quando detecta proximidade entre dispositivos.
    // Deve indicar origem, detectado, intensidade do sinal (rssi) e opcionalmente
    // o timestamp da detecção.

    @NotNull
    private Long originUserId;

    @NotNull
    private Long detectedUserId;

    @NotNull
    private Integer rssi;

    private Instant timestamp;

    public ProximityDetectionRequest() {}

    public Long getOriginUserId() {
        return originUserId;
    }

    public void setOriginUserId(Long originUserId) {
        this.originUserId = originUserId;
    }

    public Long getDetectedUserId() {
        return detectedUserId;
    }

    public void setDetectedUserId(Long detectedUserId) {
        this.detectedUserId = detectedUserId;
    }

    public Integer getRssi() {
        return rssi;
    }

    public void setRssi(Integer rssi) {
        this.rssi = rssi;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
