package com.example.proxnet.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    /**
     * Configura Firebase Admin SDK apenas para Firebase Storage.
     * O bean `FirebaseApp` carrega credenciais do arquivo
     * `serviceAccountKey.json` em `src/main/resources`.
     */

    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        // Try to load serviceAccountKey.json from classpath first (src/main/resources)
        FirebaseOptions options;
        ClassPathResource cp = new ClassPathResource("serviceAccountKey.json");
        if (cp.exists()) {
            try (InputStream is = cp.getInputStream()) {
                options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(is))
                        .setStorageBucket("network-dev-local.firebasestorage.app")
                        .build();
            }
        } else {
            // Fallback to GOOGLE_APPLICATION_CREDENTIALS env var or application default
            String credPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
            if (credPath != null && !credPath.isBlank()) {
                try (InputStream serviceAccount = new java.io.FileInputStream(credPath)) {
                    options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .setStorageBucket("network-dev-local.firebasestorage.app")
                            .build();
                }
            } else {
                options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.getApplicationDefault())
                        .setStorageBucket("network-dev-local.firebasestorage.app")
                        .build();
            }
        }

        if (FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.initializeApp(options);
        }
        return FirebaseApp.getInstance();
    }
}
