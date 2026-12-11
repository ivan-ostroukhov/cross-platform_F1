package com.example.apex.domain

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Race(
    val id: Int,
    val name: String,
    val circuitId: Int,
    val circuitName: String,
    val city: String,
    val country: String,
    val date: String,
    val round: Int
)
