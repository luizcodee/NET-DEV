# Testes sem autenticação Firebase

## ✅ Mudanças realizadas:

1. **Removida autenticação** - Todas as rotas liberadas
2. **Campo firebaseUid removido** - Não é mais necessário
3. **Firebase Storage mantido** - Upload de imagens continua funcionando

---

## 📝 Endpoints atualizados:

### 1. Criar usuário (sem token)

```bash
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "name": "João Silva",
  "bio": "Desenvolvedor Java",
  "stack": "Java, Spring Boot, MySQL",
  "position": "Desenvolvedor Backend",
  "uuidBluetooth": "PROXNET_Java_5"
}
```

**Resposta:**
```json
{
  "id": 5,
  "name": "João Silva",
  "bio": "Desenvolvedor Java",
  "stack": "Java, Spring Boot, MySQL",
  "position": "Desenvolvedor Backend",
  "uuidBluetooth": "PROXNET_Java_5",
  "profileImageUrl": null
}
```

---

### 2. Buscar usuário por ID

```bash
GET http://localhost:8080/api/users/5
```

---

### 3. Atualizar usuário

```bash
PUT http://localhost:8080/api/users/5
Content-Type: application/json

{
  "bio": "Desenvolvedor Java Sênior",
  "stack": "Java, Spring Boot, MySQL, MongoDB",
  "position": "Tech Lead"
}
```

---

### 4. Upload de foto de perfil

```bash
POST http://localhost:8080/api/users/5/upload-profile-image
Content-Type: multipart/form-data

file: [selecione arquivo de imagem]
```

**Resposta:**
```json
{
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/profile-images%2F123-foto.jpg?alt=media"
}
```

---

### 5. Registrar proximidade (ESP32)

```bash
POST http://localhost:8080/api/proximity/detect
Content-Type: application/json

{
  "originUserId": 4,
  "detectedUserId": 2,
  "rssi": -84
}
```

---

## 🧪 Teste completo via Postman:

1. **Criar usuário 1:**
```json
POST /api/users
{
  "name": "Maria",
  "stack": "Java",
  "uuidBluetooth": "PROXNET_Java_1"
}
```

2. **Criar usuário 2:**
```json
POST /api/users
{
  "name": "Pedro",
  "stack": "Java",
  "uuidBluetooth": "PROXNET_Java_2"
}
```

3. **Upload foto do usuário 1:**
```
POST /api/users/1/upload-profile-image
[arquivo de imagem]
```

4. **Registrar proximidade:**
```json
POST /api/proximity/detect
{
  "originUserId": 1,
  "detectedUserId": 2,
  "rssi": -75
}
```

---

## 🔥 Firebase Storage continua funcionando!

- ✅ Upload de imagens
- ✅ Delete de imagens antigas
- ✅ URLs públicas geradas automaticamente
- ❌ Não precisa mais de token para fazer upload

---

## 🚀 Como rodar:

1. **Rebuild do projeto:**
```bash
mvn clean package -DskipTests
```

2. **Rodar aplicação:**
```bash
mvn spring-boot:run
```

3. **Testar via Postman ou curl**

---

## ⚠️ Observação importante:

Como não há mais autenticação, qualquer pessoa pode:
- Criar usuários
- Fazer upload de imagens
- Registrar proximidades

Para produção, considere adicionar:
- API Key simples
- Rate limiting
- Validação de origem (CORS)
