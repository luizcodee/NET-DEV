# Integração RTC DS3231 - NET-DEV

## Funcionalidades adicionadas

O ESP32 agora possui **duas funcionalidades integradas**:

1. **BLE Proximity Detection** (original)
   - Detecta outros ESP32 via Bluetooth
   - Envia logs para `/api/proximity/detect`

2. **RTC Timestamp Sync** (novo)
   - Lê hora do módulo DS3231
   - Envia timestamps para `/api/rtc/sync` a cada 1 minuto
   - Armazena no banco para visualização no Grafana

## Conexões físicas DS3231 → ESP32

```
DS3231          ESP32
------          -----
VCC    →        3.3V
GND    →        GND
SDA    →        GPIO 21 (I2C padrão)
SCL    →        GPIO 22 (I2C padrão)
```

## Configuração

### 1. Instalar dependências
O `platformio.ini` já inclui a biblioteca RTClib. Ao abrir o projeto no VSCode com PlatformIO, as dependências serão instaladas automaticamente.

### 2. Ajustar hora inicial (primeira vez)
Se o RTC estiver com hora errada, o código já ajusta automaticamente na primeira inicialização usando a hora de compilação.

Para forçar ajuste manual, adicione no `setup()`:
```cpp
rtc.adjust(DateTime(2024, 1, 15, 14, 30, 0)); // ano, mês, dia, hora, min, seg
```

### 3. Verificar funcionamento
No Serial Monitor (115200 baud), você verá:
```
[RTC] DS3231 inicializado
[RTC] Sync → 200 | 2024-01-15T14:30:00
```

## Backend - Endpoints usados

### POST /api/proximity/detect (BLE) — sem autenticação
```json
{
  "originUserId": 1,
  "detectedUserId": 2,
  "rssi": -65
}
```

### POST /api/rtc/sync (RTC - novo) — sem autenticação
```json
{
  "deviceId": "esp32_1",
  "timestamp": "2024-01-15T14:30:00"
}
```

## Grafana - Visualização

Após os dados serem enviados para o backend, configure o Grafana conforme `GRAFANA_SETUP.md` para visualizar:
- Time series dos timestamps
- Histórico de sincronizações
- Delay entre RTC e servidor

## Observações

- O módulo RTC é **opcional**: se não estiver conectado, o ESP32 continua funcionando normalmente (apenas BLE)
- A bateria CR2032 do DS3231 mantém a hora mesmo sem energia
- Intervalo de sync RTC: 60 segundos (configurável via `RTC_SYNC_INTERVAL`)
- Intervalo BLE scan: 5 segundos (configurável via `SCAN_INTERVAL_MS`)
