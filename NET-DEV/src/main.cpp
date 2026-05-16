/*
 * PROXNET - ESP32 BLE Proximity Detection
 *
 * Configurações que DEVEM ser alteradas em cada ESP32:
 *   - FIREBASE_EMAIL / FIREBASE_PASSWORD  → credenciais do usuário no Firebase Auth
 *   - MY_USER_ID                          → ID do usuário no banco (Long)
 *   - MY_STACK                            → stack do usuário (deve ser igual nos dois para fazer network)
 *
 * Configurações compartilhadas (iguais nos 3):
 *   - WIFI_SSID / WIFI_PASSWORD
 *   - BACKEND_URL
 *   - FIREBASE_API_KEY
 */

#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEAdvertising.h>
#include <BLEScan.h>
#include <BLEAdvertisedDevice.h>
#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>
#include <RTClib.h>

// ─── CONFIGURAR POR ESP32 ────────────────────────────────────────────────────
#define MY_USER_ID        2  // ✓ Luiz henrique
#define MY_STACK          "Java"
// ─────────────────────────────────────────────────────────────────────────────

// ─── CONFIGURAÇÕES COMPARTILHADAS ────────────────────────────────────────────
#define WIFI_SSID         "Ezequiel"
#define WIFI_PASSWORD     "Henry58377450"
#define BACKEND_URL       "http://192.168.1.2:8080"
// ─────────────────────────────────────────────────────────────────────────────

#define BLE_PREFIX        "PROXNET_"
#define SCAN_INTERVAL_MS  5000
#define COOLDOWN_MS       300000  // 5 minutos entre detecções do mesmo par
#define RTC_SYNC_INTERVAL 60000   // Enviar timestamp RTC a cada 1 minuto

// Prefixo do nome BLE anunciado: PROXNET_Java_1  (stack_userId)
String myBleName = String(BLE_PREFIX) + MY_STACK + "_" + MY_USER_ID;

RTC_DS3231 rtc;
unsigned long lastRtcSync = 0;

// Cooldown: guarda o último timestamp de detecção por userId detectado
struct DetectionRecord {
  long userId;
  unsigned long lastDetectedAt;
};
#define MAX_TRACKED 10
DetectionRecord detectionHistory[MAX_TRACKED];
int detectionCount = 0;

// ─── COOLDOWN ────────────────────────────────────────────────────────────────
bool isOnCooldown(long userId) {
  for (int i = 0; i < detectionCount; i++) {
    if (detectionHistory[i].userId == userId) {
      return (millis() - detectionHistory[i].lastDetectedAt) < COOLDOWN_MS;
    }
  }
  return false;
}

void updateCooldown(long userId) {
  for (int i = 0; i < detectionCount; i++) {
    if (detectionHistory[i].userId == userId) {
      detectionHistory[i].lastDetectedAt = millis();
      return;
    }
  }
  if (detectionCount < MAX_TRACKED) {
    detectionHistory[detectionCount++] = {userId, millis()};
  }
}

// ─── BACKEND: POST /api/proximity/detect ─────────────────────────────────────
void reportProximity(long detectedUserId, int rssi) {
  HTTPClient http;
  http.begin(String(BACKEND_URL) + "/api/proximity/detect");
  http.addHeader("Content-Type", "application/json");

  StaticJsonDocument<128> body;
  body["originUserId"]   = MY_USER_ID;
  body["detectedUserId"] = detectedUserId;
  body["rssi"]           = rssi;
  String bodyStr;
  serializeJson(body, bodyStr);

  int code = http.POST(bodyStr);
  Serial.printf("[HTTP] /api/proximity/detect → %d (origin=%d detected=%ld rssi=%d)\n",
                code, MY_USER_ID, detectedUserId, rssi);
  http.end();
}

