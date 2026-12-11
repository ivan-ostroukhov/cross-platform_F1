package com.example.apex.data.storage

import android.content.Context
import android.content.SharedPreferences

object AndroidStorageContext {
    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    internal fun get(): Context? = appContext
}

private class AndroidKeyValueStorage(
    private val prefs: SharedPreferences
) : KeyValueStorage {

    override fun getString(key: String): String? {
        return try {
            prefs.getString(key, null)
        } catch (_: Throwable) {
            null
        }
    }

    override fun putString(key: String, value: String) {
        try {
            prefs.edit().putString(key, value).apply()
        } catch (_: Throwable) {
        }
    }

    override fun remove(key: String) {
        try {
            prefs.edit().remove(key).apply()
        } catch (_: Throwable) {
        }
    }
}

private class InMemoryFallbackStorage : KeyValueStorage {
    private val map = mutableMapOf<String, String>()

    override fun getString(key: String): String? = map[key]

    override fun putString(key: String, value: String) {
        map[key] = value
    }

    override fun remove(key: String) {
        map.remove(key)
    }
}

actual fun createKeyValueStorage(): KeyValueStorage {
    val context = AndroidStorageContext.get()
    return if (context != null) {
        AndroidKeyValueStorage(
            context.getSharedPreferences("f1_archive_storage", Context.MODE_PRIVATE)
        )
    } else {
        InMemoryFallbackStorage()
    }
}
