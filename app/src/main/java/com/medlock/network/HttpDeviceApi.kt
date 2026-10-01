package com.medlock.network

import com.medlock.model.ApiResult
import com.medlock.model.DeviceStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * HTTP client communicating with the local Smart Pill Box / Laptop prototype over Wi-Fi.
 * Supports /status, /display, and /reminder endpoints.
 */
class HttpDeviceApi {

    /**
     * Sanitizes and formats the host string into a clean base URL.
     * E.g. "192.168.1.100" -> "http://192.168.1.100"
     */
    fun base(host: String): String {
        val clean = host.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
        return "http://$clean"
    }

    /**
     * Queries the hardware device status (/api/status, /status, /api/state).
     * Includes automatic fallback to mDNS (http://medlock-box.local).
     */
    suspend fun status(host: String): DeviceStatus = withContext(Dispatchers.IO) {
        val targetHost = if (host.isBlank()) "192.168.4.1" else host
        try {
            val url = "${base(targetHost)}/api/status"
            val json = request(url, "GET", null)
            DeviceStatus(
                connected = json.optBoolean("connected", true),
                device = json.optString("device", "MEDILOCK Box"),
                message = json.optString("message", json.optString("status", "Device online"))
            )
        } catch (e: Exception) {
            try {
                val url = "${base(targetHost)}/status"
                val json = request(url, "GET", null)
                return@withContext DeviceStatus(
                    connected = json.optBoolean("connected", true),
                    device = json.optString("device", "MEDILOCK Box"),
                    message = json.optString("message", json.optString("status", "Device online"))
                )
            } catch (_: Exception) {}
            try {
                val url = "${base(targetHost)}/api/state"
                val json = request(url, "GET", null)
                return@withContext DeviceStatus(
                    connected = true,
                    device = "MEDILOCK Box",
                    message = "Device online"
                )
            } catch (_: Exception) {}
            // Fallback to mDNS if initial host is unreachable
            if (!targetHost.contains("medlock-box.local")) {
                try {
                    val fallbackUrl = "http://medlock-box.local/api/status"
                    val json = request(fallbackUrl, "GET", null)
                    return@withContext DeviceStatus(
                        connected = json.optBoolean("connected", true),
                        device = json.optString("device", "MEDILOCK Box"),
                        message = json.optString("message", json.optString("status", "Device online"))
                    )
                } catch (_: Exception) {}
            }
            DeviceStatus(
                connected = false,
                device = "None",
                message = e.message ?: "Connection failed"
            )
        }
    }

    /**
     * Sends a message to be displayed on the pill box LCD / OLED screen (/display).
     */
    suspend fun display(host: String, text: String): ApiResult = withContext(Dispatchers.IO) {
        val body = JSONObject().put("text", text)
        post(host, "/display", body)
    }

