package com.example.bladebarber.features.client.data.datasources.remote

import com.example.bladebarber.features.client.data.models.ClientDashboardDto

class ClientRemoteDataSource(private val api: ClientApi) {
    suspend fun getDashboard(): ClientDashboardDto = api.getDashboard()
}
