package com.example.bladebarber.features.client.data.repositories

import com.example.bladebarber.core.network.ApiErrorMapper
import com.example.bladebarber.features.client.data.datasources.remote.ClientRemoteDataSource
import com.example.bladebarber.features.client.data.mappers.ClientDashboardMapper
import com.example.bladebarber.features.client.domain.entities.ClientDashboardSummary
import com.example.bladebarber.features.client.domain.repositories.ClientRepository

class ClientRepositoryImpl(
    private val remoteDataSource: ClientRemoteDataSource
) : ClientRepository {
    override suspend fun getDashboard(): ClientDashboardSummary =
        try {
            ClientDashboardMapper.toSummary(remoteDataSource.getDashboard())
        } catch (exception: Exception) {
            throw ApiErrorMapper.map(exception)
        }
}
