#include "MAX30102.h"
#include "Pulse.h"
#include <avr/pgmspace.h>
#include <avr/sleep.h>

#include <Adafruit_GFX.h>
#include <Adafruit_TFTLCD.h>
#include <Wire.h>

// --- BROCHES ECRAN TFT ---
#define LCD_CS    A3
#define LCD_CD    A2
#define LCD_WR    A1
#define LCD_RD    A0
#define LCD_RESET -1

Adafruit_TFTLCD tft(LCD_CS, LCD_CD, LCD_WR, LCD_RD, LCD_RESET);

// --- CAPTEURS ---
MAX30102 sensor;
Pulse pulseIR;
Pulse pulseRed;

#define LM35_PIN A6
#define LED      LED_BUILTIN

// ID en texte (évite overflow int)
const char* DEVICE_ID = "12345876";

// Envoi
unsigned long lastSend = 0;
const unsigned long SEND_PERIOD_MS = 600000; // 10 minutes

const byte RATE_SIZE = 6;
byte rates[RATE_SIZE];
byte rateSpot = 0;

int beatAvg = 0;
int SPO2f = 0;
float tempCorps = 0.0;

bool draw_Red = false;
uint8_t sleep_counter = 0;
unsigned long lastBeat = 0;
unsigned long displaytime = 0;
unsigned long envSensorTime = 0;
bool led_on = false;

const uint8_t spo2_table[184] PROGMEM = { 95, 95, 95, 3, 2, 1 };

void print_digit(int x, int y, long val, char c = ' ', uint8_t field = 3, const int BIG = 2) {
  uint8_t ff = field;
  do {
    char ch = (val != 0) ? val % 10 + '0' : c;
    tft.drawChar(x + BIG * (ff - 1) * 6, y, ch, 0xFFFF, 0x0000, BIG);
    val = val / 10;
    --ff;
  } while (ff > 0);
}

void go_sleep() {
  tft.fillScreen(0x0000);
  delay(10);
  sensor.off();
  delay(10);
  set_sleep_mode(SLEEP_MODE_PWR_DOWN);
  sleep_mode();
}

void draw_tft(int msg) {
  static int last_msg = -1;

  if (msg != last_msg) {
    tft.fillScreen(0x0000);
    tft.setTextColor(0xFFFF, 0x0000);

    if (msg == 2) {
      tft.setTextSize(2);
      tft.setCursor(10, 20);  tft.print(F("BPM:"));
      tft.setCursor(10, 70);  tft.print(F("SpO2(%):"));
      tft.setCursor(10, 130); tft.print(F("T.Corps:"));
    }
    last_msg = msg;
  }

  tft.setTextColor(0xFFFF, 0x0000);

  switch (msg) {
    case 0:
      tft.setTextSize(3);
      tft.setCursor(30, 100);
      tft.print(F("DEVICE ERROR"));
      break;

    case 1:
      tft.setTextSize(3);
      tft.setCursor(30, 80);  tft.print(F("PLACE YOUR"));
      tft.setCursor(80, 130); tft.print(F("FINGER"));
      break;

    case 2:
      print_digit(140, 10, beatAvg, ' ', 3, 4);
      print_digit(140, 60, SPO2f,  ' ', 3, 4);

      tft.setTextSize(3);
      tft.setCursor(140, 125);
      tft.print(tempCorps, 1); tft.print(" C ");
      break;

    case 3:
      tft.setTextSize(3);
      tft.setCursor(30, 80);  tft.print(F("Health"));
      tft.setCursor(30, 130); tft.print(F("Monitor"));
      break;

    case 4:
      tft.setTextSize(3);
      tft.setCursor(60, 100); tft.print(F("OFF IN "));
      tft.drawChar(200, 100, 10 - sleep_counter / 10 + '0', 0xFFFF, 0x0000, 3);
      tft.drawChar(225, 100, 's', 0xFFFF, 0x0000, 3);
      break;
  }
}

