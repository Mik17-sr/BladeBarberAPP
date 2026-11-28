package com.example.bladebarber.features.client.data.mappers

import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.example.bladebarber.features.client.domain.entities.ClientDashboardSummary

object ClientDashboardMapper {
    fun toSummary(dto: ClientDashboardDto) = ClientDashboardSummary(
        availableServices = dto.services.size,
        upcomingAppointments = dto.appointments.count {
            it.status.equals("pending", ignoreCase = true) ||
                it.status.equals("confirmed", ignoreCase = true) ||
                it.status.equals("rescheduled", ignoreCase = true)
        },
        queueActive = dto.queueActive
    )
}
