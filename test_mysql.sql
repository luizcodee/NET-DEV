-- Script para testar o banco MySQL proxnet

-- 1. Verificar se o banco existe
SHOW DATABASES LIKE 'proxnet';

-- 2. Usar o banco
USE proxnet;

-- 3. Verificar tabelas criadas
SHOW TABLES;

-- 4. Verificar estrutura da tabela users
DESCRIBE users;

-- 5. Verificar estrutura da tabela posts
DESCRIBE posts;

-- 6. Verificar estrutura da tabela rtc_logs
DESCRIBE rtc_logs;

-- 7. Contar registros em cada tabela
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_posts FROM posts;
SELECT COUNT(*) AS total_rtc_logs FROM rtc_logs;

-- 8. Ver alguns usuários (se existirem)
SELECT id, name, email, bio, stack, position FROM users LIMIT 5;
