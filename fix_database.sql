-- ============================================================================
-- PROXNET - Script de correção do banco de dados
-- ============================================================================

USE proxnet;

-- Verificar tabelas existentes
SELECT '=== TABELAS EXISTENTES ===' AS '';
SHOW TABLES;

-- Criar tabela posts se não existir
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    description TEXT,
    image_url VARCHAR(2000),
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Verificar estrutura da tabela users
SELECT '=== ESTRUTURA DA TABELA USERS ===' AS '';
DESCRIBE users;

-- Verificar estrutura da tabela posts
SELECT '=== ESTRUTURA DA TABELA POSTS ===' AS '';
DESCRIBE posts;

-- Verificar usuários cadastrados
SELECT '=== USUÁRIOS CADASTRADOS ===' AS '';
SELECT id, name, email, profile_image_url FROM users;

-- Verificar posts cadastrados
SELECT '=== POSTS CADASTRADOS ===' AS '';
SELECT id, user_id, description, image_url, created_at FROM posts;

SELECT '=== BANCO DE DADOS CORRIGIDO COM SUCESSO ===' AS '';
