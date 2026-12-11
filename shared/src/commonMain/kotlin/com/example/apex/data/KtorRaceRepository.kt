package com.example.apex.data

import com.example.apex.data.cache.RaceCacheStore
import com.example.apex.data.remote.F1ApiService
import com.example.apex.domain.Circuit
import com.example.apex.domain.Driver
import com.example.apex.domain.Race
import com.example.apex.domain.RaceDetails
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KtorRaceRepository(
    private val cacheStore: RaceCacheStore,
    private val apiService: F1ApiService = F1ApiService()
) : RaceRepository {

    private val racesCache = mutableMapOf<Int, Race>()
    private val detailsCache = mutableMapOf<Int, RaceDetails>()
    private val circuitCache = mutableMapOf<Int, Circuit>()

    override suspend fun getRaces(limit: Int, offset: Int): RacesPage {
        return withContext(Dispatchers.Default) {
            try {
                val response = apiService.getRaces(limit = limit, offset = offset)
                val raceDtos = response.mrData.raceTable?.races ?: emptyList()

                val mapped = raceDtos.mapIndexed { index, dto ->
                    val roundInt = dto.round?.toIntOrNull() ?: (offset + index + 1)
                    val circuitIntId = dto.circuit?.circuitId?.hashCode() ?: roundInt

                    val circuit = Circuit(
                        id = circuitIntId,
                        name = dto.circuit?.circuitName ?: "",
                        city = dto.circuit?.location?.locality ?: "",
                        country = dto.circuit?.location?.country ?: ""
                    )
                    circuitCache[circuitIntId] = circuit
                    cacheStore.saveCircuit(circuitIntId, circuit)

                    val race = Race(
                        id = roundInt,
                        name = dto.raceName ?: "",
                        circuitId = circuitIntId,
                        circuitName = dto.circuit?.circuitName ?: "",
                        city = dto.circuit?.location?.locality ?: "",
                        country = dto.circuit?.location?.country ?: "",
                        date = dto.date ?: "",
                        round = roundInt
                    )
                    racesCache[roundInt] = race
                    race
                }

                cacheStore.saveRaces(racesCache.values.sortedBy { it.round })

                RacesPage(
                    races = mapped,
                    isFromCache = false,
                    endReached = mapped.size < limit
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                if (offset == 0) {
                    val cached = cacheStore.loadRaces()
                    if (cached.isNotEmpty()) {
                        cached.forEach { race ->
                            racesCache[race.id] = race
                            circuitCache[race.circuitId] = Circuit(
                                id = race.circuitId,
                                name = race.circuitName,
                                city = race.city,
                                country = race.country
                            )
                        }
                        return@withContext RacesPage(
                            races = cached,
                            isFromCache = true,
                            endReached = true
                        )
                    }
                }
                throw e
            }
        }
    }

    override suspend fun getRaceDetails(id: Int): RaceDetailsResult? {
        return withContext(Dispatchers.Default) {
            try {
                var race = racesCache[id] ?: cacheStore.loadRaces().find { it.id == id }
                if (race == null) {
                    val page = getRaces(limit = 100, offset = 0)
                    race = page.races.find { it.id == id } ?: return@withContext null
                }

                val circuit = circuitCache[race.circuitId]
                    ?: cacheStore.loadCircuit(race.circuitId)
                    ?: Circuit(
                        id = race.circuitId,
                        name = race.circuitName,
                        city = race.city,
                        country = race.country
                    )

                val response = apiService.getRaceResults(round = id)
                val raceWithResults = response.mrData.raceTable?.races?.firstOrNull()
                val results = raceWithResults?.results ?: emptyList()

                val drivers = results.mapIndexed { index, resDto ->
                    val driverDto = resDto.driver
                    val driverIdInt = driverDto?.driverId?.hashCode() ?: (index + 1)
                    val num = driverDto?.permanentNumber?.toIntOrNull()
                        ?: resDto.number?.toIntOrNull()
                        ?: (index + 1)

                    Driver(
                        id = driverIdInt,
                        firstName = driverDto?.givenName ?: "",
                        lastName = driverDto?.familyName ?: "",
                        number = num
                    )
                }

                val details = RaceDetails(
                    race = race,
                    circuit = circuit,
                    drivers = drivers
                )

                detailsCache[id] = details
                cacheStore.saveRaceDetails(id, details)
                cacheStore.saveCircuit(circuit.id, circuit)

                RaceDetailsResult(
                    details = details,
                    isFromCache = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val cached = detailsCache[id] ?: cacheStore.loadRaceDetails(id)
                if (cached != null) {
                    detailsCache[id] = cached
                    return@withContext RaceDetailsResult(
                        details = cached,
                        isFromCache = true
                    )
                }
                throw e
            }
        }
    }

    override suspend fun getCircuit(id: Int): Circuit? {
        return withContext(Dispatchers.Default) {
            circuitCache[id]?.let { return@withContext it }

            try {
                getRaces(limit = 100, offset = 0)
                circuitCache[id] ?: cacheStore.loadCircuit(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val cached = cacheStore.loadCircuit(id)
                    ?: cacheStore.loadRaces()
                        .find { it.circuitId == id }
                        ?.let {
                            Circuit(
                                id = it.circuitId,
                                name = it.circuitName,
                                city = it.city,
                                country = it.country
                            )
                        }
                if (cached != null) {
                    circuitCache[id] = cached
                    return@withContext cached
                }
                throw e
            }
        }
    }

    override suspend fun getDrivers(): List<Driver> {
        return emptyList()
    }
}
