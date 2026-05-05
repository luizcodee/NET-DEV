# 🚀 Guia Completo: Configurar 3 ESP32 para Proxnet

## 📦 O que você precisa

- ✅ 3 ESP32 físicos
- ✅ Cabo USB para conectar ao computador
- ✅ VS Code com PlatformIO instalado
- ✅ Backend Spring Boot rodando
- ✅ Firebase configurado
- ✅ Postman instalado

---

## 🔥 PASSO 1: Criar usuários no Firebase

### 1.1 - Acesse o Firebase Console
1. Vá em: https://console.firebase.google.com
2. Selecione seu projeto
3. Clique em **Authentication** → **Users** → **Add User**

### 1.2 - Crie os 3 usuários:

```
Usuário 1:
Email: luiz.henrique@proxnet.com
Senha: senha123

Usuário 2:
Email: adriel.pereira@proxnet.com
Senha: senha123

Usuário 3:
Email: joice.barbosa@proxnet.com
Senha: senha123
```

### 1.3 - Pegue a API Key do Firebase
1. No Firebase Console, vá em **Configurações do Projeto** (ícone de engrenagem)
2. Na aba **Geral**, copie o **Web API Key**
3. Guarde essa chave, você vai usar depois!

---

## 🔐 PASSO 2: Criar usuários no Backend via Postman

### 2.1 - Obter token do Firebase (para cada usuário)

**Request 1 - Login Luiz Henrique:**
```http
POST https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=SUA_FIREBASE_API_KEY
Content-Type: application/json

{
  "email": "luiz.henrique@proxnet.com",
  "password": "senha123",
  "returnSecureToken": true
}
```

**Copie o `idToken` da resposta!**

**Request 2 - Criar usuário no backend:**
```http
POST http://localhost:8080/api/users
Content-Type: application/json
Authorization: Bearer SEU_ID_TOKEN_AQUI

{
  "name": "Luiz Henrique",
  "bio": "Desenvolvedor Backend",
  "stack": "Java",
  "position": "Desenvolvedor",
  "uuidBluetooth": "esp32_luiz_001"
}
```

**Anote o ID retornado!** Exemplo: `{"id": 1, "name": "Luiz Henrique", ...}`

### 2.2 - Repita para os outros 2 usuários:

**Adriel Pereira:**
```json
{
  "name": "Adriel Pereira",
  "bio": "Desenvolvedor Full Stack",
  "stack": "Java",
  "position": "Desenvolvedor",
  "uuidBluetooth": "esp32_adriel_002"
}
```

**Joice Barbosa:**
```json
{
  "name": "Joice Barbosa",
  "bio": "Desenvolvedora Frontend",
  "stack": "Java",
  "position": "Desenvolvedora",
  "uuidBluetooth": "esp32_joice_003"
}
```

**Anote os 3 IDs retornados!** Exemplo: 1, 2, 3

---

## 💻 PASSO 3: Configurar e fazer upload nos ESP32

### 3.1 - Descubra o IP do seu computador

**Windows:**
```cmd
ipconfig
```
Procure por "Endereço IPv4" (exemplo: 192.168.1.9)

### 3.2 - Configure o ESP32 #1 (Luiz Henrique)

1. **Conecte o primeiro ESP32 no USB**
2. **Copie o conteúdo do arquivo `esp32_luiz_henrique.cpp` para `src/main.cpp`**
3. **Edite as seguintes linhas:**

```cpp
#define MY_USER_ID        1  // ← Use o ID retornado pelo backend!

#define WIFI_SSID         "Nome_da_sua_rede_WiFi"
#define WIFI_PASSWORD     "Senha_do_WiFi"
#define BACKEND_URL       "http://192.168.1.9:8080"  // ← Use SEU IP!
#define FIREBASE_API_KEY  "SUA_FIREBASE_WEB_API_KEY"
```

4. **Faça o upload:**
   - Abra o terminal do PlatformIO (Ctrl+Shift+P → "PlatformIO: Upload")
   - Ou clique no ícone de seta (→) na barra inferior do VS Code

5. **Abra o Serial Monitor** (ícone de tomada 🔌) e verifique se aparece:
```
=== ESP32 - LUIZ HENRIQUE ===
[WiFi] Conectando...
[WiFi] Conectado: 192.168.1.X
[Firebase] Login OK - Luiz Henrique
[BLE] Anunciando como: PROXNET_Java_1
```

### 3.3 - Configure o ESP32 #2 (Adriel Pereira)

1. **Desconecte o ESP32 do Luiz**
2. **Conecte o segundo ESP32**
3. **Copie o conteúdo do arquivo `esp32_adriel_pereira.cpp` para `src/main.cpp`**
4. **Edite as mesmas variáveis (WiFi, IP, API Key, USER_ID = 2)**
5. **Faça o upload**
6. **Verifique o Serial Monitor**

