package com.example.apex.domain

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class RaceDetails(
    val race: Race,
    val circuit: Circuit,
    val drivers: List<Driver>
)
