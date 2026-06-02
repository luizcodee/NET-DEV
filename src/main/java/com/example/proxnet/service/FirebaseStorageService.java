package com.example.proxnet.service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
public class FirebaseStorageService {

    private static final String BUCKET_NAME = "network-dev-local.firebasestorage.app";
    private final Storage storage;

    public FirebaseStorageService() throws IOException {
        // Carrega credenciais do serviceAccountKey.json
        ClassPathResource resource = new ClassPathResource("serviceAccountKey.json");
        GoogleCredentials credentials;
        
        try (InputStream is = resource.getInputStream()) {
            credentials = GoogleCredentials.fromStream(is);
        }
        
        // Inicializa Storage com as credenciais
        this.storage = StorageOptions.newBuilder()
                .setCredentials(credentials)
                .build()
                .getService();
    }

    public String uploadImage(MultipartFile file, String folder) throws IOException {
        System.out.println("[FIREBASE] Iniciando upload...");
        System.out.println("[FIREBASE] Pasta: " + folder);
        System.out.println("[FIREBASE] Arquivo: " + file.getOriginalFilename());
        System.out.println("[FIREBASE] Tamanho: " + file.getSize() + " bytes");
        
        // Gera nome único para o arquivo
        String fileName = folder + "/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
        System.out.println("[FIREBASE] Nome final: " + fileName);

        // Cria BlobId e BlobInfo
        BlobId blobId = BlobId.of(BUCKET_NAME, fileName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();

        // Faz upload
        System.out.println("[FIREBASE] Enviando para bucket: " + BUCKET_NAME);
        Blob blob = storage.create(blobInfo, file.getBytes());
        System.out.println("[FIREBASE] Upload concluído! Blob: " + blob.getName());

        // Retorna URL pública
        String url = String.format("https://firebasestorage.googleapis.com/v0/b/%s/o/%s?alt=media",
                BUCKET_NAME, fileName.replace("/", "%2F"));
        System.out.println("[FIREBASE] URL gerada: " + url);
        return url;
    }

    public void deleteImage(String imageUrl) {
        try {
            // Extrai o nome do arquivo da URL
            String fileName = extractFileNameFromUrl(imageUrl);
            if (fileName != null) {
                BlobId blobId = BlobId.of(BUCKET_NAME, fileName);
                storage.delete(blobId);
            }
        } catch (Exception e) {
            // Log do erro, mas não falha a operação
            System.err.println("Erro ao deletar imagem: " + e.getMessage());
        }
    }

    private String extractFileNameFromUrl(String url) {
        try {
            // Extrai o nome do arquivo da URL do Firebase Storage
            String[] parts = url.split("/o/");
            if (parts.length > 1) {
                String fileNameEncoded = parts[1].split("\\?")[0];
                return fileNameEncoded.replace("%2F", "/");
            }
        } catch (Exception e) {
            System.err.println("Erro ao extrair nome do arquivo: " + e.getMessage());
        }
        return null;
    }
}
