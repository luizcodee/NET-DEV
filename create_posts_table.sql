-- Criar tabela posts no MySQL
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    description VARCHAR(2000),
    image_url VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Inserir o post que você acabou de criar
INSERT INTO posts (id, user_id, description, image_url, created_at) 
VALUES (
    1, 
    2, 
    'Viajando para palestrar na AWS EUA\n', 
    'https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/posts%2Fc3db8fde-433c-4569-aac9-85bc5b317e8f-IMG_3529.HEIC?alt=media',
    '2026-05-22 02:16:39.649106'
);
