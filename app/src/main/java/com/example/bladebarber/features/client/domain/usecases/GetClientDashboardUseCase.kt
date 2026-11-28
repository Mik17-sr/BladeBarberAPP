package com.example.bladebarber.features.client.domain.usecases

import com.example.bladebarber.features.client.domain.repositories.ClientRepository

class GetClientDashboardUseCase(private val repository: ClientRepository) {
    suspend operator fun invoke() = repository.getDashboard()
}
