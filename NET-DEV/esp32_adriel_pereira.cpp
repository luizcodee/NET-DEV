/*
 * ESP32 - ADRIEL PEREIRA
 * 
 * INSTRUÇÕES:
 * 1. Copie este código para src/main.cpp
 * 2. Ajuste WIFI_SSID, WIFI_PASSWORD e BACKEND_URL
 * 3. Ajuste FIREBASE_API_KEY
 * 4. Ajuste MY_USER_ID com o ID retornado pelo backend
 * 5. Upload no ESP32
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
#define FIREBASE_EMAIL    "adriel.pereira@proxnet.com"
#define FIREBASE_PASSWORD "senha123"
#define MY_USER_ID        2  // ← AJUSTE COM O ID RETORNADO PELO BACKEND!
#define MY_STACK          "Java"

#define WIFI_SSID         "SUA_REDE"        // ← AJUSTE!
#define WIFI_PASSWORD     "SUA_SENHA"       // ← AJUSTE!
#define BACKEND_URL       "http://192.168.1.9:8080"  // ← AJUSTE COM SEU IP!
#define FIREBASE_API_KEY  "SUA_FIREBASE_API_KEY"     // ← AJUSTE!
// ─────────────────────────────────────────────────────────────────────────────

#define BLE_PREFIX        "PROXNET_"
#define SCAN_INTERVAL_MS  5000
#define COOLDOWN_MS       300000

String myBleName = String(BLE_PREFIX) + MY_STACK + "_" + MY_USER_ID;
String firebaseIdToken = "";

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

bool firebaseLogin() {
  HTTPClient http;
  String url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + String(FIREBASE_API_KEY);
  http.begin(url);
  http.addHeader("Content-Type", "application/json");

  StaticJsonDocument<256> body;
  body["email"] = FIREBASE_EMAIL;
  body["password"] = FIREBASE_PASSWORD;
  body["returnSecureToken"] = true;
  String bodyStr;
  serializeJson(body, bodyStr);

  int code = http.POST(bodyStr);
  if (code == 200) {
    StaticJsonDocument<1024> resp;
    deserializeJson(resp, http.getString());
    firebaseIdToken = resp["idToken"].as<String>();
    Serial.println("[Firebase] Login OK - Adriel Pereira");
    http.end();
    return true;
  }
  Serial.printf("[Firebase] Login falhou: %d\n", code);
  http.end();
  return false;
}

void reportProximity(long detectedUserId, int rssi) {
  if (firebaseIdToken.isEmpty()) {
    Serial.println("[HTTP] Sem token Firebase, tentando login...");
    if (!firebaseLogin()) return;
  }

  HTTPClient http;
  http.begin(String(BACKEND_URL) + "/api/proximity/detect");
  http.addHeader("Content-Type", "application/json");
  http.addHeader("Authorization", "Bearer " + firebaseIdToken);

  StaticJsonDocument<128> body;
  body["originUserId"]   = MY_USER_ID;
  body["detectedUserId"] = detectedUserId;
  body["rssi"]           = rssi;
  String bodyStr;
  serializeJson(body, bodyStr);

  int code = http.POST(bodyStr);
  Serial.printf("[HTTP] /api/proximity/detect → %d (origin=%d detected=%ld rssi=%d)\n",
                code, MY_USER_ID, detectedUserId, rssi);

  if (code == 401) firebaseIdToken = "";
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

  firebaseLogin();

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
