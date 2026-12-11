package com.example.apex

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.apex.data.KtorRaceRepository
import com.example.apex.data.cache.RaceCacheStore
import com.example.apex.data.storage.AppPreferencesStore
import com.example.apex.data.storage.createKeyValueStorage
import com.example.apex.navigation.Route
import com.example.apex.navigation.observeBrowserUrlChanges
import com.example.apex.navigation.readInitialBrowserRoute
import com.example.apex.navigation.updateBrowserUrl
import com.example.apex.presentation.locale.LocalAppLocale
import com.example.apex.presentation.screens.CircuitDetailsScreen
import com.example.apex.presentation.screens.RaceDetailsScreen
import com.example.apex.presentation.screens.RaceListScreen
import com.example.apex.presentation.theme.AppTheme
import com.example.apex.presentation.viewmodels.CircuitDetailsViewModel
import com.example.apex.presentation.viewmodels.RaceDetailsViewModel
import com.example.apex.presentation.viewmodels.RaceListViewModel
import f1archive.shared.generated.resources.Res
import f1archive.shared.generated.resources.app_title
import f1archive.shared.generated.resources.language_english
import f1archive.shared.generated.resources.language_russian
import f1archive.shared.generated.resources.select_race_placeholder
import f1archive.shared.generated.resources.theme_dark
import f1archive.shared.generated.resources.theme_light
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.stringResource

private val WIDE_LAYOUT_BREAKPOINT = 600.dp

private val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(
                Route.RaceList::class,
                Route.RaceList.serializer()
            )
            subclass(
                Route.RaceDetails::class,
                Route.RaceDetails.serializer()
            )
            subclass(
                Route.CircuitDetails::class,
                Route.CircuitDetails.serializer()
            )
        }
    }
}

