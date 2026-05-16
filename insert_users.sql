-- Script para inserir os usuários existentes no MySQL
-- Senha: "senha123" (hasheada com BCrypt)

-- IMPORTANTE: Execute este script APÓS rodar a aplicação pela primeira vez
-- para criar as tabelas automaticamente

-- Usuário ID 2: Luiz Henrique
INSERT INTO users (id, name, email, password_hash, bio, stack, position, uuid_bluetooth, profile_image_url)
VALUES (
    2,
    'Luiz Henrique',
    'luiz.henrique@proxnet.com',
    '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om',  -- senha123
    'Desenvolvedor Java',
    'Java',
    'Desenvolvedor Backend',
    'PROXNET_Java_2',
    NULL
);

-- Usuário ID 3: Joice Barbosa
INSERT INTO users (id, name, email, password_hash, bio, stack, position, uuid_bluetooth, profile_image_url)
VALUES (
    3,
    'Joice Barbosa',
    'joice.barbosa@proxnet.com',
    '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om',  -- senha123
    'Desenvolvedora Java',
    'Java',
    'Desenvolvedora Backend',
    'PROXNET_Java_3',
    NULL
);

-- Usuário ID 4: Adriel Pereira
INSERT INTO users (id, name, email, password_hash, bio, stack, position, uuid_bluetooth, profile_image_url)
VALUES (
    4,
    'Adriel Pereira',
    'adriel.pereira@proxnet.com',
    '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om',  -- senha123
    'Desenvolvedor Java',
    'Java',
    'Desenvolvedor Backend',
    'PROXNET_Java_4',
    NULL
);

-- Resetar o auto_increment para o próximo ID
ALTER TABLE users AUTO_INCREMENT = 5;
