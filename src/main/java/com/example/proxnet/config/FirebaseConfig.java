package com.example.proxnet.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    /**
     * Configura e fornece beans relacionados ao Firebase Admin SDK.
     * O bean `FirebaseApp` tenta carregar a credencial do arquivo
     * `serviceAccountKey.json` presente em `src/main/resources` e,
     * caso não exista, tenta usar a variável de ambiente
     * `GOOGLE_APPLICATION_CREDENTIALS` ou as credenciais padrão da aplicação.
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
                        .setStorageBucket("dev-net-24be1.firebasestorage.app")
                        .build();
            }
        } else {
            // Fallback to GOOGLE_APPLICATION_CREDENTIALS env var or application default
            String credPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
            if (credPath != null && !credPath.isBlank()) {
                try (InputStream serviceAccount = new java.io.FileInputStream(credPath)) {
                    options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .setStorageBucket("dev-net-24be1.firebasestorage.app")
                            .build();
                }
            } else {
                options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.getApplicationDefault())
                        .setStorageBucket("dev-net-24be1.firebasestorage.app")
                        .build();
            }
        }

        if (FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.initializeApp(options);
        }
        return FirebaseApp.getInstance();
    }

    @Bean
    public FirebaseAuth firebaseAuth(FirebaseApp app) {
        return FirebaseAuth.getInstance(app);
    }
}
