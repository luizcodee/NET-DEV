# Sistema de Login com Email/Senha

## ✅ Implementado:

1. ✅ Login com email/senha (armazenado no MySQL)
2. ✅ Registro de novos usuários
3. ✅ Senha hasheada com BCrypt (segurança)
4. ✅ Firebase Storage mantido (upload de fotos)
5. ✅ Sem tokens JWT (sistema simplificado)

---

## 📋 Estrutura do Banco (MySQL):

```sql
users
├── id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
├── name (VARCHAR(255), NOT NULL)
├── email (VARCHAR(255), UNIQUE, NOT NULL)
├── password_hash (VARCHAR(255), NOT NULL)
├── bio (VARCHAR(1000))
├── stack (VARCHAR(255))
├── position (VARCHAR(255))
├── uuid_bluetooth (VARCHAR(255))
└── profile_image_url (VARCHAR(2000))
```

---

## 🔐 Endpoints de Autenticação:

### 1. Registrar novo usuário

```bash
POST http://localhost:8080/api/users/register
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao.silva@proxnet.com",
  "password": "senha123",
  "bio": "Desenvolvedor Java",
  "stack": "Java",
  "position": "Desenvolvedor Backend",
  "uuidBluetooth": "PROXNET_Java_5"
}
```

**Resposta (201 Created):**
```json
{
  "userId": 5,
  "name": "João Silva",
  "email": "joao.silva@proxnet.com",
  "bio": "Desenvolvedor Java",
  "stack": "Java",
  "position": "Desenvolvedor Backend",
  "uuidBluetooth": "PROXNET_Java_5",
  "profileImageUrl": null,
  "message": "Usuário criado com sucesso"
}
```

**Erro (409 Conflict):**
```
Email já cadastrado
```

---

### 2. Login

```bash
POST http://localhost:8080/api/users/login
Content-Type: application/json

{
  "email": "luiz.henrique@proxnet.com",
  "password": "senha123"
}
```

**Resposta (200 OK):**
```json
{
  "userId": 2,
  "name": "Luiz Henrique",
  "email": "luiz.henrique@proxnet.com",
  "bio": "Desenvolvedor Java",
  "stack": "Java",
  "position": "Desenvolvedor Backend",
  "uuidBluetooth": "PROXNET_Java_2",
  "profileImageUrl": null,
  "message": "Login realizado com sucesso"
}
```

**Erro (401 Unauthorized):**
```
Email ou senha inválidos
```

---

## 👥 Usuários Pré-cadastrados:

| ID | Nome | Email | Senha | Stack | UUID |
|----|------|-------|-------|-------|------|
| 2 | Luiz Henrique | luiz.henrique@proxnet.com | senha123 | Java | PROXNET_Java_2 |
| 3 | Joice Barbosa | joice.barbosa@proxnet.com | senha123 | Java | PROXNET_Java_3 |
| 4 | Adriel Pereira | adriel.pereira@proxnet.com | senha123 | Java | PROXNET_Java_4 |

---

## 🚀 Como configurar:

### 1. Rodar a aplicação (cria as tabelas):

```bash
mvn clean package -DskipTests
mvn spring-boot:run
```

### 2. Inserir usuários existentes no MySQL:

```bash
mysql -u root -p proxnet_db < insert_users.sql
```

Ou execute manualmente no MySQL Workbench/phpMyAdmin.

---

## 📱 Fluxo Mobile:

### Tela de Login:
1. Usuário digita email e senha
2. App faz POST `/api/users/login`
3. Recebe `userId` na resposta
4. Salva `userId` localmente (SharedPreferences/AsyncStorage)
5. Usa `userId` para todas as operações

### Tela de Registro:
1. Usuário preenche formulário
2. App faz POST `/api/users/register`
3. Recebe `userId` na resposta
4. Salva `userId` e redireciona para home

---

## 🔧 ESP32 (não precisa de login):

O ESP32 **não faz login**. Ele apenas usa o `userId` fixo:

```cpp
#define MY_USER_ID        2           // ← ID do usuário
#define MY_STACK          "Java"      
#define MY_UUID_BLE       "PROXNET_Java_2"

// NÃO PRECISA MAIS:
// #define FIREBASE_EMAIL    "..."     ❌
// #define FIREBASE_PASSWORD "..."     ❌
```

---

## 🧪 Teste Completo via Postman:

### 1. Registrar novo usuário:
```
POST /api/users/register
{
  "name": "Maria Santos",
  "email": "maria.santos@proxnet.com",
  "password": "senha123",
  "stack": "Java",
  "uuidBluetooth": "PROXNET_Java_5"
}
```

### 2. Login:
```
POST /api/users/login
{
  "email": "maria.santos@proxnet.com",
  "password": "senha123"
}
```

### 3. Upload foto (usando userId retornado):
```
POST /api/users/5/upload-profile-image
[arquivo de imagem]
```

### 4. Buscar usuário:
```
GET /api/users/5
```

---

## 🔒 Segurança:

- ✅ Senhas hasheadas com BCrypt (nunca em texto puro)
- ✅ Email único (não permite duplicatas)
- ✅ Validação de email e senha mínima (6 caracteres)
- ⚠️ Sem tokens JWT (para simplificar)
- ⚠️ Sem rate limiting (adicionar em produção)

---

## 📝 Diferenças do Firebase Authentication:

| Firebase Auth | Sistema Atual |
|---------------|---------------|
| Token JWT | Sem token |
| Email verificado | Sem verificação |
| Reset de senha | Não implementado |
| OAuth (Google, etc) | Não implementado |
| Gerenciado pelo Firebase | Gerenciado no MySQL |

---

## 🎯 Próximos passos (opcional):

1. Adicionar tokens JWT para segurança
2. Implementar "Esqueci minha senha"
3. Adicionar verificação de email
4. Rate limiting para evitar brute force
5. Refresh token para sessões longas
