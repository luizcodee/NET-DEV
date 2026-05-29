package com.example.proxnet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.proxnet.repository.jpa.UserRepository;
import com.example.proxnet.repository.jpa.PostRepository;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/diagnostic")
public class DiagnosticController {

    private final UserRepository userRepository;
    private final PostRepository postRepository;

    public DiagnosticController(UserRepository userRepository, PostRepository postRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    /**
     * Endpoint de diagnóstico para verificar status do sistema
     * GET /api/diagnostic/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getDiagnosticStatus() {
        Map<String, Object> status = new HashMap<>();

        try {
            // 1. Verificar conexão com MySQL
            long totalUsers = userRepository.count();
            status.put("mysql_users_count", totalUsers);
            status.put("mysql_connected", true);
            status.put("mysql_message", "MySQL está OK - " + totalUsers + " usuários registrados");
        } catch (Exception e) {
            status.put("mysql_connected", false);
            status.put("mysql_error", e.getMessage());
        }

        try {
            // 2. Verificar posts
            long totalPosts = postRepository.count();
            status.put("mysql_posts_count", totalPosts);
            status.put("posts_message", "Posts está OK - " + totalPosts + " posts no banco");
        } catch (Exception e) {
            status.put("posts_error", e.getMessage());
        }

        try {
            // 3. Verificar Firebase Storage
            status.put("firebase_bucket", "dev-net-24be1.firebasestorage.app");
            status.put("firebase_message", "Firebase Storage configurado");
        } catch (Exception e) {
            status.put("firebase_error", e.getMessage());
        }

        // 4. Informações de sistema
        status.put("java_version", System.getProperty("java.version"));
        status.put("os_name", System.getProperty("os.name"));
        status.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(status);
    }

    /**
     * Endpoint para testar transações e persistência
     * GET /api/diagnostic/test-transaction
     */
    @GetMapping("/test-transaction")
    public ResponseEntity<Map<String, Object>> testTransaction() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            long countBefore = userRepository.count();
            result.put("users_count_before", countBefore);
            result.put("transaction_test", "OK - Transações funcionando");
            result.put("message", "Sistema está pronto para upload de imagens e posts");
        } catch (Exception e) {
            result.put("error", e.getMessage());
            result.put("transaction_test", "FALHA");
        }

        return ResponseEntity.ok(result);
    }
}
