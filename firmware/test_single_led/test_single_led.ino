// Minimal Test: Blink Box 1 LED (D5 / GPIO14) and Onboard LED (D4 / GPIO2)
#define PIN_LED_BOX1 14  // NodeMCU D5 (GPIO14)
#define PIN_BUILTIN_LED 2 // NodeMCU D4 (GPIO2)

void setup() {
  pinMode(PIN_LED_BOX1, OUTPUT);
  pinMode(PIN_BUILTIN_LED, OUTPUT);
}

void loop() {
  digitalWrite(PIN_LED_BOX1, HIGH);
  digitalWrite(PIN_BUILTIN_LED, LOW); // Active LOW onboard LED ON
  delay(1000);
  digitalWrite(PIN_LED_BOX1, LOW);
  digitalWrite(PIN_BUILTIN_LED, HIGH); // Active LOW onboard LED OFF
  delay(1000);
}
