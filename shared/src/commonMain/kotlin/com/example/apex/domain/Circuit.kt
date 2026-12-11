package com.example.apex.domain

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Circuit(
    val id: Int,
    val name: String,
    val city: String,
    val country: String
)
