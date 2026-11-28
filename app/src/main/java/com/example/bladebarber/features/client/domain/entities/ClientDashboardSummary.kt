package com.example.bladebarber.features.client.domain.entities

data class ClientDashboardSummary(
    val availableServices: Int,
    val upcomingAppointments: Int,
    val queueActive: Boolean
)
