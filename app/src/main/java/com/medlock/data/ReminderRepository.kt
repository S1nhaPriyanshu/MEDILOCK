package com.medlock.data

import android.content.Context
import android.content.SharedPreferences
import com.medlock.model.MedicineReminder
import com.medlock.model.Repeat
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local repository for persisting medicine reminders and device configuration.
 * Includes in-memory caching to eliminate redundant disk reads during UI rendering.
 */
class ReminderRepository(
    private val prefs: SharedPreferences
) {
    constructor(context: Context) : this(
        context.getSharedPreferences("reminders", Context.MODE_PRIVATE)
    )

    private var cachedReminders: List<MedicineReminder>? = null

    /**
     * Gets the configured device host IP address (default: "192.168.4.1").
     */
    fun getDeviceHost(): String {
        return prefs.getString("device_host", "192.168.4.1") ?: "192.168.4.1"
    }

    /**
     * Persists the device host IP address.
     */
    fun setDeviceHost(host: String) {
        prefs.edit().putString("device_host", host.trim()).apply()
    }

    /**
     * Retrieves all saved medicine reminders.
     * Uses memory cache for instant UI rendering.
     */
    fun all(): List<MedicineReminder> {
        cachedReminders?.let { return it }
        return reload()
    }

    /**
     * Forces a reload from persistent SharedPreferences storage into the memory cache.
     */
    fun reload(): List<MedicineReminder> {
        val loaded = runCatching {
            val jsonString = prefs.getString("items", "[]") ?: "[]"
            val array = JSONArray(jsonString)
            val list = ArrayList<MedicineReminder>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    MedicineReminder(
                        id = obj.getInt("id"),
                        medicine = obj.getString("medicine"),
                        hour = obj.getInt("hour"),
                        minute = obj.getInt("minute"),
                        repeat = Repeat.valueOf(obj.getString("repeat")),
                        compartment = obj.optInt("compartment", 1),
                        dosage = obj.optString("dosage", "1 Tablet"),
                        message = obj.optString("message", ""),
                        takenToday = obj.optBoolean("takenToday", false)
                    )
                )
            }
            list
        }.getOrDefault(emptyList())
        cachedReminders = loaded
        return loaded
    }

    /**
     * Saves or updates a medicine reminder in storage and cache.
     */
    fun save(reminder: MedicineReminder) {
        val current = all().filter { it.id != reminder.id }
        val updated = current + reminder
        cachedReminders = updated
        persist(updated)
    }

    /**
     * Deletes a medicine reminder by its unique ID.
     */
    fun delete(id: Int) {
        val updated = all().filter { it.id != id }
        cachedReminders = updated
        persist(updated)
    }

    /**
     * Updates the adherence/taken status of a reminder for today.
     */
    fun markTaken(id: Int, taken: Boolean) {
        val updated = all().map {
            if (it.id == id) it.copy(takenToday = taken) else it
        }
        cachedReminders = updated
        persist(updated)
    }

    /**
     * Clears all saved reminders.
     */
    fun clear() {
        cachedReminders = emptyList()
        prefs.edit().remove("items").apply()
    }

    private fun persist(reminders: List<MedicineReminder>) {
        val array = JSONArray()
        for (item in reminders) {
            val obj = JSONObject()
                .put("id", item.id)
                .put("medicine", item.medicine)
                .put("hour", item.hour)
                .put("minute", item.minute)
                .put("repeat", item.repeat.name)
                .put("compartment", item.compartment)
                .put("dosage", item.dosage)
                .put("message", item.message)
                .put("takenToday", item.takenToday)
            array.put(obj)
        }
        prefs.edit().putString("items", array.toString()).apply()
    }
}
