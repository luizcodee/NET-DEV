# 🚨 PROBLEMA IDENTIFICADO E SOLUÇÃO

## ❌ O Problema

Você disse: "no mysql só tem a tabela de profile_image_rul"

**ATENÇÃO:** `profile_image_url` NÃO é uma tabela, é uma **COLUNA** da tabela `users`!

```
┌─────────────────────────────────────────────────────────────┐
│                    TABELA: users                            │
├─────────────────────────────────────────────────────────────┤
│ id                  BIGINT                                  │
│ name                VARCHAR(255)                            │
│ email               VARCHAR(255)                            │
│ password_hash       VARCHAR(255)                            │
│ bio                 VARCHAR(1000)                           │
│ stack               VARCHAR(255)                            │
│ position            VARCHAR(255)                            │
│ uuid_bluetooth      VARCHAR(255)                            │
│ profile_image_url   VARCHAR(2000)  ← COLUNA para foto      │
└─────────────────────────────────────────────────────────────┘
```

## 🔍 Diagnóstico

O problema é que a **tabela `posts`** provavelmente não existe no seu banco de dados!

### Estrutura Correta do Banco:

```
proxnet (database)
├── users (tabela)
│   ├── id
│   ├── name
│   ├── email
│   ├── password_hash
│   ├── bio
│   ├── stack
│   ├── position
│   ├── uuid_bluetooth
│   └── profile_image_url ← URL da foto de perfil
│
├── posts (tabela) ← ESTA TABELA PODE ESTAR FALTANDO!
│   ├── id
│   ├── user_id
│   ├── description
│   ├── image_url ← URL da imagem do post
│   └── created_at
│
└── rtc_logs (tabela)
    ├── id
    ├── device_id
    ├── timestamp
    └── created_at
```

## ✅ Solução Rápida

### Passo 1: Criar a tabela posts

Execute no MySQL:

```sql
USE proxnet;

CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    description TEXT,
    image_url VARCHAR(2000),
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

Ou execute o script pronto:

```bash
mysql -u root -p < fix_database.sql
```

### Passo 2: Verificar se funcionou

```sql
USE proxnet;
SHOW TABLES;
-- Deve mostrar: posts, rtc_logs, users

DESCRIBE posts;
-- Deve mostrar as colunas: id, user_id, description, image_url, created_at
```

### Passo 3: Testar upload

```bash
# Testar foto de perfil
curl -X POST http://localhost:8080/api/users/2/upload-profile-image ^
  -F "file=@C:\caminho\sua-foto.jpg"

# Testar post com imagem
curl -X POST http://localhost:8080/api/posts/create-with-image ^
  -F "userId=2" ^
  -F "description=Teste de post" ^
  -F "image=@C:\caminho\sua-foto.jpg"
```

## 🎯 Como Funciona o Upload

```
┌─────────────────────────────────────────────────────────────┐
│                    FLUXO DE UPLOAD                          │
└─────────────────────────────────────────────────────────────┘

1. Mobile envia imagem → Spring Boot
   POST /api/users/2/upload-profile-image
   Body: file=imagem.jpg

2. Spring Boot → Firebase Storage
   FirebaseStorageService.uploadImage()
   Pasta: "profile-images/"
   Retorna: URL pública

3. Spring Boot → MySQL
   UPDATE users SET profile_image_url = 'https://...' WHERE id = 2
   Salva a URL na coluna profile_image_url

4. Spring Boot → Mobile
   Retorna: { "imageUrl": "https://..." }

5. Mobile usa a URL para exibir a imagem
   <Image source={{ uri: imageUrl }} />
```

## 📊 Onde Fica Cada Coisa

| Componente | Onde Fica | O Que Armazena |
|------------|-----------|----------------|
| **Imagem Real** | Firebase Storage | Arquivo binário (JPG, PNG, etc.) |
| **URL da Imagem** | MySQL (coluna) | String com link do Firebase |
| **Dados do Usuário** | MySQL (tabela users) | Nome, email, bio, etc. |
| **Dados do Post** | MySQL (tabela posts) | Descrição, user_id, etc. |

## 🔧 Comandos Úteis

```bash
# Verificar estrutura do banco
mysql -u root -p -e "USE proxnet; SHOW TABLES; DESCRIBE users; DESCRIBE posts;"

# Executar script de correção
mysql -u root -p < fix_database.sql

# Diagnóstico completo
diagnostico_completo.bat

# Testar endpoints
test_upload.bat
```

## ❓ FAQ

**P: A mudança é no backend ou no mobile?**
R: No **BACKEND** (banco de dados). O código do Spring Boot está correto!

**P: Por que não aparece a tabela posts?**
R: Provavelmente você não executou o script `create_database.sql` completo, ou executou apenas parte dele.

**P: As imagens ficam no MySQL?**
R: NÃO! As imagens ficam no **Firebase Storage**. No MySQL fica apenas a **URL** (link) da imagem.

**P: Como o mobile acessa as imagens?**
R: O mobile recebe a URL do backend e usa essa URL para carregar a imagem diretamente do Firebase.

## 🎓 Entendendo a Arquitetura

```
Mobile App
    ↓ (envia imagem)
Spring Boot API
    ↓ (upload)
Firebase Storage ← Armazena o arquivo real (imagem.jpg)
    ↓ (retorna URL)
Spring Boot API
    ↓ (salva URL)
MySQL Database ← Armazena apenas a URL (texto)
    ↓ (retorna dados)
Spring Boot API
    ↓ (retorna JSON com URL)
Mobile App ← Usa a URL para exibir a imagem
```

## ✅ Checklist Final

- [ ] Executei `fix_database.sql`
- [ ] Tabela `posts` existe no MySQL
- [ ] Coluna `profile_image_url` existe na tabela `users`
- [ ] Coluna `image_url` existe na tabela `posts`
- [ ] Arquivo `serviceAccountKey.json` está em `src/main/resources/`
- [ ] Spring Boot está rodando (porta 8080)
- [ ] Testei com `curl` e funcionou
- [ ] Agora posso testar no mobile!

---

**Resumo:** O problema é que a tabela `posts` não existe. Execute o `fix_database.sql` e tudo vai funcionar! 🚀
