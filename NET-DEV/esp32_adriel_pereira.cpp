/*
 * ESP32 - ADRIEL PEREIRA
 *
 * INSTRUÇÕES:
 * 1. Copie este código para src/main.cpp
 * 2. Ajuste WIFI_SSID, WIFI_PASSWORD e BACKEND_URL
 * 3. Upload no ESP32
 */

#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEAdvertising.h>
#include <BLEScan.h>
#include <BLEAdvertisedDevice.h>
#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>

// ─── CONFIGURAR ESTAS VARIÁVEIS ─────────────────────────────────────────────
#define MY_USER_ID        4
#define MY_STACK          "Java"

#define WIFI_SSID         "Ezequiel"
#define WIFI_PASSWORD     "Henry58377450"
#define BACKEND_URL       "http://192.168.1.2:8080"
// ─────────────────────────────────────────────────────────────────────────────

#define BLE_PREFIX        "PROXNET_"
#define SCAN_INTERVAL_MS  5000
#define COOLDOWN_MS       300000

String myBleName = String(BLE_PREFIX) + MY_STACK + "_" + MY_USER_ID;

struct DetectionRecord {
  long userId;
  unsigned long lastDetectedAt;
};
#define MAX_TRACKED 10
DetectionRecord detectionHistory[MAX_TRACKED];
int detectionCount = 0;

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

class ProxnetScanCallback : public BLEAdvertisedDeviceCallbacks {
  void onResult(BLEAdvertisedDevice device) override {
    String name = device.getName().c_str();
    if (!name.startsWith(BLE_PREFIX)) return;

    String payload = name.substring(strlen(BLE_PREFIX));
    int sep = payload.lastIndexOf('_');
    if (sep < 0) return;

    String detectedStack  = payload.substring(0, sep);
    long   detectedUserId = payload.substring(sep + 1).toInt();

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

void setup() {
  Serial.begin(115200);
  Serial.println("\n=== ESP32 - ADRIEL PEREIRA ===");

  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("[WiFi] Conectando");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.printf("\n[WiFi] Conectado: %s\n", WiFi.localIP().toString().c_str());

  BLEDevice::init(myBleName.c_str());
  BLEAdvertising* adv = BLEDevice::getAdvertising();
  adv->setScanResponse(true);
  adv->start();
  Serial.printf("[BLE] Anunciando como: %s\n", myBleName.c_str());

  BLEScan* scan = BLEDevice::getScan();
  scan->setAdvertisedDeviceCallbacks(new ProxnetScanCallback(), true);
  scan->setActiveScan(true);
  scan->setInterval(100);
  scan->setWindow(99);
}

void loop() {
  BLEDevice::getScan()->start(5, false);
  delay(SCAN_INTERVAL_MS);
  BLEDevice::getScan()->clearResults();
}