void lireLM35() {
  int analogValue = analogRead(LM35_PIN);
  float voltage = analogValue * (5.0 / 1023.0);
  tempCorps = voltage * 100.0;
}

void sendVitalsToESP01() {
  // Format: VITALS,temperature,oxygen,heart_rate,ID
  Serial.print("VITALS,");
  Serial.print(tempCorps, 1); Serial.print(",");
  Serial.print(SPO2f);        Serial.print(",");
  Serial.print(beatAvg);      Serial.print(",");
  Serial.print(DEVICE_ID);
  Serial.print("\n");
}

void setup(void) {
  // Serial matériel D0/D1 => ESP-01
  Serial.begin(9600);

  tft.reset();
  uint16_t identifier = tft.readID();
  if (identifier == 0x0101 || identifier == 0x0000 || identifier == 0xFFFF || identifier == 0xD3D3) {
    identifier = 0x9341;
  }
  tft.begin(identifier);
  tft.setRotation(1);
  tft.fillScreen(0x0000);

  pinMode(LED, OUTPUT);
  for (byte i = 0; i < RATE_SIZE; i++) rates[i] = 0;

  draw_tft(3);

  Wire.begin();
  delay(3000);

  if (!sensor.begin()) {
    draw_tft(0);
    while (1);
  }
  sensor.setup();
}

void loop() {
  sensor.check();
  unsigned long now = millis();

  if (now - envSensorTime > 1000) {
    lireLM35();
    envSensorTime = now;
    if (beatAvg > 0) draw_tft(2);
  }

  if (!sensor.available()) return;

  uint32_t irValue = sensor.getIR();
  uint32_t redValue = sensor.getRed();
  sensor.nextSample();

  if (irValue < 5000) {
    draw_tft(sleep_counter <= 50 ? 1 : 4);
    delay(200);
    ++sleep_counter;

    if (sleep_counter > 100) {
      go_sleep();
      sleep_counter = 0;
    }

    for (byte i = 0; i < RATE_SIZE; i++) rates[i] = 0;
    rateSpot = 0;
    beatAvg = 0;
    SPO2f = 0;
    lastBeat = now;

  } else {
    sleep_counter = 0;

    int16_t IR_signal  = pulseIR.dc_filter(irValue);
    int16_t Red_signal = pulseRed.dc_filter(redValue);

    bool beatRed = pulseRed.isBeat(pulseRed.ma_filter(Red_signal));
    bool beatIR  = pulseIR.isBeat(pulseIR.ma_filter(IR_signal));

    if (draw_Red ? beatRed : beatIR) {
      unsigned long delta = now - lastBeat;
      lastBeat = now;

      if (delta > 300 && delta < 1500) {
        long btpm = 60000 / (long)delta;
        rates[rateSpot++] = (byte)btpm;
        rateSpot %= RATE_SIZE;

        int sum = 0, count = 0;
        for (byte i = 0; i < RATE_SIZE; i++) {
          if (rates[i] != 0) { sum += rates[i]; count++; }
        }
        if (count > 0) beatAvg = sum / count;

        digitalWrite(LED, HIGH);
        led_on = true;

        long numerator   = (pulseRed.avgAC() * pulseIR.avgDC()) / 256;
        long denominator = (pulseRed.avgDC() * pulseIR.avgAC()) / 256;
        int RX100 = (denominator > 0) ? (numerator * 100) / denominator : 999;

        SPO2f = (10400 - RX100 * 17 + 50) / 100;
        if (SPO2f > 100) SPO2f = 100;
        if (SPO2f < 0)   SPO2f = 0;
      }
    }

    if (now - displaytime > 250) {
      displaytime = now;
      if (beatAvg > 0) draw_tft(2);
    }

    if (now - lastSend >= SEND_PERIOD_MS && beatAvg > 0) {
      lastSend = now;
      sendVitalsToESP01();
    }
  }

  if (led_on && (now - lastBeat) > 25) {
    digitalWrite(LED, LOW);
    led_on = false;
  }
}