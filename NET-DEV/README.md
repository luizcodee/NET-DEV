# NET-DEV - ESP32 BLE Proximity Detection

Código ESP32 para detecção de proximidade via Bluetooth Low Energy (BLE) integrado ao backend Proxnet.

## Configuração

Edite as constantes em `src/main.cpp`:

```cpp
// Por ESP32 (diferente em cada):
#define FIREBASE_EMAIL    "esp32_1@proxnet.com"
#define FIREBASE_PASSWORD "senha123"
#define MY_USER_ID        1
#define MY_STACK          "Java"

// Compartilhadas (iguais em todos):
#define WIFI_SSID         "SUA_REDE"
#define WIFI_PASSWORD     "SUA_SENHA"
#define BACKEND_URL       "http://192.168.1.9:8080"
#define FIREBASE_API_KEY  "SUA_FIREBASE_API_KEY"
```

## Upload

1. Instale PlatformIO no VS Code
2. Abra esta pasta
3. Conecte o ESP32
4. Execute: `PlatformIO: Upload`
