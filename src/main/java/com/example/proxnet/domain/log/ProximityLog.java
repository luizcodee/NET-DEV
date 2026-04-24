package com.example.proxnet.domain.log;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "proximity_logs")
public class ProximityLog {

    /**
     * Documento MongoDB que armazena detecções de proximidade entre
     * dispositivos/usuários. Campos:
     * - userIdOrigin: id do usuário que detectou outro dispositivo
     * - userIdDetected: id do usuário detectado
     * - timestamp: momento da detecção
     * - rssi: intensidade do sinal (quanto maior negativo, mais fraco)
     */

    @Id
    private String id;

    private Long userIdOrigin;

    private Long userIdDetected;

    private Instant timestamp;

    private Integer rssi;

    public ProximityLog() {}

    public ProximityLog(String id, Long userIdOrigin, Long userIdDetected, Instant timestamp, Integer rssi) {
        this.id = id;
        this.userIdOrigin = userIdOrigin;
        this.userIdDetected = userIdDetected;
        this.timestamp = timestamp;
        this.rssi = rssi;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getUserIdOrigin() {
        return userIdOrigin;
    }

    public void setUserIdOrigin(Long userIdOrigin) {
        this.userIdOrigin = userIdOrigin;
    }

    public Long getUserIdDetected() {
        return userIdDetected;
    }

    public void setUserIdDetected(Long userIdDetected) {
        this.userIdDetected = userIdDetected;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getRssi() {
        return rssi;
    }

    public void setRssi(Integer rssi) {
        this.rssi = rssi;
    }
}
