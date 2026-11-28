package com.example.bladebarber.features.client.data.datasources.remote

import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import retrofit2.http.GET

interface ClientApi {
    @GET("client/dashboard")
    suspend fun getDashboard(): ClientDashboardDto
}
