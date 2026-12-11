package com.example.apex.data.storage

import java.io.File
import java.util.Properties

private class JvmKeyValueStorage(
    private val storageFile: File
) : KeyValueStorage {

    private val lock = Any()
    private val properties = Properties()

    init {
        loadFromDisk()
    }

    private fun loadFromDisk() {
        synchronized(lock) {
            try {
                if (storageFile.exists()) {
                    storageFile.inputStream().use { input ->
                        properties.load(input)
                    }
                }
            } catch (_: Throwable) {
                properties.clear()
            }
        }
    }

    private fun saveToDisk() {
        try {
            storageFile.parentFile?.mkdirs()
            storageFile.outputStream().use { output ->
                properties.store(output, "F1Archive key-value storage")
            }
        } catch (_: Throwable) {
        }
    }

    override fun getString(key: String): String? = synchronized(lock) {
        properties.getProperty(key)
    }

    override fun putString(key: String, value: String) {
        synchronized(lock) {
            properties.setProperty(key, value)
            saveToDisk()
        }
    }

    override fun remove(key: String) {
        synchronized(lock) {
            properties.remove(key)
            saveToDisk()
        }
    }
}

actual fun createKeyValueStorage(): KeyValueStorage {
    val homeDir = System.getProperty("user.home") ?: "."
    val file = File(File(homeDir, ".f1archive"), "storage.properties")
    return JvmKeyValueStorage(file)
}
