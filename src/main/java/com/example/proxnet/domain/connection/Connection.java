package com.example.proxnet.domain.connection;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "connections")
public class Connection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long requesterId;

    @Column(nullable = false)
    private Long receiverId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private Instant createdAt;

    public Connection() {}

    public Connection(Long requesterId, Long receiverId) {
        this.requesterId = requesterId;
        this.receiverId  = receiverId;
        this.status      = "PENDING";
        this.createdAt   = Instant.now();
    }

    public Long getId()           { return id; }
    public Long getRequesterId()  { return requesterId; }
    public Long getReceiverId()   { return receiverId; }
    public String getStatus()     { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; }
}