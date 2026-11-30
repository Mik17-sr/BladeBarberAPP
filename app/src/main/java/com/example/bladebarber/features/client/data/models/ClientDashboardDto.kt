package com.example.bladebarber.features.client.data.models

import com.google.gson.annotations.SerializedName

data class ClientDashboardDto(
    val services: List<ServiceDto>,
    val barbers: List<BarberDto>,
    val posts: List<PostDto>,
    val appointments: List<AppointmentDto>,
    @SerializedName("queue_active")
    val queueActive: Boolean
)

data class ServiceDto(
    @SerializedName("service_id")
    val id: Int,
    val name: String,
    val description: String?,
    val price: Double,
    @SerializedName("duration_minutes")
    val durationMinutes: Int
)

data class BarberDto(
    @SerializedName("barber_id")
    val id: Int,
    @SerializedName("username")
    val user: PublicUserDto
)

data class PostDto(
    @SerializedName("post_id")
    val id: Int,
    val content: String,
    val date: String,
    val images: List<String>
)

data class AppointmentDto(
    @SerializedName("appointment_id")
    val id: Int,
    @SerializedName("appointment_date")
    val date: String,
    @SerializedName("appointment_time")
    val time: String,
    val status: String,
    @SerializedName("barber_id")
    val barberId: Int,
    val barber: PublicUserDto?,
    val services: List<ServiceDto>,
    val total: Double,
    @SerializedName("duration_minutes")
    val durationMinutes: Int
)

data class PublicUserDto(
    @SerializedName("user_id")
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val role: String,
    val photo: String?
)
