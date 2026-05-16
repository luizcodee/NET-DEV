-- ============================================================================
-- MIGRAÇÃO: Adicionar email/senha e remover firebase_uid
-- ============================================================================

-- 0. Selecionar o banco correto
USE proxnet;

-- 1. Adicionar colunas email e password_hash
ALTER TABLE users 
ADD COLUMN email VARCHAR(255) UNIQUE AFTER name;

ALTER TABLE users 
ADD COLUMN password_hash VARCHAR(255) AFTER email;

-- 2. Atualizar usuários existentes com emails e senhas
-- Senha padrão: "senha123" (hasheada com BCrypt)
UPDATE users 
SET email = 'luiz.henrique@proxnet.com',
    password_hash = '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om'
WHERE id = 2;

UPDATE users 
SET email = 'joice.barbosa@proxnet.com',
    password_hash = '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om'
WHERE id = 3;

UPDATE users 
SET email = 'adriel.pereira@proxnet.com',
    password_hash = '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om'
WHERE id = 4;

-- 3. Tornar colunas obrigatórias (após preencher dados)
ALTER TABLE users 
MODIFY COLUMN email VARCHAR(255) NOT NULL UNIQUE;

ALTER TABLE users 
MODIFY COLUMN password_hash VARCHAR(255) NOT NULL;

-- 4. Remover coluna firebase_uid (não é mais usada)
ALTER TABLE users 
DROP COLUMN firebase_uid;

-- 5. Verificar resultado
SELECT id, name, email, bio, stack, position, uuid_bluetooth 
FROM users 
ORDER BY id;

-- ============================================================================
-- RESULTADO ESPERADO:
-- +----+-----------------+-------------------------------+-----+-------+-----+
-- | id | name            | email                         | ... | stack | ... |
-- +----+-----------------+-------------------------------+-----+-------+-----+
-- |  2 | Luiz Henrique   | luiz.henrique@proxnet.com     | ... | Java  | ... |
-- |  3 | Joice Barbosa   | joice.barbosa@proxnet.com     | ... | Java  | ... |
-- |  4 | Adriel Pereira  | adriel.pereira@proxnet.com    | ... | Java  | ... |
-- +----+-----------------+-------------------------------+-----+-------+-----+
-- ============================================================================
