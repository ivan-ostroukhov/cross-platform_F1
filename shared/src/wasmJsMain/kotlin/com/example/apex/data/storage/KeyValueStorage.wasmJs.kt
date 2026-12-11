package com.example.apex.data.storage

import kotlinx.browser.localStorage

private class WasmKeyValueStorage : KeyValueStorage {

    override fun getString(key: String): String? {
        return try {
            localStorage.getItem(key)
        } catch (_: Throwable) {
            null
        }
    }

    override fun putString(key: String, value: String) {
        try {
            localStorage.setItem(key, value)
        } catch (_: Throwable) {
        }
    }

    override fun remove(key: String) {
        try {
            localStorage.removeItem(key)
        } catch (_: Throwable) {
        }
    }
}

actual fun createKeyValueStorage(): KeyValueStorage = WasmKeyValueStorage()
