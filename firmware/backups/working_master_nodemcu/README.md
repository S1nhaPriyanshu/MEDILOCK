# MEDILOCK — Verified Working Firmware Backup

**Backup Timestamp**: September 25, 2026  
**Hardware Target**: NodeMCU ESP-12E (ESP8266EX, 4MB Flash)  
**Board Settings**: DIO mode, 40MHz, 115200 baud  

### Included Files:
1. `nodemcu_master_working_latest.bin`: Exact binary currently executing on the hardware.
2. `nodemcu_master_verified_20260925_214935.bin`: Timestamped immutable copy of this build.
3. `nodemcu_medlock_standalone_verified.ino`: Complete source sketch matching this build.
4. `restore_working_firmware.sh`: Executable one-step script to flash this backup.

### Features Verified in This Backup:
- **Buzzer**: 100% silent at boot, only chirps/pulses during active medication alerts.
- **LED Isolation**: Strict 1-to-1 mapping for Box 1 (D5/GPIO14), Box 2 (D6/GPIO12), Box 3 (D7/GPIO13), Box 4 (D8/GPIO15).
- **Time Sync**: Dual-engine (DS3231 RTC + software epoch counter via millis) with fallback support.
- **Reminders**: `/api/reminder` schedule table programming + auto-alert at scheduled time.
- **Alarm Stop on Pill Taken**: Automatically silences buzzer and turns off box LED when pill is marked taken in app.
- **SoftAP**: `SmartPillBox` / `PillBox123` on `192.168.4.1`.

### How to Rollback / Restore:
```bash
# Ensure serial port permissions
sudo chmod 666 /dev/ttyUSB0

# Run the rollback script
cd "/home/priyanshu/MY Files/MEDILOCK/firmware/backups/working_master_nodemcu"
./restore_working_firmware.sh
```
Or directly via esptool:
```bash
python3 -m esptool --port /dev/ttyUSB0 --baud 115200 write-flash -fm dio -fs 4MB 0x0 nodemcu_master_working_latest.bin
```
