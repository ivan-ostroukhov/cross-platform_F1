package com.example.apex.navigation

actual fun readInitialBrowserRoute(): Route? = null

actual fun updateBrowserUrl(route: Route) = Unit

actual fun observeBrowserUrlChanges(onRouteChanged: (Route) -> Unit): () -> Unit = {}