// ─── RTC: POST /api/rtc/sync ─────────────────────────────────────────────────
void syncRtcTimestamp() {
  if (!rtc.begin()) {
    Serial.println("[RTC] Módulo não encontrado, pulando sync.");
    return;
  }

  DateTime now = rtc.now();
  char timestamp[25];
  sprintf(timestamp, "%04d-%02d-%02dT%02d:%02d:%02d",
          now.year(), now.month(), now.day(),
          now.hour(), now.minute(), now.second());

  HTTPClient http;
  http.begin(String(BACKEND_URL) + "/api/rtc/sync");
  http.addHeader("Content-Type", "application/json");

  StaticJsonDocument<128> body;
  body["deviceId"] = String("esp32_") + MY_USER_ID;
  body["timestamp"] = timestamp;
  String bodyStr;
  serializeJson(body, bodyStr);

  int code = http.POST(bodyStr);
  Serial.printf("[RTC] Sync → %d | %s\n", code, timestamp);
  http.end();
}

// ─── BLE SCAN CALLBACK ───────────────────────────────────────────────────────
class ProxnetScanCallback : public BLEAdvertisedDeviceCallbacks {
  void onResult(BLEAdvertisedDevice device) override {
    String name = device.getName().c_str();

    // Filtra apenas dispositivos PROXNET
    if (!name.startsWith(BLE_PREFIX)) return;

    // Formato esperado: PROXNET_<stack>_<userId>
    String payload = name.substring(strlen(BLE_PREFIX)); // "Java_2"
    int sep = payload.lastIndexOf('_');
    if (sep < 0) return;

    String detectedStack  = payload.substring(0, sep);   // "Java"
    long   detectedUserId = payload.substring(sep + 1).toInt(); // 2

    // Ignora a si mesmo
    if (detectedUserId == MY_USER_ID) return;

    Serial.printf("[BLE] Detectado: %s | stack=%s userId=%ld rssi=%d\n",
                  name.c_str(), detectedStack.c_str(), detectedUserId, device.getRSSI());

    if (detectedStack != MY_STACK) {
      Serial.println("[BLE] Stacks diferentes, sem network.");
      return;
    }

    if (isOnCooldown(detectedUserId)) {
      Serial.printf("[BLE] userId=%ld em cooldown, ignorando.\n", detectedUserId);
      return;
    }

    Serial.printf("[NETWORK] Match! Stack=%s com userId=%ld\n", MY_STACK, detectedUserId);
    updateCooldown(detectedUserId);
    reportProximity(detectedUserId, device.getRSSI());
  }
};

// ─── SETUP ───────────────────────────────────────────────────────────────────
void setup() {
  Serial.begin(115200);

  // WiFi
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("[WiFi] Conectando");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.printf("\n[WiFi] Conectado: %s\n", WiFi.localIP().toString().c_str());

  // RTC init
  if (rtc.begin()) {
    Serial.println("[RTC] DS3231 inicializado");
    if (rtc.lostPower()) {
      Serial.println("[RTC] Perdeu energia, ajustando hora...");
      rtc.adjust(DateTime(F(__DATE__), F(__TIME__)));
    }
  } else {
    Serial.println("[RTC] DS3231 não encontrado (opcional)");
  }

  // BLE init
  BLEDevice::init(myBleName.c_str());

  // Advertise (anunciar presença)
  BLEAdvertising* adv = BLEDevice::getAdvertising();
  adv->setScanResponse(true);
  adv->start();
  Serial.printf("[BLE] Anunciando como: %s\n", myBleName.c_str());

  // Scanner
  BLEScan* scan = BLEDevice::getScan();
  scan->setAdvertisedDeviceCallbacks(new ProxnetScanCallback(), true);
  scan->setActiveScan(true);
  scan->setInterval(100);
  scan->setWindow(99);
}

// ─── LOOP ────────────────────────────────────────────────────────────────────
void loop() {
  // BLE scan
  BLEDevice::getScan()->start(5, false);
  delay(SCAN_INTERVAL_MS);
  BLEDevice::getScan()->clearResults();

  // RTC sync periódico
  if (millis() - lastRtcSync >= RTC_SYNC_INTERVAL) {
    syncRtcTimestamp();
    lastRtcSync = millis();
  }
}
