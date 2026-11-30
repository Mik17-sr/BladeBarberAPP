package com.example.bladebarber.features.client.domain.entities

data class ClientDashboardSummary(
    val availableServices: Int,
    val upcomingAppointments: Int,
    val queueActive: Boolean,
    val services: List<String> = emptyList(),
    val barbers: List<String> = emptyList(),
    val posts: List<String> = emptyList(),
    val appointments: List<String> = emptyList()
)
