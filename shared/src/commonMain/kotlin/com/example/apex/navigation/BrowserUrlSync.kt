package com.example.apex.navigation

fun Route.toHashPath(): String = when (this) {
    is Route.RaceList -> "#/races"
    is Route.RaceDetails -> "#/race/$raceId"
    is Route.CircuitDetails -> "#/circuit/$circuitId"
}

fun parseHashPathToRoute(hash: String): Route? {
    val cleaned = hash.trim().removePrefix("#").removePrefix("/")
    if (cleaned.isEmpty() || cleaned == "races") return Route.RaceList
    val segments = cleaned.split("/")
    if (segments.size == 2) {
        val id = segments[1].toIntOrNull() ?: return null
        return when (segments[0]) {
            "race" -> Route.RaceDetails(raceId = id)
            "circuit" -> Route.CircuitDetails(circuitId = id)
            else -> null
        }
    }
    return null
}

expect fun readInitialBrowserRoute(): Route?

expect fun updateBrowserUrl(route: Route)

expect fun observeBrowserUrlChanges(onRouteChanged: (Route) -> Unit): () -> Unit
