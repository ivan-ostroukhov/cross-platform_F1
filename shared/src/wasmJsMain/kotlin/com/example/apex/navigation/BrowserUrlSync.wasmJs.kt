package com.example.apex.navigation

import kotlinx.browser.window
import org.w3c.dom.events.Event

actual fun readInitialBrowserRoute(): Route? {
    return try {
        parseHashPathToRoute(window.location.hash)
    } catch (_: Throwable) {
        null
    }
}

actual fun updateBrowserUrl(route: Route) {
    try {
        val targetHash = route.toHashPath()
        if (window.location.hash != targetHash) {
            window.location.hash = targetHash
        }
    } catch (_: Throwable) {
    }
}

actual fun observeBrowserUrlChanges(onRouteChanged: (Route) -> Unit): () -> Unit {
    val listener: (Event) -> Unit = {
        try {
            val route = parseHashPathToRoute(window.location.hash)
            if (route != null) {
                onRouteChanged(route)
            }
        } catch (_: Throwable) {
        }
    }
    return try {
        window.addEventListener("hashchange", listener)
        val cleanup: () -> Unit = {
            try {
                window.removeEventListener("hashchange", listener)
            } catch (_: Throwable) {
            }
        }
        cleanup
    } catch (_: Throwable) {
        {}
    }
}