@Composable
fun App() {
    val storage = remember { createKeyValueStorage() }
    val preferencesStore = remember { AppPreferencesStore(storage) }
    val cacheStore = remember { RaceCacheStore(storage) }
    val repository = remember { KtorRaceRepository(cacheStore = cacheStore) }

    var darkTheme by remember { mutableStateOf(preferencesStore.getDarkTheme()) }
    var language by remember { mutableStateOf(preferencesStore.getLanguage()) }

    val initialRoutes = remember {
        val browserRoute = readInitialBrowserRoute()
        if (browserRoute != null && browserRoute != Route.RaceList) {
            arrayOf(Route.RaceList, browserRoute)
        } else {
            arrayOf(Route.RaceList)
        }
    }

    val backStack = rememberNavBackStack(
        navConfig,
        *initialRoutes
    )

    val raceListViewModel = remember {
        RaceListViewModel(
            repository = repository,
            preferencesStore = preferencesStore
        )
    }

    val currentTopRoute = backStack.lastOrNull() as? Route ?: Route.RaceList

    LaunchedEffect(currentTopRoute) {
        updateBrowserUrl(currentTopRoute)
    }

    DisposableEffect(Unit) {
        val dispose = observeBrowserUrlChanges { route ->
            if (backStack.lastOrNull() != route) {
                while (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
                if (route != Route.RaceList) {
                    backStack.add(route)
                }
            }
        }
        onDispose { dispose() }
    }

    val openRaceDetails: (Int, Boolean) -> Unit = { raceId, isWide ->
        if (isWide) {
            while (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
            backStack.add(Route.RaceDetails(raceId = raceId))
        } else {
            backStack.add(Route.RaceDetails(raceId = raceId))
        }
    }

    AppTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(
            LocalAppLocale provides language
        ) {
            key(language) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(Res.string.app_title),
                                style = MaterialTheme.typography.titleLarge
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val next = !darkTheme
                                        darkTheme = next
                                        preferencesStore.setDarkTheme(next)
                                    }
                                ) {
                                    Text(
                                        text = if (darkTheme) {
                                            stringResource(Res.string.theme_light)
                                        } else {
                                            stringResource(Res.string.theme_dark)
                                        }
                                    )
                                }

                                Button(
                                    onClick = {
                                        val next = if (language == "ru") "en" else "ru"
                                        language = next
                                        preferencesStore.setLanguage(next)
                                    }
                                ) {
                                    Text(
                                        text = if (language == "ru") {
                                            stringResource(Res.string.language_english)
                                        } else {
                                            stringResource(Res.string.language_russian)
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { paddingValues ->
                    val raceListState by raceListViewModel.uiState.collectAsStateWithLifecycle()

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        val isWideLayout = maxWidth >= WIDE_LAYOUT_BREAKPOINT
                        val selectedRaceId = backStack
                            .filterIsInstance<Route.RaceDetails>()
                            .lastOrNull()
                            ?.raceId

                        if (isWideLayout) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .fillMaxHeight()
                                ) {
                                    RaceListScreen(
                                        state = raceListState,
                                        selectedRaceId = selectedRaceId,
                                        onSearchQueryChange = { query ->
                                            raceListViewModel.onSearchQueryChange(query)
                                        },
                                        onShowFavoritesOnlyChange = { onlyFavorites ->
                                            raceListViewModel.onShowFavoritesOnlyChange(onlyFavorites)
                                        },
                                        onToggleFavorite = { raceId ->
                                            raceListViewModel.onToggleFavorite(raceId)
                                        },
                                        onRaceClick = { raceId ->
                                            openRaceDetails(raceId, true)
                                        },
                                        onLoadNextPage = {
                                            raceListViewModel.loadNextPage()
                                        },
                                        onRetry = {
                                            raceListViewModel.loadInitialRaces()
                                        }
                                    )
                                }

                                VerticalDivider()

                                Box(
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .fillMaxHeight()
                                ) {
                                    when (val detailRoute = currentTopRoute) {
                                        is Route.RaceDetails -> {
                                            val viewModel = remember(detailRoute.raceId) {
                                                RaceDetailsViewModel(
                                                    raceId = detailRoute.raceId,
                                                    repository = repository,
                                                    preferencesStore = preferencesStore
                                                )
                                            }
                                            val state by viewModel.uiState.collectAsStateWithLifecycle()

                                            RaceDetailsScreen(
                                                state = state,
                                                showBackButton = false,
                                                onBack = {
                                                    backStack.removeLastOrNull()
                                                },
                                                onCircuitClick = { circuitId ->
                                                    backStack.add(
                                                        Route.CircuitDetails(circuitId = circuitId)
                                                    )
                                                },
                                                onToggleFavorite = {
                                                    viewModel.onToggleFavorite()
                                                },
                                                onRetry = {
                                                    viewModel.loadRace()
                                                }
                                            )
                                        }

                                        is Route.CircuitDetails -> {
                                            val viewModel = remember(detailRoute.circuitId) {
                                                CircuitDetailsViewModel(
                                                    circuitId = detailRoute.circuitId,
                                                    repository = repository
                                                )
                                            }
                                            val state by viewModel.uiState.collectAsStateWithLifecycle()

                                            CircuitDetailsScreen(
                                                state = state,
                                                onBack = {
                                                    backStack.removeLastOrNull()
                                                },
                                                onRetry = {
                                                    viewModel.loadCircuit()
                                                }
                                            )
                                        }

                                        is Route.RaceList -> {
                                            SelectRacePlaceholder()
                                        }
                                    }
                                }
                            }
                        } else {
                            NavDisplay(
                                backStack = backStack,
                                modifier = Modifier.fillMaxSize(),
                                transitionSpec = {
                                    slideInHorizontally(
                                        initialOffsetX = { it }
                                    ) togetherWith slideOutHorizontally(
                                        targetOffsetX = { -it }
                                    )
                                },
                                popTransitionSpec = {
                                    slideInHorizontally(
                                        initialOffsetX = { -it }
                                    ) togetherWith slideOutHorizontally(
                                        targetOffsetX = { it }
                                    )
                                },
                                entryProvider = entryProvider {
                                    entry<Route.RaceList> {
                                        RaceListScreen(
                                            state = raceListState,
                                            onSearchQueryChange = { query ->
                                                raceListViewModel.onSearchQueryChange(query)
                                            },
                                            onShowFavoritesOnlyChange = { onlyFavorites ->
                                                raceListViewModel.onShowFavoritesOnlyChange(onlyFavorites)
                                            },
                                            onToggleFavorite = { raceId ->
                                                raceListViewModel.onToggleFavorite(raceId)
                                            },
                                            onRaceClick = { raceId ->
                                                openRaceDetails(raceId, false)
                                            },
                                            onLoadNextPage = {
                                                raceListViewModel.loadNextPage()
                                            },
                                            onRetry = {
                                                raceListViewModel.loadInitialRaces()
                                            }
                                        )
                                    }

                                    entry<Route.RaceDetails> { route ->
                                        val viewModel = remember(route.raceId) {
                                            RaceDetailsViewModel(
                                                raceId = route.raceId,
                                                repository = repository,
                                                preferencesStore = preferencesStore
                                            )
                                        }
                                        val state by viewModel.uiState.collectAsStateWithLifecycle()

                                        RaceDetailsScreen(
                                            state = state,
                                            showBackButton = true,
                                            onBack = {
                                                backStack.removeLastOrNull()
                                            },
                                            onCircuitClick = { circuitId ->
                                                backStack.add(
                                                    Route.CircuitDetails(circuitId = circuitId)
                                                )
                                            },
                                            onToggleFavorite = {
                                                viewModel.onToggleFavorite()
                                            },
                                            onRetry = {
                                                viewModel.loadRace()
                                            }
                                        )
                                    }

                                    entry<Route.CircuitDetails> { route ->
                                        val viewModel = remember(route.circuitId) {
                                            CircuitDetailsViewModel(
                                                circuitId = route.circuitId,
                                                repository = repository
                                            )
                                        }
                                        val state by viewModel.uiState.collectAsStateWithLifecycle()

                                        CircuitDetailsScreen(
                                            state = state,
                                            onBack = {
                                                backStack.removeLastOrNull()
                                            },
                                            onRetry = {
                                                viewModel.loadCircuit()
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectRacePlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(Res.string.select_race_placeholder),
            style = MaterialTheme.typography.titleMedium
        )
    }
}
