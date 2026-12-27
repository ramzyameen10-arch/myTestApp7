package com.ramzyameen.ittisali

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ProfileEntry(
    val id: String,
    val displayName: String,
    val uri: String
)

class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("ittisali_profiles", Context.MODE_PRIVATE)

    fun loadProfiles(): List<ProfileEntry> {
        val raw = prefs.getString("items", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    ProfileEntry(
                        id = obj.optString("id"),
                        displayName = obj.optString("name", "تكوين"),
                        uri = obj.optString("uri", "")
                    )
                )
            }
        }
    }

    fun addProfileFromUri(uri: String, customName: String?): ProfileEntry {
        val trimmed = uri.trim()
        val fragmentName = trimmed.substringAfter("#", "").takeIf { it.isNotBlank() }
        val resolvedName = customName?.trim()?.takeIf { it.isNotEmpty() }
            ?: fragmentName
            ?: "تكوين ${loadProfiles().size + 1}"
        val entry = ProfileEntry(
            id = System.currentTimeMillis().toString(),
            displayName = resolvedName,
            uri = trimmed
        )
        val current = loadProfiles().toMutableList()
        current.add(0, entry)
        saveProfiles(current)
        setSelectedId(entry.id)
        return entry
    }

    fun getSelectedId(): String? = prefs.getString("selected_id", null)

    fun setSelectedId(id: String) {
        prefs.edit().putString("selected_id", id).apply()
    }

    private fun saveProfiles(list: List<ProfileEntry>) {
        val arr = JSONArray()
        for (item in list) {
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.displayName)
                    .put("uri", item.uri)
            )
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }
}
