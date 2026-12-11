package com.example.apex.domain

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Driver(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val number: Int
)
