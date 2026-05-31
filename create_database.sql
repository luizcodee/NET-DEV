-- ============================================================================
-- PROXNET - Criação completa do banco de dados
-- ============================================================================

-- 1. Criar banco de dados
DROP DATABASE IF EXISTS proxnet;
CREATE DATABASE proxnet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE proxnet;

-- 2. Criar tabela users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    bio VARCHAR(1000),
    stack VARCHAR(255),
    position VARCHAR(255),
    uuid_bluetooth VARCHAR(255),
    profile_image_url VARCHAR(2000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Criar tabela posts
CREATE TABLE posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    description TEXT,
    image_url VARCHAR(2000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Criar tabela post_likes
CREATE TABLE post_likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Criar tabela post_comments
CREATE TABLE post_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    text VARCHAR(2000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Criar tabela rtc_logs
CREATE TABLE rtc_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(255) NOT NULL,
    timestamp VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Inserir usuários de teste
-- Senha para todos: "senha123" (hasheada com BCrypt)
INSERT INTO users (id, name, email, password_hash, bio, stack, position, uuid_bluetooth, profile_image_url) VALUES
(2, 'Luiz Henrique', 'luiz.henrique@proxnet.com', '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om', 'Desenvolvedor Java', 'Java', NULL, 'PROXNET_Java_2','https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/profile-images%2F107cc454-432c-4e0b-a33f-c723d873b7cb-88da066a-0254-4f17-a296-ce86017370a8.jpg?alt=media'),
(3, 'Joice Barbosa', 'joice.barbosa@proxnet.com', '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om', 'Desenvolvedora Java', 'Java', NUll , 'PROXNET_Java_3','https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/profile-images%2F107cc454-432c-4e0b-a33f-c723d873b7cb-88da066a-0254-4f17-a296-ce86017370a8.jpg?alt=media'),
(4, 'Adriel Pereira', 'adriel.pereira@proxnet.com', '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om', 'Desenvolvedor Java', 'Java', NULL, 'PROXNET_Java_4','https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/profile-images%2F107cc454-432c-4e0b-a33f-c723d873b7cb-88da066a-0254-4f17-a296-ce86017370a8.jpg?alt=media');

-- 6. Ajustar auto_increment para próximo ID
ALTER TABLE users AUTO_INCREMENT = 5;

-- 7. Verificar criação
SELECT '=== TABELAS CRIADAS ===' AS '';
SHOW TABLES;

SELECT '=== ESTRUTURA DA TABELA USERS ===' AS '';
DESCRIBE users;

SELECT '=== USUÁRIOS CADASTRADOS ===' AS '';
SELECT id, name, email, stack, uuid_bluetooth FROM users;

-- ============================================================================
-- RESULTADO ESPERADO:
-- 
-- Tabelas: posts, rtc_logs, users
-- 
-- Usuários:
-- ID 2: luiz.henrique@proxnet.com / senha123
-- ID 3: joice.barbosa@proxnet.com / senha123
-- ID 4: adriel.pereira@proxnet.com / senha123
-- ============================================================================
