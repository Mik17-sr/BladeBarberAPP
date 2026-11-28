package com.example.bladebarber.features.client.domain.repositories

import com.example.bladebarber.features.client.domain.entities.ClientDashboardSummary

interface ClientRepository {
    suspend fun getDashboard(): ClientDashboardSummary
}
