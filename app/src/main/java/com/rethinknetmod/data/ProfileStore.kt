package com.rethinknetmod.data

import android.content.Context
import com.rethinknetmod.model.ProxyProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Tiny SharedPreferences-backed store for proxy profiles.
 * Replace with Room/DataStore for production.
 */
class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("profiles", Context.MODE_PRIVATE)

    fun list(): List<ProxyProfile> {
        val raw = prefs.getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    ProxyProfile(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        config = o.getString("config"),
                        enabled = o.optBoolean("enabled", true)
                    )
                )
            }
        }
    }

    fun save(profile: ProxyProfile) {
        val items = list().filterNot { it.id == profile.id } + profile
        persist(items)
    }

    fun delete(id: String) {
        persist(list().filterNot { it.id == id })
    }

    fun setActive(id: String) {
        prefs.edit().putString(KEY_ACTIVE, id).apply()
    }

    fun active(): ProxyProfile? {
        val id = prefs.getString(KEY_ACTIVE, null) ?: return list().firstOrNull()
        return list().firstOrNull { it.id == id } ?: list().firstOrNull()
    }

    private fun persist(items: List<ProxyProfile>) {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("config", p.config)
                put("enabled", p.enabled)
            })
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    companion object {
        private const val KEY = "profiles_json"
        private const val KEY_ACTIVE = "active_profile_id"
    }
}
