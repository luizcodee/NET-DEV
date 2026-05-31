package com.example.proxnet.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.proxnet.dto.CreateUserRequest;
import com.example.proxnet.dto.LoginRequest;
import com.example.proxnet.dto.LoginResponse;
import com.example.proxnet.domain.user.User;
import com.example.proxnet.dto.UserUpdateRequest;
import com.example.proxnet.repository.jpa.UserRepository;
import com.example.proxnet.repository.jpa.PostRepository;
import com.example.proxnet.domain.post.Post;
import com.example.proxnet.service.FirebaseStorageService;
import com.example.proxnet.service.PasswordService;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    /**
     * Controller responsável por gerenciar usuários.
     * 
     * Endpoints disponíveis:
     * - POST /api/users/register - Registrar novo usuário
     * - POST /api/users/login - Fazer login
     * - GET /api/users/{id} - Buscar usuário por ID
     * - PUT /api/users/{id} - Atualizar perfil do usuário
    * - POST /api/users/{id}/upload-profile-image - Upload de foto de perfil
    * - DELETE /api/users/{id} - Deletar usuário (remove registro e imagem de perfil)
     * 
     * Observações:
     * - Não há autenticação por token (todos os endpoints são públicos)
     * - Senhas são hasheadas com BCrypt antes de salvar
     * - Imagens são armazenadas no Firebase Storage
     */

    private final UserRepository userRepository;
    private final FirebaseStorageService storageService;
    private final PasswordService passwordService;
    private final PostRepository postRepository;

    public UserController(UserRepository userRepository, FirebaseStorageService storageService, PasswordService passwordService, PostRepository postRepository) {
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.passwordService = passwordService;
        this.postRepository = postRepository;
    }

    /**
     * Registra um novo usuário no sistema.
     * 
     * @param req Dados do usuário (name, email, password, bio, stack, position, uuidBluetooth)
     * @return LoginResponse com dados do usuário criado (201 Created) ou erro (409 Conflict se email já existe)
     * 
     * Validações:
     * - Email deve ser válido e único
     * - Senha deve ter no mínimo 6 caracteres
     * - Nome é obrigatório
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody CreateUserRequest req) {
        // Verifica se email já existe
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email já cadastrado");
        }

        // Cria novo usuário
        User u = new User();
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setPasswordHash(passwordService.hashPassword(req.getPassword()));
        u.setBio(req.getBio());
        u.setStack(req.getStack());
        u.setPosition(req.getPosition());
        u.setUuidBluetooth(req.getUuidBluetooth());
        u.setProfileImageUrl(req.getProfileImageUrl());

        User saved = userRepository.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(new LoginResponse(saved, "Usuário criado com sucesso"));
    }

    /**
     * Realiza login do usuário.
     * 
     * @param req Email e senha do usuário
     * @return LoginResponse com dados do usuário (200 OK) ou erro (401 Unauthorized)
     * 
     * Observações:
     * - Não retorna token JWT (sistema simplificado)
     * - Salve o userId retornado para usar em outras requisições
     * - Senha é verificada usando BCrypt
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        Optional<User> opt = userRepository.findByEmail(req.getEmail());
        
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou senha inválidos");
        }

        User user = opt.get();
        
        if (!passwordService.verifyPassword(req.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou senha inválidos");
        }

        return ResponseEntity.ok(new LoginResponse(user, "Login realizado com sucesso"));
    }

    /**
     * Busca usuário por ID.
     * 
     * @param id ID do usuário
     * @return User (200 OK) ou 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(opt.get());
    }

    /**
     * Lista todos os usuários cadastrados.
     * 
     * @return Lista de usuários (200 OK)
     */
    @GetMapping
    public ResponseEntity<java.util.List<User>> getAllUsers() {
        java.util.List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }



    /**
     * Atualiza perfil do usuário.
     * 
     * @param id ID do usuário
     * @param req Dados para atualizar (bio, stack, position, uuidBluetooth) - todos opcionais
     * @return User atualizado (200 OK) ou 404 Not Found
     * 
     * Observações:
     * - Apenas os campos enviados serão atualizados
     * - Email e senha NÃO podem ser alterados por este endpoint
     */
    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<User> updateProfile(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest req) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        User u = opt.get();
        if (req.getBio() != null) u.setBio(req.getBio());
        if (req.getStack() != null) u.setStack(req.getStack());
        if (req.getPosition() != null) u.setPosition(req.getPosition());
        if (req.getUuidBluetooth() != null) u.setUuidBluetooth(req.getUuidBluetooth());
        User saved = userRepository.save(u);
        return ResponseEntity.ok(saved);
    }

    /**
     * Deleta um usuário e sua imagem de perfil (se existir).
     *
     * @param id ID do usuário
     * @return 200 OK se deletado, 404 Not Found se não existir
     */
    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = opt.get();

        // Deleta imagens e registros de posts relacionados ao usuário
        try {
            java.util.List<Post> posts = postRepository.findByUserId(id);
            for (Post p : posts) {
                if (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) {
                    try {
                        storageService.deleteImage(p.getImageUrl());
                    } catch (Exception e) {
                        System.err.println("[DELETE] Erro ao deletar imagem do post id=" + p.getId() + ": " + e.getMessage());
                    }
                }
            }
            // Remove os posts do banco
            if (!posts.isEmpty()) {
                postRepository.deleteAll(posts);
            }
        } catch (Exception e) {
            System.err.println("[DELETE] Erro ao remover posts do usuário: " + e.getMessage());
        }

        // Tenta deletar imagem de perfil no storage (não impede a remoção do usuário)
        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
            try {
                storageService.deleteImage(user.getProfileImageUrl());
            } catch (Exception e) {
                System.err.println("[DELETE] Erro ao deletar imagem de perfil: " + e.getMessage());
            }
        }

        userRepository.deleteById(id);
        return ResponseEntity.ok().body("Usuário e posts deletados com sucesso");
    }

    /**
     * Faz upload de foto de perfil para o Firebase Storage.
     * 
     * @param id ID do usuário
     * @param file Arquivo de imagem (multipart/form-data)
     * @return ImageUploadResponse com URL da imagem (200 OK) ou erro (404/500)
     * 
     * Observações:
     * - A imagem antiga é deletada automaticamente
     * - URL retornada é pública e pode ser usada diretamente
     * - Formatos suportados: JPEG, PNG, GIF, WebP
     * - Imagem é armazenada na pasta "profile-images/" no Firebase Storage
     */
    @Transactional
    @PostMapping("/{id}/upload-profile-image")
    public ResponseEntity<?> uploadProfileImage(
            @PathVariable Long id,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        MultipartFile uploadedFile = file != null ? file : image;
        if (uploadedFile == null || uploadedFile.isEmpty()) {
            return ResponseEntity.badRequest().body("Nenhum arquivo enviado. Use 'file' ou 'image'.");
        }

        System.out.println("[UPLOAD] Iniciando upload de foto de perfil para usuário ID: " + id);
        System.out.println("[UPLOAD] Nome do arquivo: " + uploadedFile.getOriginalFilename());
        System.out.println("[UPLOAD] Tamanho do arquivo: " + uploadedFile.getSize() + " bytes");
        System.out.println("[UPLOAD] Content-Type: " + uploadedFile.getContentType());
        
        try {
            Optional<User> opt = userRepository.findById(id);
            if (opt.isEmpty()) {
                System.out.println("[UPLOAD] ERRO: Usuário não encontrado");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado");
            }

            User user = opt.get();
            System.out.println("[UPLOAD] Usuário encontrado: " + user.getName());
            System.out.println("[UPLOAD] URL antiga: " + user.getProfileImageUrl());

            // Deleta imagem antiga se existir
            if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                System.out.println("[UPLOAD] Deletando imagem antiga...");
                storageService.deleteImage(user.getProfileImageUrl());
            }

            // Faz upload da nova imagem
            System.out.println("[UPLOAD] Fazendo upload para Firebase Storage...");
            String imageUrl = storageService.uploadImage(uploadedFile, "profile-images");
            System.out.println("[UPLOAD] Upload concluído! URL: " + imageUrl);
            
            user.setProfileImageUrl(imageUrl);
            System.out.println("[UPLOAD] Salvando no banco de dados...");
            userRepository.save(user);
            System.out.println("[UPLOAD] Salvo com sucesso!");

            return ResponseEntity.ok().body(new ImageUploadResponse(imageUrl));
        } catch (Exception e) {
            System.err.println("[UPLOAD] ERRO: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao fazer upload: " + e.getMessage());
        }
    }

    @Transactional
    @PostMapping("/upload-profile-image")
    public ResponseEntity<?> uploadProfileImageWithoutId(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "user_id", required = false) Long userIdSnake,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        Long id = userId != null ? userId : userIdSnake;
        if (id == null) {
            return ResponseEntity.badRequest().body("userId é obrigatório");
        }
        return uploadProfileImage(id, file, image);
    }

    // Classe auxiliar para resposta
    static class ImageUploadResponse {
        private String imageUrl;

        public ImageUploadResponse(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
    }
}
