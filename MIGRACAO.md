# 🔄 Migração: Firebase Auth → Email/Senha MySQL

## ❌ O que foi REMOVIDO:

```java
// ❌ Não existe mais
@Column(name = "firebase_uid", unique = true)
private String firebaseUid;

// ❌ Não existe mais
Optional<User> findByFirebaseUid(String firebaseUid);

// ❌ Não existe mais
POST /api/users (com token Firebase)
GET /api/users/me (com token Firebase)
```

## ✅ O que foi ADICIONADO:

```java
// ✅ Novos campos
@Column(unique = true, nullable = false)
private String email;

@Column(nullable = false)
private String passwordHash;

// ✅ Novo método
Optional<User> findByEmail(String email);

// ✅ Novos endpoints
POST /api/users/register
POST /api/users/login
GET /api/users/{id}
POST /api/users/{id}/upload-profile-image
```

---

## 📱 MOBILE - Como usar:

### Tela de Login:

```javascript
// Fazer login
const response = await fetch('http://seu-backend/api/users/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    email: 'luiz.henrique@proxnet.com',
    password: 'senha123'
  })
});

const data = await response.json();
// data = { userId: 2, name: "Luiz Henrique", email: "...", ... }

// Salvar userId localmente
await AsyncStorage.setItem('userId', data.userId.toString());
```

### Tela de Registro:

```javascript
const response = await fetch('http://seu-backend/api/users/register', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    name: 'João Silva',
    email: 'joao.silva@proxnet.com',
    password: 'senha123',
    stack: 'Java',
    position: 'Desenvolvedor',
    uuidBluetooth: 'PROXNET_Java_5'
  })
});

const data = await response.json();
await AsyncStorage.setItem('userId', data.userId.toString());
```

### Upload de Foto:

```javascript
const userId = await AsyncStorage.getItem('userId');
const formData = new FormData();
formData.append('file', {
  uri: imageUri,
  type: 'image/jpeg',
  name: 'profile.jpg'
});

await fetch(`http://seu-backend/api/users/${userId}/upload-profile-image`, {
  method: 'POST',
  body: formData
});
```

---

## 🔧 ESP32 - Como usar:

### ❌ ANTES (com Firebase Auth):

```cpp
#define FIREBASE_EMAIL    "luiz.henrique@proxnet.com"  // ❌
#define FIREBASE_PASSWORD "senha123"                    // ❌
#define MY_USER_ID        2
#define MY_STACK          "Java"

void setup() {
  // Login no Firebase
  Firebase.signIn(FIREBASE_EMAIL, FIREBASE_PASSWORD);
  String token = Firebase.getIdToken();
  
  // Enviar com token
  http.addHeader("Authorization", "Bearer " + token);
}
```

### ✅ AGORA (sem autenticação):

```cpp
#define MY_USER_ID        2           // ✅ Só precisa do ID
#define MY_STACK          "Java"      // ✅ E da stack
#define MY_UUID_BLE       "PROXNET_Java_2"

void setup() {
  // Não precisa de login!
}

void detectProximity(int detectedUserId, int rssi) {
  // Enviar direto, sem token
  String json = "{\"originUserId\":" + String(MY_USER_ID) + 
                ",\"detectedUserId\":" + String(detectedUserId) + 
                ",\"rssi\":" + String(rssi) + "}";
  
  http.begin("http://seu-backend/api/proximity/detect");
  http.addHeader("Content-Type", "application/json");
  http.POST(json);
}
```

---

## 🗄️ BANCO DE DADOS:

### 1. Rodar aplicação (cria tabelas):

```bash
mvn spring-boot:run
```

### 2. Inserir usuários de teste:

```bash
mysql -u root -p proxnet_db < insert_users.sql
```

Ou manualmente:

```sql
INSERT INTO users (id, name, email, password_hash, stack, uuid_bluetooth)
VALUES (
  2,
  'Luiz Henrique',
  'luiz.henrique@proxnet.com',
  '$2a$10$N9qo8uLOickgx2ZrVzY6we4PzpfmNuOeVrfMQp2aEZGcU3N.VO8Om',
  'Java',
  'PROXNET_Java_2'
);
```

---

## 🧪 TESTAR:

### Via Postman:

```bash
# 1. Login
POST http://localhost:8080/api/users/login
{
  "email": "luiz.henrique@proxnet.com",
  "password": "senha123"
}

# Resposta: { "userId": 2, "name": "Luiz Henrique", ... }

# 2. Buscar usuário
GET http://localhost:8080/api/users/2

# 3. Registrar proximidade (ESP32)
POST http://localhost:8080/api/proximity/detect
{
  "originUserId": 2,
  "detectedUserId": 3,
  "rssi": -75
}
```

---

## 🎯 RESUMO:

| Componente | Antes | Agora |
|------------|-------|-------|
| **Mobile** | Firebase Auth SDK | Fetch API simples |
| **ESP32** | Login + Token | Só userId fixo |
| **Backend** | Token JWT | Sem token |
| **Banco** | firebaseUid | email + passwordHash |
| **Segurança** | Firebase gerencia | BCrypt hash |

---

## ⚠️ IMPORTANTE:

- ✅ Firebase Storage **CONTINUA** funcionando (upload de fotos)
- ✅ Senhas são hasheadas com BCrypt (seguras)
- ✅ Email é único (não permite duplicatas)
- ⚠️ Sem tokens JWT (sistema simplificado)
- ⚠️ Adicionar HTTPS em produção