    /**
     * Synchronizes a medicine reminder to the hardware device (/reminder).
     * Includes dosage, compartment, and formatted lines for the OLED display.
     */
    suspend fun reminder(
        host: String,
        medicine: String,
        time: String,
        dosage: String = "1 Tablet",
        compartment: Int = 1
    ): ApiResult = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("medicine", medicine)
            .put("time", time)
            .put("dosage", dosage)
            .put("compartment", compartment)
            .put("section", compartment)
        post(host, "/reminder", body)
    }

    /**
     * Synchronizes current phone time to the hardware DS3231 Real-Time Clock (/api/rtc/sync and /api/time).
     */
    suspend fun syncTime(
        host: String,
        epochSeconds: Long = System.currentTimeMillis() / 1000
    ): ApiResult = withContext(Dispatchers.IO) {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
        val formatted = sdf.format(java.util.Date(epochSeconds * 1000))
        val body = JSONObject()
            .put("action", "SYNC_TIME")
            .put("epoch", epochSeconds)
            .put("datetime", formatted)

        // Try direct RTC sync endpoint first for instant hardware response
        try {
            val res = post(host, "/api/rtc/sync", body)
            if (res.success) {
                return@withContext res
            }
        } catch (_: Exception) {}
        try {
            val res = post(host, "/api/time", JSONObject().put("epoch", epochSeconds))
            if (res.success) {
                return@withContext res
            }
        } catch (_: Exception) {}
        try {
            val res = post(host, "/api/time/sync", body)
            if (res.success) {
                return@withContext res
            }
        } catch (_: Exception) {}
        post(host, "/sync-time", body)
    }

    /**
     * Commands the hardware to physically illuminate the LED and sound the alert for a specific box.
     */
    suspend fun locateCompartment(
        host: String,
        compartment: Int,
        medicine: String,
        dosage: String = "1 Tablet"
    ): ApiResult = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("command", "ALERT_START")
            .put("compartment", compartment)
            .put("section", compartment)
            .put("box_id", compartment)
            .put("medicine", medicine)
            .put("dosage", dosage)
        // Directly trigger alert for this specific compartment on the hardware
        val res = post(host, "/api/alert/trigger", body)
        runCatching { display(host, "B$compartment: ${medicine.take(8)}") }
        if (!res.success) {
            runCatching { post(host, "/api/test/led", body) }
        }
        res
    }

    /**
     * Commands the hardware to stop the alert for a specific box.
     */
    suspend fun stopCompartment(host: String, compartment: Int): ApiResult = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("command", "ALERT_STOP")
            .put("compartment", compartment)
            .put("section", compartment)
        val res = post(host, "/api/alert/stop", body)
        runCatching { post(host, "/api/stop", JSONObject()) }
        runCatching { display(host, "MEDILOCK Ready") }
        res
    }

    /**
     * Stops all active alarms, buzzers, and flashing LEDs across all compartments.
     */
    suspend fun stopAllAlerts(host: String): ApiResult = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("command", "ALERT_STOP_ALL")
            .put("action", "SILENCE_BUZZER")
        val res = post(host, "/api/alert/stop", body)
        runCatching { post(host, "/api/stop", JSONObject()) }
        runCatching { display(host, "MEDILOCK Ready") }
        res
    }

    /**
     * Queries the live detection status of all 4 pill box compartments.
     */
    suspend fun compartments(host: String): List<com.medlock.model.CompartmentInfo> = withContext(Dispatchers.IO) {
        try {
            val url = "${base(host)}/compartments"
            val json = request(url, "GET", null)
            val array = json.optJSONArray("compartments")
            if (array != null) {
                val list = mutableListOf<com.medlock.model.CompartmentInfo>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        com.medlock.model.CompartmentInfo(
                            id = obj.optInt("id", i + 1),
                            medicine = obj.optString("medicine").ifBlank { null },
                            hasPill = obj.optBoolean("hasPill", false),
                            isAlertActive = obj.optBoolean("isAlertActive", false)
                        )
                    )
                }
                list
            } else {
                defaultCompartments()
            }
        } catch (e: Exception) {
            defaultCompartments()
        }
    }

    private fun defaultCompartments(): List<com.medlock.model.CompartmentInfo> {
        return (1..4).map { com.medlock.model.CompartmentInfo(id = it) }
    }

    private suspend fun post(host: String, path: String, body: JSONObject): ApiResult = withContext(Dispatchers.IO) {
        val url = "${base(host)}$path"
        val response = request(url, "POST", body.toString())
        ApiResult(
            success = response.optBoolean("success", true),
            message = response.optString("message", response.optString("status", "Command executed successfully"))
        )
    }

    private fun request(urlString: String, method: String, body: String?): JSONObject {
        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            // Fast 2-second fail-fast timeouts prevent UI thread and coroutine lag
            conn.connectTimeout = 2000
            conn.readTimeout = 2000
            conn.setRequestProperty("Accept", "application/json")

            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                    os.flush()
                }
            }

            val responseCode = conn.responseCode
            val stream = if (responseCode in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val responseText = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }

            return if (responseText.isNotBlank()) {
                JSONObject(responseText)
            } else {
                JSONObject().put("status", if (responseCode in 200..299) "success" else "error")
            }
        } finally {
            conn.disconnect()
        }
    }
}
