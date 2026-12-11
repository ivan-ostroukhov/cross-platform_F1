package com.example.apex.presentation.screens.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apex.domain.Race
import f1archive.shared.generated.resources.Res
import f1archive.shared.generated.resources.add_to_favorites
import f1archive.shared.generated.resources.ic_star_filled
import f1archive.shared.generated.resources.ic_star_outline
import f1archive.shared.generated.resources.remove_from_favorites
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RaceCard(
    race: Race,
    isFavorite: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val cardColors = if (isSelected) {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    } else {
        CardDefaults.cardColors()
    }

    val border = if (isSelected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        null
    }

    Card(
        onClick = onClick,
        colors = cardColors,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 4.dp,
                vertical = 4.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = race.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = race.circuitName,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "${race.city}, ${race.country}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = race.date,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Image(
                    painter = painterResource(
                        if (isFavorite) Res.drawable.ic_star_filled else Res.drawable.ic_star_outline
                    ),
                    contentDescription = stringResource(
                        if (isFavorite) {
                            Res.string.remove_from_favorites
                        } else {
                            Res.string.add_to_favorites
                        }
                    ),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
