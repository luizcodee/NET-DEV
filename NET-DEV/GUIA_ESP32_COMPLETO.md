# 🚀 Guia Completo: Configurar 3 ESP32 para Proxnet

## 📦 O que você precisa

- ✅ 3 ESP32 físicos
- ✅ Cabo USB para conectar ao computador
- ✅ VS Code com PlatformIO instalado
- ✅ Backend Spring Boot rodando
- ✅ Postman instalado

---

## 🔐 PASSO 1: Criar usuários no Backend via Postman

### 1.1 - Criar usuário no backend

**Luiz Henrique:**
```http
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "name": "Luiz Henrique",
  "bio": "Desenvolvedor Backend",
  "stack": "Java",
  "position": "Desenvolvedor",
  "uuidBluetooth": "esp32_luiz_001"
}
```

**Anote o ID retornado!** Exemplo: `{"id": 2, "name": "Luiz Henrique", ...}`

### 1.2 - Repita para os outros 2 usuários:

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

**Anote os 3 IDs retornados!** Exemplo: 2, 3, 4

---

## 💻 PASSO 2: Configurar e fazer upload nos ESP32

### 2.1 - Descubra o IP do seu computador

**Windows:**
```cmd
ipconfig
```
Procure por "Endereço IPv4" (exemplo: 192.168.1.9)

### 2.2 - Configure o ESP32 #1 (Luiz Henrique)

1. **Conecte o primeiro ESP32 no USB**
2. **Copie o conteúdo do arquivo `esp32_luiz_henrique.cpp` para `src/main.cpp`**
3. **Edite as seguintes linhas:**

```cpp
#define MY_USER_ID        2  // ← Use o ID retornado pelo backend!

#define WIFI_SSID         "Nome_da_sua_rede_WiFi"
#define WIFI_PASSWORD     "Senha_do_WiFi"
#define BACKEND_URL       "http://192.168.1.9:8080"  // ← Use SEU IP!
```

4. **Faça o upload:**
   - Abra o terminal do PlatformIO (Ctrl+Shift+P → "PlatformIO: Upload")
   - Ou clique no ícone de seta (→) na barra inferior do VS Code

5. **Abra o Serial Monitor** (ícone de tomada 🔌) e verifique se aparece:
```
=== ESP32 - LUIZ HENRIQUE ===
[WiFi] Conectando...
[WiFi] Conectado: 192.168.1.X
[BLE] Anunciando como: PROXNET_Java_2
```

### 2.3 - Configure o ESP32 #2 (Joice Barbosa)

1. **Desconecte o ESP32 do Luiz**
2. **Conecte o segundo ESP32**
3. **Copie o conteúdo do arquivo `esp32_joice_barbosa.cpp` para `src/main.cpp`**
4. **Edite as mesmas variáveis (WiFi, IP, USER_ID = 3)**
5. **Faça o upload**

### 2.4 - Configure o ESP32 #3 (Adriel Pereira)

1. **Desconecte o ESP32 da Joice**
2. **Conecte o terceiro ESP32**
3. **Copie o conteúdo do arquivo `esp32_adriel_pereira.cpp` para `src/main.cpp`**
4. **Edite as mesmas variáveis (WiFi, IP, USER_ID = 4)**
5. **Faça o upload**

---

## 🧪 PASSO 3: Testar a detecção de proximidade

### 3.1 - Ligue os 3 ESP32 ao mesmo tempo
- Conecte todos em fontes USB (power bank, carregador de celular, etc.)
- Coloque-os próximos uns dos outros (menos de 5 metros)

### 3.2 - Monitore os logs
Conecte um ESP32 por vez no computador e abra o Serial Monitor. Você deve ver:

```
[BLE] Detectado: PROXNET_Java_3 | stack=Java userId=3 rssi=-45
[NETWORK] Match! Stack=Java com userId=3
[HTTP] /api/proximity/detect → 201 (origin=2 detected=3 rssi=-45)
```

### 3.3 - Verifique no banco de dados

**Via Postman:**
```http
GET http://localhost:8080/api/proximity/logs
```

---

## ❓ Troubleshooting

### Problema: ESP32 não conecta no WiFi
- ✅ Verifique se o SSID e senha estão corretos
- ✅ Certifique-se que é uma rede 2.4GHz (ESP32 não suporta 5GHz)

### Problema: HTTP 404 no /api/proximity/detect
- ✅ Verifique se o backend está rodando
- ✅ Confirme o IP e porta no BACKEND_URL

### Problema: ESP32 não detecta outros dispositivos
- ✅ Certifique-se que todos têm a mesma stack ("Java")
- ✅ Verifique se o BLE está funcionando (deve aparecer "Anunciando como: PROXNET_Java_X")
- ✅ Aproxime os dispositivos (menos de 5 metros)

---

## 📊 Resumo das configurações

| ESP32 | User ID | Nome BLE |
|-------|---------|----------|
| Luiz Henrique | 2 | PROXNET_Java_2 |
| Joice Barbosa | 3 | PROXNET_Java_3 |
| Adriel Pereira | 4 | PROXNET_Java_4 |

**Configurações iguais nos 3:**
- WIFI_SSID
- WIFI_PASSWORD
- BACKEND_URL
- MY_STACK = "Java"

---

## ✅ Checklist final

- [ ] 3 usuários criados no backend (via Postman)
- [ ] IDs dos usuários anotados (2, 3, 4)
- [ ] IP do computador descoberto
- [ ] Código configurado e enviado para ESP32 #1 (Luiz)
- [ ] Código configurado e enviado para ESP32 #2 (Joice)
- [ ] Código configurado e enviado para ESP32 #3 (Adriel)
- [ ] Todos os ESP32 conectam no WiFi
- [ ] Detecções aparecem no Serial Monitor
- [ ] Logs salvos no banco de dados

---

## 🎯 Próximos passos

Depois que tudo estiver funcionando:
1. Teste afastar os ESP32 (a detecção para quando RSSI < -80)
2. Teste mudar a stack de um ESP32 para "Python" (não deve fazer network)
3. Crie posts via Postman e veja o feed social

Boa sorte! 🚀
