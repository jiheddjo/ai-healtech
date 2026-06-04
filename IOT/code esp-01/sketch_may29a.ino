#include <ESP8266WiFi.h>
#include <ESP8266HTTPClient.h>
#include <WiFiClient.h>
#include <WiFiManager.h>

const char* API_URL = "http://healtech.atwebpages.com/connection/insert_vitals.php";
const unsigned long CONFIG_PORTAL_TIMEOUT_S = 180;

static String urlEncode(const String& s) {
  String out;
  const char *hex = "0123456789ABCDEF";
  for (size_t i = 0; i < s.length(); i++) {
    uint8_t c = (uint8_t)s[i];
    // caractères "safe"
    if ((c >= 'a' && c <= 'z') ||
        (c >= 'A' && c <= 'Z') ||
        (c >= '0' && c <= '9') ||
        c == '-' || c == '_' || c == '.' || c == '~') {
      out += (char)c;
    } else {
      out += '%';
      out += hex[(c >> 4) & 0x0F];
      out += hex[c & 0x0F];
    }
  }
  return out;
}

void connectWiFiWithPortal() {
  WiFiManager wm;
  wm.setConfigPortalTimeout(CONFIG_PORTAL_TIMEOUT_S);

  bool ok = wm.autoConnect("ESP01-Setup");
  if (!ok) {
    ESP.restart();
    delay(1000);
  }
}

void setup() {
  Serial.begin(9600);
  delay(200);

  WiFi.mode(WIFI_STA);
  connectWiFiWithPortal();
}

void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    connectWiFiWithPortal();
  }

  if (!Serial.available()) return;

  String line = Serial.readStringUntil('\n');
  line.trim();

  if (!line.startsWith("VITALS,")) return;

  WiFiClient client;
  HTTPClient http;

  if (!http.begin(client, API_URL)) {
    return;
  }

  http.addHeader("Content-Type", "application/x-www-form-urlencoded");

  // IMPORTANT: encoder pour x-www-form-urlencoded
  String body = "data=" + urlEncode(line);

  int code = http.POST(body);
  // Tu peux lire la réponse si tu veux (debug)
  // String resp = http.getString();

  http.end();

  // (Optionnel) si tu veux renvoyer le code au Nano:
  // Serial.println(code);
}