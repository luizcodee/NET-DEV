package com.example.proxnet.controller;

import com.example.proxnet.domain.connection.Connection;
import com.example.proxnet.repository.jpa.ConnectionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/connections")
public class ConnectionController {

    private final ConnectionRepository connectionRepository;

    public ConnectionController(ConnectionRepository connectionRepository) {
        this.connectionRepository = connectionRepository;
    }

    // Enviar solicitação
    @PostMapping("/request")
    public ResponseEntity<Connection> sendRequest(
            @RequestParam Long requesterId,
            @RequestParam Long receiverId) {
        Connection connection = new Connection(requesterId, receiverId);
        return ResponseEntity.status(HttpStatus.CREATED).body(connectionRepository.save(connection));
    }

    // Solicitações recebidas (PENDING)
    @GetMapping("/received/{userId}")
    public ResponseEntity<List<Connection>> getReceived(@PathVariable Long userId) {
        return ResponseEntity.ok(connectionRepository.findByReceiverIdAndStatus(userId, "PENDING"));
    }

    // Solicitações enviadas (PENDING)
    @GetMapping("/sent/{userId}")
    public ResponseEntity<List<Connection>> getSent(@PathVariable Long userId) {
        return ResponseEntity.ok(connectionRepository.findByRequesterIdAndStatus(userId, "PENDING"));
    }

    // Conexões aceitas
    @GetMapping("/accepted/{userId}")
    public ResponseEntity<List<Connection>> getAccepted(@PathVariable Long userId) {
        return ResponseEntity.ok(connectionRepository.findAcceptedByUserId(userId));
    }

    // Aceitar solicitação
    @PutMapping("/{id}/accept")
    public ResponseEntity<Connection> accept(@PathVariable Long id) {
        return connectionRepository.findById(id).map(conn -> {
            conn.setStatus("ACCEPTED");
            return ResponseEntity.ok(connectionRepository.save(conn));
        }).orElse(ResponseEntity.notFound().build());
    }
    //Solicitações recusadas
    @GetMapping("/declined/{userId}")
    public ResponseEntity<List<Connection>> getDeclined(@PathVariable Long userId) {
        return ResponseEntity.ok(connectionRepository.findByRequesterIdAndStatus(userId, "DECLINED"));
}

    // Recusar solicitação
    @PutMapping("/{id}/decline")
    public ResponseEntity<Connection> decline(@PathVariable Long id) {
        return connectionRepository.findById(id).map(conn -> {
            conn.setStatus("DECLINED");
            return ResponseEntity.ok(connectionRepository.save(conn));
        }).orElse(ResponseEntity.notFound().build());
    }
}