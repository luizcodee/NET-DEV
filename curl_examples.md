# 📡 Exemplos cURL - Proxnet API

> Exemplos de requisições para testar a API via linha de comando

**Base URL:** `http://localhost:8080/api`

---

## 🔐 Autenticação

### Registrar Novo Usuário

```bash
curl -X POST "http://localhost:8080/api/users/register" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao.silva@example.com",
    "password": "senha123",
    "bio": "Desenvolvedor Full Stack",
    "stack": "Java, Spring Boot, React",
    "position": "Desenvolvedor Sênior"
  }'
```

### Login

```bash
curl -X POST "http://localhost:8080/api/users/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao.silva@example.com",
    "password": "senha123"
  }'
```

---

## 👤 Usuários

### Buscar Usuário por ID

```bash
curl -X GET "http://localhost:8080/api/users/5"
```

### Atualizar Perfil

```bash
curl -X PUT "http://localhost:8080/api/users/5" \
  -H "Content-Type: application/json" \
  -d '{
    "bio": "Desenvolvedor Full Stack Sênior",
    "stack": "Java, Spring Boot, React, Node.js",
    "position": "Tech Lead"
  }'
```

### Upload de Foto de Perfil

```bash
curl -X POST "http://localhost:8080/api/users/5/upload-profile-image" \
  -F "file=@/path/to/image.jpg"
```

---

## 📝 Posts

### Criar Post (Apenas Texto)

```bash
curl -X POST "http://localhost:8080/api/posts" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 5,
    "description": "Meu primeiro post no Proxnet! 🚀",
    "imageUrl": null
  }'
```

### Criar Post com Imagem

```bash
curl -X POST "http://localhost:8080/api/posts/create-with-image" \
  -F "userId=5" \
  -F "description=Olha essa foto incrível!" \
  -F "image=@/path/to/photo.jpg"
```

### Listar Posts (Feed)

```bash
# Primeira página (20 posts)
curl -X GET "http://localhost:8080/api/posts?page=0&size=20&sort=createdAt,desc"

# Segunda página
curl -X GET "http://localhost:8080/api/posts?page=1&size=20&sort=createdAt,desc"
```

---

## 📡 Proximidade (BLE)

### Registrar Detecção de Proximidade

```bash
curl -X POST "http://localhost:8080/api/proximity/detect" \
  -H "Content-Type: application/json" \
  -d '{
    "originUserId": 2,
    "detectedUserId": 3,
    "rssi": -75,
    "timestamp": "2024-01-15T10:40:00Z"
  }'
```

### Sem timestamp (usa Instant.now())

```bash
curl -X POST "http://localhost:8080/api/proximity/detect" \
  -H "Content-Type: application/json" \
  -d '{
    "originUserId": 2,
    "detectedUserId": 3,
    "rssi": -75
  }'
```

---

## ⏰ RTC (Real-Time Clock)

### Sincronizar Timestamp

```bash
curl -X POST "http://localhost:8080/api/rtc/sync" \
  -H "Content-Type: application/json" \
  -d '{
    "deviceId": "esp32_2",
    "timestamp": "2024-01-15T10:45:00"
  }'
```

---

## 🧪 Fluxo Completo de Teste

```bash
# 1. Registrar usuário
curl -X POST "http://localhost:8080/api/users/register" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Maria Santos",
    "email": "maria.santos@example.com",
    "password": "senha123",
    "stack": "Java",
    "position": "Desenvolvedora"
  }'

# 2. Login (salve o userId retornado)
curl -X POST "http://localhost:8080/api/users/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "maria.santos@example.com",
    "password": "senha123"
  }'

# 3. Upload de foto de perfil (use o userId do passo 2)
curl -X POST "http://localhost:8080/api/users/5/upload-profile-image" \
  -F "file=@/path/to/profile.jpg"

# 4. Criar post com imagem
curl -X POST "http://localhost:8080/api/posts/create-with-image" \
  -F "userId=5" \
  -F "description=Meu primeiro post!" \
  -F "image=@/path/to/post.jpg"

# 5. Ver feed
curl -X GET "http://localhost:8080/api/posts?page=0&size=20"

# 6. Buscar perfil
curl -X GET "http://localhost:8080/api/users/5"
```

---

## 💡 Dicas

### Salvar resposta em arquivo

```bash
curl -X GET "http://localhost:8080/api/posts" -o feed.json
```

### Ver headers da resposta

```bash
curl -i -X GET "http://localhost:8080/api/users/5"
```

### Modo verbose (debug)

```bash
curl -v -X POST "http://localhost:8080/api/users/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"senha123"}'
```

### Testar com ngrok

```bash
# Substitua a URL base
curl -X GET "https://abc123.ngrok.io/api/posts"
```

---

## ⚠️ Notas Importantes

- **Não há autenticação por token** nesta API
- Todos os endpoints são públicos
- Salve o `userId` retornado no login para usar em outras requisições
- URLs de imagens são públicas e podem ser acessadas diretamente
- RSSI (proximidade) deve ser um número negativo (-30 a -90)
