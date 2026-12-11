package com.example.apex.data.cache

import com.example.apex.data.storage.KeyValueStorage
import com.example.apex.domain.Circuit
import com.example.apex.domain.Race
import com.example.apex.domain.RaceDetails
import kotlinx.serialization.json.Json

class RaceCacheStore(
    private val storage: KeyValueStorage
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun loadRaces(): List<Race> {
        val raw = storage.getString(KEY_RACES) ?: return emptyList()
        return try {
            json.decodeFromString<List<Race>>(raw)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun saveRaces(races: List<Race>) {
        try {
            storage.putString(KEY_RACES, json.encodeToString(races))
        } catch (_: Throwable) {
        }
    }

    fun loadRaceDetails(raceId: Int): RaceDetails? {
        val raw = storage.getString("$KEY_RACE_DETAILS_PREFIX$raceId") ?: return null
        return try {
            json.decodeFromString<RaceDetails>(raw)
        } catch (_: Throwable) {
            null
        }
    }

    fun saveRaceDetails(raceId: Int, details: RaceDetails) {
        try {
            storage.putString("$KEY_RACE_DETAILS_PREFIX$raceId", json.encodeToString(details))
        } catch (_: Throwable) {
        }
    }

    fun loadCircuit(circuitId: Int): Circuit? {
        val raw = storage.getString("$KEY_CIRCUIT_PREFIX$circuitId") ?: return null
        return try {
            json.decodeFromString<Circuit>(raw)
        } catch (_: Throwable) {
            null
        }
    }

    fun saveCircuit(circuitId: Int, circuit: Circuit) {
        try {
            storage.putString("$KEY_CIRCUIT_PREFIX$circuitId", json.encodeToString(circuit))
        } catch (_: Throwable) {
        }
    }

    private companion object {
        const val KEY_RACES = "cache_races_v1"
        const val KEY_RACE_DETAILS_PREFIX = "cache_race_details_v1_"
        const val KEY_CIRCUIT_PREFIX = "cache_circuit_v1_"
    }
}
