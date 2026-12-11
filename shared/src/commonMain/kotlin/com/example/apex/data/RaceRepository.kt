package com.example.apex.data

import androidx.compose.runtime.Immutable
import com.example.apex.domain.Circuit
import com.example.apex.domain.Driver
import com.example.apex.domain.Race
import com.example.apex.domain.RaceDetails

@Immutable
data class RacesPage(
    val races: List<Race>,
    val isFromCache: Boolean = false,
    val endReached: Boolean = false
)

@Immutable
data class RaceDetailsResult(
    val details: RaceDetails,
    val isFromCache: Boolean = false
)

interface RaceRepository {

    suspend fun getRaces(limit: Int = 10, offset: Int = 0): RacesPage

    suspend fun getRaceDetails(id: Int): RaceDetailsResult?

    suspend fun getCircuit(id: Int): Circuit?

    suspend fun getDrivers(): List<Driver>
}