### 3.4 - Configure o ESP32 #3 (Joice Barbosa)

1. **Desconecte o ESP32 do Adriel**
2. **Conecte o terceiro ESP32**
3. **Copie o conteúdo do arquivo `esp32_joice_barbosa.cpp` para `src/main.cpp`**
4. **Edite as mesmas variáveis (WiFi, IP, API Key, USER_ID = 3)**
5. **Faça o upload**
6. **Verifique o Serial Monitor**

---

## 🧪 PASSO 4: Testar a detecção de proximidade

### 4.1 - Ligue os 3 ESP32 ao mesmo tempo
- Conecte todos em fontes USB (pode ser power bank, carregador de celular, etc.)
- Coloque-os próximos uns dos outros (menos de 5 metros)

### 4.2 - Monitore os logs
Conecte um ESP32 por vez no computador e abra o Serial Monitor. Você deve ver:

```
[BLE] Detectado: PROXNET_Java_2 | stack=Java userId=2 rssi=-45
[NETWORK] Match! Stack=Java com userId=2
[HTTP] /api/proximity/detect → 200 (origin=1 detected=2 rssi=-45)
```

### 4.3 - Verifique no banco de dados

**Via Postman:**
```http
GET http://localhost:8080/api/proximity/logs
Authorization: Bearer SEU_TOKEN_FIREBASE
```

Você deve ver registros como:
```json
[
  {
    "id": "...",
    "originUserId": 1,
    "detectedUserId": 2,
    "rssi": -45,
    "timestamp": "2025-01-15T10:30:00"
  },
  {
    "id": "...",
    "originUserId": 2,
    "detectedUserId": 1,
    "rssi": -47,
    "timestamp": "2025-01-15T10:30:01"
  }
]
```

---

## ❓ Troubleshooting

### Problema: ESP32 não conecta no WiFi
- ✅ Verifique se o SSID e senha estão corretos
- ✅ Certifique-se que é uma rede 2.4GHz (ESP32 não suporta 5GHz)

### Problema: Firebase login falha (código 400)
- ✅ Verifique se o email/senha estão corretos
- ✅ Confirme que a API Key está correta
- ✅ Verifique se o usuário foi criado no Firebase Authentication

### Problema: HTTP 401 no /api/proximity/detect
- ✅ Token Firebase expirado (o ESP32 vai relogar automaticamente)
- ✅ Verifique se o usuário foi criado no backend

### Problema: HTTP 404 no /api/proximity/detect
- ✅ Verifique se o backend está rodando
- ✅ Confirme o IP e porta no BACKEND_URL

### Problema: ESP32 não detecta outros dispositivos
- ✅ Certifique-se que todos têm a mesma stack ("Java")
- ✅ Verifique se o BLE está funcionando (deve aparecer "Anunciando como: PROXNET_Java_X")
- ✅ Aproxime os dispositivos (menos de 5 metros)

---

## 📊 Resumo das configurações

| ESP32 | Email | User ID | Nome BLE |
|-------|-------|---------|----------|
| #1 | luiz.henrique@proxnet.com | 1 | PROXNET_Java_1 |
| #2 | adriel.pereira@proxnet.com | 2 | PROXNET_Java_2 |
| #3 | joice.barbosa@proxnet.com | 3 | PROXNET_Java_3 |

**Configurações iguais nos 3:**
- WIFI_SSID
- WIFI_PASSWORD
- BACKEND_URL
- FIREBASE_API_KEY
- MY_STACK = "Java"

---

## ✅ Checklist final

- [ ] 3 usuários criados no Firebase Authentication
- [ ] 3 usuários criados no backend (via Postman)
- [ ] IDs dos usuários anotados (1, 2, 3)
- [ ] Firebase API Key copiada
- [ ] IP do computador descoberto
- [ ] Código configurado e enviado para ESP32 #1
- [ ] Código configurado e enviado para ESP32 #2
- [ ] Código configurado e enviado para ESP32 #3
- [ ] Todos os ESP32 conectam no WiFi
- [ ] Todos fazem login no Firebase
- [ ] Detecções aparecem no Serial Monitor
- [ ] Logs salvos no banco de dados (MongoDB)

---

## 🎯 Próximos passos

Depois que tudo estiver funcionando:
1. Teste afastar os ESP32 (a detecção para quando RSSI < -80)
2. Teste mudar a stack de um ESP32 para "Python" (não deve fazer network)
3. Crie posts via Postman e veja o feed social
4. Implemente notificações quando houver match de proximidade

Boa sorte! 🚀
