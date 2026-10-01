#!/bin/bash
# ==============================================================================
# MEDILOCK — Instant Firmware Rollback Script
# Restores the verified working master build (Buzzer silent, 1-to-1 Box LEDs,
# Dual-engine RTC time sync, Reminders alarm schedule table, and SoftAP 192.168.4.1).
# ==============================================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BIN_PATH="$SCRIPT_DIR/nodemcu_master_working_latest.bin"
PORT="${1:-/dev/ttyUSB0}"

if [ ! -f "$BIN_PATH" ]; then
    echo "[ERROR] Backup binary not found at: $BIN_PATH"
    exit 1
fi

echo "====================================================="
echo " Restoring MEDILOCK Working Firmware to $PORT..."
echo "====================================================="

python3 -m esptool --port "$PORT" --baud 115200 write-flash -fm dio -fs 4MB 0x0 "$BIN_PATH"

echo "====================================================="
echo " Rollback Complete! Rebooting NodeMCU into SmartPillBox AP."
echo "====================================================="
