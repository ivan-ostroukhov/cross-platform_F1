package com.example.apex.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apex.presentation.viewmodels.RaceDetailsUiState
import f1archive.shared.generated.resources.Res
import f1archive.shared.generated.resources.add_to_favorites
import f1archive.shared.generated.resources.back
import f1archive.shared.generated.resources.circuit
import f1archive.shared.generated.resources.city
import f1archive.shared.generated.resources.country
import f1archive.shared.generated.resources.date
import f1archive.shared.generated.resources.drivers
import f1archive.shared.generated.resources.error_loading
import f1archive.shared.generated.resources.ic_star_filled
import f1archive.shared.generated.resources.ic_star_outline
import f1archive.shared.generated.resources.loading
import f1archive.shared.generated.resources.offline_mode_banner
import f1archive.shared.generated.resources.open_circuit
import f1archive.shared.generated.resources.race_not_found
import f1archive.shared.generated.resources.refresh
import f1archive.shared.generated.resources.remove_from_favorites
import f1archive.shared.generated.resources.retry
import f1archive.shared.generated.resources.stage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RaceDetailsScreen(
    state: RaceDetailsUiState,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onCircuitClick: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (state.isOffline) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(Res.string.offline_mode_banner),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onRetry) {
                        Text(text = stringResource(Res.string.refresh))
                    }
                }
            }
        }

        when {
            state.isLoading -> {
                CircularProgressIndicator()
                Text(
                    text = stringResource(Res.string.loading),
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            state.isError -> {
                Text(text = stringResource(Res.string.error_loading))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(text = stringResource(Res.string.retry))
                }
            }

            state.notFound -> {
                Text(text = stringResource(Res.string.race_not_found))
            }

            state.details != null -> {
                val details = state.details

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = details.race.name,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    IconButton(onClick = onToggleFavorite) {
                        Image(
                            painter = painterResource(
                                if (state.isFavorite) {
                                    Res.drawable.ic_star_filled
                                } else {
                                    Res.drawable.ic_star_outline
                                }
                            ),
                            contentDescription = stringResource(
                                if (state.isFavorite) {
                                    Res.string.remove_from_favorites
                                } else {
                                    Res.string.add_to_favorites
                                }
                            ),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Text(
                    text = "${stringResource(Res.string.stage)}: ${details.race.round}"
                )

                Text(
                    text = "${stringResource(Res.string.date)}: ${details.race.date}"
                )

                Text(
                    text = "${stringResource(Res.string.city)}: ${details.race.city}"
                )

                Text(
                    text = "${stringResource(Res.string.country)}: ${details.race.country}"
                )

                Text(
                    text = "${stringResource(Res.string.circuit)}: ${details.circuit.name}"
                )

                Button(
                    onClick = { onCircuitClick(details.circuit.id) },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(text = stringResource(Res.string.open_circuit))
                }

                Text(
                    text = stringResource(Res.string.drivers),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 24.dp)
                )

                details.drivers.forEach { driver ->
                    Text(
                        text = "#${driver.number} ${driver.firstName} ${driver.lastName}"
                    )
                }
            }
        }

        if (showBackButton) {
            Button(
                onClick = onBack,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(text = stringResource(Res.string.back))
            }
        }
    }
}
